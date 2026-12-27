package com.careershield.verification;

import com.careershield.employer.Employer;
import com.careershield.employer.EmployerRegistry;
import com.careershield.employer.OpeningResult;
import com.careershield.employer.OpeningVerifier;
import com.careershield.risk.RiskFinding;
import com.careershield.risk.RiskInput;
import com.careershield.risk.RuleBasedRiskEngine;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import static com.careershield.risk.RiskFinding.Category.*;
import static com.careershield.verification.VerificationReport.State.*;

@Service
public final class VerificationService {

    private static final Set<String> SOURCES = Set.of("LINKEDIN", "NAUKRI", "WHATSAPP", "EMAIL", "OTHER");
    private final RuleBasedRiskEngine engine;
    private final EmployerRegistry employers;
    private final OpeningVerifier openings;

    public VerificationService(RuleBasedRiskEngine engine, EmployerRegistry employers, OpeningVerifier openings) {
        this.engine = engine;
        this.employers = employers;
        this.openings = openings;
    }

    public VerificationReport check(CheckRequest request) {
        validate(request);
        var employer = employers.find(request.employer());
        List<RiskFinding> findings = engine.evaluate(new RiskInput(
                request.messageText(), request.jobUrl(), request.recruiterDomain(),
                employer.map(Employer::reviewedDomains).orElseGet(Set::of)));
        OpeningResult opening = openings.check(employer, request.employer(), request.requisitionId());
        boolean hasMessage = present(request.messageText());
        return new VerificationReport("RULES_ONLY", List.of(
                openingCheck(opening),
                unresolved("CONTACT", "CONTACT_NOT_CORROBORATED", "Recruiter authorization has not been corroborated.",
                        "Confirm the outreach through a contact you find on the employer’s official website."),
                assessed("PAYMENT", findings, category -> category == PAYMENT, hasMessage,
                        "The rules found no payment indicator in the submitted text.", "Pause before paying any recruitment fee."),
                assessed("URL_DOMAIN", findings, category -> category == URL_DOMAIN, false,
                        "The destination or domain has not been independently corroborated.",
                        "Use the employer’s official site to find a trusted route."),
                assessed("MISLEADING_OR_SENSITIVE", findings, category -> category == MISLEADING_CLAIM
                                || category == SENSITIVE_INFORMATION || category == PRESSURE, hasMessage,
                        "The rules found no misleading claim, information request, or pressure indicator in the submitted text.",
                        "Confirm unexpected requests before sharing information.")),
                List.of("A published opening does not authenticate the sender or invitation.",
                        "This report cannot establish that an opportunity is genuine."), opening);
    }

    private static VerificationReport.Check openingCheck(OpeningResult opening) {
        String message = switch (opening.outcome()) {
            case EXACT_OFFICIAL_MATCH -> "The supplied identifier matched a published opening in the official source.";
            case NO_MATCHING_LISTING -> "No matching listing was found in the source checked.";
            case GUIDED_VERIFICATION_REQUIRED -> "Guided verification required. CareerShield has not confirmed this opening.";
            case UNSUPPORTED_EMPLOYER -> "The opening has not been checked against an employer source. This employer is outside the reviewed registry.";
            case EMPLOYER_REQUIRED -> "The opening has not been checked against an employer source. Enter the employer name to see available guidance.";
            case AMBIGUOUS_MATCH -> "More than one published listing matched the identifier.";
            case SOURCE_UNAVAILABLE -> "The official source did not return usable evidence.";
            case STALE_EVIDENCE -> "Only older source data is available. It does not confirm a current opening.";
        };
        String nextStep = opening.guidance() == null
                ? "Find the requisition independently on the employer’s careers site." : opening.guidance();
        var state = opening.outcome() == OpeningResult.Outcome.EXACT_OFFICIAL_MATCH ? CONFIRMED_EVIDENCE : UNRESOLVED;
        return new VerificationReport.Check("OPENING", state, opening.outcome().name(), message,
                List.of(), nextStep, List.of());
    }

    private static VerificationReport.Check assessed(String dimension, List<RiskFinding> findings,
                                                      Predicate<RiskFinding.Category> match, boolean checkedText,
                                                      String message, String nextStep) {
        List<RiskFinding> indicators = findings.stream().filter(finding -> match.test(finding.category())).toList();
        if (!indicators.isEmpty()) {
            return new VerificationReport.Check(dimension, SUSPICIOUS_INDICATOR, "RULE_MATCH",
                    "The local rules flagged evidence for review.",
                    indicators.stream().flatMap(finding -> finding.evidence().stream()).distinct().toList(),
                    nextStep, indicators);
        }
        if (dimension.equals("URL_DOMAIN")) {
            return unresolved(dimension, "DESTINATION_NOT_CORROBORATED", message, nextStep);
        }
        if (!checkedText) {
            return unresolved(dimension, "MESSAGE_NOT_PROVIDED", "No recruitment message was supplied for this check.",
                    "Paste a redacted message to review this evidence.");
        }
        return new VerificationReport.Check(dimension, NO_INDICATOR_OBSERVED, "NO_RULE_MATCH",
                message, List.of(), nextStep, List.of());
    }

    private static VerificationReport.Check unresolved(String dimension, String code, String message, String nextStep) {
        return new VerificationReport.Check(dimension, UNRESOLVED, code, message, List.of(), nextStep, List.of());
    }

    private static void validate(CheckRequest request) {
        length("messageText", request.messageText(), RuleBasedRiskEngine.MAX_MESSAGE_LENGTH);
        length("jobUrl", request.jobUrl(), 2048);
        length("employer", request.employer(), 120);
        length("recruiterDomain", request.recruiterDomain(), 254);
        length("requisitionId", request.requisitionId(), 80);
        if (present(request.source()) && !SOURCES.contains(request.source())) {
            throw new InvalidCheckException("source", "Choose a supported recruitment source.");
        }
        if (!(present(request.messageText()) || present(request.jobUrl()) || present(request.recruiterDomain())
                || present(request.employer()) || present(request.requisitionId()))) {
            throw new InvalidCheckException("messageText", "Enter a recruitment message or at least one job detail.");
        }
        if (present(request.jobUrl()) && !RuleBasedRiskEngine.supportsJobUrl(request.jobUrl().strip())) {
            throw new InvalidCheckException("jobUrl", "Enter a complete HTTP or HTTPS URL.");
        }
        if (present(request.recruiterDomain()) && !RuleBasedRiskEngine.supportsRecruiterDomain(request.recruiterDomain())) {
            throw new InvalidCheckException("recruiterDomain", "Enter a domain such as example.org, without an email address.");
        }
    }

    private static boolean present(String value) {
        return value != null && !value.isBlank();
    }

    private static void length(String field, String value, int maximum) {
        if (value != null && value.length() > maximum) {
            throw new InvalidCheckException(field, "Use " + maximum + " characters or fewer.");
        }
    }
}
