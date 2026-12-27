# CareerShield AI · Stage 3 Design

**Approved Stage 3 design.** This design uses the provisional lifecycle sequence. Example data, limits, timings and test expectations are illustrative or proposed. See the Evidence Pack for implementation and validation history.

**Approval safeguards.** Display source retrieval timestamps and label fresh live, cached and unavailable employer evidence explicitly. Cached responses preserve their original retrieval time, including when stale. Every detection rule must have a unique stable identifier, an explanation and supporting evidence. AI suggestions are supplemental and cannot overwrite independently verified evidence. Include selectable fictional demo cases that judges can exercise without submitting personal information.

## 1. System architecture

```text
Applicant browser
  -> HTTPS hosting edge
  -> Java 17 Spring Boot application
       UI / REST -> request guards -> verification coordinator
                                       |-> rule engine (local)
                                       |-> employer registry -> approved adapter -> official feed
                                       |-> optional extraction -> approved AI endpoint
                                       '-> evidence report -> Thymeleaf or JSON
```

One application serves the responsive pages and performs verification. A person can paste a message, decline AI, and still get domain checks, payment and sensitive-data findings, and any available official opening evidence. The application keeps only bounded in-memory public listing metadata, usage counters, and short-lived consent bookkeeping. An app restart may make a feed temporarily unavailable or require a fresh preview.

The service boundary is also a trust boundary. Browser input is untrusted. The source registry and neutral rule explanations are controlled configuration. Employer feed records and hosted model responses are external data and must validate before they may affect a report. A source can establish that an opening was published. Only evidence about the specific outreach can corroborate that outreach.

## 2. Components and responsibility

| Component | Responsibility |
| --- | --- |
| Web and REST | Thymeleaf, HTML, Bootstrap, CSS and minimal JavaScript for the UI. Share validation, coordinator and response mapping with JSON controllers. Serve assets locally. |
| Request guards | Bound payload size, validate fields, enforce quotas, and protect stateful AI actions with same-origin and CSRF controls. |
| Verification coordinator | Normalize inputs, invoke applicable checks under a deadline, and merge facts into a result without overwriting unrelated findings. |
| Rule engine | Inspect recruitment text and parsed hostnames offline. Generate evidence-grounded indicators for any employer, including unknown employers. |
| Employer registry | Reviewed aliases, official careers links, authorized contact channels and adapter settings. Record verification dates and employer-to-board mapping. |
| Source adapters | Read permitted job data from configured endpoints. Normalize record identity, timestamps, source links and provider failures. |
| Consent and extraction | Build a redacted preview, bind consent to that preview, call the configured model only after confirmation, and validate its output. |
| Evidence presenter | Show each check's status, input excerpt or source citation, scope and next step. External links come from trusted registry sources or validated official source records. |
| Operations | Health, readiness, aggregate counts and failure categories. User content stays out of diagnostics. |

## 3. Request and response flow

1. The applicant enters any approved input in the browser. The form accepts pasted listing or message text, job URL, recruiter domain, employer and requisition ID. Treat every input as data, including text that looks like instructions.
2. The server applies request size, input validation and rate limits before external work. It normalizes domains and IDs and masks sensitive values before presenting excerpts.
3. Local rules evaluate the message, visible host and context. The coordinator resolves the employer, performs a bounded lookup on an approved adapter when configured, and compares any contact evidence with published channels. A guided-only employer returns its official route immediately.
4. The report shows five independent findings: opening, contact, payment, URL/domain, and misleading claims or sensitive-data requests. A matched opening and a suspicious payment request can appear together. A check with insufficient data stays unresolved.
5. The optional AI preview and confirmation use a separate flow. A declined, expired or failed AI check leaves the baseline report available. A successful extraction adds only locally validated claims and evidence.

## 4. Java package plan

Base package is provisionally `com.careershield`. The final namespace and supported Spring Boot patch can be pinned during Build.

