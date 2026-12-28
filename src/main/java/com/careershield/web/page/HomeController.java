package com.careershield.web.page;

import com.careershield.ai.AiWorkflow;
import com.careershield.employer.Employer;
import com.careershield.employer.EmployerRegistry;
import com.careershield.verification.CheckRequest;
import com.careershield.verification.InvalidCheckException;
import com.careershield.verification.VerificationService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
class HomeController {

    private final VerificationService service;
    private final EmployerRegistry employers;
    private final AiWorkflow ai;

    HomeController(VerificationService service, EmployerRegistry employers, AiWorkflow ai) {
        this.service = service;
        this.employers = employers;
        this.ai = ai;
    }

    @ModelAttribute("aiAvailable")
    boolean aiAvailable() {
        return ai.available();
    }

    @ModelAttribute("reviewedEmployers")
    List<Employer> reviewedEmployers() {
        return employers.reviewedEmployers();
    }

    @GetMapping("/")
    String home(Model model) {
        model.addAttribute("checkRequest", CheckRequest.empty());
        return "home";
    }

    @PostMapping(path = "/checks", consumes = "application/x-www-form-urlencoded")
    String check(@ModelAttribute CheckRequest checkRequest, Model model, HttpServletResponse response) {
        try {
            var report = service.check(checkRequest);
            model.addAttribute("report", report);
            model.addAttribute("reportView", ReportPresentation.from(report));
        } catch (InvalidCheckException exception) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            model.addAttribute("error", exception.getMessage());
            model.addAttribute("errorField", exception.getField());
        }
        // A rendered response should not repopulate submitted recruitment details on either path.
        model.addAttribute("checkRequest", CheckRequest.empty());
        return "home";
    }
}
