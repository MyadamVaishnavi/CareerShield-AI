package com.careershield.employer.greenhouse;

import com.careershield.employer.EmployerAdapter;
import com.careershield.employer.OfficialPosting;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Component
public final class GreenhouseEmployerAdapter implements EmployerAdapter {

    private static final String PROVIDER = "greenhouse";
    private static final int MAX_POSTINGS = 2_000;
    // Candidate endpoints only. The employer registry must separately enable an eligible source.
    private static final Map<String, URI> ENDPOINTS = Map.of(
            "gleanwork", URI.create("https://boards-api.greenhouse.io/v1/boards/gleanwork/jobs"),
            "hackerrank", URI.create("https://boards-api.greenhouse.io/v1/boards/hackerrank/jobs"));

    private final GreenhouseTransport transport;
    private final JsonMapper mapper;

    public GreenhouseEmployerAdapter() {
        this(GreenhouseTransport.boundedHttpClient());
    }

    GreenhouseEmployerAdapter(GreenhouseTransport transport) {
        this.transport = transport;
        this.mapper = JsonMapper.builder()
                .enable(tools.jackson.databind.DeserializationFeature.FAIL_ON_TRAILING_TOKENS,
                        tools.jackson.databind.DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY)
                .build();
    }

    @Override
    public String provider() {
        return PROVIDER;
    }

    @Override
    public Optional<List<OfficialPosting>> load(String board) {
        URI endpoint = board == null ? null : ENDPOINTS.get(board);
        if (endpoint == null) {
            return Optional.empty();
        }
        try {
            var response = transport.get(endpoint);
            if (response.status() == 429 || response.status() == 503 && response.retryAfter() != null) {
                throw new RetryLater(retryAt(response.retryAfter()));
            }
            if (response.status() != 200 || response.contentType() == null
                    || !MediaType.APPLICATION_JSON.isCompatibleWith(MediaType.parseMediaType(response.contentType()))
                    || response.bytes().length > GreenhouseTransport.MAX_BYTES) {
                return Optional.empty();
            }
            return parse(board, response.bytes());
        } catch (IOException | JacksonException | IllegalArgumentException exception) {
            // Transport and parser details may contain response content. Keep them out of app logs.
            return Optional.empty();
        }
    }

    private static Instant retryAt(String header) {
        Instant now = Instant.now();
        if (header != null) {
            try {
                long seconds = Long.parseLong(header.strip());
                if (seconds >= 0) {
                    return now.plusSeconds(seconds);
                }
            } catch (NumberFormatException | java.time.DateTimeException | ArithmeticException exception) {
                try {
                    return ZonedDateTime.parse(header, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant();
                } catch (DateTimeParseException invalidDate) {
                    // An invalid header falls through to the conservative default.
                }
            }
        }
        return now.plus(Duration.ofMinutes(15));
    }

    private Optional<List<OfficialPosting>> parse(String board, byte[] bytes) {
        JsonNode jobs = mapper.readTree(bytes).path("jobs");
        if (!jobs.isArray() || jobs.size() > MAX_POSTINGS) {
            return Optional.empty();
        }
        List<OfficialPosting> postings = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (JsonNode job : jobs) {
            JsonNode idNode = job.path("id");
            String id = idNode.asText();
            String title = boundedText(job.path("title"), 240);
            String location = boundedText(job.path("location").path("name"), 240);
            JsonNode requisition = job.path("requisition_id");
            if (!idNode.isIntegralNumber() || !id.matches("[1-9][0-9]{0,18}") || title == null
                    || !seen.add(id) || (!requisition.isMissingNode() && !requisition.isNull()
                    && boundedText(requisition, 80) == null && !(requisition.isString() && requisition.asString().isBlank()))) {
                return Optional.empty();
            }
            // Ignore supplied links. Build the citation from the exact allowlisted board and public numeric ID.
            URI source = URI.create("https://job-boards.greenhouse.io/" + board + "/jobs/" + id);
            postings.add(new OfficialPosting(PROVIDER, id, boundedText(requisition, 80), title, location, source));
        }
        return Optional.of(List.copyOf(postings));
    }

    private static String boundedText(JsonNode value, int maximum) {
        if (!value.isString()) {
            return null;
        }
        String text = value.asString().strip();
        return text.isEmpty() || text.length() > maximum || text.chars().anyMatch(Character::isISOControl)
                ? null : text;
    }
}