| Package | Contents |
| --- | --- |
| `web.page`, `web.api` | Page and JSON controllers, request DTOs, presentation mapping and API error mapping |
| `verification` | Coordinator, evidence/result types, and reason codes |
| `risk` | Text normalization, rule evaluation and host comparison |
| `employer` | Registry, lookup interface, record normalization and cache policy |
| `employer.greenhouse` | First candidate adapter and provider response mapping |
| `ai` | Preview, consent lifecycle and optional extraction |
| `security`, `config` | Request quotas, client restrictions, secure headers and validated settings |

Controllers depend on the coordinator. Core matching and rules depend on the employer interface, not a provider transport. Thymeleaf templates and static assets sit under Maven resources. Test packages mirror production responsibilities.

## 5. REST contracts

Same-origin JSON API under `/api/v1`. Server-rendered forms invoke the same application logic. Examples use fictional employer data and reserved example domains.

| Method and resource | Proposed behavior |
| --- | --- |
| `POST /checks` | Accept any nonblank supported input. Run baseline checks only. Return 200 for a complete or degraded report. |
| `POST /ai/previews` | Accept the same input. Return only the exact redacted excerpt proposed for model transfer, an opaque preview ID and expiry. No hosted model call. |
| `POST /ai/extractions` | Accept the preview ID, exact preview payload and explicit consent. Validate session binding, CSRF, expiry, payload integrity and single use before calling the provider. Return supplemental findings or an explicit AI-unavailable outcome. The browser retains the baseline report for the current page. |
| `GET /actuator/health` | Return minimal availability information. Model and feed degradation should not remove a functioning rules-only service from readiness. |

Baseline request example:

```json
{
  "employer": "Example Systems",
  "requisitionId": "EX-204",
  "messageText": "Pay INR 899 to attend the interview.",
  "jobUrl": "https://interviews.example.net/EX-204",
  "recruiterDomain": "example.net"
}
```

Illustrative response for a copied public opening paired with an uncorroborated invitation:

```json
{
  "mode": "RULES_ONLY",
  "checks": [
    {
      "check": "OPENING", "state": "CONFIRMED_EVIDENCE", "code": "EXACT_POSTING_MATCH",
      "message": "The employer source listed EX-204 at the time shown.",
      "evidence": [{"type": "OFFICIAL_SOURCE", "url": "https://careers.example.org/jobs/EX-204", "observedAt": "2026-12-01T09:00:00Z", "sourcePostingId": "EX-204"}],
      "nextStep": "Use the official listing to confirm application details."
    },
    {
      "check": "CONTACT", "state": "UNRESOLVED", "code": "CONTACT_NOT_CORROBORATED",
      "message": "The submitted domain is not listed in the reviewed contact sources.",
      "evidence": [{"type": "INPUT_HOST", "text": "example.net"}],
      "nextStep": "Confirm the invitation through the employer careers page."
    },
    {
      "check": "PAYMENT", "state": "SUSPICIOUS_INDICATOR", "code": "REQUIRED_INTERVIEW_FEE",
      "message": "The message makes payment a condition of attending the interview.",
      "evidence": [{"type": "INPUT_EXCERPT", "text": "Pay INR 899 to attend the interview."}],
      "nextStep": "Pause payment and contact the employer through an official channel."
    },
    {
      "check": "URL_DOMAIN", "state": "UNRESOLVED", "code": "HOST_NOT_CORROBORATED",
      "message": "The visible host has no reviewed association with the employer.",
      "evidence": [{"type": "INPUT_HOST", "text": "interviews.example.net"}],
      "nextStep": "Ask for confirmation through the employer careers page."
    },
    {
      "check": "MISLEADING_OR_SENSITIVE", "state": "NO_INDICATOR_OBSERVED", "code": "NO_RULE_MATCH",
      "message": "The evaluated text did not match these rules.",
      "evidence": [],
      "nextStep": "Recheck if you receive a request for credentials or identification."
    }
  ],
  "limitations": ["An official listing does not authenticate this invitation."]
}
```

Preview response and separate confirmation request:

```json
{"previewId":"demo-preview","expiresInSeconds":300,"modelPayload":{"excerpt":"Pay INR 899 to attend the interview."}}
```

```json
{"previewId":"demo-preview","consent":true,"modelPayload":{"excerpt":"Pay INR 899 to attend the interview."}}
```

