package com.careershield.employer;

import java.util.List;
import java.util.Optional;
import java.time.Instant;

public interface EmployerAdapter {

    String provider();

    /** The board comes from the reviewed registry. User input is never passed to outbound adapters. */
    Optional<List<OfficialPosting>> load(String board);

    /** Carries only retry timing, never the upstream body or applicant data. */
    final class RetryLater extends RuntimeException {
        private final Instant retryAt;

        public RetryLater(Instant retryAt) {
            super("Employer source requested a retry delay");
            this.retryAt = retryAt;
        }

        public Instant retryAt() {
            return retryAt;
        }
    }
}
