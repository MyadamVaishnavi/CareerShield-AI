# CareerShield AI · Stage 5 test report

## Revised user validation · Developer-led and fictional scenarios

The developer's previous manual testing and approval of the Improvement 03 visual review are recorded as developer-led UAT. The developer was the only available human user. An isolated Edge run verified five fictional usability scenarios covering fees, sensitive data, a legitimate scheduling control, a claimed official-domain mismatch and metadata-only intake. Privacy guidance, rule evidence and actions, unresolved verification and the distinction between an assessed message and an unassessed report were observed. The original five-person external requirement and comprehension and timing targets are deferred. No external participants were tested. [User validation report](USER-VALIDATION-REPORT.md)

## Improvement 03 · UI and accessibility regression

Final Maven clean verification passed 144 tests. Native Edge and production smoke passed. All seven UAT results matched the REST report. The optional service, ordinary deadline and metadata-only cases passed. Intake and report layouts were checked at seven widths, and the shared UAT-008 excerpt remained associated with both findings. The frozen V1–V5 results matched Improvement 02 at the case, metric and gate levels. See [UI/UX report](UI-UX-IMPROVEMENT-REPORT.md) for actual commands, screenshots, accessibility scope and limitations.

## Detection Improvement 02 · Context regression and frozen comparison

The initial fixtures reproduced five missing findings and one optional-service false positive. All seven corrected reports now agree across the engine, REST and native Edge form. Maven clean verification passed 144 tests. Production smoke, checked privacy and security controls, and local browser smoke passed. V5 improved from 89/134 to 134/134 exact label sets and met every proposed category threshold on the 134 fictional cases. Historical V4 improved from 16/24 to 21/24. Three older paid-access or pressure misses remain. V1 through V3 were unchanged. See the [detection improvement report](DETECTION-IMPROVEMENT-REPORT.md) for full metrics, case-by-case changes and screenshots.

## Manual Testing Improvement 01 · Report assessment state

During manual UAT, the builder observed the no-indicators summary after entering a fictional Naukri message containing a mandatory refundable interview fee, an Aadhaar and bank-account request, and time pressure. The exact input did not reproduce the all-clear in the engine, REST or browser on the checksum-verified baseline JAR or in the existing local application on port 8080. The original browser request was unavailable. A metadata-only submission did reproduce the same summary alongside `MESSAGE_NOT_PROVIDED`.

The Thymeleaf findings panel previously used the absence of a suspicious check as the sole condition for the no-indicators summary. The panel now uses the existing `MESSAGE_NOT_PROVIDED` code to label an unassessed message. With an assessed message, the no-indicators summary appears only if the report has no suspicious indicators. Employer guidance and unresolved opening and recruiter states remain independent. Detection rules and report mapping were unchanged.

The shared fictional fixture runs through the engine, REST, MVC report and native browser form with and without Accenture. The checks assert `PAY-001`, `DATA-002` with Aadhaar and bank account evidence, and `PRESS-001` on the payment due today. Opening and recruiter authorization remain unresolved. Controls cover employer-only, job URL-only, requisition-only, blank and whitespace-only messages with valid metadata, a fee-free interview and an ordinary application deadline.

| Verification | Observed result |
| --- | --- |
| Maven clean verify | 131 passed, zero failures, errors or skips on Java 17. |
| Edge native form | Both exact-message variants, metadata-only variants and benign controls passed. Widths 360, 768, 1280 and 1920 px, local-only requests, keyboard checks and temporary profile cleanup also passed. |
| Privacy and security | Existing HTML escaping, no-store, log privacy, outbound destination, disabled-integration and consent tests passed. Production JAR smoke passed. Gitleaks, configuration and sensitive file checks passed. OSV returned HTTP 200 with zero matches across 46 runtime Maven coordinates. |
| Frozen regression | Ran V1 through V4 against both the protected Stage 8 JAR and the newly built JAR. Fixture hashes, per-case labels and rule IDs, category metrics and gates matched across builds. Exact label sets were 71/72, 63/64, 64/64 and 16/24 respectively. These are today’s replays on two builds with the same detection rules. The historical Stage 5 measurements are preserved below. |

[Indicators detected](evidence/manual-uat-01/manual-uat-01-indicators.png) · [Assessed with no indicators](evidence/manual-uat-01/manual-uat-01-no-indicators.png) · [Message not assessed](evidence/manual-uat-01/manual-uat-01-not-assessed.png)

The isolated sentence “This offer expires in two hours” did not trigger pressure independently. The full fixture triggered pressure from the payment due today. Paid-access, urgency and misleading-promise limitations are unchanged and remain separate detection work. The rendering fix does not establish what caused the original screenshot outcome.

