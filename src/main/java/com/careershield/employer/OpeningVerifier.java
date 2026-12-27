package com.careershield.employer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.careershield.employer.OpeningResult.Freshness.*;
import static com.careershield.employer.OpeningResult.Outcome.*;

@Service
public final class OpeningVerifier {

    private final Map<String, EmployerAdapter> adapters;
    private final Clock clock;
    private final OpeningCache cache = new OpeningCache();

    @Autowired
    public OpeningVerifier(List<EmployerAdapter> adapters) {
        this(adapters, Clock.systemUTC());
    }

    OpeningVerifier(List<EmployerAdapter> adapters, Clock clock) {
        this.adapters = adapters.stream().collect(Collectors.toUnmodifiableMap(EmployerAdapter::provider, Function.identity()));
        this.clock = clock;
    }

    public OpeningResult check(Optional<Employer> reviewed, String employerName, String requisition) {
        if (reviewed.isEmpty()) {
            var outcome = employerName == null || employerName.isBlank() ? EMPLOYER_REQUIRED : UNSUPPORTED_EMPLOYER;
            return result(outcome, NOT_CHECKED, null, null, null);
        }
        Employer employer = reviewed.orElseThrow();
        if (employer.source() == null || requisition == null || requisition.isBlank()) {
            return result(GUIDED_VERIFICATION_REQUIRED, NOT_CHECKED, employer, null, null);
        }
        EmployerAdapter adapter = adapters.get(employer.source().adapter());
        if (adapter == null) {
            return result(SOURCE_UNAVAILABLE, UNAVAILABLE, employer, null, null);
        }

        var data = cache.read(employer.source(), adapter, clock);
        if (data.freshness() == UNAVAILABLE) {
            return result(SOURCE_UNAVAILABLE, UNAVAILABLE, employer, null, null);
        }
        String exactId = requisition.strip().toUpperCase(Locale.ROOT);
        List<OfficialPosting> matches = data.postings().stream()
                .filter(post -> exact(exactId, post.requisitionId()) || exact(exactId, post.postingId()))
                .toList();
        if (data.freshness() == STALE) {
            OfficialPosting previous = matches.size() == 1 ? matches.get(0) : null;
            return result(STALE_EVIDENCE, STALE, employer, previous, data.retrievedAt());
        }
        if (matches.size() == 1) {
            return result(EXACT_OFFICIAL_MATCH, data.freshness(), employer, matches.get(0), data.retrievedAt());
        }
        return result(matches.isEmpty() ? NO_MATCHING_LISTING : AMBIGUOUS_MATCH,
                data.freshness(), employer, null, data.retrievedAt());
    }

    private static boolean exact(String submitted, String source) {
        return source != null && submitted.equals(source.strip().toUpperCase(Locale.ROOT));
    }

    private static OpeningResult result(OpeningResult.Outcome outcome, OpeningResult.Freshness freshness,
                                        Employer employer, OfficialPosting posting, Instant retrievedAt) {
        if (employer == null) {
            return new OpeningResult(outcome, freshness, null, null, null, null, null, null, posting, retrievedAt);
        }
        return new OpeningResult(outcome, freshness, employer.name(), employer.careersUrl(),
                employer.advisoryUrl(), employer.advisoryLabel(), employer.requisitionFormat(), employer.guidance(),
                posting, retrievedAt);
    }
}