Illustrative degraded AI response:

```json
{"aiStatus":"UNAVAILABLE","supplementalFindings":[],"message":"Your baseline report is still available."}
```

API failures use a problem-details response with stable code and optional field names, never submitted values. Use 400 for missing or malformed input, 403 for missing consent or CSRF, 409 for edited or consumed previews, 410 for expired or evicted previews, 413 for body limits, 415 for an unsupported content type, 429 with Retry-After for rate limits, and 503 if an optional capability is disabled before a preview is created. Upstream source timeouts map to 200 with unresolved evidence. Unexpected request failures return a generic 500 with a correlation ID.

## 6. Employer verification adapter

The contract takes a configured employer identity and normalized lookup criterion. It returns normalized public metadata or an explicit status such as fresh match, possible match, no record, guided only, unsupported, stale, unavailable. Do not assume provider posting IDs equal employer requisition IDs. Match exact identifiers only within the right employer and the field actually published by the source. Titles and locations can identify possible matches only. When the record is old or unavailable, report that state without treating its absence as a fraud signal.

The coordinator selects an adapter from the registry. A Greenhouse implementation can serve multiple qualified boards through configuration. The adapter constructs requests from the trusted base URL and configured board identity. It matches applicant identifiers against records locally and never uses them to choose a remote destination. Preserve provider namespace, upstream ID, retrieval time and canonical source URL. Use a bounded, proposed 24-hour freshness window with shorter configured refreshes. If neither candidate qualifies, select another reviewed public feed and preserve guided checks. Require approval to relax the automated release gate.

## 7. Rule engine and evidence model

Rules run on normalized text while preserving excerpt positions in the redacted display text. Each returns a stable code, category, explanation, severity if applicable, observable evidence and a documented next step. Evaluate local context for negation, fees required to progress, and optional services. Support signals such as mandatory interview payment, paid job access, credential or OTP requests, guaranteed placement claims, conflicting displayed contact domains, and hostname mismatch. WhatsApp, a generic email provider, or an unknown platform alone leaves channel evidence unresolved. Report scope such as insufficient text or unsupported language. Start with English and measure coverage before making multilingual claims.

| Model | Key fields |
| --- | --- |
| CheckInput | Optional message or listing text, employer, requisition ID, job URL and recruiter domain |
| OfficialPosting | Employer ID, provider namespace, provider post ID, published requisition ID if present, title, location, canonical source URL and retrieval time |
| EvidenceItem | Type, redacted excerpt and offsets or official citation, source ID and observation time |
| Finding | Check dimension, state, reason code, explanation, evidence list, next step and optional indicator severity |
| VerificationReport | Mode, five check dimensions, findings per dimension, limitations and source freshness |
| PreviewReceipt | Opaque ID, payload digest, expiry, session binding and consumption state. Raw excerpt stays in the browser during preview. |

States are confirmed evidence, suspicious indicator, unresolved, and no indicator observed. A dimension may contain multiple findings. No indicator observed describes evaluated inputs only. A suspicious finding always carries supporting evidence. There is no overall safe/fake verdict or inferred recruiter authorization.

## 8. Optional extraction and consent

The app proposes a redacted excerpt and only the fields needed for extraction. Disclose the configured recipient and applicable retention terms before confirmation. The client keeps the preview in page memory. The server keeps only short-lived bounded bookkeeping, proposed five minutes, with a digest of the exact canonical payload and a same-session binding. Editing invalidates the preview. Confirmation is explicit, single-use and rate limited. The provider call sends the approved excerpt with fixed system instructions and a constrained output schema. The app handles runtime budget and availability independently of source verification.

The model proposes structured claims and excerpt references. It receives no tools, secrets or browsing privileges. Reject unsupported categories and quotations absent from the approved excerpt. Application rules own the final states and source links. The model cannot declare an opening genuine, change source configuration, authenticate a recruiter, or initiate a network action. Treat all model output as data and render it as text.

## 9. Responsive wireframes

