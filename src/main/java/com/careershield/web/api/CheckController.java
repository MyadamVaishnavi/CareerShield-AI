package com.careershield.web.api;

import com.careershield.verification.CheckRequest;
import com.careershield.verification.InvalidCheckException;
import com.careershield.verification.VerificationReport;
import com.careershield.verification.VerificationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
class CheckController {

    private final VerificationService service;

    CheckController(VerificationService service) {
        this.service = service;
    }

    @PostMapping(path = "/api/v1/checks", consumes = "application/json", produces = "application/json")
    VerificationReport check(@RequestBody CheckRequest request) {
        return service.check(request);
    }

    @ExceptionHandler(InvalidCheckException.class)
    ProblemDetail invalid(InvalidCheckException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
        problem.setProperty("code", "INVALID_INPUT");
        problem.setProperty("field", exception.getField());
        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail malformed() {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Supply a valid JSON request.");
        problem.setProperty("code", "MALFORMED_JSON");
        return problem;
    }
}
