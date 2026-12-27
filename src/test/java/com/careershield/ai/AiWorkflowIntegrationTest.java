package com.careershield.ai;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "careershield.ai.enabled=true", "careershield.ai.deployment-approved=true",
        "careershield.ai.provider=fixture", "careershield.ai.retention-notice=Local fixture only."
})
@AutoConfigureMockMvc
@Import(AiWorkflowIntegrationTest.FixtureConfig.class)
class AiWorkflowIntegrationTest {

    @Autowired private MockMvc mvc;
    @Autowired private FixtureProvider provider;
    private final JsonMapper json = JsonMapper.builder().build();

    @Test
    void pageAndApiRequireSameSessionExplicitConsentAndExactPreview() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Review redacted text")));
        var previewResponse = mvc.perform(post("/api/v1/ai/previews").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"messageText\":\"Pay INR 899. Email someone@example.org\"}"))
                .andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(content().string(not(containsString("someone@example.org"))))
                .andReturn();
        var preview = json.readTree(previewResponse.getResponse().getContentAsByteArray());
        MockHttpSession session = (MockHttpSession) previewResponse.getRequest().getSession(false);
        String csrf = preview.path("csrfToken").asString();
        String excerpt = preview.path("modelPayload").path("excerpt").asString();
        String previewId = preview.path("previewId").asString();
        assertThat(provider.received).isNull();
        String coerced = approval(previewId, "true", excerpt);
        mvc.perform(post("/api/v1/ai/extractions").session(session).header("X-CareerShield-CSRF", csrf)
                        .contentType(MediaType.APPLICATION_JSON).content(coerced))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("CONSENT_REQUIRED"));
        String exact = approval(previewId, true, excerpt);
        mvc.perform(post("/api/v1/ai/extractions").session(new MockHttpSession()).header("X-CareerShield-CSRF", csrf)
                        .contentType(MediaType.APPLICATION_JSON).content(exact))
                .andExpect(status().isForbidden());
        assertThat(provider.received).isNull();
        mvc.perform(post("/api/v1/ai/extractions").session(session).header("X-CareerShield-CSRF", csrf)
                        .contentType(MediaType.APPLICATION_JSON).content(exact))
                .andExpect(status().isOk()).andExpect(jsonPath("$.supplementalFindings[0].quote").value("Pay INR 899"))
                .andExpect(jsonPath("$.supplementalFindings.length()").value(1));
        assertThat(provider.received).isEqualTo(excerpt);
        mvc.perform(post("/api/v1/ai/extractions").session(session).header("X-CareerShield-CSRF", csrf)
                        .contentType(MediaType.APPLICATION_JSON).content(exact))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/v1/checks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"employer\":\"CGI\",\"messageText\":\"Pay INR 899 to attend the interview.\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.mode").value("RULES_ONLY"))
                .andExpect(jsonPath("$.opening.outcome").value("GUIDED_VERIFICATION_REQUIRED"))
                .andExpect(jsonPath("$.checks[2].indicators[0].ruleId").value("PAY-001"));
    }

    private String approval(String id, Object consent, String excerpt) {
        return json.writeValueAsString(Map.of("previewId", id, "consent", consent, "modelPayload", Map.of("excerpt", excerpt)));
    }

    @TestConfiguration
    static class FixtureConfig {
        @Bean
        FixtureProvider fixtureAiProvider() {
            return new FixtureProvider();
        }
    }

    static final class FixtureProvider implements AiProvider {
        private String received;
        @Override public String id() { return "fixture"; }
        @Override public String recipient() { return "Local fixture"; }
        @Override public boolean configured() { return true; }
        @Override public List<AiClaim> extract(String excerpt) {
            received = excerpt;
            return List.of(new AiClaim(AiClaim.Kind.PAYMENT_LANGUAGE, "Pay INR 899"),
                    new AiClaim(AiClaim.Kind.PAYMENT_LANGUAGE, "Pay a fabricated fee"));
        }
    }
}
