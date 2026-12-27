package com.careershield.employer.greenhouse;

import com.careershield.security.BoundedHttpBody;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@FunctionalInterface
interface GreenhouseTransport {

    int MAX_BYTES = 512 * 1024;

    Response get(URI endpoint) throws IOException;

    record Response(int status, String contentType, String retryAfter, byte[] bytes) {}

    static GreenhouseTransport boundedHttpClient() {
        HttpClient client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NEVER)
                .connectTimeout(Duration.ofSeconds(1))
                .build();
        return endpoint -> {
            var request = HttpRequest.newBuilder(endpoint).timeout(Duration.ofSeconds(3))
                    .header("Accept", "application/json").GET().build();
            var pending = client.sendAsync(request, info -> new BoundedHttpBody(info.statusCode() == 200,
                    info.headers().firstValueAsLong("Content-Length").orElse(-1), MAX_BYTES));
            try {
                var response = pending.get(3, TimeUnit.SECONDS);
                return new Response(response.statusCode(), response.headers().firstValue("Content-Type").orElse(null),
                        response.headers().firstValue("Retry-After").orElse(null), response.body());
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IOException("Employer request interrupted", exception);
            } catch (TimeoutException | ExecutionException exception) {
                throw new IOException("Employer request unavailable", exception);
            } finally {
                if (!pending.isDone()) {
                    pending.cancel(true);
                }
            }
        };
    }
}
