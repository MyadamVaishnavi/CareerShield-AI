package com.careershield;

import com.careershield.employer.Employer;
import com.careershield.employer.EmployerAdapter;
import com.careershield.employer.EmployerRegistry;
import com.careershield.employer.OfficialPosting;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(EmployerVerificationWorkflowTest.ControlledEmployer.class)
class EmployerVerificationWorkflowTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void reportsFixtureMatchIndependentlyFromTheSuspiciousFeeAndRecruiter() throws Exception {
        mvc.perform(post("/api/v1/checks").contentType(MediaType.APPLICATION_JSON).content("""
                {"employer":"Fixture Employer","requisitionId":"EX-204",
                "messageText":"Pay INR 899 to attend the interview.",
                "jobUrl":"https://untrusted.example/submitted?token=DEMO"}
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.opening.outcome").value("EXACT_OFFICIAL_MATCH"))
                .andExpect(jsonPath("$.opening.retrievedAt").isNotEmpty())
                .andExpect(jsonPath("$.opening.posting.sourceUrl").value("https://careers.example.org/jobs/102"))
                .andExpect(jsonPath("$.checks[0].state").value("CONFIRMED_EVIDENCE"))
                .andExpect(jsonPath("$.checks[1].state").value("UNRESOLVED"))
                .andExpect(jsonPath("$.checks[2].indicators[0].ruleId").value("PAY-001"));
        mvc.perform(post("/checks").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .content("employer=Fixture+Employer&requisitionId=EX-204&messageText=Pay+INR+899+to+attend+the+interview."))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Fixture Java Developer")))
                .andExpect(content().string(containsString("Cached retrieval")))
                .andExpect(content().string(containsString("PAY-001")))
                .andExpect(content().string(containsString("Recruiter authorization has not been corroborated")));
    }

    @Test
    void guidedEmployerReturnsVerifiedNavigationWithoutClaimingAnOpeningMatch() throws Exception {
        mvc.perform(post("/checks").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .content("employer=Accenture&requisitionId=ATCI-5700957-S2061630"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Guided verification required")))
                .andExpect(content().string(containsString("https://www.accenture.com/in-en/careers/jobsearch")))
                .andExpect(content().string(containsString("Accenture employment scam alert")));
    }

    @Test
    void unsupportedEmployerStillGetsRiskRules() throws Exception {
        mvc.perform(post("/api/v1/checks").contentType(MediaType.APPLICATION_JSON).content("""
                {"employer":"Unreviewed Employer","messageText":"Pay INR 899 to attend the interview."}
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.opening.outcome").value("UNSUPPORTED_EMPLOYER"))
                .andExpect(jsonPath("$.checks[2].indicators[0].ruleId").value("PAY-001"));
    }

    @TestConfiguration
    static class ControlledEmployer {
        @Bean
        @Primary
        EmployerRegistry fixtureRegistry() {
            return new EmployerRegistry() {
                @Override
                public Optional<Employer> find(String employerName) {
                    if ("Fixture Employer".equals(employerName)) {
                        return Optional.of(new Employer("fixture", "Fixture Employer", Set.of(),
                                URI.create("https://careers.example.org"), null, null, "EX-204",
                                "Check the fictional board.", Set.of("careers.example.org"),
                                new Employer.Source("fixture", "only-fixture")));
                    }
                    return super.find(employerName);
                }
            };
        }

        @Bean
        EmployerAdapter fixtureAdapter() {
            return new EmployerAdapter() {
                @Override
                public String provider() {
                    return "fixture";
                }

                @Override
                public Optional<List<OfficialPosting>> load(String board) {
                    if (!board.equals("only-fixture")) {
                        throw new AssertionError("Unexpected fixture board");
                    }
                    return Optional.of(List.of(new OfficialPosting("fixture", "102", "EX-204",
                            "Fixture Java Developer", "Bengaluru, India", URI.create("https://careers.example.org/jobs/102"))));
                }
            };
        }
    }
}