```text
Phone / input                Phone / report
CareerShield AI              CareerShield AI
[Paste recruitment text]     Opening   Official match
[Employer] [Job ID]            Source + last checked
[Job URL]                    Payment   Suspicious indicator
[Recruiter domain]            Excerpt + recommended action
[Check evidence]             Contact   Unresolved
                             URL/domain
                             Claims and sensitive data
                             [Optional AI review]

Phone / AI preview            Desktop
[Exact redacted excerpt]      Input | Evidence report
Provider / retention info    Form  | Findings and sources
[Cancel] [Consent and send]   Optional AI preview in report flow
```

On 360 px screens use a single column, full-width primary action and wrapping text. At wider breakpoints a two-column layout may keep inputs visible beside the report. Use a text label as well as color for each status. Labels, keyboard focus, error announcement, and evidence order remain usable without a mouse. Do not rely on JavaScript for baseline submission or the core report.

## 10. Security architecture and threat model

Assets include recruitment inputs, consent provenance, provider credentials, the source registry and service budget. External boundaries are browser intake, official feeds, hosting proxy, and optional model.

| Threat | Control and proposed initial limits |
| --- | --- |
| Abuse and oversized requests | Edge plus application quotas, scoped buckets per trusted proxy-derived client identity, separate tighter AI quotas and a global AI cap. Initial tuning values are 10 checks/minute/client, 2 AI calls/minute/client, 32 KiB request body, 8,000 message characters. Bound cache, preview and quota memory. Return 413/429 before external calls. |
| XSS and malicious navigation | Thymeleaf escaped text, no raw HTML rendering, DOM text APIs, restrictive CSP, no user link activation, validated trusted HTTPS destination for official links. Local Bootstrap assets. |
| Requests to untrusted destinations | Dedicated RestClient configurations for approved origins, fixed scheme/host/port/path rules, disabled redirect following, and deployment-level outbound restrictions where supported. App never calls or resolves submitted hosts, shorteners, or model-supplied URLs. Verify effective destinations and controlled network behavior before release. |
| Prompt manipulation and false evidence | Separate instructions from data. Constrain schema, disable tools, validate quotes and types, and keep all status decisions in deterministic application logic. |
| Replayed or bypassed consent | Secure session and CSRF protection, same-origin requests, exact-payload digest check, short expiry and atomic consumption. No loaning consent across sessions. |
| Accidental disclosure | Redact before AI and in displayed quotations where necessary. Disable capturing bodies in app, proxy, tracing and hosted logs. Use server-side secrets and restricted CI variables. Metrics store outcome categories and aggregate counts. |
| Dependency failure | Proposed connect timeout 1 second, source read timeout 2 seconds and AI read timeout 8 seconds. Bound overall work, avoid in-request retry cascades, and use cached public metadata only within its freshness policy. |

