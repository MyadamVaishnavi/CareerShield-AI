package com.careershield.web.api;

import com.careershield.ai.AiProblem;
import com.careershield.ai.AiWorkflow;
import com.careershield.verification.CheckRequest;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping(path = "/api/v1/ai", consumes = "application/json", produces = "application/json")
class AiController {

    private final AiWorkflow workflow;

    AiController(AiWorkflow workflow) {
        this.workflow = workflow;
    }

    @PostMapping("/previews")
    AiWorkflow.Preview preview(@RequestBody CheckRequest input, HttpServletRequest request) {
        String session = workflow.available() ? request.getSession().getId() : null;
        return workflow.preview(input.messageText(), session);
    }

    @PostMapping("/extractions")
    AiWorkflow.Extraction extract(@RequestBody JsonNode body,
                                  @RequestHeader(name = "X-CareerShield-CSRF", required = false) String csrf,
                                  HttpServletRequest request) {
        var session = request.getSession(false);
        JsonNode consent = body.path("consent");
        JsonNode id = body.path("previewId");
        JsonNode excerpt = body.path("modelPayload").path("excerpt");
        var approval = new AiWorkflow.Approval(id.isString() ? id.asString() : null,
                consent.isBoolean() && consent.asBoolean(), new AiWorkflow.ModelPayload(excerpt.isString() ? excerpt.asString() : null));
        return workflow.extract(approval, session == null ? null : session.getId(), csrf);
    }

    @ExceptionHandler(AiProblem.class)
    ProblemDetail controlled(AiProblem exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(exception.status(), exception.getMessage());
        problem.setProperty("code", exception.code());
        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail malformed() {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Supply a valid JSON request.");
        problem.setProperty("code", "MALFORMED_JSON");
        return problem;
    }
}
