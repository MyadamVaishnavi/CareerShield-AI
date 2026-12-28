package com.careershield;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "careershield.checks-per-minute=40")
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class VerificationWorkflowTest {

    @Autowired
    private MockMvc mvc;

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            LINKEDIN | Purchase our premium package to access job openings at other companies. | PAY-002
            NAUKRI | You have been shortlisted. Pay INR 899 to attend the interview. | PAY-001
            EMAIL | Your interview uses a third-party platform. There is no interview fee. | No suspicious indicators
            WHATSAPP | We may have a role that fits. Are you open to a conversation? | No suspicious indicators
            """)
    void rendersAFindingOrAnExplicitlyUnresolvedReport(String source, String message, String expected) throws Exception {
        mvc.perform(post("/checks").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .content("source=" + source + "&messageText=" + java.net.URLEncoder.encode(message,
                                java.nio.charset.StandardCharsets.UTF_8)))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(content().string(containsString(expected)))
                .andExpect(content().string(containsString("Recruiter authorization has not been corroborated")))
                .andExpect(content().string(containsString("The opening has not been checked")));
    }

    @Test
    void jsonContractKeepsOpeningAndContactIndependentOfPayment() throws Exception {
        mvc.perform(post("/api/v1/checks").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"source":"NAUKRI","messageText":"Pay INR 899 to attend the interview."}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mode").value("RULES_ONLY"))
                .andExpect(jsonPath("$.checks[0].state").value("UNRESOLVED"))
                .andExpect(jsonPath("$.checks[1].state").value("UNRESOLVED"))
                .andExpect(jsonPath("$.checks[2].indicators[0].ruleId").value("PAY-001"))
                .andExpect(jsonPath("$.checks[2].indicators[0].severity").value("HIGH"))
                .andExpect(jsonPath("$.checks[2].indicators[0].evidence[0].text").value("Pay INR 899 to attend the interview"));
    }

    @Test
    void invalidEmptyMalformedAndOversizedRequestsHaveSafeErrors() throws Exception {
        mvc.perform(post("/api/v1/checks").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_INPUT"));
        mvc.perform(post("/api/v1/checks").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("MALFORMED_JSON"));
        mvc.perform(post("/api/v1/checks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jobUrl\":\"javascript:demo\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.field").value("jobUrl"));
        mvc.perform(post("/api/v1/checks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jobUrl\":\"https://@\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.field").value("jobUrl"));
        mvc.perform(post("/api/v1/checks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"messageText\":\"" + "x".repeat(8_001) + "\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.field").value("messageText"));
        mvc.perform(post("/api/v1/checks").contentType(MediaType.APPLICATION_JSON).content("x".repeat(32_769)))
                .andExpect(status().is(413)).andExpect(jsonPath("$.code").value("PAYLOAD_TOO_LARGE"));
        mvc.perform(post("/checks").contentType(MediaType.APPLICATION_FORM_URLENCODED).content("messageText="))
                .andExpect(status().isBadRequest()).andExpect(content().string(containsString("Enter a recruitment message")));
    }

    @Test
    void rendersHtmlAsTextAndKeepsFictionalPayloadsOutOfLogs(CapturedOutput output) throws Exception {
        String message = "Pay INR 899 to attend the interview <script>FictionalLogProbe</script>";
        mvc.perform(post("/checks").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .content("messageText=" + java.net.URLEncoder.encode(message, java.nio.charset.StandardCharsets.UTF_8)))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Security-Policy", containsString("default-src 'self'")))
                .andExpect(content().string(containsString("&lt;script&gt;FictionalLogProbe&lt;/script&gt;")))
                .andExpect(content().string(not(containsString("<script>FictionalLogProbe</script>"))));
        mvc.perform(post("/api/v1/checks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"messageText\":\"Send your password: FICTIONAL_SECRET for the interview.\"}"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("FICTIONAL_SECRET"))));
        assertThat(output.getAll()).doesNotContain("FictionalLogProbe", "FICTIONAL_SECRET");
    }

    @Test
    void neverContactsTheSubmittedDestination() throws Exception {
        AtomicInteger hits = new AtomicInteger();
        HttpServer destination = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        destination.createContext("/", exchange -> {
            hits.incrementAndGet();
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
        });
        destination.start();
        try {
            String url = "http://127.0.0.1:" + destination.getAddress().getPort() + "/private?token=DEMO";
            mvc.perform(post("/api/v1/checks").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"jobUrl\":\"" + url + "\",\"messageText\":\"Invitation: " + url + "\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.checks[3].indicators[0].ruleId").value("URL-002"))
                    .andExpect(content().string(not(containsString("token=DEMO"))));
            assertThat(hits.get()).isZero();
        } finally {
            destination.stop(0);
        }
    }

    @Test
    void rejectedFormDoesNotRepopulateSensitiveText() throws Exception {
        mvc.perform(post("/checks").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .content("messageText=FICTIONAL_PASSWORD_821&recruiterDomain=bad%20domain"))
                .andExpect(status().isBadRequest())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(content().string(not(containsString("FICTIONAL_PASSWORD_821"))));
    }

    @Test
    void servesBootstrapLocallyAndRejectsCrossSiteSubmissions() throws Exception {
        mvc.perform(get("/webjars/bootstrap/5.3.8/css/bootstrap.min.css")).andExpect(status().isOk());
        mvc.perform(post("/api/v1/checks").contentType(MediaType.APPLICATION_JSON)
                        .header("Sec-Fetch-Site", "cross-site").content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void defaultHostedAiIsDisabledWhileBaselineReportsRemainAvailable() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Hosted AI is disabled")));
        mvc.perform(post("/api/v1/ai/previews").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"messageText\":\"Fictional excerpt\"}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("AI_DISABLED"));
    }
}
