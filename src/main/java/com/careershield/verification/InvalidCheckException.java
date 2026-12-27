package com.careershield.verification;

public final class InvalidCheckException extends RuntimeException {

    private final String field;

    public InvalidCheckException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
