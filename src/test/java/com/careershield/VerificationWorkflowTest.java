package com.careershield;

import com.careershield.risk.RiskFinding;
import com.careershield.risk.RiskInput;
import com.careershield.risk.RuleBasedRiskEngine;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.web.servlet.MockMvc;

import java.net.InetSocketAddress;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Stream;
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

    private static final String NO_INDICATORS = "No suspicious indicators were detected by the supported rules.";
    private static final String NOT_ASSESSED =
            "No recruitment message was assessed. Paste the recruitment message to check for suspicious indicators.";

    @Autowired
    private MockMvc mvc;

    static Stream<String> improvementCases() throws Exception {
        return new ClassPathResource("manual-uat-02.tsv").getContentAsString(StandardCharsets.UTF_8)
                .lines().skip(1);
    }

    @ParameterizedTest
    @MethodSource("improvementCases")
    void manualDetectionImprovementsMatchThroughEngineAndApi(String row) throws Exception {
        var fields = row.split("\t", -1);
        var ids = Map.of("fee", "PAY-001", "paid-access", "PAY-002", "pressure", "PRESS-001",
                "url", "URL-003", "personal", "DATA-002", "credentials", "DATA-001", "claim", "CLAIM-001");
        var expected = Arrays.stream(fields[1].split(",")).filter(label -> !label.isEmpty())
                .map(ids::get).toArray(String[]::new);
        var findings = new RuleBasedRiskEngine().evaluate(new RiskInput(fields[5], fields[4], null,
                fields[3].equals("Accenture") ? Set.of("accenture.com") : Set.of()));
        assertThat(findings).extracting(RiskFinding::ruleId).containsExactlyInAnyOrder(expected);
        assertThat(findings).allSatisfy(finding -> {
            assertThat(finding.evidence()).isNotEmpty();
            assertThat(finding.nextAction()).isNotBlank();
        });
        mvc.perform(post("/api/v1/checks").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"source":"%s","employer":"%s","jobUrl":"%s","messageText":"%s"}
                                """.formatted(fields[2], fields[3], fields[4], fields[5])))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.checks[0].state").value("UNRESOLVED"))
                .andExpect(jsonPath("$.checks[1].state").value("UNRESOLVED"))
                .andExpect(jsonPath("$.checks[*].indicators[*].ruleId",
                        org.hamcrest.Matchers.containsInAnyOrder(expected)));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void exactManualReportKeepsAllFindingsAndOpeningIndependence(boolean includeEmployer) throws Exception {
        String message = new ClassPathResource("manual-uat-01.txt").getContentAsString(StandardCharsets.UTF_8).stripTrailing();
        String employer = includeEmployer ? "Accenture" : "";
        String openingCode = includeEmployer ? "GUIDED_VERIFICATION_REQUIRED" : "EMPLOYER_REQUIRED";
        var findings = new RuleBasedRiskEngine().evaluate(
                new RiskInput(message, null, null, includeEmployer ? Set.of("accenture.com") : Set.of()));
        assertThat(findings).extracting(RiskFinding::ruleId)
                .containsExactlyInAnyOrder("PAY-001", "DATA-002", "PRESS-001");
        assertThat(findings).filteredOn(finding -> finding.ruleId().equals("DATA-002")).singleElement()
                .satisfies(finding -> assertThat(finding.evidence()).extracting(RiskFinding.Evidence::text)
                        .anySatisfy(text -> assertThat(text).contains("Aadhaar", "bank account details")));
        assertThat(findings).filteredOn(finding -> finding.ruleId().equals("PRESS-001")).singleElement()
                .satisfies(finding -> assertThat(finding.evidence()).extracting(RiskFinding.Evidence::text)
                        .anySatisfy(text -> assertThat(text).contains("pay", "today")));

        mvc.perform(post("/api/v1/checks").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"source":"NAUKRI","employer":"%s","messageText":"%s"}
                                """.formatted(employer, message)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.checks[0].state").value("UNRESOLVED"))
                .andExpect(jsonPath("$.checks[0].code").value(openingCode))
                .andExpect(jsonPath("$.checks[1].state").value("UNRESOLVED"))
                .andExpect(jsonPath("$.checks[2].indicators[0].ruleId").value("PAY-001"))
                .andExpect(jsonPath("$.checks[4].indicators[0].ruleId").value("PRESS-001"))
                .andExpect(jsonPath("$.checks[4].indicators[0].evidence[0].text", containsString("today")))
                .andExpect(jsonPath("$.checks[4].indicators[1].ruleId").value("DATA-002"))
                .andExpect(jsonPath("$.checks[4].indicators[1].evidence[0].text", containsString("Aadhaar")))
                .andExpect(jsonPath("$.checks[4].indicators[1].evidence[0].text", containsString("bank account details")));

        mvc.perform(post("/checks").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .content("source=NAUKRI&employer=" + employer + "&messageText="
                                + URLEncoder.encode(message, StandardCharsets.UTF_8)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("PAY-001")))
                .andExpect(content().string(containsString("DATA-002")))
                .andExpect(content().string(containsString("PRESS-001")))
                .andExpect(content().string(containsString("Recruiter authorization has not been corroborated")))
                .andExpect(content().string(containsString(includeEmployer
                        ? "CareerShield has not confirmed this opening" : "The opening has not been checked")))
                .andExpect(content().string(not(containsString(NO_INDICATORS))));
    }

    @ParameterizedTest
    @ValueSource(strings = {"employer=Accenture", "jobUrl=https%3A%2F%2Fexample.org%2Fcareers",
            "requisitionId=EX-123", "employer=Accenture&messageText=", "employer=Accenture&messageText=%20%20%09"})
    void metadataOnlyNeverImpliesMessageAssessment(String form) throws Exception {
        mvc.perform(post("/checks").contentType(MediaType.APPLICATION_FORM_URLENCODED).content(form))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(NOT_ASSESSED)))
                .andExpect(content().string(not(containsString(NO_INDICATORS))))
                .andExpect(content().string(containsString("Recruiter authorization has not been corroborated")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"There is no fee for this interview.", "Please submit your application by Friday at 5 PM."})
    void assessedOrdinaryMessagesRetainNoIndicatorsSummary(String message) throws Exception {
        mvc.perform(post("/checks").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .content("messageText=" + URLEncoder.encode(message, StandardCharsets.UTF_8)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(NO_INDICATORS)))
                .andExpect(content().string(not(containsString(NOT_ASSESSED))));
    }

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
