package com.careershield.risk;

import java.util.List;

public record RiskFinding(
        String ruleId,
        Category category,
        Severity severity,
        String explanation,
        List<Evidence> evidence,
        String nextAction) {

    public RiskFinding {
        evidence = List.copyOf(evidence);
    }

    public enum Category {
        PAYMENT, SENSITIVE_INFORMATION, MISLEADING_CLAIM, URL_DOMAIN, PRESSURE
    }

    public enum Severity {
        HIGH, MEDIUM
    }

    /** Message offsets cover the original input span; displayed evidence may be masked. */
    public record Evidence(Source source, String text, Integer startOffset, Integer endOffset) {

        public Evidence(Source source, String text) {
            this(source, text, null, null);
        }

        public enum Source {
            MESSAGE_EXCERPT, MESSAGE_URL, JOB_URL, RECRUITER_DOMAIN, REVIEWED_DOMAIN
        }
    }
}
