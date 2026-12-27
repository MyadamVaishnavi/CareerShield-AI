package com.careershield.ai;

import org.springframework.http.HttpStatus;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

final class AiConsentStore {

    static final Duration TTL = Duration.ofMinutes(5);
    private static final int MAX_RECEIPTS = 512;
    private final SecureRandom random = new SecureRandom();
    private final Map<String, Receipt> receipts = new HashMap<>();
    private final Clock clock;

    AiConsentStore(Clock clock) {
        this.clock = clock;
    }

    synchronized Ticket issue(String session, String excerpt) {
        Instant now = clock.instant();
        receipts.values().removeIf(receipt -> !now.isBefore(receipt.expiresAt()));
        if (receipts.size() >= MAX_RECEIPTS) {
            throw new AiProblem(HttpStatus.TOO_MANY_REQUESTS, "PREVIEW_LIMIT", "Try creating a new preview later.");
        }
        // A session needs only the latest preview. Editing or starting over replaces it.
        receipts.values().removeIf(receipt -> receipt.session().equals(session));
        String id = token();
        String csrf = token();
        receipts.put(id, new Receipt(session, digest(csrf), digest(excerpt), now.plus(TTL), false));
        return new Ticket(id, csrf);
    }

    synchronized void consume(String id, String session, String csrf, String excerpt) {
        Receipt receipt = receipts.get(id);
        if (receipt == null || !clock.instant().isBefore(receipt.expiresAt())) {
            receipts.remove(id);
            throw new AiProblem(HttpStatus.GONE, "PREVIEW_EXPIRED", "Create a new preview before sending.");
        }
        if (!Objects.equals(receipt.session(), session) || csrf == null
                || csrf.length() != 43 || !MessageDigest.isEqual(receipt.csrfDigest(), digest(csrf))) {
            throw new AiProblem(HttpStatus.FORBIDDEN, "INVALID_CONSENT_CONTEXT", "Confirm consent in the session that created the preview.");
        }
        if (receipt.consumed()) {
            throw new AiProblem(HttpStatus.CONFLICT, "PREVIEW_USED", "This preview has already been used. Create a new one.");
        }
        receipts.put(id, new Receipt(receipt.session(), receipt.csrfDigest(), receipt.excerptDigest(), receipt.expiresAt(), true));
        if (!MessageDigest.isEqual(receipt.excerptDigest(), digest(excerpt))) {
            throw new AiProblem(HttpStatus.CONFLICT, "PREVIEW_CHANGED", "The text changed. Review a new preview before sending.");
        }
    }

    private String token() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static byte[] digest(String text) {
        try {
            MessageDigest hash = MessageDigest.getInstance("SHA-256");
            // Bind exact Java code units, including malformed surrogate input, without encoder substitution.
            for (int index = 0; index < text.length(); index++) {
                char unit = text.charAt(index);
                hash.update((byte) (unit >>> 8));
                hash.update((byte) unit);
            }
            return hash.digest();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("Required digest unavailable", exception);
        }
    }

    record Ticket(String id, String csrf) {}

    private record Receipt(String session, byte[] csrfDigest, byte[] excerptDigest, Instant expiresAt, boolean consumed) {}
}
