package com.careershield.employer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.careershield.employer.OpeningResult.Freshness.*;
import static com.careershield.employer.OpeningResult.Outcome.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class OpeningVerifierTest {

    private static final Instant START = Instant.parse("2026-01-01T09:00:00Z");
    private static final OfficialPosting POSTING = new OfficialPosting("fixture", "102", "EX-204",
            "Backend Developer", "Bengaluru, India", URI.create("https://careers.example.org/jobs/102"));
    private static final Employer FIXTURE = new Employer("fixture", "Fixture", Set.of(),
            URI.create("https://careers.example.org"), null, null, "EX-204", "Check the official board.",
            Set.of("careers.example.org"), new Employer.Source("fixture", "test-board"));

    private final EmployerAdapter adapter = mock(EmployerAdapter.class);
    private final MutableClock clock = new MutableClock();

    @Test
    void productionRegistryHasNoLiveBindingsWhileTheEligibilityGateIsOpen() {
        assertThat(new EmployerRegistry().reviewedEmployers())
                .allSatisfy(employer -> assertThat(employer.source())
                        .as("Automated eligibility for %s is pending", employer.name())
                        .isNull());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Accenture", "Amazon", "Walmart Global Tech", "CGI India", "Infosys Limited"})
    void guidedEmployersHaveReviewedLinksAndNeverTriggerAnAdapter(String name) {
        EmployerRegistry registry = new EmployerRegistry();
        var verifier = verifier();
        clearInvocations(adapter);
        var result = verifier.check(registry.find(name), name, "123");
        assertThat(result.outcome()).isEqualTo(GUIDED_VERIFICATION_REQUIRED);
        assertThat(result.freshness()).isEqualTo(NOT_CHECKED);
        assertThat(result.careersUrl().getScheme()).isEqualTo("https");
        assertThat(result.advisoryUrl().getScheme()).isEqualTo("https");
        assertThat(result.requisitionFormat()).isNotBlank();
        assertThat(result.posting()).isNull();
        verifyNoInteractions(adapter);
    }

    @Test
    void exactMatchUsesOnlyTheEmployerSourceAndKeepsTheCacheTimestamp() {
        when(adapter.load("test-board")).thenReturn(Optional.of(List.of(POSTING)));
        var verifier = verifier();
        var fresh = verifier.check(Optional.of(FIXTURE), "Fixture", " ex-204 ");
        assertThat(fresh.outcome()).isEqualTo(EXACT_OFFICIAL_MATCH);
        assertThat(fresh.freshness()).isEqualTo(FRESH);
        assertThat(fresh.posting()).isEqualTo(POSTING);
        clock.advance(Duration.ofMinutes(1));
        var cached = verifier.check(Optional.of(FIXTURE), "Fixture", "102");
        assertThat(cached.freshness()).isEqualTo(CACHED);
        assertThat(cached.retrievedAt()).isEqualTo(START);
        verify(adapter, times(1)).load("test-board");
    }

    @Test
    void partialIdsAndTitlesAreNotExactMatches() {
        when(adapter.load("test-board")).thenReturn(Optional.of(List.of(POSTING)));
        var verifier = verifier();
        assertThat(verifier.check(Optional.of(FIXTURE), "Fixture", "EX-20").outcome()).isEqualTo(NO_MATCHING_LISTING);
        assertThat(verifier.check(Optional.of(FIXTURE), "Fixture", "Backend Developer").outcome()).isEqualTo(NO_MATCHING_LISTING);
    }

    @Test
    void sharedRequisitionIdsAreAmbiguous() {
        var duplicate = new OfficialPosting("fixture", "103", "EX-204", "Backend Developer",
                "Pune, India", URI.create("https://careers.example.org/jobs/103"));
        when(adapter.load("test-board")).thenReturn(Optional.of(List.of(POSTING, duplicate)));
        var result = verifier().check(Optional.of(FIXTURE), "Fixture", "EX-204");
        assertThat(result.outcome()).isEqualTo(AMBIGUOUS_MATCH);
        assertThat(result.posting()).isNull();
    }

    @Test
    void outagePreservesHistoricalEvidenceOnlyWithinRetentionAndBacksOffRetries() {
        when(adapter.load("test-board")).thenReturn(Optional.of(List.of(POSTING)), Optional.empty());
        var verifier = verifier();
        verifier.check(Optional.of(FIXTURE), "Fixture", "EX-204");
        clock.advance(Duration.ofMinutes(16));
        var stale = verifier.check(Optional.of(FIXTURE), "Fixture", "EX-204");
        assertThat(stale.outcome()).isEqualTo(STALE_EVIDENCE);
        assertThat(stale.freshness()).isEqualTo(STALE);
        assertThat(stale.retrievedAt()).isEqualTo(START);
        assertThat(stale.posting()).isEqualTo(POSTING);
        verifier.check(Optional.of(FIXTURE), "Fixture", "missing");
        verify(adapter, times(2)).load("test-board");
        clock.advance(Duration.ofHours(24));
        var expired = verifier.check(Optional.of(FIXTURE), "Fixture", "EX-204");
        assertThat(expired.outcome()).isEqualTo(SOURCE_UNAVAILABLE);
        assertThat(expired.posting()).isNull();
        assertThat(expired.retrievedAt()).isNull();
    }

    @Test
    void unknownEmployerCannotSelectAnotherEmployersBoard() {
        var verifier = verifier();
        assertThat(verifier.check(Optional.empty(), "Fake CGI Recruiter", "102").outcome()).isEqualTo(UNSUPPORTED_EMPLOYER);
        assertThat(verifier.check(Optional.empty(), null, "102").outcome()).isEqualTo(EMPLOYER_REQUIRED);
        verify(adapter, never()).load(anyString());
    }

    @Test
    void backsOffForTheFullProviderRetryWindow() {
        when(adapter.load("test-board")).thenThrow(new EmployerAdapter.RetryLater(START.plus(Duration.ofHours(1))));
        var verifier = verifier();
        assertThat(verifier.check(Optional.of(FIXTURE), "Fixture", "EX-204").outcome()).isEqualTo(SOURCE_UNAVAILABLE);
        clock.advance(Duration.ofMinutes(59));
        verifier.check(Optional.of(FIXTURE), "Fixture", "EX-204");
        verify(adapter, times(1)).load("test-board");
        clock.advance(Duration.ofMinutes(1));
        verifier.check(Optional.of(FIXTURE), "Fixture", "EX-204");
        verify(adapter, times(2)).load("test-board");
    }

    private OpeningVerifier verifier() {
        when(adapter.provider()).thenReturn("fixture");
        return new OpeningVerifier(List.of(adapter), clock);
    }

    private static final class MutableClock extends Clock {
        private Instant instant = START;

        void advance(Duration duration) {
            instant = instant.plus(duration);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return Clock.fixed(instant, zone);
        }

        @Override
        public Instant instant() {
            return instant;
        }
    }
}