[Spring Boot REST clients](https://docs.spring.io/spring-boot/reference/io/rest-client.html) · [OWASP SSRF prevention](https://cheatsheetseries.owasp.org/cheatsheets/Server_Side_Request_Forgery_Prevention_Cheat_Sheet.html) · [OWASP XSS prevention](https://cheatsheetseries.owasp.org/cheatsheets/Cross_Site_Scripting_Prevention_Cheat_Sheet.html) · [OWASP prompt injection prevention](https://cheatsheetseries.owasp.org/cheatsheets/LLM_Prompt_Injection_Prevention_Cheat_Sheet.html)

## 11. Failure and fallback behavior

Unknown employer, missing IDs or ambiguous results still return text and URL findings. A stale or failing feed produces a scoped unresolved opening and a guided official link where one exists. Model failure, denied consent or an exhausted budget keeps baseline findings visible. Expired or invalid previews require explicit re-preview before AI. When no employer candidate qualifies, demo guided results and a separately labeled synthetic adapter. Do not present synthetic results as live or claim the release gate has passed. A host that cannot meet the public service's privacy, quota or outbound controls remains a deployment dependency.

## 12. Architecture decisions

| ADR | Decision and rationale | Trade-off |
| --- | --- | --- |
| 01 | One Java 17/Spring Boot deployment with Thymeleaf and Bootstrap keeps the build, UI and security boundary small for one developer. Maven manages dependencies. | No independent service scaling in the pilot. |
| 02 | No persistent database. Registry files and bounded memory are sufficient for public metadata and short-lived consent. | Restarts clear cache and previews. Keep the pilot single-instance until distributed state is justified. |
| 03 | Use an employer adapter interface and Spring RestClient with dedicated clients, timeouts and fixed configured destinations. | A blocking client is straightforward at pilot traffic, with concurrency and deadlines bounded. |
| 04 | Make rules and official evidence the baseline. AI proposes structured claims after consent. | Local rules can miss novel wording. Measure misses and preserve uncertainty. |
| 05 | Keep verification dimensions independent. Exact matches and source times are explicit. | Results may contain both positive evidence and suspicious indicators, which the report explains. |
| 06 | Build one Docker image with Maven verification and use GitHub Actions with minimum necessary permissions. Prefer local and free-host execution. | Cold starts and JVM memory limits need smoke checks before launch. |

## 13. Testing architecture

JUnit 5 tests normalization, contextual rules, exact identity matching and state mapping. Mockito isolates unavailable adapters and model responses. MockMvc exercises form and JSON parity, validation, CSRF/consent, rate/size limits, headers, and escaping. Use a local HTTP stub for timeout, response-shape and destination-control contract tests. Add a defensive check that user URLs never reach the outbound client. Run mobile and keyboard smoke checks at 360, 768 and 1280 px. Use sealed synthetic and consented redacted fixtures for held-out detection and keep provider and user validation separate from stub tests. Run image smoke checks locally and on an authorized host. No real recruitment messages, provider tokens or fixture secrets enter CI.

## 14. Deployment and CI/CD

Local Java 17/Maven Wrapper and a Docker build reproduce the app. GitHub Actions builds and runs Maven verification on PRs, then builds a candidate container for the approved release flow. Use read-only default permissions and scoped publishing/deploy credentials only in authorized release jobs. Deploy one stateless-with-respect-to-user-content instance behind managed HTTPS, with bounded memory, server-side secrets, readiness, aggregate metrics and an approved egress strategy. Run an external clean-browser smoke test and retain the prior release for rollback. Prefer free hosting if Java startup, memory, cold starts and abuse controls pass. A no-model release needs no provider credentials. A runnable Docker release is the challenge fallback if needed. No paid hosting, API credits, domains or subscriptions without explicit approval.

## 15. Requirements traceability

| Requirement | Design owner | Acceptance evidence |
| --- | --- | --- |
| Approved text inputs and any-employer risk checks | Intake, coordinator, rule engine | All eight input forms exercised. Unknown-employer fee example with AI off. Held-out detection targets from Stage 1. |
| Official match, guided coverage and expansion | Registry, adapter and freshness policy | Five guided routes. One eligible source with five live India ID checks across two days. Exact/ambiguous/stale tests and adapter contract. |
| Independent findings, source and next step | Evidence presenter and state model | Every suspicious finding supported. Zero sender confirmations based on a listing and zero fraud labels based on its absence. |
| Consent and minimal retention | Preview receipt, redaction and outbound model gate | Zero pre-consent requests. Exact preview transferred. Zero seeded sensitive markers in persistent storage, logs, telemetry or remote payload. |
| Secure intake and rendering | Request guards, template escaping and separate clients | No outbound requests to user destinations. Validate CSRF, headers, size limits, rate limits and degraded results. |
| Responsive public MVP | Thymeleaf pages, Docker and release workflow | Check declared viewports, keyboard navigation, clean-browser live URL and working Docker release. |
| User value | Report flow and official next-step links | Paired pilot with at least five applicants. Four distinguish opening from sender and target 30% faster median next step with decision accuracy maintained. |
| Challenge evidence | GitHub flow and Codex Evidence Pack | AGENTS.md, meaningful commits, stage evidence, runtime release and model/effort capture when verified. |

## Approval and open decisions

Approve the single-service design, two-step AI consent contract, and deployment gates before Build. Employer source approval and India coverage, exact Spring Boot patch, approved hosting options and effective egress controls, model provider and retention, language coverage beyond English, pilot availability, official stage names, and Codex model/effort capture remain open. None of the proposed checks has an observed pass result.
