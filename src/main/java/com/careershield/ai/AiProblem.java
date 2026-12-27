package com.careershield.ai;

import org.springframework.http.HttpStatus;

public final class AiProblem extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    AiProblem(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public HttpStatus status() {
        return status;
    }

    public String code() {
        return code;
    }
}
