package com.careershield.employer;

import java.net.URI;
import java.time.Instant;

public record OpeningResult(Outcome outcome, Freshness freshness, String employerName,
                            URI careersUrl, URI advisoryUrl, String advisoryLabel,
                            String requisitionFormat, String guidance, OfficialPosting posting,
                            Instant retrievedAt) {

    public enum Outcome {
        EXACT_OFFICIAL_MATCH, NO_MATCHING_LISTING, GUIDED_VERIFICATION_REQUIRED,
        UNSUPPORTED_EMPLOYER, EMPLOYER_REQUIRED, AMBIGUOUS_MATCH, SOURCE_UNAVAILABLE, STALE_EVIDENCE
    }

    public enum Freshness {
        FRESH, CACHED, STALE, UNAVAILABLE, NOT_CHECKED
    }

    public String getFreshnessLabel() {
        return switch (freshness) {
            case FRESH -> "Fresh retrieval";
            case CACHED -> "Cached retrieval";
            case STALE -> "Stale historical record";
            case UNAVAILABLE -> "Source unavailable";
            case NOT_CHECKED -> "No automated lookup";
        };
    }
}