## Objectives and method

Evaluate the delivered rules-only MVP, guided employer checks and consent-gated AI boundary against the approved Stage 1 acceptance gates. Review the [design](CAREERSHIELD-DESIGN.md), preserve Stage 4 at `bd6e8cc`, and distinguish local behavior, synthetic classification results and real-user evidence.

- Use JUnit for deterministic rule, timeout, consent and adapter tests. Use MockMvc for request-to-report integration and a real local Edge browser for the default web flow.
- Evaluate fixed category labels at the JSON API boundary. Record one binary confusion matrix per category over the full set. Compute precision as TP/(TP+FP), recall as TP/(TP+FN), F1 as 2TP/(2TP+FP+FN), and false-positive rate as FP/(FP+TN). A zero denominator is reported as undefined.
- Run the packaged application on ephemeral loopback ports. Hosted AI and automated employer checks are disabled. Simulated provider and feed tests use local fixtures. No user-supplied destination is fetched.
- Run workload requests over loopback and time HTTP from dispatch through body consumption. Use a warmed app for sequential and concurrent measurements and a separate process for the rate-limit probe.

## Environment

Windows 11 x64, Intel Core 5 220U, 12 available logical CPUs and 31.6 GiB visible memory. Oracle Java 17.0.21.1, Maven Wrapper 3.9.9, Node 26.15.1, and Microsoft Edge headless. Initial tests used Spring Boot 4.2.0. The final build uses 4.2.1. Working set is the Java process working set sampled through Windows, with no sustained profiling. Test traffic used loopback. These measurements do not establish production capacity.

## Requirements and observed test boundaries

| Requirement | Tests and boundary |
| --- | --- |
| Baseline check and input limits | Browser fictional cases and actual HTTP evaluation, long text, empty input, malformed hostname, invalid JSON, field length and body size. |
| Evidence and recruiter authorization remain independent | Production evaluation checks both statuses stay unresolved. MockMvc uses the test-only exact opening fixture with a fee finding and unresolved recruiter. No live source result is implied. |
| Deterministic source handling | Registry, exact/ambiguous/missing/stale/outage cases, cache backoff and timestamps, blocked redirects and bounded chunked body tests. An unresponsive loopback fixture exercises the transport deadline. |
| Privacy and safe rendering | Escaping and CSP, a loopback tripwire for submitted URLs, no cache for submitted reports, presence of a deployment gate, scoped preview token, same session, exact payload, explicit boolean consent, expiry, replay and quota. |
| Optional AI boundaries | Local fake provider and response-envelope tests only. Untrusted text is sent as data in the fixture transport, unsupported or fabricated quotes are dropped, refusals and upstream failure cannot supply a verdict. |
| Real user usefulness | Five participant sessions and measured comprehension and time improvement remain pending. |

## Functional, security and privacy coverage

The functional suite covers the exact accepted input boundary and the categories represented by the fictional datasets. Existing tests exercise both page and REST routes, confirmed opening alongside a suspicious fee, recruiter-domain and hostname handling, Boolean consent, CSRF, refusal, paid access, placement guarantees, sensitive requests, mixed indicators and no-result responses.

The defensive checks use controlled local fixtures and benign synthetic markers. The submitted-URL tripwire observes zero calls, and the transport fixture observes no redirect follow-up. Literal HTML is escaped in rendered reports. Unresolved hostnames are parsed locally, including internationalized hostnames and opaque/malformed address controls. Runtime and fixture tests exercise malformed requests, bounded bodies, per-client quotas and disabled hosted routes. They are scoped regression tests, not a penetration test.

The consent MockMvc test checks eight fictional markers: email, phone, Aadhaar-like number, PAN-like value, bank account, OTP, password and bearer-like token. It checks the preview and outgoing fixture payload, captured application output, and absence of session attributes carrying content. The server-only environment marker probe checks the actual HTTP environment endpoint and captured process output. The application has no persistent recruitment store or configured telemetry exporter. Production reverse-proxy logs, third-party integrations and any uninstrumented storage outside this process remain unverified. Redaction is heuristic, especially for free-form names and unlabeled or novel identifiers. The user must review the exact preview even with matching controls.

### HTTP functional outcomes

The packaged app returned HTTP 200 with the expected state or code for the fictional guaranteed offer, the guided result with a mandatory fee, an unknown employer, an identifier without message text, and an 8,000-character message. Empty, malformed JSON, malformed domain, and over-field-limit input returned 400. An over-body-limit request returned 413. A hosted-AI preview request under the default-disabled configuration returned 503 with `AI_DISABLED`. The environment endpoint returned 404. Fictional log and environment markers were absent from the checked response/output. The test-only match-plus-fee scenario retained its payment warning and unresolved recruiter status.

