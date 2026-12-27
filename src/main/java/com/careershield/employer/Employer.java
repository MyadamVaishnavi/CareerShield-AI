package com.careershield.employer;

import java.net.URI;
import java.util.Set;

/** Maintainer-reviewed configuration. Applicant fields never create an Employer or a source. */
public record Employer(String id, String name, Set<String> aliases, URI careersUrl, URI advisoryUrl,
                       String advisoryLabel, String requisitionFormat, String guidance,
                       Set<String> reviewedDomains, Source source) {

    public Employer {
        aliases = Set.copyOf(aliases);
        reviewedDomains = Set.copyOf(reviewedDomains);
    }

    /** A binding is added to the registry only after the source passes the release gate. */
    public record Source(String adapter, String board) {}
}
