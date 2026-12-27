package com.careershield.ai;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class AiWorkflowTest {

    private final AiProvider provider = mock(AiProvider.class);
    private final TestClock clock = new TestClock();

    @Test
    void previewIsRedactedAndNoProviderCallOccursBeforeConsent() throws IOException {
        AiWorkflow service = workflow(true, true, 20);
        var preview = service.preview("Pay INR 899 for the interview. Email sample@example.org or use "
                + "https://example.org/?key=demo. OTP: FictionalCode; Aadhaar: 1234 5678 9012; Bearer MOCK-secret-token.", "session");
        String excerpt = preview.modelPayload().excerpt();
        assertThat(excerpt).contains("Pay INR 899", "[redacted]")
                .doesNotContain("sample@example.org", "key=demo", "FictionalCode", "1234 5678 9012", "MOCK-secret-token");
        assertThatThrownBy(() -> service.extract(new AiWorkflow.Approval(preview.previewId(), false,
                preview.modelPayload()), "session", preview.csrfToken())).isInstanceOf(AiProblem.class);
        verify(provider, never()).extract(anyString());
    }

    @Test
    void blockingConfigurationCannotBeBypassedWithAProviderPresent() throws IOException {
        assertThat(workflow(true, false, 20).available()).isFalse();
        assertThat(workflow(false, true, 20).available()).isFalse();
        verify(provider, never()).extract(anyString());
    }

    @Test
    void alteredPayloadIsRejectedAndCannotReuseTheReceipt() throws IOException {
        AiWorkflow service = workflow(true, true, 20);
        var preview = service.preview("Pay INR 899.", "session");
        var edited = new AiWorkflow.Approval(preview.previewId(), true, new AiWorkflow.ModelPayload("Send a different text"));
        assertThatThrownBy(() -> service.extract(edited, "session", preview.csrfToken()))
                .isInstanceOfSatisfying(AiProblem.class, error -> assertThat(error.code()).isEqualTo("PREVIEW_CHANGED"));
        assertThatThrownBy(() -> service.extract(approve(preview), "session", preview.csrfToken()))
                .isInstanceOfSatisfying(AiProblem.class, error -> assertThat(error.code()).isEqualTo("PREVIEW_USED"));
        verify(provider, never()).extract(anyString());
    }

    @Test
    void enforcesSessionCsrfAndExpiry() throws IOException {
        AiWorkflow service = workflow(true, true, 20);
        var preview = service.preview("Pay INR 899.", "session");
        assertThatThrownBy(() -> service.extract(approve(preview), "other", preview.csrfToken()))
                .isInstanceOfSatisfying(AiProblem.class, error -> assertThat(error.status().value()).isEqualTo(403));
        assertThatThrownBy(() -> service.extract(approve(preview), "session", null))
                .isInstanceOfSatisfying(AiProblem.class, error -> assertThat(error.status().value()).isEqualTo(403));
        clock.now = clock.now.plus(Duration.ofMinutes(5));
        assertThatThrownBy(() -> service.extract(approve(preview), "session", preview.csrfToken()))
                .isInstanceOfSatisfying(AiProblem.class, error -> assertThat(error.status().value()).isEqualTo(410));
        verify(provider, never()).extract(anyString());
    }

    @Test
    void onlyReturnsGroundedCategoryQuotesAndReservesDailyQuota() throws IOException {
        AiWorkflow service = workflow(true, true, 1);
        var preview = service.preview("Pay INR 899 to attend the interview. We are genuine.", "session");
        var exact = new AiClaim(AiClaim.Kind.PAYMENT_LANGUAGE, "Pay INR 899 to attend the interview");
        when(provider.extract(preview.modelPayload().excerpt())).thenReturn(List.of(exact, exact,
                new AiClaim(AiClaim.Kind.PAYMENT_LANGUAGE, "Pay INR 1000"), new AiClaim(AiClaim.Kind.TIMING_LANGUAGE, "We are genuine.")));
        var result = service.extract(approve(preview), "session", preview.csrfToken());
        assertThat(result.supplementalFindings()).containsExactly(exact);
        var second = service.preview("Pay INR 999.", "another");
        assertThatThrownBy(() -> service.extract(approve(second), "another", second.csrfToken()))
                .isInstanceOfSatisfying(AiProblem.class, error -> assertThat(error.status().value()).isEqualTo(429));
        verify(provider, times(1)).extract(anyString());
    }

    @Test
    void providerFailureReturnsAnUnmodifiedBaselineFallbackWithoutLeakingDetails() throws IOException {
        AiWorkflow service = workflow(true, true, 20);
        var preview = service.preview("Payment required.", "session");
        when(provider.extract(anyString())).thenThrow(new IOException("FICTIONAL_SECRET"));
        var result = service.extract(approve(preview), "session", preview.csrfToken());
        assertThat(result.aiStatus()).isEqualTo("UNAVAILABLE");
        assertThat(result.supplementalFindings()).isEmpty();
        assertThat(result.message()).doesNotContain("FICTIONAL_SECRET");
    }

    private AiWorkflow workflow(boolean enabled, boolean approved, int dailyLimit) {
        when(provider.id()).thenReturn("fixture");
        when(provider.configured()).thenReturn(true);
        when(provider.recipient()).thenReturn("Fixture provider");
        return new AiWorkflow(new AiSettings(enabled, approved, "fixture", "Fictional retention notice.",
                2000, 4, 2, dailyLimit, 1, 256), List.of(provider), clock);
    }

    private static AiWorkflow.Approval approve(AiWorkflow.Preview preview) {
        return new AiWorkflow.Approval(preview.previewId(), true, preview.modelPayload());
    }

    private static final class TestClock extends Clock {
        private Instant now = Instant.parse("2026-01-01T00:00:00Z");
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return Clock.fixed(now, zone); }
        @Override public Instant instant() { return now; }
    }
}
