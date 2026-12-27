package com.careershield.security;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Flow;

/** Cancellation, rather than draining an oversized body, enforces the actual receive cap. */
public final class BoundedHttpBody implements HttpResponse.BodySubscriber<byte[]> {
    private final CompletableFuture<byte[]> body = new CompletableFuture<>();
    private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    private final boolean collect;
    private final int limit;
    private final long advertisedLength;
    private Flow.Subscription subscription;

    public BoundedHttpBody(boolean collect, long advertisedLength, int limit) {
        this.collect = collect;
        this.limit = limit;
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
        } else if (advertisedLength > limit) {
            oversized();
        } else {
            next.request(1);
        }
    }

    @Override
    public void onNext(List<ByteBuffer> chunks) {
        for (ByteBuffer chunk : chunks) {
            if (chunk.remaining() > limit - buffer.size()) {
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
        body.completeExceptionally(new IOException("HTTP response exceeded the byte limit"));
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
