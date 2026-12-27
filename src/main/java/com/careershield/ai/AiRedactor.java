package com.careershield.ai;

import java.text.Normalizer;
import java.util.List;
import java.util.regex.Pattern;

final class AiRedactor {

    private static final List<Pattern> PRIVATE_VALUES = List.of(
            regex("(?<!\\p{L})(?:https?://|www\\.)[^\\s<>]+"),
            regex("[\\p{L}\\p{N}._%+\\-]+@[\\p{L}\\p{N}.\\-]+\\.[\\p{L}]{2,63}"),
            regex("\\bbearer\\s+[A-Za-z0-9_./+=-]+|\\bsk-[A-Za-z0-9_-]{8,}"),
            regex("\\b(?:name|address|date of birth|dob|applicant|candidate|recruiter)\\s*[:=]\\s*[^\\r\\n;]+"),
            regex("\\b(?:password|otp|one[- ]time (?:code|password)|passcode|pin|cvv|access token|api key|"
                    + "aadhaar|aadhar|pan number|passport(?: number)?|account number|bank account|card number)"
                    + "\\s+(?:is\\s+)?(?=[A-Za-z0-9_-]*\\d)[A-Za-z0-9_-]+"),
            regex("\\b(?:password|otp|passcode|pin|cvv|secret|access token|api key|aadhaar(?: number)?|"
                    + "aadhar(?: number)?|pan(?: number)?|passport(?: number)?|account number|bank account|card number)"
                    + "\\s*(?:[:=]\\s*|\\bis\\s+)[^\\r\\n,;]+"),
            regex("\\b[A-Z]{5}\\d{4}[A-Z]\\b|\\b[A-Z]\\d{7}\\b"),
            regex("(?<![\\p{L}\\p{N}])(?:\\+?\\d[ .()\\-]?){7,19}(?!\\d)")
    );

    private AiRedactor() {}

    static String redact(String raw) {
        String result = Normalizer.normalize(raw, Normalizer.Form.NFKC)
                .replaceAll("[\\p{Cf}\\p{Cc}&&[^\\r\\n\\t]]", "");
        for (Pattern pattern : PRIVATE_VALUES) {
            result = pattern.matcher(result).replaceAll("[redacted]");
        }
        return result.strip();
    }

    private static Pattern regex(String value) {
        return Pattern.compile(value, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }
}
