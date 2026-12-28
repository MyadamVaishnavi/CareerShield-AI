package com.careershield.risk;

import java.util.List;

import static com.careershield.risk.RiskFinding.Category.MISLEADING_CLAIM;
import static com.careershield.risk.RiskFinding.Category.PAYMENT;
import static com.careershield.risk.RiskFinding.Category.SENSITIVE_INFORMATION;
import static com.careershield.risk.RiskFinding.Category.URL_DOMAIN;
import static com.careershield.risk.RiskFinding.Severity.HIGH;
import static com.careershield.risk.RiskFinding.Severity.MEDIUM;

enum RiskRule {
    REQUIRED_FEE("PAY-001", PAYMENT, HIGH,
            "The message links a payment or deposit to a recruitment step.",
            "Pause payment and verify the requirement through the employer's official careers channel."),
    PAID_JOB_ACCESS("PAY-002", PAYMENT, HIGH,
            "The message offers access to jobs, referrals, or interviews in exchange for payment.",
            "Verify the advertised opening with the employer before buying access."),
    CREDENTIAL_REQUEST("DATA-001", SENSITIVE_INFORMATION, HIGH,
            "The message asks for an authentication secret or payment-card credential.",
            "Never share passwords, OTPs, or payment-card credentials with a recruiter. Verify the outreach through an independently sourced official channel."),
    EARLY_PERSONAL_DATA("DATA-002", SENSITIVE_INFORMATION, MEDIUM,
            "The message asks for identity or banking information with limited verified hiring context.",
            "Confirm the employer and purpose before sharing documents or financial details."),
    GUARANTEED_PLACEMENT("CLAIM-001", MISLEADING_CLAIM, MEDIUM,
            "The message promises guaranteed employment or selection. The claim needs independent confirmation.",
            "Ask the employer to confirm the role and selection process through its official careers channel."),
    URL_USER_INFO("URL-001", URL_DOMAIN, MEDIUM,
            "The link contains a user-info segment before the destination host, which can obscure where it goes.",
            "Use an independently sourced official link instead of opening the submitted destination."),
    PLAIN_HTTP("URL-002", URL_DOMAIN, MEDIUM,
            "The link uses HTTP, which does not encrypt the connection.",
            "Find the employer's official HTTPS page before submitting information."),
    DOMAIN_MISMATCH("URL-003", URL_DOMAIN, MEDIUM,
            "The destination or sender is outside the reviewed employer domains despite an official claim or a reviewed domain appearing in the address.",
            "Verify the actual destination with the employer using a trusted careers or contact page."),
    PRESSURE("PRESS-001", RiskFinding.Category.PRESSURE, MEDIUM,
            "The message uses a short deadline, threatened loss, or discourages independent verification.",
            "Pause and verify through an official channel before paying or sharing information.");

    private final String id;
    private final RiskFinding.Category category;
    private final RiskFinding.Severity severity;
    private final String explanation;
    private final String nextAction;

    RiskRule(String id, RiskFinding.Category category, RiskFinding.Severity severity,
             String explanation, String nextAction) {
        this.id = id;
        this.category = category;
        this.severity = severity;
        this.explanation = explanation;
        this.nextAction = nextAction;
    }

    RiskFinding finding(List<RiskFinding.Evidence> evidence) {
        return new RiskFinding(id, category, severity, explanation, evidence, nextAction);
    }
}
