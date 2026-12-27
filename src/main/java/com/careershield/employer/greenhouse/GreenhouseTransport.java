package com.careershield.employer.greenhouse;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Flow;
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
            var pending = client.sendAsync(request, info -> new BoundedBody(info.statusCode() == 200,
                    info.headers().firstValueAsLong("Content-Length").orElse(-1)));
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

    /** Cancellation, rather than draining an oversized body, enforces the actual receive cap. */
    final class BoundedBody implements HttpResponse.BodySubscriber<byte[]> {
        private final CompletableFuture<byte[]> body = new CompletableFuture<>();
        private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        private final boolean collect;
        private final long advertisedLength;
        private Flow.Subscription subscription;

        BoundedBody(boolean collect, long advertisedLength) {
            this.collect = collect;
            this.advertisedLength = advertisedLength;
        }

        @Override
        public CompletionStage<byte[]> getBody() {
            return body;
        }

        @Override
        public void onSubscribe(Flow.Subscription next) {
            subscription = next;
            if (!collect) {
                body.complete(new byte[0]);
                next.cancel();
            } else if (advertisedLength > MAX_BYTES) {
                oversized();
            } else {
                next.request(1);
            }
        }

        @Override
        public void onNext(List<ByteBuffer> chunks) {
            for (ByteBuffer chunk : chunks) {
                if (chunk.remaining() > MAX_BYTES - buffer.size()) {
                    oversized();
                    return;
                }
                byte[] bytes = new byte[chunk.remaining()];
                chunk.get(bytes);
                buffer.writeBytes(bytes);
            }
            subscription.request(1);
        }

        private void oversized() {
            body.completeExceptionally(new IOException("Employer response exceeded the byte limit"));
            subscription.cancel();
        }

        @Override
        public void onError(Throwable error) {
            body.completeExceptionally(error);
        }

        @Override
        public void onComplete() {
            body.complete(buffer.toByteArray());
        }
    }
}
