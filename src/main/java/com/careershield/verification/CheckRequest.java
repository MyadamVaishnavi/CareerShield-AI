package com.careershield.verification;

public record CheckRequest(
        String source,
        String messageText,
        String employer,
        String recruiterDomain,
        String jobUrl,
        String requisitionId) {

    public static CheckRequest empty() {
        return new CheckRequest(null, null, null, null, null, null);
    }
}
