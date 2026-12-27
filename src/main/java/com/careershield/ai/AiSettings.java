package com.careershield.ai;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("careershield.ai")
public record AiSettings(
        @DefaultValue("false") boolean enabled,
        @DefaultValue("false") boolean deploymentApproved,
        @DefaultValue("") String provider,
        @DefaultValue("") String retentionNotice,
        @DefaultValue("3000") int maxExcerptChars,
        @DefaultValue("8") int timeoutSeconds,
        @DefaultValue("2") int requestsPerMinute,
        @DefaultValue("20") int requestsPerDay,
        @DefaultValue("2") int maxConcurrentRequests,
        @DefaultValue("384") int maxOutputTokens) {

    public AiSettings {
        maxExcerptChars = bound(maxExcerptChars, 256, 6000);
        timeoutSeconds = bound(timeoutSeconds, 1, 10);
        requestsPerMinute = bound(requestsPerMinute, 1, 10);
        requestsPerDay = bound(requestsPerDay, 1, 500);
        maxConcurrentRequests = bound(maxConcurrentRequests, 1, 4);
        maxOutputTokens = bound(maxOutputTokens, 128, 768);
    }

    private static int bound(int value, int minimum, int maximum) {
        return Math.min(maximum, Math.max(minimum, value));
    }
}