## Frozen detection evaluation

The labels are independent of executed model or rule output, but the cases were authored in the same project by Codex and do not represent population sampling or independent human annotation. The runner submitted each complete case through the verification API and collected rule categories, not a fraud verdict. Representative mixes include negated fees, assertions and questions, third-party invitations, vague messages, impersonation-like hostnames and overlapping fee, pressure and sensitive-data requests.

| Set | Frozen ref | Cohorts | Explicit-fee recall | Fee-free control false positives | Defined false reassurance |
| --- | --- | --- | ---: | ---: | ---: |
| [V1](evaluation/stage5-frozen-v1.tsv) | `8abf528` | 22 explicit fees, 20 fee-free, 8 ambiguous, 22 other | 17/22 = 77.27% | 0/20 | 0/72 |
| [V2](evaluation/stage5-frozen-v2.tsv) | `b83a075` | 20 explicit fees, 20 fee-free, 6 ambiguous, 18 other | 19/20 = 95% | 0/20 | 0/64 |

V1 failed the 90% explicit-fee recall gate. The original [V1 outcomes](evaluation/results/stage5-v1-detection.json) remain unchanged. After reviewing V1 errors, new cases were frozen before scoring V2. V2 met the synthetic targets of at least 90% explicit-fee recall, at most 10% fee-free false positives and zero defined false reassurance. The latter means the production evaluation did not promote opening or recruiter evidence to confirmed for any evaluated case. The more demanding test-only mixed-match case also kept recruiter authorization unresolved.

**V2 confusion matrix across all 64 cases.** Each row is a binary classification across V2, including multi-label cases. The primary fee threshold uses the explicit-fee subset above.

| Risk category | TP | TN | FP | FN | Precision | Recall | F1 | FPR |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Mandatory fee | 20 | 43 | 0 | 1 | 100% | 95.24% | 97.56% | 0% |
| Paid job access | 4 | 60 | 0 | 0 | 100% | 100% | 100% | 0% |
| Misleading promise | 3 | 60 | 0 | 1 | 100% | 75% | 85.71% | 0% |
| Sensitive-information request | 5 | 59 | 0 | 0 | 100% | 100% | 100% | 0% |
| URL or domain inconsistency | 3 | 61 | 0 | 0 | 100% | 100% | 100% | 0% |
| Pressure | 3 | 61 | 0 | 0 | 100% | 100% | 100% | 0% |

V1 per-category results (TP/TN/FP/FN): fee 18/48/1/5; paid access 3/67/0/2; promise 4/67/0/1; sensitive 5/66/0/1; URL 4/68/0/0; pressure 2/69/0/1. The V1 JSON also retains precision, recall, F1, FPR and the exact row outcomes. V2 had 62/64 exact label sets. A valid fee stated against a written assessment slot using an administration-charge phrase (G01) and an unconditional contract promise without standard guarantee phrasing (J08) remained undetected. V2 was left untouched, and those misses remain limitations. Small positive counts limit interpretation of 100% category scores.

The original broader release gate specified at least ten misleading-claim or sensitive-data cases and ten hostname inconsistencies with at least 90% recall per group. V2 contained nine positives across misleading claims and sensitive data, eight of which were detected, and three URL positives, of which two were hostname mismatches and one was plain HTTP. This broader gate remains open. The dependency-patch rerun reproduced the V2 result exactly; it is a repeatability check on the same labels.

## Defects and corrections

| Finding | Action |
| --- | --- |
| Explicit requirements using “requires,” contrast clauses using “although,” and paid-entry instruments could be missed. | Expanded payment requirement language and clause separation with targeted regression examples, then measured a fresh frozen set. |
| Certain paid listing packages, passive tax-ID requests, categorical placement claims, and coercion linked to sending a payment were missed or miscategorized. | Extended the relevant local patterns and retained targeted unit regressions. No verdict rules or source-authorization logic changed. |
| The first runtime dependency query matched `org.apache.tomcat.embed:tomcat-embed-core:11.0.27` to GHSA-hjgg-fgrg-v37h / CVE-2026-118028. | Upgraded the Spring Boot patch release to 4.2.1, which manages Tomcat 11.0.30, beyond the vendor's first fixed 11.0.29 release. Checked versions and ran the dependency scan on the patched build. No exploit reproduction was attempted. [Apache advisories](https://tomcat.apache.org/security-11) · [Spring Boot 4.2.1](https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1) |

