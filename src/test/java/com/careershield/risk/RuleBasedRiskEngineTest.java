package com.careershield.risk;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Set;

import static com.careershield.risk.RiskFinding.Evidence.Source.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Fictional development regressions. The held-out pilot evaluation is separate. */
class RuleBasedRiskEngineTest {

    private final RuleBasedRiskEngine engine = new RuleBasedRiskEngine();

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            Pay INR 899 to attend the interview. | PAY-001
            To attend the interview you must pay a refundable platform fee. | PAY-001
            The interview platform fee is mandatory. | PAY-001
            The candidate needs to pay an administration charge for the screening interview. | PAY-001
            You have been shortlisted. Pay Rs. 500. | PAY-001
            No application fee, but pay ₹499 to attend the interview. | PAY-001
            No application fee, pay INR 499 to attend the interview. | PAY-001
            A background verification fee is required. | PAY-001
            This onboarding round requires a document processing charge. | PAY-001
            There is no registration fee, although the screening interview requires a deposit. | PAY-001
            Buy an entry pass for the interview. | PAY-001
            Job listings become available only after a subscription. | PAY-002
            Your tax identifier must be submitted before the screening interview. | DATA-002
            Purchase our premium package to access job openings at other companies. | PAY-002
            Jobs are available only after payment. | PAY-002
            Pay for access to job listings. | PAY-002
            Please share the OTP sent to your phone. | DATA-001
            Send your CVV to confirm your application. | DATA-001
            Upload your Aadhaar before the interview. | DATA-002
            Provide your bank account details to be shortlisted. | DATA-002
            We offer guaranteed job placement after training. | CLAIM-001
            Your selection is guaranteed. | CLAIM-001
            Do not contact the employer to verify this. | PRESS-001
            Pay INR 399 immediately or lose your interview slot. | PRESS-001
            Share your Aadhaar within 20 minutes. | PRESS-001
            This offer expires in two hours. | PRESS-001
            Activate your membership within the next two hours or your eligibility will expire. | PRESS-001
            Every registered candidate will receive a permanent employment contract. | CLAIM-001
            Your selection is already confirmed without any technical interview or assessment. | CLAIM-001
            No candidate will be rejected. | CLAIM-001
            You will receive an offer letter with a salary of 18 LPA regardless of your qualifications or interview performance. | CLAIM-001
            """)
    void detectsSupportedSignalsForAnUnknownEmployer(String message, String ruleId) {
        assertThat(check(message)).anySatisfy(finding -> {
            assertThat(finding.ruleId()).isEqualTo(ruleId);
            assertThat(finding.severity()).isNotNull();
            assertThat(finding.explanation()).isNotBlank();
            assertThat(finding.nextAction()).isNotBlank();
            assertThat(finding.evidence()).isNotEmpty().allSatisfy(item -> assertThat(item.text()).isNotBlank());
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "There is no interview fee.",
            "The applicant does not need to pay an interview fee.",
            "The interview platform fee is not required.",
            "We do not charge an application fee.",
            "If a scammer asks you to pay a fee to attend an interview, report the message.",
            "Do not pay INR 500 to attend an interview.",
            "An optional course costs INR 599. Job applications are free of charge.",
            "Our optional paid package lists jobs. The interview is free of charge.",
            "We pay INR 700 per hour for contract jobs.",
            "The salary for this job is INR 900000 per year.",
            "Please pay attention to the job description.",
            "An interview platform fee was mentioned.",
            "Will payment be required for the interview?",
            "Do I have to pay INR 499 for the interview?",
            "Security deposit and placement information are available.",
            "Reply by Friday to confirm your interview slot.",
            "Please RSVP within 20 minutes to reschedule your interview.",
            "Your application will be rejected if the required documents are incomplete.",
            "Your interview will take place on a third-party platform. Join the WhatsApp group for directions.",
            "Enter your email address on the candidate portal and never share your OTP.",
            "After offer acceptance, submit your bank account details for payroll.",
            "We cannot guarantee placement.",
            "Please send a CV and portfolio before the interview."
    })
    void leavesOrdinaryAmbiguousOrAdvisoryMessagesUnflagged(String message) {
        assertThat(check(message)).isEmpty();
    }

    @Test
    void combinesDistinctIndicatorsWithoutDuplicatingRuleIds() {
        var result = check("Pay INR 300 to attend the interview. Pay INR 400 to confirm the interview. "
                + "Send your CVV. Your job is guaranteed. Do not contact the employer to verify this.");
        assertThat(result).extracting(RiskFinding::ruleId)
                .containsExactly("PAY-001", "DATA-001", "CLAIM-001", "PRESS-001");
        assertThat(result.get(0).evidence()).hasSize(2);
    }

    @Test
    void keepsThePaymentDemandAndTheAdjacentRecruitmentContextAsEvidence() {
        String message = "The interview is scheduled. Pay INR 500.";
        assertThat(check(message)).singleElement().satisfies(finding -> {
            assertThat(finding.ruleId()).isEqualTo("PAY-001");
            assertThat(finding.evidence()).extracting(RiskFinding.Evidence::text)
                    .containsExactly("Pay INR 500", "The interview is scheduled");
            assertThat(finding.evidence()).allSatisfy(item ->
                    assertThat(message.substring(item.startOffset(), item.endOffset())).isEqualTo(item.text()));
        });
    }

    @Test
    void retainsShortReviewableEvidenceAndMasksCommonSensitiveValues() {
        var result = check("Share your OTP: DEMO123 and email test@example.net, or send Aadhaar 1234 5678 9012.");
        assertThat(result).extracting(RiskFinding::ruleId).containsExactly("DATA-001", "DATA-002");
        assertThat(result).allSatisfy(finding ->
                assertThat(finding.evidence()).singleElement().satisfies(item -> {
                    assertThat(item.source()).isEqualTo(MESSAGE_EXCERPT);
                    assertThat(item.text()).contains("Share your OTP:", "[redacted]", "[email]", "[redacted number]")
                            .doesNotContain("DEMO123", "test@example.net", "1234 5678 9012");
                }));
    }

    @Test
    void distinguishesAnEmbeddedTrustedDomainFromTheActualDestination() {
        var result = engine.evaluate(new RiskInput(null, "https://careers.example.org.other.example.net/private?token=DEMO",
                null, Set.of("example.org")));
        assertThat(result).singleElement().satisfies(finding -> {
            assertThat(finding.ruleId()).isEqualTo("URL-003");
            assertThat(finding.evidence()).containsExactly(
                    new RiskFinding.Evidence(JOB_URL, "careers.example.org.other.example.net"),
                    new RiskFinding.Evidence(REVIEWED_DOMAIN, "example.org"));
            assertThat(finding.toString()).doesNotContain("token", "private", "DEMO");
        });
    }

    @Test
    void checksSenderDomainAndLinksEmbeddedInTextWithoutResolvingThem() {
        var result = engine.evaluate(new RiskInput("Join at http://interview.example.net/room.",
                null, "EXAMPLE.ORG.other.example.net.", Set.of("example.org")));
        assertThat(result).extracting(RiskFinding::ruleId).containsExactly("URL-003", "URL-002");
        assertThat(result.get(0).evidence().get(0).source()).isEqualTo(RECRUITER_DOMAIN);
        assertThat(result.get(1).evidence()).containsExactly(
                new RiskFinding.Evidence(MESSAGE_URL, "http://interview.example.net"));
    }

    @Test
    void identifiesObscuredDestinationWithoutReturningUrlCredentials() {
        var result = engine.evaluate(new RiskInput(null,
                "https://careers.example.org:demo-secret@other.example.net/session?key=fixture",
                null, Set.of("example.org")));
        assertThat(result).singleElement().satisfies(finding -> {
            assertThat(finding.ruleId()).isEqualTo("URL-001");
            assertThat(finding.evidence().get(0).text()).contains("other.example.net")
                    .doesNotContain("demo-secret", "fixture");
        });
    }

    @Test
    void normalizesUnicodeHostnamesAndDetectsAnAppendedDestination() {
        var findings = engine.evaluate(new RiskInput(null, "https://café.example.org.other.example.net/meet",
                null, Set.of("café.example.org")));
        assertThat(findings).singleElement().satisfies(finding -> {
            assertThat(finding.ruleId()).isEqualTo("URL-003");
            assertThat(finding.evidence()).extracting(RiskFinding.Evidence::text)
                    .containsExactly("xn--caf-dma.example.org.other.example.net", "xn--caf-dma.example.org");
        });
    }

    @Test
    void leavesAReviewedInternationalizedDomainUnflagged() {
        assertThat(engine.evaluate(new RiskInput(null, "https://jobs.café.example.org/opening", null,
                Set.of("xn--caf-dma.example.org")))).isEmpty();
    }

    @Test
    void masksAnExplicitIdentifierInSensitiveRequestEvidence() {
        assertThat(check("Please send your passport number: FICTIONAL84 before the interview."))
                .singleElement().satisfies(finding -> {
                    assertThat(finding.ruleId()).isEqualTo("DATA-002");
                    assertThat(finding.evidence().get(0).text()).contains("[redacted]").doesNotContain("FICTIONAL84");
                });
    }

    @Test
    void handlesALongAmbiguousInputWithoutUnboundedPatternWork() {
        org.junit.jupiter.api.Assertions.assertTimeout(java.time.Duration.ofSeconds(2),
                () -> assertThat(check("interview ".repeat(790))).isEmpty());
    }

    @Test
    void keepsTheTriggerVisibleWhenItAppearsLateInALongClause() {
        String message = "Role description ".repeat(60) + "Pay INR 899 to attend the interview";
        assertThat(check(message)).singleElement().satisfies(finding ->
                assertThat(finding.evidence().get(0).text()).contains("Pay INR 899"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "https://jobs.example.org./position",
            "https://external-video.example.net/meeting",
            "https://short.example.net/a",
            "https://notexample.org.other.example.net/",
            "mailto:jobs@example.org",
            "https://",
            "not-a-url"
    })
    void leavesUncorroboratedOrMalformedInputsWithoutAFraudIndicator(String url) {
        assertThat(engine.evaluate(new RiskInput(null, url, null, Set.of("example.org")))).isEmpty();
    }

    @Test
    void boundsInputAndDoesNotEchoRejectedData() {
        assertThatThrownBy(() -> check("x".repeat(RuleBasedRiskEngine.MAX_MESSAGE_LENGTH + 1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Recruitment text exceeds the supported length");
        assertThatThrownBy(() -> engine.evaluate(new RiskInput(null, "x".repeat(2_049), null, Set.of())))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Job URL exceeds the supported length");
    }

    @Test
    void emptyInputProducesNoIndicators() {
        assertThat(engine.evaluate(new RiskInput(null, null, null, null))).isEmpty();
    }

    private List<RiskFinding> check(String message) {
        return engine.evaluate(new RiskInput(message, null, null, Set.of()));
    }
}
