package com.careershield.risk;

import java.util.Set;

/**
 * Reviewed domains come from application configuration, never from a user's claim of ownership.
 * Pass only domains approved for the relevant employer or recruiting partner.
 */
public record RiskInput(String messageText, String jobUrl, String recruiterDomain, Set<String> reviewedDomains) {

    public RiskInput {
        reviewedDomains = reviewedDomains == null ? Set.of() : Set.copyOf(reviewedDomains);
    }
}
