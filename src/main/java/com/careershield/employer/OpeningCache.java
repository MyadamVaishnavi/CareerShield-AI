package com.careershield.employer;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.careershield.employer.OpeningResult.Freshness.*;

final class OpeningCache {

    private static final int MAX_SOURCES = 8;
    private static final int MAX_POSTINGS = 2_000;
    private static final Duration FRESH_FOR = Duration.ofMinutes(15);
    private static final Duration RETAIN_FOR = Duration.ofHours(24);
    private static final Duration RETRY_AFTER = Duration.ofMinutes(1);

    private final Map<Employer.Source, Entry> entries = new LinkedHashMap<>(16, 0.75f, true);

    // Serialize refreshes so simultaneous user checks cannot trigger concurrent requests to a board.
    synchronized Snapshot read(Employer.Source source, EmployerAdapter adapter, Clock clock) {
        Instant now = clock.instant();
        Entry old = entries.get(source);
        Instant retrieved = old == null ? null : old.retrievedAt();
        if (retrieved != null && now.isBefore(retrieved.plus(FRESH_FOR))) {
            return new Snapshot(CACHED, old.postings(), retrieved);
        }
        if (old != null && now.isBefore(old.retryAt())) {
            return fallback(old, now);
        }
        Optional<List<OfficialPosting>> loaded;
        try {
            loaded = adapter.load(source.board()).filter(postings -> postings.size() <= MAX_POSTINGS);
        } catch (EmployerAdapter.RetryLater delayed) {
            Instant failed = clock.instant();
            Instant minimum = failed.plus(RETRY_AFTER);
            return rememberFailure(source, old, failed, delayed.retryAt().isAfter(minimum) ? delayed.retryAt() : minimum);
        }
        Instant finished = clock.instant();
        if (loaded.isPresent()) {
            List<OfficialPosting> postings = List.copyOf(loaded.orElseThrow());
            put(source, new Entry(postings, finished, finished.plus(FRESH_FOR)));
            return new Snapshot(FRESH, postings, finished);
        }
        return rememberFailure(source, old, finished, finished.plus(RETRY_AFTER));
    }

    private Snapshot rememberFailure(Employer.Source source, Entry old, Instant now, Instant retryAt) {
        Snapshot previous = fallback(old, now);
        put(source, new Entry(previous.postings(), previous.retrievedAt(), retryAt));
        return previous;
    }

    private void put(Employer.Source source, Entry entry) {
        entries.put(source, entry);
        if (entries.size() > MAX_SOURCES) {
            entries.remove(entries.keySet().iterator().next());
        }
    }

    private static Snapshot fallback(Entry entry, Instant now) {
        if (entry != null && entry.retrievedAt() != null && now.isBefore(entry.retrievedAt().plus(RETAIN_FOR))) {
            return new Snapshot(STALE, entry.postings(), entry.retrievedAt());
        }
        return new Snapshot(UNAVAILABLE, List.of(), null);
    }

    record Snapshot(OpeningResult.Freshness freshness, List<OfficialPosting> postings, Instant retrievedAt) {}

    private record Entry(List<OfficialPosting> postings, Instant retrievedAt, Instant retryAt) {}
}
