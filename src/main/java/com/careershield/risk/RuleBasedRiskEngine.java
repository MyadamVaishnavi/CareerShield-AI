package com.careershield.risk;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public final class RuleBasedRiskEngine {

    public static final int MAX_MESSAGE_LENGTH = 8_000;
    private static final int MAX_URL_LENGTH = 2_048;
    private static final int MAX_DOMAIN_LENGTH = 254;
    private static final int MAX_EVIDENCE_PER_RULE = 3;

    public static boolean supportsJobUrl(String value) {
        return value != null && HostRules.validWebUrl(value);
    }

    public static boolean supportsRecruiterDomain(String value) {
        return HostRules.normalizeDomain(value) != null;
    }

    /**
     * Evaluates an English recruitment excerpt locally. An empty list means no supported rule
     * matched; it makes no statement about the authenticity of the outreach.
     */
    public List<RiskFinding> evaluate(RiskInput input) {
        Objects.requireNonNull(input, "Risk input is required");
        enforceLength(input.messageText(), MAX_MESSAGE_LENGTH, "Recruitment text");
        enforceLength(input.jobUrl(), MAX_URL_LENGTH, "Job URL");
        enforceLength(input.recruiterDomain(), MAX_DOMAIN_LENGTH, "Recruiter domain");

        String message = input.messageText() == null ? "" : input.messageText();
        Map<RiskRule, List<RiskFinding.Evidence>> evidenceByRule = new LinkedHashMap<>();
        MessageRules.evaluate(message, (rule, evidence) -> addEvidence(evidenceByRule, rule, evidence));
        HostRules.evaluate(input, message, (rule, evidence) -> addEvidence(evidenceByRule, rule, evidence));
        return evidenceByRule.entrySet().stream()
                .map(entry -> entry.getKey().finding(entry.getValue()))
                .toList();
    }

    private static void addEvidence(Map<RiskRule, List<RiskFinding.Evidence>> findings, RiskRule rule,
                                    List<RiskFinding.Evidence> incoming) {
        List<RiskFinding.Evidence> existing = findings.computeIfAbsent(rule, ignored -> new ArrayList<>());
        List<RiskFinding.Evidence> additions = incoming.stream()
                .filter(evidence -> !existing.contains(evidence))
                .distinct()
                .toList();
        if (existing.size() + additions.size() <= MAX_EVIDENCE_PER_RULE) {
            existing.addAll(additions);
        }
    }

    private static void enforceLength(String value, int maximum, String label) {
        if (value != null && value.length() > maximum) {
            throw new IllegalArgumentException(label + " exceeds the supported length");
        }
    }
}
