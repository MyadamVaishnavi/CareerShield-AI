package com.careershield.ai;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Semaphore;

@Service
public final class AiWorkflow {

    private final AiSettings settings;
    private final AiProvider provider;
    private final Clock clock;
    private final AiConsentStore consent;
    private final Semaphore capacity;
    private final Map<String, Integer> minuteCounts = new HashMap<>();
    private long minuteWindow = -1;
    private long dayWindow = -1;
    private int dailyRequests;

    @Autowired
    public AiWorkflow(AiSettings settings, List<AiProvider> providers) {
        this(settings, providers, Clock.systemUTC());
    }

    AiWorkflow(AiSettings settings, List<AiProvider> providers, Clock clock) {
        this.settings = settings;
        this.provider = providers.stream().filter(candidate -> candidate.id().equals(settings.provider())).findFirst().orElse(null);
        this.clock = clock;
        this.consent = new AiConsentStore(clock);
        this.capacity = new Semaphore(settings.maxConcurrentRequests());
    }

    public boolean available() {
        return settings.enabled() && settings.deploymentApproved() && !settings.retentionNotice().isBlank()
                && provider != null && provider.configured();
    }

    public Preview preview(String raw, String session) {
        requireAvailable();
        if (raw == null || raw.isBlank() || raw.length() > 8_000) {
            throw new AiProblem(HttpStatus.BAD_REQUEST, "INVALID_EXCERPT", "Enter a recruitment excerpt up to 8,000 characters.");
        }
        String excerpt = AiRedactor.redact(raw);
        if (excerpt.isBlank() || excerpt.length() > settings.maxExcerptChars()) {
            throw new AiProblem(HttpStatus.BAD_REQUEST, "EXCERPT_LIMIT", "Shorten the excerpt before previewing.");
        }
        AiConsentStore.Ticket ticket = consent.issue(session, excerpt);
        return new Preview(ticket.id(), AiConsentStore.TTL.toSeconds(), ticket.csrf(), provider.recipient(),
                settings.retentionNotice(), new ModelPayload(excerpt));
    }

    public Extraction extract(Approval approval, String session, String csrf) {
        requireAvailable();
        if (!approval.consent()) {
            throw new AiProblem(HttpStatus.FORBIDDEN, "CONSENT_REQUIRED", "Explicit consent is required before sending.");
        }
        ModelPayload payload = approval.modelPayload();
        if (approval.previewId() == null || approval.previewId().length() != 43 || payload == null
                || payload.excerpt() == null || payload.excerpt().isBlank() || payload.excerpt().length() > settings.maxExcerptChars()) {
            throw new AiProblem(HttpStatus.BAD_REQUEST, "INVALID_APPROVAL", "Provide the exact excerpt and its preview identifier.");
        }
        consent.consume(approval.previewId(), session, csrf, payload.excerpt());
        if (!capacity.tryAcquire()) {
            throw limit();
        }
        try {
            reserveQuota(session, clock.instant());
            List<AiClaim> proposed;
            try {
                proposed = Objects.requireNonNull(provider.extract(payload.excerpt()));
            } catch (IOException | RuntimeException failure) {
                // Upstream exceptions can include payloads or credentials. Return a fixed fallback.
                return new Extraction("UNAVAILABLE", List.of(), "AI extraction is unavailable. The baseline report is unchanged.");
            }
            List<AiClaim> supported = proposed.stream().filter(Objects::nonNull)
                    .filter(claim -> supported(claim, payload.excerpt())).distinct().limit(8).toList();
            return new Extraction("COMPLETE", supported,
                    "These are supplemental excerpts for review. Baseline evidence and findings are unchanged.");
        } finally {
            capacity.release();
        }
    }

    private static boolean supported(AiClaim claim, String excerpt) {
        String quote = claim.quote();
        return claim.kind() != null && quote != null && quote.length() >= 5 && quote.length() <= 240
                && !quote.isBlank() && excerpt.contains(quote) && claim.kind().supports(quote);
    }

    private synchronized void reserveQuota(String session, Instant now) {
        long day = Math.floorDiv(now.getEpochSecond(), 86_400);
        long minute = Math.floorDiv(now.getEpochSecond(), 60);
        if (dayWindow != day) {
            dayWindow = day;
            dailyRequests = 0;
        }
        if (minuteWindow != minute) {
            minuteWindow = minute;
            minuteCounts.clear();
        }
        int used = minuteCounts.getOrDefault(session, 0);
        if (used >= settings.requestsPerMinute() || dailyRequests >= settings.requestsPerDay()) {
            throw limit();
        }
        minuteCounts.put(session, used + 1);
        dailyRequests++;
    }

    private void requireAvailable() {
        if (!available()) {
            throw new AiProblem(HttpStatus.SERVICE_UNAVAILABLE, "AI_DISABLED",
                    "Hosted AI extraction is unavailable. You can still use the baseline checks.");
        }
    }

    private static AiProblem limit() {
        return new AiProblem(HttpStatus.TOO_MANY_REQUESTS, "AI_USAGE_LIMIT",
                "AI usage is limited. The baseline checks remain available.");
    }

    public record ModelPayload(String excerpt) {}
    public record Approval(String previewId, boolean consent, ModelPayload modelPayload) {}
    public record Preview(String previewId, long expiresInSeconds, String csrfToken, String recipient,
                          String retentionNotice, ModelPayload modelPayload) {}
    public record Extraction(String aiStatus, List<AiClaim> supplementalFindings, String message) {}
}