OSV returned zero matches for the [46 final Maven runtime coordinates](evaluation/results/stage5-dependency-after.json) at 17:58 UTC on December 27, 2026. The [initial inventory](evaluation/results/stage5-dependency-before.json) records the advisory match. This point-in-time check covers resolved Maven runtime coordinates, not the Java runtime, operating system, test dependencies or undisclosed vulnerabilities. The initial offline Maven inventory attempt lacked cached dependency-plugin artifacts. The authorized online retry resolved the inventory. [OSV batch API](https://google.github.io/osv.dev/post-v1-querybatch/)

## Local performance and UI

The final patched [HTTP run](evaluation/results/stage5-final-local.json) observed 6.83 s from JVM launch to the startup log marker. Java process working set was 207.4 MiB before warmup and 210.9 MiB after the workload. The app used a fixed fictional guided-employer fee request, 12 warmup requests and an elevated test-process quota for timing. A separate process limited to two requests per minute returned 200, 200, 429 and `Retry-After: 60`. The unresponsive loopback fixture satisfied the transport timeout test. No live provider latency was measured.

| HTTP workload | Requests | Median | P95 | P99 | Errors |
| --- | ---: | ---: | ---: | ---: | ---: |
| One at a time | 60 | 5.34 ms | 6.80 ms | 8.30 ms | 0 |
| Eight concurrent workers | 120 | 14.36 ms | 22.16 ms | 24.16 ms | 0 |

Edge smoke ran the four demo flows at 360, 768, 1280 and 1920 px with no horizontal overflow in the checked report layouts. It verified form labels, initial Tab order and visible keyboard focus, validation messages, local-only requests and finite profile cleanup. Measured contrast ratios for introductory text, submit button and header link were 5.69:1, 7.93:1 and 13.71:1 respectively. These are sampled checks, with no claim of full WCAG conformance. The browser verified the disabled consent state. The enabled consent flow was exercised through MockMvc and a local provider fixture. [Contrast criterion](https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html)

Screenshots: [desktop](evidence/stage5-desktop.png) and [360 px mobile](evidence/stage5-mobile.png). Earlier screenshots are preserved.

## Regression and release status

Final Maven clean verification passed 119/119 tests, with 0 failures, 0 errors and 0 skipped. Commands from the project root with Java 17 selected:

```powershell
.\mvnw.cmd --batch-mode --no-transfer-progress clean verify
pwsh -NoProfile -File scripts/stage5-dependency-audit.ps1
node scripts/stage5-validate.mjs evaluation/stage5-frozen-v2.tsv
.\mvnw.cmd --offline --batch-mode --no-transfer-progress clean verify
node scripts/ui-smoke.mjs
```

Stage 5 evidence is ready for review. Remaining gates include the broader detection coverage above, five real participant sessions, authorized employer-source reuse and the original two-day live employer gate, hosted-model approval, and deployment-specific privacy/security verification. Hosted AI and automated employer verification remain disabled. No public release was attempted.

## User acceptance checklist · Deferred external objective

Recruit five consenting India-based freshers or IT professionals with up to five years of experience. Use pseudonymous IDs U01–U05 and fictional content only. Explain that one example uses simulated source evidence. Do not ask participants to provide their own messages or personal data.

1. Give each participant a role with an official matching record and an uncorroborated sender. Ask separately whether publication is confirmed and whether the sender is authorized. Count success only when both answers are correct.
2. Show a fee request alongside an opening match. Ask the participant to locate and explain confirmed, suspicious and unresolved information. Check whether they can identify what the result leaves unknown.
3. Ask the participant to choose an independent official next step. Score accuracy against the official careers or published recruiting channel. Record whether they avoided relying on the supplied sender or suspicious link.
4. Time from first display of the task to the first correct independently sourced next step. Pair a CareerShield task with a manual-search task of comparable difficulty and different fictional content. Alternate order between participants. Treat timeout or no correct action as incomplete and report it separately.
5. Record ease of use on a 1–5 scale, points of confusion, keyboard or mobile friction, and whether the consent screen communicates what would be transmitted. Do not send data to a hosted model.

| Participant | Order | Opening vs authorization correct? | Appropriate next step? | Manual seconds | App seconds | Ease 1–5 | Notes |
| --- | --- | --- | --- | --- | --- | --- | --- |
| U01–U05 | Pending | Pending | Pending | Pending | Pending | Pending | Pending |

Acceptance targets: at least four of five participants distinguish an opening match from recruiter authorization. Target a 30% lower median time to the official next step while preserving accuracy. Record missing or incomplete attempts, participant count and task order before calculating outcomes. No external participants, timings or feedback have been recorded for this objective.
