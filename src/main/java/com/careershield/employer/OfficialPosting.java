package com.careershield.employer;

import java.net.URI;

/** Only public listing metadata is retained by adapters and the cache. */
public record OfficialPosting(String provider, String postingId, String requisitionId, String title,
                              String location, URI sourceUrl) {
}
