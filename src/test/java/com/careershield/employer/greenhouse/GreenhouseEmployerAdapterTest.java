package com.careershield.employer.greenhouse;

import com.careershield.employer.EmployerAdapter;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GreenhouseEmployerAdapterTest {

    private static final URI ENDPOINT = URI.create("https://boards-api.greenhouse.io/v1/boards/gleanwork/jobs");

    @Test
    void mapsOnlyPublicMetadataAndBuildsCanonicalLinks() {
        var adapter = fixture(200, null, """
                {"jobs":[{"id":102,"requisition_id":"EX-204","title":"Backend Developer",
                "location":{"name":"Bengaluru, India"},"absolute_url":"https://untrusted.example/?token=FAKE"}]}
                """);
        assertThat(adapter.load("gleanwork").orElseThrow()).singleElement().satisfies(posting -> {
            assertThat(posting.postingId()).isEqualTo("102");
            assertThat(posting.requisitionId()).isEqualTo("EX-204");
            assertThat(posting.sourceUrl()).hasToString("https://job-boards.greenhouse.io/gleanwork/jobs/102");
            assertThat(posting.location()).isEqualTo("Bengaluru, India");
        });
    }

    @Test
    void refusesUnreviewedBoardKeysWithoutMakingARequest() {
        var adapter = new GreenhouseEmployerAdapter(endpoint -> {
            throw new AssertionError("An unapproved endpoint reached the transport");
        });
        assertThat(adapter.load("https://untrusted.example/jobs")).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "{\"jobs\":[",
            "{\"wrong\":[]}",
            "{\"jobs\":[{\"id\":102}]}",
            "{\"jobs\":[{\"id\":102,\"title\":\"Role\"},{\"id\":102,\"title\":\"Another\"}]}",
            "{\"jobs\":[]} {\"jobs\":[]}"
    })
    void rejectsMalformedOrAmbiguousSourcePayloads(String response) {
        assertThat(fixture(200, null, response).load("gleanwork")).isEmpty();
    }

    @Test
    void emptyOfficialArrayIsAUsableSnapshot() {
        assertThat(fixture(200, null, "{\"jobs\":[]}").load("gleanwork"))
                .hasValueSatisfying(postings -> assertThat(postings).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(ints = {302, 503})
    void returnsUnavailableForRedirectAndOutage(int status) {
        assertThat(fixture(status, null, "").load("gleanwork")).isEmpty();
    }

    @Test
    void reportsProviderRetryAfter() {
        Instant before = Instant.now();
        assertThatThrownBy(() -> fixture(429, "3600", "").load("gleanwork"))
                .isInstanceOfSatisfying(EmployerAdapter.RetryLater.class,
                        error -> assertThat(error.retryAt()).isAfterOrEqualTo(before.plusSeconds(3600)));
    }

    @Test
    void productionTransportDoesNotFollowRedirects() throws Exception {
        AtomicInteger followups = new AtomicInteger();
        HttpServer loopback = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        loopback.createContext("/feed", exchange -> {
            exchange.getResponseHeaders().set("Location", "/unapproved");
            exchange.sendResponseHeaders(302, -1);
            exchange.close();
        });
        loopback.createContext("/unapproved", exchange -> {
            followups.incrementAndGet();
            exchange.sendResponseHeaders(200, -1);
            exchange.close();
        });
        loopback.start();
        try {
            assertThat(GreenhouseTransport.boundedHttpClient().get(loopbackUri(loopback)).status()).isEqualTo(302);
            assertThat(followups.get()).isZero();
        } finally {
            loopback.stop(0);
        }
    }

    @Test
    void productionTransportCancelsAnOversizedChunkedBody() throws Exception {
        HttpServer loopback = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        loopback.createContext("/feed", exchange -> {
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, 0);
            try (var body = exchange.getResponseBody()) {
                body.write(new byte[GreenhouseTransport.MAX_BYTES + 16_384]);
            } catch (IOException cancelledByClient) {
                // The subscriber may close the stream as soon as the limit is crossed.
            } finally {
                exchange.close();
            }
        });
        loopback.start();
        try {
            assertThatThrownBy(() -> GreenhouseTransport.boundedHttpClient().get(loopbackUri(loopback)))
                    .isInstanceOf(IOException.class).hasStackTraceContaining("HTTP response exceeded the byte limit");
        } finally {
            loopback.stop(0);
        }
    }

    @Test
    void productionTransportTimesOutAnUnresponsiveFixture() throws Exception {
        var executor = Executors.newSingleThreadExecutor();
        var received = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        HttpServer loopback = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        loopback.setExecutor(executor);
        loopback.createContext("/feed", exchange -> {
            received.countDown();
            try {
                release.await();
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            } finally {
                exchange.close();
            }
        });
        loopback.start();
        try {
            Instant start = Instant.now();
            assertThatThrownBy(() -> GreenhouseTransport.boundedHttpClient().get(loopbackUri(loopback)))
                    .isInstanceOf(IOException.class).hasMessage("Employer request unavailable");
            assertThat(received.getCount()).isZero();
            assertThat(Duration.between(start, Instant.now()).toMillis()).isBetween(2_500L, 7_000L);
        } finally {
            release.countDown();
            loopback.stop(0);
            executor.shutdownNow();
        }
    }

    private static URI loopbackUri(HttpServer server) {
        return URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/feed");
    }

    private static GreenhouseEmployerAdapter fixture(int status, String retryAfter, String payload) {
        return new GreenhouseEmployerAdapter(endpoint -> {
            assertThat(endpoint).isEqualTo(ENDPOINT);
            return new GreenhouseTransport.Response(status, "application/json", retryAfter,
                    payload.getBytes(StandardCharsets.UTF_8));
        });
    }
}
