package com.careershield.ai;

import java.util.regex.Pattern;

/** Supplemental extraction only. The provider cannot supply a verdict, URL, or action. */
public record AiClaim(Kind kind, String quote) {

    public enum Kind {
        PAYMENT_LANGUAGE("\\b(?:fee|pay|payment|deposit|package|charge|INR|UPI)\\b|₹"),
        SENSITIVE_DATA_LANGUAGE("\\b(?:OTP|password|PIN|CVV|aadhaar|aadhar|passport|bank|documents?|redacted)\\b"),
        RECRUITMENT_PROMISE("\\b(?:guarantee[ds]?|assured|placement|selection|offer|job)\\b"),
        TIMING_LANGUAGE("\\b(?:urgent|today|hours?|minutes?|deadline|immediately|now|slots?)\\b"),
        CONTACT_LANGUAGE("\\b(?:WhatsApp|Telegram|email|recruiter|link|domain|portal|contact)\\b");

        private final Pattern cue;

        Kind(String cue) {
            this.cue = Pattern.compile(cue, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        }

        public boolean supports(String text) {
            return cue.matcher(text).find();
        }
    }
}
