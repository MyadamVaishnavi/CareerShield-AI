# CareerShield AI · Codex Evidence Pack

## Final competition handoff · Local candidate 0.1.0-rc.1

The builder approved revised user validation at `43eadfa` and requested the remaining local completion work. Codex reused the developer-led UAT and fictional usability evidence and kept the feature source frozen. Exact visible Codex model and reasoning effort remained unavailable. The final Maven release workflow passed 144 tests, native Edge, production smoke, security checks and the V3/V4 acceptance checks. A supplementary V5 replay again matched 134/134 fictional cases. The versioned bundle reuses the byte-identical verified JAR, packages the editable seven-slide deck and was checked with the ZIP/JAR verifier. A second production smoke ran against the distribution filename. Docker remained unavailable and returned exit 2. Earlier release hashes were rechecked and all existing milestone tags were preserved.

The [final report](FINAL-PROJECT-REPORT.md) records the engineering review, actual test outcomes, checksums and unresolved gates. The [demo runbook](COMPETITION-DEMO.md) and [publication readiness review](PUBLICATION-READINESS.md) prepare the handoff without publishing anything. The final local UI and evidence remain traceable to `8db70c5` and `7d4fa99`. [Release manifest](evidence/final-project/release-verification.json) · [ZIP checksum](evidence/final-project/careershield-ai-0.1.0-rc.1.zip.sha256)

## Revised user validation · Local evaluation

The builder approved Improvement 03 after functional verification and visual review and reported being the only available human user. Codex documented earlier manual reports and approval as developer-led UAT and conducted five fictional persona scenarios in a separate production-profile Edge process. The scenario harness verified exact form submission, privacy text and field association, visible evidence and next steps, unresolved verification, and the assessed and unassessed summaries. All five scripted checks passed. Browser requests stayed local and the temporary profile was removed. The five-participant external objective, including the original comprehension and timing targets, remains deferred. No external sessions, satisfaction data or new human feedback were collected. Exact visible Codex model and reasoning-effort settings were unavailable. [User validation report](USER-VALIDATION-REPORT.md)

## Improvement 03 · Professional intake and report design

The builder approved the UI cycle after the independent Improvement 02 verification. Codex captured the baseline intake, reviewed historical reports and implemented a Thymeleaf-only presentation model with severity ordering, counts, rule-specific action links and shared excerpts. Exact visible Codex model and reasoning effort were unavailable. Visual review found a skip-link capture issue and the final test confirmed the CSS correction. The final local build passed 144 Maven tests, native Edge and production smoke, seven responsive widths, an independent accessibility-tree and script-free form check, privacy/security checks and frozen comparison. Both remote features stayed disabled and archive hashes were preserved. [Verification and screenshots](UI-UX-IMPROVEMENT-REPORT.md)

## Improvement 02 · Contextual risk detection

The builder approved focused detection changes after manual UAT. Codex reproduced the seven cases across engine, REST and native Edge before editing the rules. Froze 134 fictional labels at `32bc81d` and implemented the verified changes at `8ad6bd1`. Exact visible model and reasoning effort remained unavailable. Early Maven tests isolated an overbroad fee-to-access reclassification. Codex narrowed the commercial gating check before scoring the improved build on V5. The final clean verification passed 144 tests. Edge, production smoke, privacy and security checks passed. V5 improved from 89/134 to 134/134 exact labels, and historical V4 from 16/24 to 21/24. See the [improvement report](DETECTION-IMPROVEMENT-REPORT.md) for actual commands, metrics, remaining misses, screenshots and local evidence. Both remote integrations stayed disabled and archived release hashes matched.

## Manual Testing Improvement 01 · Approved local correction

The builder approved correcting the metadata-only report wording and adding regressions, preserving baseline `637a98d` and all milestones and archived releases. Exact visible Codex model and reasoning-effort settings were unavailable. Codex traced the exact fictional message through the verified JAR, local process, REST and native Edge form. The original all-clear could not be reproduced. The headline was reproducible on a control with no message because the Thymeleaf predicate did not distinguish absence of findings from `MESSAGE_NOT_PROVIDED`.

The fix is confined to `home.html`. Extended `VerificationWorkflowTest` and `ui-smoke.mjs` with the same fictional fixture, presence and absence of Accenture, metadata-only inputs and benign controls. Maven clean verification passed with 131 tests. Native Edge, production smoke and security checks passed. Replayed all four frozen datasets on the baseline and new builds and compared fixture hashes, rows, categories and acceptance gates. All matched across builds. The exact all-clear observation remains unresolved, and the isolated spelled-out offer expiry remains a known pressure-rule limitation. [Test report and screenshots](TEST-REPORT.md#manual-testing-improvement-01--report-assessment-state)

Commands included `mvnw.cmd --offline --batch-mode --no-transfer-progress clean verify`, `node scripts/ui-smoke.mjs`, `node scripts/release-smoke.mjs`, `node scripts/evaluate.mjs stage5-frozen-v1.tsv stage5-frozen-v2.tsv stage6-frozen-v3.tsv stage7-frozen-v4.tsv`, and `pwsh -NoProfile -File scripts/security-check.ps1`. Scoped diagnostic copies under ignored build output verified the archived JAR and compared both replay outputs. Stage 7 archived JAR and ZIP and the Stage 8 candidate ZIP checksums were checked. Hosted AI and automated employer verification remained disabled. Deployment and publication remain pending.

## Local lifecycle closeout · Builder approved

The builder approved Stage 8 and closed all eight provisional stages locally. Stage 8 evidence remains at `5af6a16` and `milestone-automation`. The Stage 7 release and earlier milestones are preserved. The lifecycle names are provisional. Local completion records the engineering work and its evidence. Public deployment and competition submission remain pending.

**Baseline candidate:** The verified Stage 8 ZIP remains in `target/automation/release-290f5a273f024009a2569eab6e9f7276/`. Keep [its checksum](evidence/stage8/careershield-ai-stage8-candidate.zip.sha256) and [verification manifest](evidence/stage8/release-verification.json) with the bundle. Hosted AI and automated employer verification remain disabled.

**Open acceptance and release gates:** Complete real-user validation and broader independent detection coverage. Preserve the V4 limitations of 4/7 paid-access, 1/5 pressure and 3/4 misleading promise cases. Automated employer verification still requires documented metadata reuse permission and the original verification gate across two real days. Hosted AI remains subject to provider, retention, privacy and cost approval. Docker runtime and image scanning, remote CI, and hosted TLS, rate limiting, privacy and ingress checks remain pending. Repository identity metadata review and explicit publication and deployment approval remain outstanding. Final competition requirements and submission status remain unconfirmed.

Development is paused at the builder's instruction. Future marketplace features remain documented in [FUTURE-SCOPE.md](FUTURE-SCOPE.md).


## Stage 8 · Automate · Locally verified candidate

**Builder decision and Codex session 019:** The builder approved Stage 7 and tasked Codex with reproducible CI, security verification, browser smoke, frozen evaluations, deployment preparation and evidence packaging. Exact visible model and reasoning-effort settings were unavailable. Reused the existing Maven, browser and rule evaluation paths to keep the automation consistent with the tested product. No detection or marketplace features changed.

**Implementation:** `.github/workflows/verify.yml` sets up Java 17 and Node, caches Maven and runs the local release checks on Windows. A separate Ubuntu job prepares Docker smoke and Trivy scanning. Actions were pinned to commits resolved from their public repositories. The jobs use read-only repository permissions and upload a candidate and safe verification summaries without publishing a release. The Render Blueprint selects Free, uses the Dockerfile and `/healthz`, and disables automatic deploys. Both YAML files parsed locally. [Automation guide](AUTOMATION.md)

**Observed commands and results:** On Java 17.0.21.1, `pwsh -NoProfile -File scripts/build-release.ps1 -OfflineMaven` ran clean Maven verification, packaged the executable JAR, and passed 122 tests with zero failures, errors or skips. The production JAR ran from a separate working directory. Edge passed the four fictional browser flows at 360, 768, 1280 and 1920 px. The first run needed manual closure of two independently verified, test-profile Edge browser processes and the credential scanner was unavailable to that invocation. A release verifier confirmed the incomplete archive's content digests and returned exit 1 for its status. The rerun used a bounded fallback scoped to the exact owned Edge profile, reported one browser process and removed the temporary directory. A helper probe with an unused profile found zero processes. [Command and result manifest](evidence/stage8/release-verification.json) · Desktop (private baseline evidence) · Mobile (private baseline evidence)

**Frozen evaluation:** The automation checked canonical labels against their original refs and replayed V3 and V4 without changing rules or historical results. Exact matches were 64/64 and 16/24 respectively. V4 remained 4/7 paid-access, 1/5 pressure, 3/4 claims, and 2/2 explicit fee positives with one extra fee-category finding. V3 passed its five configured thresholds. V4 gates without enough positives were marked not assessed. The bundle includes category counts, metrics and case outcomes in Markdown and JSON. These are regression replays on fictional data. [V3 report](evidence/stage8/stage6-frozen-v3.tsv.md) · [V4 report](evidence/stage8/stage7-frozen-v4.tsv.md)

**Security:** Gitleaks 8.30.1 was checksum-verified against the official release. An initial directory-wide scan flagged examples in the downloaded tool's own README. Scoped the scan to reachable Git history and tracked changes, added sensitive filename checks for build source, and required clean working tree and credential checks for packaging. The scoped credential, filename and production settings checks passed. OSV returned HTTP 200 with zero matches across 46 Maven runtime coordinates. Mocked regression tests covered redaction, consent, exact preview, outbound restrictions and disabled integrations. The production smoke test observed no fictional recruitment marker in captured logs. [Security statuses](evidence/stage8/security.json) · [OSV report](evidence/stage8/dependencies.json)

**Bundle and outstanding gates:** The verified ZIP is under `target/automation/release-290f5a273f024009a2569eab6e9f7276/`. `scripts/verify-release.ps1` verified ZIP and JAR digests and exited zero. Its status is `LOCAL_CHECKS_PASSED_PUBLIC_GATES_OPEN`. Stage 7 release hashes matched the preserved originals after Maven clean. Docker smoke returned exit 2 because Docker is unavailable locally. GitHub Actions, Docker runtime, image scanning, hosted ingress, real-user validation and wider detection coverage remain open. Automated employer verification and hosted AI remain disabled. No external repository, release or service was created. [ZIP SHA-256](evidence/stage8/careershield-ai-stage8-candidate.zip.sha256)

**Git references:** Automation implementation `fad49e1`, packaging and credential gates `b76b095`, scoped browser cleanup and verified build source `d443151`. The evidence checkpoint is tagged `milestone-automation`. Stage 7 remains `91ff9b6` with `milestone-deployment-prep`. The official lifecycle wording remains provisional pending challenge confirmation.


## Stage 7 · Deploy · Local release candidate

**Builder decision and Codex session 018:** Builder approved Stage 6 and authorized local release preparation. Exact visible Codex model and reasoning effort were unavailable. Used Codex to create a minimal production profile and health endpoint, separate environment verification from detection testing, investigate browser startup timing, review deployment options, and document launch gates. No external resources were provisioned.

**Production and Docker:** Added the `prod` profile, loopback default bind, PORT override, 20-second graceful shutdown phase, secure cookies, generic errors and a no-store `/healthz` endpoint. Forwarding remains disabled. The multi-stage Dockerfile uses Java 17, numeric non-root UID, a 50% JVM heap limit and a bounded health probe. Docker CLI was unavailable. Image build, shutdown, scanning and resource measurements remain open.

**Browser:** The previous Stage 6 runs timed out in Page.enable or Page.navigate. The runner had used a Tomcat startup log as its readiness signal and allowed five seconds per DevTools command. Added an actual HTTP readiness probe, a process-exit check, and increased the bounded command timeout to 15 seconds. The subsequent run and a repeat with the prod profile passed all four fictional flows, 360/768/1280/1920 px checks, local request checks, basic keyboard and contrast checks, and reported removal of its owned temporary profile. The original timeout was not independently isolated to one variable. Desktop (private baseline evidence) · Mobile (private baseline evidence)

**Detection:** Froze 24 additional fictional cases at `7f4a560`, before running `node scripts/stage5-validate.mjs evaluation/stage7-frozen-v4.tsv`. Results: paid access 4/7, pressure 1/5, misleading claims 3/4, fee flags 2/2 plus one extra fee-category finding on a job package. All three fee-free controls and both ordinary deadline notifications stayed clear of risk flags. Exact label sets matched in 16/24 and the runner recorded zero defined false-reassurance outcomes. Sensitive-data and URL categories had no positive cases in this set. No rules were changed in Stage 7. Preserve the misses as follow-up work and use a fresh set if the rules change. [Frozen cases](evaluation/stage7-frozen-v4.tsv) · [Detection output](evaluation/results/stage7-v4-detection.json) · [Runtime output](evaluation/results/stage7-local-validation.json)

**Verification and artifact:** `mvnw.cmd --offline --batch-mode --no-transfer-progress clean verify` passed with 122 tests and zero failures, errors or skips on Java 17.0.21.1. `node scripts/release-smoke.mjs` started the executable JAR from a temporary working directory. Health, landing, REST, no-store, unresolved employer and contact states, AI disablement, omitted actuator environment endpoint, forwarded-header rate limiting and absence of a fictional request marker in captured application logs were observed. A refreshed OSV query returned HTTP 200 and zero advisory matches for 46 Maven runtime coordinates. This is a dated dependency check. It excludes image and platform dependencies. [Release notes](RELEASE-NOTES.md) · [OSV results](evaluation/results/stage7-dependency-audit.json)

**Repository and hosting:** Reviewed every reachable commit with path and content signature searches. No matches for screened token/private-key patterns, common personal mail domains or local-user path patterns. Tracked images reviewed as project evidence by provenance. Git author/committer email is exposed by repository history and requires owner review before publication. Pattern searches are limited. No license was applied, and existing history was preserved. Render Free is the preferred conditional judging host at an estimated $0 within allowances, with Railway and Koyeb documented alternatives. [Deployment guide](DEPLOYMENT-GUIDE.md)

**Next gates:** Stage 6 remains at `a9bbdaf` and `milestone-review`. Stage 7 is referenced by the local `milestone-deployment-prep` tag. Live employer permission and two-day checks remain open. AI approval, broader detection and user validation, Docker execution and hosted TLS, privacy, limits and ingress checks remain open. Public deployment and repository publication require separate approval. Stage 8 awaits builder review.


## Stage 6 · Review · Ready for builder review

**Builder decision and Codex session 017:** The builder approved Stage 5 and asked for a comprehensive engineering review, targeted fixes and deployment readiness assessment. Exact visible Codex model and reasoning effort were unavailable. Reviewed the existing source, architecture and recorded outcomes. Used reproducible local tests and fresh fictional inputs to keep review evidence separate from the prior holdouts.

**Changes:** Corrected missing payment obligation wording and corresponding negation in `MessageRules`. Cleared submitted fields on rejected browser forms in `HomeController`, kept the no-store response and added a fictional marker regression. Updated the empty findings guidance in `home.html` and corrected same-session receipt replacement at capacity in `AiConsentStore`. [Review report](REVIEW-REPORT.md)

**Commands and observed outcomes:** `mvnw.cmd --offline --batch-mode --no-transfer-progress clean verify` succeeded on Java 17.0.21.1 with 122 tests, zero failures, zero errors and zero skips. `node scripts/stage5-validate.mjs evaluation/stage6-frozen-v3.tsv` scored a separately frozen 64-case set, including 20/20 explicit fees, 0/21 fee-free false positives, 0/64 defined false reassurance and 64/64 exact label sets. The local JAR probes confirmed request limiting and the absence of the fictional log marker. [Frozen set](evaluation/stage6-frozen-v3.tsv) · [Detection output](evaluation/results/stage6-v3-detection.json) · [Runtime output](evaluation/results/stage6-local-validation.json)

**Browser smoke:** The Stage 6 run and a retry of `node scripts/ui-smoke.mjs` reported DevTools timeouts at `Page.navigate` and `Page.enable`, with temporary profile cleanup. Prior Stage 5 browser evidence remains available. Stage 6 browser confirmation remains open.

**History and gates:** Stage 5 stays at `d331e30` and `milestone-testing` with original datasets and reports. V3 was committed before scoring at `eb9e213`. The Stage 6 review is identified by `milestone-review`. Guided baseline is ready for Stage 7 planning after builder review. Broader category coverage, real-user validation, Docker and hosted operational checks remain open. Production automated employer verification and hosted AI remain disabled. Source reuse permission, the original two-day gate and hosted model approval remain unresolved. No live integrations were exercised.


## Stage 5 · Test · Ready for builder review

**Builder decision and Codex session 016:** The builder approved Stage 4 and requested Stage 5 only. Exact visible Codex model and reasoning-effort settings were unavailable. Used Codex to prepare pre-labeled cases, run deterministic integration and browser tests, interpret errors, make scoped corrections and retest. Chose fixture-based verification for consent and source behavior to keep both production integrations disabled.

**Frozen evaluation:** Committed 72 labeled fictional cases before scoring (`a498790`). V1 detected 17/22 explicit fees, below the 90% target. Preserved the original results and froze 64 fresh cases before measuring the corrected rules (`7bb192c`). V2 detected 19/20 explicit fees, with 0/20 fee-free false positives and 0/64 defined false reassurance cases. Two V2 label sets were missed. Repeating V2 after the dependency-only patch produced identical results. The original broader category coverage gate and real-user validation are still open. Neither synthetic run estimates field accuracy.

**Commands and evidence:** See [TEST-REPORT.md](./TEST-REPORT.md) for category confusion matrices, HTTP status checks, privacy and security boundaries, working set, latency, acceptance checklist and limitations. Ran Maven clean verification, OSV batch scanning of the runtime coordinates, `node scripts/stage5-validate.mjs evaluation/stage5-frozen-v2.tsv`, and `node scripts/ui-smoke.mjs`. The final Maven suite has 119 passing tests and no failures, errors or skips. Eight synthetic privacy markers stayed out of the checked preview, fixture-provider payload and captured application output. Updated desktop (private baseline evidence) and mobile (private baseline evidence) screenshots preserve earlier evidence. Final loopback P95 was 6.80 ms sequentially and 22.16 ms at eight-way concurrency.

**Defects and fixes:** Expanded payment, clause-negation boundaries, and narrower supporting patterns for paid access, sensitive requests and unconditional promises after V1. Added regressions and a loopback timeout case. The runtime scan matched the original Tomcat 11.0.27 to GHSA-hjgg-fgrg-v37h. Spring Boot 4.2.1 resolves Tomcat 11.0.30, and a follow-up query returned zero matches for the 46 runtime coordinates. No exploit reproduction, hosted model call, live employer check, purchase, publication, or push occurred.

**Commit reference:** The local `milestone-testing` tag identifies the Stage 5 closeout. Stage 4 and all earlier milestone references remain intact. Pause for Stage 6 approval.

## Stage 4 · Build · Optional AI and future-scope closeout

**Builder decisions and Codex session 015:** The builder approved guided employer integration, adapter design and browser cleanup and authorized the remaining Stage 4 implementation. Preserve `be171d4` and all milestone history. Exact visible Codex model and reasoning effort were unavailable and were not changed. Used local provider fixtures and all-core regression tests because hosted provider selection, privacy, retention and cost approval remain open.

**Schedule and employer gate:** The Codex scheduler returned `deleted` for the device-local December 28 Day 2 follow-up. This supersedes the earlier scheduling record. There was no follow-up probe in this session. The original two-day live gate remains open, source reuse permission remains outstanding, and production automated employer verification stays disabled.

**Future scope:** [FUTURE-SCOPE.md](./FUTURE-SCOPE.md) separates today's opportunity verification MVP from the future trusted recruitment ecosystem. It documents the seven requested features, priorities, technical dependencies, limitations and privacy considerations. Marketplace, registration, candidate/employer identity verification, posting and database features remain future scope.

**Implementation:** Added `ai` workflow, redactor, bounded short-lived consent receipts, a provider interface and a configurable candidate OpenAI Responses adapter. The browser requests a local preview from `POST /api/v1/ai/previews`, displays the exact excerpt, recipient and retention notice, and requires explicit consent before `POST /api/v1/ai/extractions`. The app verifies the session, CSRF token, expiry, exact excerpt digest and single use. A provider failure produces a fixed supplemental fallback. The baseline form and `POST /api/v1/checks` remain rules-only. Optional AI output contains only typed, locally checked quotes; it cannot modify official evidence, baseline statuses or risk rules.

**Production gates and config:** Defaults are `CAREERSHIELD_AI_ENABLED=false` and `CAREERSHIELD_AI_DEPLOYMENT_APPROVED=false`. A selected provider (candidate ID `openai`), nonblank approved retention notice and provider model/key are additionally required. The keys `CAREERSHIELD_AI_RETENTION_NOTICE`, `CAREERSHIELD_AI_OPENAI_MODEL` and `CAREERSHIELD_AI_OPENAI_API_KEY` are server-only settings, with no actual model or key chosen here. Excerpt size, timeout, output tokens and per-minute, daily and concurrent request limits are bounded and configurable. Quotas are per running instance and reset on restart. Before any production activation, confirm the provider, compatible model, retention, privacy wording, budget and secure session-cookie configuration for HTTPS. Never commit secrets. Redaction is best effort. Users review the exact excerpt before it leaves the app. OpenAI's `store:false` is separate from its abuse-monitoring retention terms. [Structured Outputs](https://developers.openai.com/api/docs/guides/structured-outputs) · [Data controls](https://developers.openai.com/api/docs/guides/your-data)

**REST consent contract:** A preview receives the existing check JSON shape with `messageText` and returns `previewId`, `expiresInSeconds`, `csrfToken`, `recipient`, `retentionNotice`, and `modelPayload.excerpt`. Extraction requires the session cookie, `X-CareerShield-CSRF`, and a JSON body containing the same preview ID and exact model payload plus a literal boolean `consent: true`. Validation errors, no consent, expired or used previews, quota limits, and disabled AI return scoped problem codes. Provider failure returns `UNAVAILABLE` and no excerpts. Only fixed, supplemental claim kinds with matching quotations can be returned.

**Transport:** Shared the existing bounded response subscriber between employer and AI transports to retain the byte cap without duplicating cancellation logic. The candidate adapter targets the fixed Responses endpoint over HTTPS, with no redirects, tools, user-supplied destinations, or automatic application retries. No hosted calls, purchases, external publication or push occurred.

**Verified:** Ran offline Maven `clean verify` and a final `verify` after tightening excerpt digesting and token masking. The final run returned BUILD SUCCESS with 112 tests, zero failures, zero errors and zero skips. Fixtures covered default disablement, redaction, the exact outgoing excerpt, session and CSRF binding, literal consent, edited and reused previews, expiry, quota, provider refusal/failure, and rejection of unsupported quotations. The OpenAI request/response contract was exercised with a local fake transport. JavaScript syntax checks passed. The packaged default-disabled build passed the four fictional baseline cases in the local Edge smoke at desktop and mobile widths, with no remote requests and cleanup of the temporary profile. No live hosted-provider call or live employer gate check was run.

**Commit reference:** Local tag `milestone-optional-ai` identifies the completed local AI implementation and future-scope documentation. Existing commits and milestone tags, including `be171d4`, remain intact. Live source and model availability remain conditional release dependencies.

## Stage 4 · Build · Employer Verification Integration

**Status: Partially approved.** Guided employer verification and the adapter implementation are approved based on the deterministic results. The builder approved Day 1 research. Automated source eligibility and the live release gate remain open. No automated employer is enabled in the production registry. No user-submitted URL is fetched.

### Approval follow-up · browser cleanup and Day 2

**Codex session 014:** Recorded approval and preserved `4882772`, `f8c4ab3`, `milestone-employer-guided` and all earlier history. Exact visible Codex model and reasoning effort remain unavailable. Continued local lock diagnostics and permission research within this milestone. The builder required a review pause before AI integration.

**Windows lock:** Ordinary CIM access was restricted. A scoped read-only CIM query with approval identified two previous headless Edge browser trees referring specifically to `target/edge-ui-bUsz1e` and `target/edge-ui-xyHCAk`, including browser PIDs 23020 and 27996. Their profile-specific DevTools port files identified live endpoints. Closed only those browsers with `Browser.close`. Both endpoints shut down and a follow-up scoped CIM query found zero processes referencing those profiles. No unrelated browser process or personal browser profile was targeted.

**Reproducible browser smoke:** Promoted the prior temporary script to [scripts/ui-smoke.mjs](./scripts/ui-smoke.mjs). It creates a unique profile in the OS temporary directory, uses the profile's browser-level DevTools identity for graceful shutdown, and checks the resolved profile path before removing that owned directory in a cleanup block. Verification screenshots go to `target/browser-evidence` so reviewed screenshots remain intact. Local Windows command: `node scripts/ui-smoke.mjs` with the Maven-built JAR, Node 22+ and Edge available. Use `CAREERSHIELD_EDGE_PATH` for an alternate Edge installation.

**Actual checks:** After graceful shutdown, `mvnw.cmd --offline --batch-mode --no-transfer-progress clean verify` completed with BUILD SUCCESS, 102 tests, zero failures, zero errors and zero skipped. The clean removed build outputs and both old generated profiles from target. `node --check scripts/ui-smoke.mjs` passed. The normal browser smoke completed the four fictional cases, verified no horizontal overflow at 360, 768 and 1280 px, and reported removal of its temporary profile. A deliberate run with a nonexistent Edge executable returned exit 1, printed its cleanup confirmation and left zero new temporary profiles. No production source configuration was changed.

**Permission follow-up:** Greenhouse's customer agreement describes rights granted to Greenhouse to deliver its services. Its Job Board API guidance explains employer-operated careers sites. Its FlexJobs partner instructions describe obtaining the specific company's board identifier as part of that integration. These sources do not document permission for CareerShield's use. Glean's website public-display restriction remains relevant to content within its scope. HackerRank's general terms did not establish a license to publicly display its recruiting metadata. Prefer an employer-authorized provider route documenting the permitted data fields, public display, cache duration, and request limits before activation. No third party was contacted. [Greenhouse customer agreement](https://www.greenhouse.com/master-subscription-agreement) · [Job Board API overview](https://support.greenhouse.io/hc/en-us/articles/10568627186203-Greenhouse-API-overview) · [FlexJobs integration](https://support.greenhouse.io/hc/en-us/articles/360000468952-FlexJobs-integration) · [Glean website terms](https://www.glean.com/website-terms) · [HackerRank terms](https://www.hackerrank.com/about-us/terms-of-service)

**Day 2 schedule:** The date at setup was December 27, 2026 UTC and local time. Created one active device-local Codex follow-up for December 28, 2026 at 09:00 India time. Its prompt checks the actual UTC date, repeats the bounded read-only probes on a separate date, records actual outcomes and returns for review with production live verification disabled. This is a scheduled follow-up. Day 2 has not been performed and public-use permission remains unresolved.

**Builder decisions and Codex session 012:** Approved the responsive UI, authorized employer integration only, and instructed the agent to preserve prior commits and tags and stop before the next milestone. Exact visible Codex model and reasoning effort were unavailable and were not changed. Used public-source research and a fixture-first implementation to keep eligibility observations distinct from verified code behavior.

### Guided registry

| Employer | Reviewed identifier format and official route |
| --- | --- |
| Accenture | Representative India job number `ATCI-5700957-S2061630`. Search by job number and consult its employment scam notice. [Job example](https://www.accenture.com/in-en/careers/jobdetails?id=ATCI-5700957-S2061630_en) · [Recruitment FAQ](https://www.accenture.com/in-en/careers/explore-careers/area-of-interest/journey-to-accenture) · [Scam notice](https://www.accenture.com/en/support/email-employment-investment-scam-alert) |
| Amazon | Numeric job ID, such as `3134249`. Use the employer's existing official offer guidance separately from job lookup. [Job example](https://www.amazon.jobs/en/jobs/3134249/associate-ml-data-operations-go-ai-operations) · [India recruitment fraud advisory](https://www.aboutamazon.in/news/amazon-india-news/identifying-and-protecting-against-recruitment-fraud) |
| Walmart | External Workday requisition such as `R-2711086`. The registry labels the available advisory as general fraud guidance. [Global Tech Careers](https://tech.walmart.com/content/walmart-global-tech/en_us/careers.html) · [India example](https://walmart.wd504.myworkdayjobs.com/en-US/walmartexternal/job/IN-KA-BANGALORE-Home-Office-Building-11/XMLNAME--IND--STAFF--SOFTWARE--ENGINEER_R-2711086) · [General fraud alerts](https://corporate.walmart.com/privacy-security/fraud-alerts) |
| CGI | `J` number such as `J0626-1196` displayed through CGI's Njoyn portal. [CGI India careers](https://www.cgi.com/india/en/careers/join-our-team-of-experienced-talented-professionals) · [India example](https://cgi.njoyn.com/corp/xweb/xweb.asp?BRID=1326319&Jobid=J0626-1196&NTKN=c&Page=JobDetails&clid=21001&lang=1) · [Recruitment warning](https://www.cgi.com/en/careers/warning-fraudulent-job-offers) |
| Infosys | India example `INFSYS-EXTERNAL-254269`; the official advisory provides a separate offer validation route. [India listings](https://career.infosys.com/joblist?countrycode=IN&type=ALL) · [Job example](https://career.infosys.com/jobdesc?jobReferenceCode=INFSYS-EXTERNAL-254269) · [Recruitment fraud alert](https://www.infosys.com/careers/apply/recruitment-fraud-alert.html) |

Formats are examples, not an exhaustive registry of valid employer identifiers. Guidance links are fixed and kept independent of any URL submitted in the request. Unrecognized employers still receive the baseline rule results. The opening can remain unresolved while the risk engine reports a suspicious fee.

### Public-source observations, separate from fixtures

**Review window:** 2026-12-27, approximately 16:59–17:08 UTC. These are the review session times, not timestamps asserted by the source. The browser research tool reports crawl dates and may return cached pages. Treat these as desk-review observations rather than direct, repeatable live release checks.

| Candidate | Observed relationship and coverage | Permission and disposition |
| --- | --- | --- |
| Glean | Employer careers page and branded Greenhouse board were reviewed. The board displayed Bangalore openings and the browser research tool returned a JSON response for the public endpoint. The prior Stage 1 review documented an official careers-to-Greenhouse linkage. | Greenhouse documents public listings access for careers integrations. That does not establish CareerShield's permission to cache and display posts in a third-party public MVP. Glean's site license limits public display of site content. The applicability and authorization for the connected board feed are unconfirmed. Disabled. [Careers](https://www.glean.com/careers) · [Board](https://job-boards.greenhouse.io/gleanwork) · [Feed](https://boards-api.greenhouse.io/v1/boards/gleanwork/jobs) · [Glean website terms](https://www.glean.com/website-terms) |
| HackerRank | First-party careers page describes Bengaluru hiring. The branded Greenhouse board lists India roles, including Bangalore backend and SDET roles. The official pages corroborate the hiring market. This pass did not establish a reproducible first-party-to-feed mapping and usable JSON response for the public MVP. | No documented permission for CareerShield's public reuse was established. Disabled. [Careers](https://www.hackerrank.com/careers) · [Board](https://job-boards.greenhouse.io/hackerrank/) · [Candidate feed](https://boards-api.greenhouse.io/v1/boards/hackerrank/jobs) |
| Smallest AI / Ashby fallback screening | First-party careers page and a public Ashby Bangalore listing found. Ashby documents a public job-board API. | Site terms restrict automated access to the services. No permission for third-party reuse of the board was established. Keep disabled. [Careers](https://smallest.ai/careers) · [India posting](https://jobs.ashbyhq.com/smallest/f0879803-4119-4278-bcfc-4f0b25df943b/) · [Terms](https://smallest.ai/terms-and-conditions) · [Ashby API](https://developers.ashbyhq.com/docs/public-job-posting-api) |

Glean same-day sample: the job board displayed five Bangalore entries. Individual public pages resolved for [4766971005](https://job-boards.greenhouse.io/gleanwork/jobs/4766971005), [4755669005](https://job-boards.greenhouse.io/gleanwork/jobs/4755669005), [4762047005](https://job-boards.greenhouse.io/gleanwork/jobs/4762047005) and [4006731005](https://job-boards.greenhouse.io/gleanwork/jobs/4006731005). The research tool could not open [4747460005](https://job-boards.greenhouse.io/gleanwork/jobs/4747460005) in that check. No second-day checks or authorized application-level live feed validation were performed. [Greenhouse API scope](https://docs.greenhouse.io/job-board)

**Unresolved gate:** Record explicit applicable permission and a repeatable first-party board mapping for one source, then verify at least five live India IDs across two distinct days. Keep the app guided until both gates pass. The fallback choice is an alternative explicitly authorized source with India coverage, or builder approval of a revised release gate if no eligible source is found. Synthetic test data never count toward the live release gate.

### Day 1 direct public-source probe · 2026-12-27

**Codex session 013:** The builder clarified that first-day verification should continue, the second day must occur on a distinct real date, and no source may be enabled before every requirement passes. Exact visible Codex model and reasoning effort remain unavailable. The documented public URLs were each queried once from the shell with curl, a 12-second timeout, a 512 KiB cap, and no redirect following, credentials or retries. Response bodies were examined in memory. Timestamps below are local UTC clock readings at successful response completion. They do not assert when upstream content was published or cached.

| Candidate | UTC retrieval | HTTP outcome and India evidence |
| --- | --- | --- |
| Glean | 2026-12-27T17:12:41.5309763Z | HTTP 200 with JSON. 13 postings had India, Bangalore, or Bengaluru in the location field. Six sampled exact IDs were present with Bangalore, India: `4766971005`, `4755669005`, `4762047005`, `4006731005`, `4012745005`, `4747460005`. This includes the ID the earlier web tool could not open individually. [Public endpoint](https://boards-api.greenhouse.io/v1/boards/gleanwork/jobs) |
| HackerRank | 2026-12-27T17:12:42.4574383Z | HTTP 200 with JSON. 17 postings had India, Bangalore, or Bengaluru in the location field. Five sampled exact IDs were present: `8232868`, `6993983`, `8273522`, `7824249` in Bangalore, and `7461142` in Bengaluru. This resolves the earlier uncertainty about direct JSON accessibility for today only. [Public endpoint](https://boards-api.greenhouse.io/v1/boards/hackerrank/jobs) |

**Completed:** First-day read-only probe, registry inspection and previous guided/adapter/evidence implementation. Direct feed accessibility and India coverage were observed for both candidates on this date. No production employer route has an adapter binding. Added a deterministic guard test in `OpeningVerifierTest` that requires bindings to remain empty while eligibility is open.

**Regression result:** `mvnw.cmd --offline --batch-mode --no-transfer-progress verify` on Java 17.0.21.1 returned BUILD SUCCESS with 102 tests, zero failures, zero errors, and zero skips. This includes the production registry guard and does not contact the candidate boards. Follow-up commit: “Record day-one employer feed checks and guard activation”. The earlier `milestone-employer-guided` tag remains at `4882772`.

**Pending:** Applicable permission to cache and display listing metadata in CareerShield's public MVP, documented employer-to-board provenance as needed for the selected source, and a new operator-run check on a distinct real date for the same candidate and at least five India IDs. Record actual timestamps, source URLs and outcomes again. Keep the production registry guided only until all requirements are met. No second-day request, activation, or release gate completion occurred.

### Implementation and controlled verification

- Added employer registry, posting and outcome models, adapter interface, exact ID verifier and bounded public-metadata cache under `com.careershield.employer`. Fresh retrievals can be reused for fifteen minutes. Historical matches survive an outage for up to 24 hours and remain unresolved. The original source retrieval timestamp is preserved. The LRU cache is capped at eight source snapshots and 2,000 posts per snapshot. Backoff honors applicable provider Retry-After responses.
- The Greenhouse adapter only accepts the two coded candidate board keys. All destinations and canonical posting links are constructed from reviewed base URLs and source IDs. No user URL or user requisition is sent upstream. Used the JDK HTTP client with redirects disabled, one-second connect and three-second overall timeout, and a cancelling 512 KiB response subscriber. Inspection of Spring Web 7.1.0 with javap confirmed its standard response close paths drain unread bodies, so the transport uses direct cancellation to enforce the cap.
- Updated the shared verification service, JSON report and Thymeleaf rendering. A controlled fixture at EX-204 supplies the exact opening while the submitted interview fee still raises PAY-001 and the recruiter check remains unresolved. The fixture adapter and employer exist only in test code.
- Added employer unit tests, Greenhouse adapter and transport contract tests, and MockMvc report integration tests. No model integration, commercial purchase or public deployment.

**Commands and results:** Inspected the repository with `git status` and `git log`. Initial offline Maven verification passed 99 tests with the first transport implementation. Inspected Spring transport cleanup with `javap -c` before switching to a bounded JDK body subscriber. A subsequent `clean verify` stopped during clean because Windows locked a file in an ignored Edge screenshot profile from the previous milestone. Reran `mvnw.cmd --offline --batch-mode --no-transfer-progress verify` on Java 17.0.21.1. BUILD SUCCESS. 101 tests passed, with 0 failures, 0 errors and 0 skipped, including 14 adapter/transport, 11 verifier and 3 employer workflow cases. Loopback tests observed no redirect follow-up and verified cancellation on an over-limit chunked body. Compiler reported a Jackson deprecation note and an unchecked Mockito test note. Verified staged whitespace and local history.

**Commit reference:** Local tag `milestone-employer-guided` identifies the guided implementation and fixture-verified adapter work. The tag deliberately does not designate the live eligibility gate as passed. Previous commits and tags are unchanged. No hosted AI, remote or live adapter calls were made by the application.

## Stage 4 · Build · Responsive UI and Risk Engine Integration

**Builder decisions:** Approved the risk engine subject to focused review and authorized the responsive UI, baseline API and verification workflow only. Preserve `6244809` and `milestone-risk-engine`. Employer integrations, AI, purchases and publication remain outside this milestone.

**Codex session 011:** Exact visible model and reasoning effort were unavailable to the agent and were not changed. Used a targeted code review followed by unit, request-to-report and real-browser checks. This combination distinguishes confirmed regression behavior from visual behavior and detection accuracy.

### Focused review

| Area | Finding and action |
| --- | --- |
| Payment context and ambiguity | A no-fee clause could swallow a following comma-separated payment demand. Split explicit follow-on directives and added a regression. Retained legitimate ordinary invitation, optional purchase, no-fee, ambiguous question and salary controls. |
| Hostnames and Unicode | Java URI host lookup can omit textual Unicode hosts. Added strict local authority parsing and IDN conversion, port validation and shared URL/domain validation for the HTTP boundary. Added reviewed IDN and misleading appended-host cases. No DNS or redirects. Unrecognized or visually confusable names without a known match do not establish identity. |
| Input and disclosure | Added bounded request/body checks and regression coverage for long rule inputs. Scoped visible evidence around late-in-clause triggers and masked more explicit identifier labels. Report markup escapes evidence and never links user-submitted URLs. Redaction is pattern-based and users should remove personal information before submission. |
| Architecture | The two controllers share the same service and local rules. Confirmed and unresolved statuses remain independent of risk indicators. There is no hosted-model or outbound verification path in this release. |

**Files:** Updated `pom.xml` with the locally served Bootstrap 5.3.8 WebJar; its 5.3.9 classic WebJar path returned 404 from Maven Central. Added request guard, verification DTO/service/report, JSON controller, application logging configuration, demo JavaScript and workflow/security tests. Updated the Thymeleaf page, styles, page controller, risk parsers and their JUnit regressions. The sample cases are fictional development materials, never used as held-out accuracy evidence.

**Developer checks:** Initial Maven clean verify passed through 70 tests; removed an accidental duplicate WebJar declaration from that iteration. An intermediate verify passed 72 tests. The first browser smoke exercised all four scenarios and confirmed the 360 px layout; its network assertion was too broad and rejected an embedded Bootstrap data image. Refined the assertion to distinguish embedded images from network requests. Final command and results below.

**Final Maven verification:** `mvnw.cmd --offline --batch-mode --no-transfer-progress verify` on Java 17.0.21.1 returned BUILD SUCCESS. 73 tests passed (61 risk, 9 workflow, 2 guard, 1 startup), with 0 failures, 0 errors, 0 skipped. MockMvc covered the page, JSON, malformed/empty/oversized requests, escaping, safe errors, same-origin guard behavior and local Bootstrap. The loopback URL trap observed zero requests. Fictional secret markers were absent from captured app logging. These are development and integration checks. No held-out detection accuracy was measured.

**Real browser smoke:** Ran the packaged JAR on an ephemeral loopback port and used a temporary Node/Edge DevTools script under `target` to click and submit all four samples. LinkedIn returned PAY-002 and Naukri returned PAY-001. Legitimate and ambiguous examples returned no indicator. All four kept opening and recruiter authorization unresolved. No horizontal overflow at 360, 768 or 1280 px. Browser HTTP requests remained local. A real HTTP JSON check returned 200 and its fictional sensitive marker was absent from both the response and captured application output. Stopped the local smoke processes afterward.

**Screenshots:** Desktop LinkedIn package report (private baseline evidence) and 360 px mobile interview-fee report (private baseline evidence). Both use fictional examples.

**Commit and limits:** Local tag `milestone-responsive-ui` identifies the reviewed commit. Scope is rule-based intake and reporting. Employer verification, hosted AI, production proxy log/egress checks, full multilingual/confusable detection, public deployment and held-out evaluation remain open. No remote or paid service was used.

## Stage 4 · Build · Rule-Based Risk Detection Engine

**Builder decisions:** Approved Project Foundation at `e675595` and authorized this milestone only. Preserve `milestone-foundation` at that commit. Keep the engine usable for any employer without AI, keep evaluation data separate, and pause before the next milestone.

**Codex session 010:** Exact visible model and reasoning effort were unavailable to the agent and were not changed. A focused implementation and verification pass was used because contextual negatives and local hostname handling can be exercised with small deterministic tests. Rechecked Spring's official stable release announcement and Java compatibility. Retained Spring Boot 4.2.0 and Java 17 because the release supports Java 17 and the approved Spring MVC stack. [Official release](https://spring.io/blog/2026/11/19/spring-boot-4-2-0-available-now/) · [System requirements](https://docs.spring.io/spring-boot/system-requirements.html)

**Files and rationale:** Added `RiskInput`, `RiskFinding`, `RiskRule`, `RuleBasedRiskEngine`, `MessageRules` and `HostRules` under `com.careershield.risk`, and one JUnit test class in the matching test package. A rule catalog centralizes stable IDs, explanations, severity and next actions. Separate text and hostname checks make their evidence easy to distinguish. The engine combines findings and caps retained evidence. It performs no network access and has no employer or AI dependency. Host evidence omits paths, queries and credentials. Message evidence masks common sensitive values and carries original input offsets. These checks do not replace consent-time redaction or the later HTTP intake and rendering controls.

**Evaluation separation:** The JUnit cases are fictional development regressions. None is a held-out evaluation result. The planned independent pilot set and acceptance metrics were not created, accessed or run here. The text rules cover selected English patterns and cannot infer intent or detect every paraphrase. Unknown external hosts and unsupported inputs do not establish trust.

**Commands and outcomes:** Inspected the clean workspace and checked the foundation tag using Git. The first targeted Maven compile rejected an enum initializer whose category name collided with its rule constant. Qualified the category and the subsequent targeted run returned BUILD SUCCESS with 53 cases, 0 failures, 0 errors and 0 skipped. Added a regression for adjacent recruitment context and evidence offsets after that run. Full build and commit confirmation are recorded below.

**Final verification:** Ran `mvnw.cmd --offline --batch-mode --no-transfer-progress clean verify` on Java 17.0.21.1. BUILD SUCCESS, with 55 risk tests and one Spring startup test, 0 failures, 0 errors and 0 skipped. The final run includes a negative case for a routine application condition, so it does not trigger pressure solely by mentioning rejection.

**Commit reference:** The local `milestone-risk-engine` tag identifies the focused follow-up commit. Foundation commit `e675595` and its tag remain intact. No remote push, UI or REST integration, hosted AI, live employer checks or held-out evaluation took place.

## Stage 4 · Build · Project Foundation

**Scope:** Local Git foundation, Maven/Spring Boot skeleton, landing page, startup smoke test and CI definition. Risk detection, employer integrations, consent workflows, and submission UI are deferred to later milestones. No repository publication, purchase or deployment.

**Codex session 009:** Model and reasoning effort were not visible to the agent in this session. The model and effort were not changed. A focused build-and-verify pass was chosen because the milestone is bounded and has observable startup and rendering behavior.

**Files:** Added AGENTS.md, .gitignore, pom.xml, the application entry point, MVC page controller, Thymeleaf template, local CSS, JUnit/MockMvc test and .github/workflows/verify.yml. Updated this pack and the design approval. The foundation instantiates only the root and page packages. Empty future packages would give the false impression of implemented components and will be added when needed.

**Human decisions:** Builder approved Stage 3 and authorized Project Foundation only. The four safeguards below apply to later verification and demo code. Thymeleaf and a small local CSS file serve the initial landing page. Bootstrap and JavaScript are reserved for the interactive UI milestone. Spring Boot 4.2.0 supports Java 17 and supplies compatible versions for MVC, Thymeleaf and testing. [Spring Boot requirements](https://docs.spring.io/spring-boot/system-requirements.html)

**Commands and observations:** Inspected the workspace and verified its Git root with git rev-parse after git init -b main. Git reported 2.53.0.windows.1. The installed JDK reported 17.0.21.1 and Maven reported 3.9.9 after setting JAVA_HOME for the command session. Offline Maven verify confirmed the Thymeleaf starter was absent from the cache. A first online run was blocked by cache permissions. The authorized Maven run resolved dependencies and completed with BUILD SUCCESS, 1 test, 0 failures, 0 errors, 0 skipped. The test started the Spring context and rendered the Thymeleaf route with MockMvc. Ran the packaged JAR bound to 127.0.0.1 on an assigned port and observed HTTP 200 for the rendered landing page and CSS, then stopped the process. Generated the official script-only Maven Wrapper 3.3.4, pinned to Maven 3.9.9, and configured the CI workflow to use it. GitHub Actions has not run.

**Wrapper verification:** Ran `mvnw.cmd -version` and confirmed the wrapper uses Maven 3.9.9 and Java 17.0.21.1. A restricted offline verification stalled during test initialization and was stopped. Repeating `mvnw.cmd --offline --batch-mode --no-transfer-progress verify` with authorized local process permissions returned BUILD SUCCESS and 1 test with 0 failures, 0 errors and 0 skipped. Reviewed the staged file list and ran `git diff --cached --check`.

**Commit reference:** Local tag `milestone-foundation` identifies the reviewed foundation commit. No remotes were configured. Model/effort evidence, implementation of the approved safeguards, feed eligibility, hosted-model privacy controls and public-deployment validation remain open as applicable.

## Stage 3 · Design approval

**Status:** Approved. The [Stage 3 design](./CAREERSHIELD-DESIGN.md) covers the system and component architecture, request flows, Java packages, REST contracts, adapters, local risk engine, evidence models, AI consent, mobile wireframes, threat model, fallbacks, ADRs, test and deployment design, and requirements traceability.

The builder approved the architecture and authorized only the Project Foundation milestone first. The design now explicitly requires source retrieval times and fresh/cached/unavailable labels, stable rule IDs with explanations and evidence, independently verified facts that AI cannot overwrite, and fictional judge cases. These decisions preserve evidence provenance, keep rule outputs traceable, and let judges exercise the product without submitting their information. Employer access and coverage, runtime model settings and retention, host controls, pilot availability, official lifecycle labels, and Codex model/effort capture remain open.

**Codex session 008:** Recorded Stage 2 approval, checked Spring and OWASP guidance, and prepared the design for builder review. No application artifacts, repository setup, deployment, provider tests, user validation or purchases. Confirmed provider terms, coverage, privacy settings, hosting capabilities, official stage names and exact Codex model/effort all remain open.

## Stage 2 · Planning baseline for approval

**Status:** Approved by the builder with the constraints below. Design authorized. Implementation awaits explicit Stage 3 approval. Stage names remain provisional pending the official rubric.

**Approval record:** Builder approved the MVP priorities, 30-day roadmap, source fallback, testing, Git workflow, evidence strategy and deliverables. Locked Java 17, Spring Boot, Thymeleaf, HTML/CSS/JavaScript/Bootstrap, Maven, Spring RestClient or justified equivalent, JUnit 5/Mockito/MockMvc, GitHub Actions and Docker. Retain one service and no database unless demonstrated need. Optional hosted AI remains consent-gated and the baseline works independently. This reduces deployment and maintenance time for a solo developer.

**Capacity adjustment:** Two hours per weekday plus five per weekend day is approximately 20 hours per week, or 84–90 hours across 30 days depending on calendar alignment. Plan 76 hours of scheduled work (14 for setup and source checks, 18 for baseline, 18 for sources and AI, 16 for validation, 10 for release) plus eight hours of contingency. Fit those work blocks around the actual weekday and weekend slots, overlapping short reviews and release preparation where needed. Drop should/could scope or move optional polish first when hours are constrained. Preserve the source eligibility checkpoint and must-have release gates. The earlier estimate below is retained as planning history.

**Budget and security:** Prefer free tools, local execution and free hosting where practical. Paid hosting, credits, subscriptions and domains require explicit builder approval. Require rate and payload limits, secure rendering, prompt-injection defenses, client timeouts, secrets controls, configurable usage limits, restricted destinations and no sensitive recruitment data in logs or telemetry. These are acceptance requirements, with tests proposed in the Stage 3 design.

**Dependencies carried forward:** Eligible automated employer and documented conditions of use, repeatable India coverage, fallback approval if the gate cannot be met, hosting and egress feasibility within budget, hosted AI retention and consent verification, pilot participants, test results, official challenge labels and visible Codex settings. None has been closed by approval.

### Priorities and architecture boundaries

| Priority | Scope |
| --- | --- |
| Must have | Responsive public form and results for all approved textual inputs. Employer-independent rule analysis, exact supporting evidence and a next step for every suspicious indicator. Five official guided routes. A documented and approved automated source with interchangeable adapters. Independent job, contact, payment, URL and misleading-claim/sensitive-data findings. Consent-gated AI extraction with a fully usable rules-only flow. Privacy controls, passing release gates, and competition artifacts. |
| Should have | Fictional demo cases selectable from the landing page, a concise guide to interpreting findings, and operational counters containing no submission text. |
| Could have | Screenshot OCR, evaluated only after the core release gates pass. A second automated adapter only if needed for coverage or it fits the remaining contingency. |
| Out of scope | Job discovery, inbox or WhatsApp integrations, account history, raw message storage, opening or scanning submitted destinations, automated employer contact or fraud reports, and employer blacklists. |

Use Java 17, a supported compatible Spring Boot release, Maven Wrapper, an MVC form with server-rendered responsive HTML and lightweight CSS, and one container. Keep verification rules, official-source adapters, optional model extraction, and evidence presentation separate inside the application. Use a small reviewed employer registry and a bounded in-memory cache for public source metadata. Defer a database unless a proven requirement emerges. A source adapter returns normalized employer and posting identifiers, source URL, retrieval time and explicit availability status. A static guided route remains independently available during adapter failure.

### 30-day roadmap and effort

Assume one developer working 22 sessions averaging four focused hours. Estimate 80 hours of planned work plus eight hours of contingency. The calendar includes external waiting time and flex days. Start only after plan approval.

| Calendar | Deliverable and checkpoint | Effort |
| --- | --- | --- |
| Days 1–5 | Confirm provider terms and source mapping, sample India postings, choose the first host and runtime-model candidate, confirm data flow and evidence states, set up repository and delivery checklist, and start recruiting pilot participants. Source decision checkpoint on day 5. | 14 h |
| Days 6–12 | Build responsive intake and evidence views, arbitrary-employer rules, guided links, and illustrative fixtures. Demonstrate the two original scenarios without hosted AI. | 20 h |
| Days 13–19 | Add registry-backed automated matching, model preview and consent, degradation states, and defensive controls. Verify exact and ambiguous matching and AI-off behavior. | 20 h |
| Days 20–25 | Run held-out and mobile checks, execute public-service smoke tests in a controlled test deployment, run applicant walkthroughs, and fix release-blocking failures. | 16 h |
| Days 26–30 | Release approved build, publish reproducible instructions and evidence, check live URL, tag release and rehearse the judge demo. | 10 h |
| Across the month | Contingency reserved for source changes, failed gates or calendar slippage. | 8 h |

### Dependencies and source fallback

- **Source eligibility:** Check Glean first, with HackerRank in parallel as backup. Record provider terms or permission, employer-to-board linkage, sample India roles and IDs, rate limits and permitted caching/display. Re-observe at least five exact India matches across two days and check missing, stale and unavailable states. Prior research observed Glean JSON and a HackerRank board. It did not qualify either source for release.
- **Day 5 fallback:** If neither passes, first look for another India-relevant employer on documented Greenhouse, Lever or Ashby feeds and apply the identical gate. Continue rules and guided work independently while qualifying the replacement. If no source qualifies by day 12, prepare a public rules-and-guided MVP and a clearly labeled synthetic adapter demo. Ask the builder to approve a reduced release gate or defer release until a source qualifies. Synthetic data never count as live validation. [Greenhouse](https://docs.greenhouse.io/job-board) · [Lever](https://github.com/lever/postings-api) · [Ashby](https://developers.ashbyhq.com/docs/public-job-posting-api)
- **Model and deployment:** Confirm redaction, reviewed payload, model retention, cost controls and secret handling before live submissions. Disable the hosted model if that path is unavailable and preserve the public baseline. Confirm HTTPS, Java 17 container memory, cold starts, health endpoints, outbound allowlisting, bounded rate limits and body-free logs. Hosting, model keys, provider usage approval and pilot availability are dependencies, not completed checks.

### User stories and acceptance

| Story | Done when |
| --- | --- |
| As an applicant, I can check a message from any employer. | Text, domain, URL or ID can be entered from a phone. A mandatory interview fee triggers a cited finding plus an action even with AI off and an unknown employer. No-fee wording and optional services are tested separately. |
| As an applicant, I can check a claimed vacancy. | An approved fresh exact match shows the employer, identifier, source URL and retrieval time. Possible, missing, unsupported and unavailable matches stay distinguishable. Five original employers provide guided official routes. |
| As an applicant, I can assess outreach independently. | A copied genuine posting with suspicious contact or payment evidence still displays those indicators and never receives a safety guarantee. Each suspicious finding explains the evidence and provides a next step. |
| As an applicant, I can inspect a link without opening it. | The interface displays the parsed host and supported discrepancies. Shortened links stay unresolved. No submitted destination is fetched or activated and trusted alternatives come from the registry. |
| As an applicant, I control what AI sees. | The exact redacted payload is previewed, edits invalidate consent, decline/timeout still returns rules-only findings, and tests show withheld data never enters AI calls or persistence. |
| As a maintainer, I can add an employer source. | A second test adapter can be registered through the adapter contract without changing the risk engine or result view. Contract tests cover exact matches, ambiguity and outages. |
| As a mobile visitor or judge, I can complete the flow. | A 360 px viewport has no horizontal overflow for the core flow, controls are labeled and keyboard operable, and all findings and actions are visible at 360, 768 and 1280 px. |

### Risks and mitigation

| Risk | Owner action and trigger |
| --- | --- |
| Source rights, coverage or instability | Builder verifies access and India-role sample early. Switch candidates at day 5, escalate gate decision at day 12, show source freshness and retain guided routes. |
| False reassurance or false positives | Separate findings, quote evidence and avoid global safety verdicts. Freeze held-out cases before tuning and include negative/ambiguous controls and copied jobs. |
| Sensitive data in logs or model traffic | Keep inputs ephemeral, redact and preview remotely submitted excerpts, require explicit consent, inspect logs with seeded markers, and disable hosted calls if controls fail. |
| Untrusted links or instructions | Render input as text, never fetch submitted URLs, restrict egress to reviewed sources, validate model output and test the relevant defensive boundaries. |
| Schedule, cost or public abuse | Protect rules-only workflow first. Drop OCR and second-provider scope, reserve eight hours, bound requests and AI usage, and offer independently functioning guided routes during failures. |
| Pilot availability and unconfirmed rubric | Recruit early, report actual participant counts and measured outcomes, and retain provisional stage mapping until official labels are confirmed. |

### Testing, Git and Codex

- Separate synthetic development fixtures from a frozen held-out set of at least 60 cases. Use unit checks for deterministic rules, contract and integration checks with stub feeds/models, and end-to-end browser checks for consent, mobile, keyboard and failure paths. Check seeded markers in outbound payloads, app logs, analytics and storage. Run sanctioned read-only live lookups separately from CI. Measure the approved thresholds and capture confusion counts, limitations and coverage by dimension. Conduct paired walkthroughs with at least five target users, compare time and decision accuracy with manual checks, and record anonymized results. Synthetic or stub success does not establish live provider behavior.
- Keep main releasable. Use short branches for the form/rules, sources, AI privacy, and release work, with focused commits and pull-request review before merge. Preserve meaningful history. Run Maven verification in CI and keep real data and secrets out of Git. Tag a reviewed release, link the commit and smoke-test record, and retain a rollback target. No public repository or branch was created in Planning.
- Use a faster available Codex model/profile for well-scoped edits and routine checks. Use deeper reasoning where available for source fallbacks, privacy design, conflicting evidence and failures. In Build and Test, record commands and observed outputs. In Review, use a separate review pass and capture human decisions. In Deploy and Operate, log smoke checks, approved changes and incident outcomes. Record the exact visible model and effort and why chosen per session. All actual settings are pending confirmation. Choose and evaluate the product runtime model separately. [OpenAI Codex](https://openai.com/codex/)

### Deployment and operating estimates

| Option | Planning estimate and trade-off |
| --- | --- |
| Render Free | USD 0 for eligible compute within limits. Free service sleeps after 15 idle minutes. Suitable for staging or a budget-constrained demo if the Java memory and startup checks pass. [Free web services](https://render.com/docs/free) |
| Render paid web service | Budget USD 7–15/month for a small instance as a planning allowance. Recheck the actual selected tier and JVM headroom before purchase and prefer an awake service for judging. [Render pricing](https://render.com/pricing) |
| Railway Hobby | USD 5/month minimum with usage credited toward the minimum. Actual CPU, memory and egress can increase the bill. Consider if Render memory or deployment fit is poor. [Railway pricing](https://docs.railway.com/pricing) |

Illustrative runtime AI cost is USD 1.10 per 1,000 consented requests at 2,000 input and 300 output tokens per call, using an example tariff of USD 0.25 and USD 2 per million input and output tokens respectively. Recheck the selected model's rates and billable tokens before release. Rules-only adds no model charges. Budget roughly USD 8–17/month for small paid hosting plus 1,000 such calls, excluding taxes, overages and any custom domain. Use application-level request and token caps. No paid plan or model has been selected. [Example OpenAI rates](https://openai.com/index/introducing-gpt-5-for-developers/)

### Competition deliverable checklist

- [ ] Public GitHub repo with meaningful history, AGENTS.md, setup instructions and a tagged runnable release.
- [ ] Public live URL with clean-browser smoke check and mobile demo. Keep a runnable release available as the challenge fallback.
- [ ] Evidence for all eight stages, with exact model/effort where verified, artifacts, decisions, commands, results and human review.
- [ ] Source eligibility record, held-out evaluation, participant results, privacy validation and known limits.
- [ ] Demo script covering both discovery cases, a genuine third-party invite, an official match with suspicious outreach, and rules-only operation.
- [ ] Final rubric mapping against 30 lifecycle, 25 capability use, 20 discipline, 15 working result and 10 originality marks. Confirm official stage labels and model settings separately.

**Codex session 007:** Recorded the approval and drafted this plan. Reviewed published pricing and fallback feed documentation. Tests, validation, hosting purchase, exact model and reasoning effort remain pending. No implementation.

## Stage 1 · Final requirements for approval

**Status:** Approved by the builder with the additions recorded below. Stage 2 planning authorized. Implementation awaits explicit Stage 2 plan approval. Earlier discovery remains below.

**Approval record:** The builder approved the India 0–5-year audience, public MVP, five guided employers, conditional Glean primary and HackerRank backup, inputs, evidence and privacy model, release gates and validation targets. They added risk analysis for any employer, citation and next step for each indicator, independent rules-only operation, interchangeable adapters, no safety guarantee based on a listing, responsive mobile UI, optional OCR, and an automated-source fallback. These choices keep the service useful with uneven source coverage, protect user choice around AI and keep expansion independent of the initial employer set. All prior validation tasks, dependencies and unresolved risks stay open.

### Audience, launch and use cases

The public MVP serves India-based freshers and IT professionals with 0–5 years of experience and must be usable by judges and prospective users. The first demo follows a LinkedIn opening into a WhatsApp channel selling job-access packages. The second follows a Naukri application into an interview invitation requiring a platform fee. Use fictionalized inputs for both, alongside a genuine external interview invitation and a copied genuine requisition with unsupported outreach.

Accept pasted job descriptions, LinkedIn and Naukri posting text, WhatsApp messages, email excerpts, interview invitations and payment requests. Also accept job URLs, recruiter email domains and requisition IDs. A URL-only submission can return hostname findings and an official search link. It can trigger a posting lookup only when a supported employer and identifier can be safely derived and checked against an approved source. Screenshots and OCR are optional after the core. Accounts, inbox connections, public accusations, automated reporting and job discovery are outside the one-month scope.

### Employer coverage assessment

Desk research checked employer careers sources, sample listings or identification routes, and available feed documentation. Human-facing access was established for all five original employers. No documented, permitted third-party posting feed for these five was identified in this review. Publicly accessible pages and browser endpoints alone do not establish automation or republication permission. Launch with guided official checks for the five. Promote individual employers to automated coverage when the access and data gates below pass.

| Employer | Official source and feasibility | Initial coverage |
| --- | --- | --- |
| Accenture | India careers search and recruiting FAQ explicitly support job-number searches. An approved third-party feed is unconfirmed. | Guided job-number search and official employment scam guidance. [Search](https://www.accenture.com/in-en/careers/jobsearch) · [FAQ](https://www.accenture.com/in-en/careers/explore-careers/area-of-interest/journey-to-accenture) · [Scam notice](https://www.accenture.com/en/support/email-employment-investment-scam-alert) |
| Amazon | Amazon Jobs publishes listings with numeric job IDs. The India fraud advisory provides a separate official route for offer documents. The public search site's underlying interfaces were not established as approved third-party APIs. | Guided search by job ID and link to official fraud guidance. [Job search](https://www.amazon.jobs/en/search) · [Example listing](https://www.amazon.jobs/en/jobs/3134249/associate-ml-data-operations-go-ai-operations) · [India fraud advisory](https://www.aboutamazon.in/news/amazon-india-news/identifying-and-protecting-against-recruitment-fraud) |
| Walmart | Walmart Global Tech has a careers entry point and a sample India vacancy is on Walmart's external Workday tenant with an R-number. A tenant-specific authorized feed for this use is unconfirmed. | Guided Global Tech careers check with the R-number. [Global Tech Careers](https://tech.walmart.com/content/walmart-global-tech/en_us/careers.html) · [India sample](https://walmart.wd504.myworkdayjobs.com/en-US/walmartexternal/job/IN-KA-BANGALORE-Home-Office-Building-11/XMLNAME--IND--STAFF--SOFTWARE--ENGINEER_R-2711086) |
| CGI | Official careers portal and India jobs on CGI's Njoyn board expose J-number job IDs. Public candidate access and vendor documentation reviewed did not establish third-party feed access. | Guided CGI careers check using the published J-number. [CGI Careers](https://www.cgi.com/en/careers) · [India sample](https://cgi.njoyn.com/corp/xweb/xweb.asp?BRID=1326319&Jobid=J0626-1196&NTKN=c&Page=JobDetails&clid=21001&lang=1) |
| Infosys | Official India listings plus a distinct employer-operated offer validation route linked from the fraud advisory. A documented third-party India listing feed is unconfirmed. | Guided India careers search and outbound link to the official offer validator. CareerShield collects no offer-validation credentials or documents. [India job list](https://career.infosys.com/joblist?countrycode=IN&type=ALL) · [Fraud advisory and offer validation](https://www.infosys.com/careers/apply/recruitment-fraud-alert.html) |

**Alternative for automated evidence:** Prioritize Glean. Its official careers page links to Greenhouse, a backend role was observed on its board, and its documented public jobs endpoint returned JSON during the check. Confirm India-role sample, permissible public MVP use, stable identity mapping and failure behavior before publishing. HackerRank is a secondary candidate. Its Greenhouse board showed Bangalore roles including SDET II, but the JSON endpoint was not accessible through the research tool. Confirm the employer-to-board link and endpoint response before committing. Keep the same provider adapter for additional qualified employers. [Glean careers](https://www.glean.com/careers) · [Glean feed](https://boards-api.greenhouse.io/v1/boards/gleanwork/jobs) · [HackerRank careers](https://www.hackerrank.com/careers) · [HackerRank board](https://job-boards.greenhouse.io/hackerrank/) · [Greenhouse Job Board API](https://docs.greenhouse.io/job-board)

### Verification and privacy requirements

- Check five dimensions independently: official opening, contact-channel corroboration, payment requests, URL/domain inconsistencies, and misleading claims or sensitive-data requests. A contact-domain match supports the channel only. It cannot authenticate the individual or invitation. Pay-to-interview, paid job access, guaranteed placement and early requests for sensitive data are examples to check in context.
- Report confirmed evidence, suspicious indicators and unresolved information with supporting excerpts or source links, timestamps where relevant, and a safe next step. An absent, stale, unsupported or unavailable listing remains unresolved. Distinguish exact employer plus source ID from possible title/location matches. Mark guided checks as awaiting user verification. A matched listing can coexist with suspicious outreach.
- Treat submitted URLs as inert text. Compare the visible hostname against independently configured employer and partner sources. Flag observable mismatches and leave shortened or unknown destinations unresolved. Only trusted registry links appear as navigation. Never fetch user-supplied destinations.
- Before hosted AI processing, redact the excerpt, show the exact outgoing content with the option to edit, and obtain explicit consent for that submission. Editing requires a fresh preview before sending. Keep baseline source, domain and rules checks usable without consent or during model failure. Validate AI findings and cited excerpts against the supplied content.
- Keep raw inputs, credentials supplied by users, sensitive personal data and documents out of persistent storage, logs, telemetry and the public Evidence Pack by default. Cache public listing metadata only. Confirm provider retention, public privacy notice, traffic limits, logging configuration and applicable privacy obligations before launch.

### One-month scope and proposed release gates

Use Java 17 and one Spring Boot application with a public paste-and-check interface, an employer registry, one authorized job-board adapter, deterministic verification, and consented AI claim extraction. Week 1 after approval confirms data access, human-guided sources, fixtures and design. Week 2 delivers the core evidence flow. Week 3 adds AI extraction, defensive checks and test coverage. Week 4 evaluates the public release and collects demo evidence.

| Gate | Proposed acceptance criterion |
| --- | --- |
| Input and coverage | All eight requested input types are exercised and all five checks produce a finding or explicit unresolved reason. All five original employers have a reviewed official guided route. At least one approved automated source passes five exact checks on live India posting IDs sampled across two days, using minimal public metadata. Demonstrate expiry and source failure. A guided route never reports an automated match. |
| Evidence integrity | 100% of exact matches cite employer, ID, source and retrieval time. 100% of suspicious findings cite the supporting excerpt or hostname comparison. Zero exact matches for wrong employer, ambiguous ID, stale-only result or unavailable source. Zero sender authorizations inferred from a job match. Zero fraud claims based solely on a missing listing. |
| Detection | Use at least 60 held-out synthetic or consented, redacted cases with at least 20 explicit mandatory-fee cases and 20 fee-free cases. Target at least 90% recall for mandatory fees and at most 10% false-positive rate on fee-free cases. Include at least 10 explicit misleading-claim or sensitive-data cases and 10 hostname inconsistency cases, with at least 90% recall per group and explicit clean controls. Categories may overlap. Report counts, errors and coverage per check. |
| Privacy and resilience | Zero hosted AI requests before consent or after it is declined. Payload equals the final redacted preview. Zero seeded sensitive markers in persistent storage, logs, telemetry or outgoing AI payloads. Zero user-URL fetches. Model and feed failures produce a degraded result with explicit unresolved states. |
| User outcome | Paired, counterbalanced test with at least five target applicants. At least four distinguish job corroboration from sender authorization. Target a 30% reduction in median time to find an official next step versus manual checking, with decision accuracy maintained. |
| Public deliverables | Public GitHub repository with meaningful commit history and AGENTS.md, updated Codex Evidence Pack, and public MVP URL. Run an end-to-end smoke check from a clean browser. A runnable release is also accepted by the challenge as reported by the builder, while the project baseline targets a live MVP. |

### Challenge evidence and remaining dependencies

Builder-provided scoring: Lifecycle Coverage and Depth 30, Codex Capability Use and Fit 25, Model and Reasoning-Effort Discipline 20, Working Result and Engineering Craft 15, Problem Worth Solving and Originality 10. The existing eight-stage evidence map is provisional. Capture official names and exact visible model and reasoning effort when confirmed. Record the reason for each setting, the prompt or session reference, artifacts and observed outcomes. The Codex model and the product's runtime model are separate.

Release dependencies: verify approved use and repeatable India coverage for at least one automated source, confirm model retention and deployment settings, schedule the applicant walkthroughs, and confirm the official rubric labels and app settings. If data-source approval or coverage fails, guided checks can still be demonstrated. The automated verification release gate stays open until an eligible source is found or the builder approves a revised baseline.

**Codex session 006:** Read official employer sources and public board documentation, observed a Glean JSON response, and incorporated the builder's audience, inputs, verification, privacy and judging decisions. No automated integration, permission agreement, fixture run, or user test has been completed. Exact model and reasoning effort pending. No implementation.

## Stage 1 · CareerShield AI requirements draft

**Status:** Awaiting builder decisions and explicit requirements approval. Implementation has not started. The CareerPilot discovery record follows this draft.

### User and decision

Proposed pilot audience: India-based applicants encountering a paid job funnel or suspicious outreach after using LinkedIn or Naukri. The user needs to decide whether to proceed, pause, or contact an employer independently before paying, opening a link, or sharing information. The initial cases are the builder's LinkedIn-to-WhatsApp paid package and Naukri-to-interview-platform fee. Include a copied real requisition paired with uncorroborated outreach, a genuine third-party invitation, and an old or privately sourced job. The builder's two experiences establish discovery inputs, with ground truth about the companies and messages still unavailable.

### Market and differentiation

| Existing option | Publicly documented scope and implications |
| --- | --- |
| LinkedIn | Job badges attest to certain company or poster information on LinkedIn. Independently corroborating a subsequent WhatsApp channel or a fee request is a separate check. [LinkedIn Help](https://www.linkedin.com/help/linkedin/answer/a1497886) |
| Naukri and National Career Service | Publish warning signs and recommend due diligence. Applicants still have to check the specific role, message and channel in their own case. [Naukri Security Centre](https://company.naukri.com/landing-page/fakejobtrend/new/index.html) · [NCS advisory](https://jan-sampark.nic.in/campaigns/2023/16-Aug/NCS3/index.html) |
| Scamio | Analyzes pasted text, links, images and QR codes across scam categories. Its public overview does not describe role-level corroboration against employer requisition data. [Bitdefender Scamio](https://www.bitdefender.com/en-us/consumer/scamio) |
| JobCop and RoleScoop | JobCop advertises job text, domain, recruiter and prior report checks. RoleScoop provides risk signals and a verification checklist. This is direct overlap. Their public pages leave open how consistently they display fresh, exact employer requisition matches independently of sender and payment evidence. [JobCop](https://www.jobcop.com/job-verification) · [RoleScoop](https://rolescoop.com/tools/job-offer-scam-checker/) |

Differentiation hypothesis: show a dated official job record, evaluate the outreach and payment request independently, and give one next step linked to a trusted source. Test the same fictional cases across the documented workflows where available. Compare evidence quality, unsupported assurances, and time to reach an official channel. Novelty and demand remain unvalidated.

### Verification contract

| Check | Evidence and outcome |
| --- | --- |
| Opening | Curate 5–10 employers after a coverage sample. Link each official careers site to its employer-controlled board before ingestion. Use one documented public board adapter first. Match employer plus exact posting/requisition ID when present. A unique title/location match without an ID is a possible match. Report matched as of the check time, possible match, no matching record in sources checked, unsupported employer, or source unavailable. Use a proposed 24-hour freshness limit for positive current matches and show stale cache as historical evidence. Public listings establish publication only. |
| Contact and interview channel | Compare the displayed sender domain, interview host, or agency channel to independently published employer or partner information. Show what matches and which source confirms it. A matching domain or vendor can corroborate a channel but cannot authenticate a sender, prove authorization for a particular requisition, or validate an invitation. Free email, WhatsApp, and a legitimate third-party interview service can appear in genuine hiring. Offer an independently sourced careers/contact route when available. |
| Payments and links | Cite the fee, deposit, package, or sensitive-data request in context. Distinguish a demand to pay for an interview or access to jobs from voluntary services, warnings about scams, and statements that no fee is charged. Parse user URLs as inert text and compare hostnames to trusted sources. Short links and unknown destinations remain unresolved. User-supplied links are not fetched, rendered as clickable destinations, or sent to a scanner in the pilot. |

Greenhouse and Lever expose employer-specific public posting feeds. Coverage depends on a validated employer-to-board mapping, source terms, and local hiring coverage. Internal roles, removed postings, and live hiring activity remain outside what the feeds can establish. Assess selected boards for India roles and relevant IDs before fixing the allowlist. [Greenhouse](https://docs.greenhouse.io/job-board) · [Lever](https://github.com/lever/postings-api)

### Proposed four-week MVP

One Spring Boot service on Java 17, with a simple paste-and-check web page, employer/source registry, one official board integration, and one evidence report. Inputs are redacted text and optional employer, requisition ID, displayed sender domain, or URL. AI extracts claims and exact excerpts into a bounded format. Application logic checks fees in context, validates excerpts, matches source records, and assigns evidence states. If model extraction fails, show available deterministic findings and surface the missing check. Only cache public employer records. Exclude accounts, inbox integration, document uploads, public accusations, automated reports, and job discovery from the pilot.

1. Week 1 after approval: sample employer boards, confirm authorization and source mapping, label fixtures, and design the report.
2. Week 2: build input, official-source lookup and evidence states.
3. Week 3: add bounded AI extraction, payment and URL checks, fallback behavior, and edge-case testing.
4. Week 4: run held-out evaluation, conduct pilot walkthroughs, fix issues, and prepare the approved demo and evidence.

### Privacy, security and false positives

- Prompt users to redact names, phone numbers, email local parts, ID and bank details, and tokens in links. Preview the exact payload before remote model submission. Keep raw messages out of persistence, telemetry, prompts in the Evidence Pack, and routine logs. Confirm runtime model retention and deployment before processing real submissions. [OpenAI API data controls](https://developers.openai.com/api/docs/guides/your-data)
- Render excerpts as text, validate AI fields against original input, and give the model no tools or influence over outbound requests. Restrict server egress to configured official feeds and approved model endpoints, bound input size and traffic, and keep provider secrets server-side. [OWASP SSRF guidance](https://cheatsheetseries.owasp.org/cheatsheets/Server_Side_Request_Forgery_Prevention_Cheat_Sheet.html)
- Avoid verdicts like genuine, safe, or fake company. Distinguish conflicting, missing, and stale evidence. Validate negations, voluntary services, normal third-party invitations, same-title requisitions, copied jobs, and source outages.

### Proposed stage acceptance and validation

Use a held-out set of at least 60 labeled synthetic or consented redacted cases with at least 20 payment-demand and 20 fee-free examples. Label exact-match, ambiguous, outside-coverage, and unavailable-source cases in advance. Record counts and errors separately for each dimension. These are pilot thresholds and do not establish population-level performance.

| Measure | Proposed target |
| --- | --- |
| Evidence traceability and uncertainty | Every official match cites the source and retrieval time. Every payment flag quotes an exact excerpt. Zero official matches for wrong-company, ambiguous, stale-only, or out-of-scope cases. Zero sender confirmations inferred from a matched role. |
| Payment check | At least 90% recall for explicit required fees and at most 10% false-positive rate on labeled fee-free controls. Include no-fee wording, optional services, and payment warnings. |
| Privacy and resilience | Zero outbound fetches to submitted destinations during checks. Zero test message markers in logs, telemetry, or storage. Expected degraded report on model timeout and feed outage. |
| User outcome | In a paired, counterbalanced walkthrough with at least five applicants, at least four distinguish opening corroboration from sender authorization. Target at least 30% lower median time than manual checking to find an official next step, with no lower decision accuracy on the paired cases. |

### Codex capabilities and evidence across eight stages

| Stage | Codex capability and artifact |
| --- | --- |
| Understand | Source research, competitor comparison, use-case synthesis, provisional requirements |
| Plan | Backlog sequencing, estimates, dependencies, coverage gate and scope decisions |
| Design | Data flow, trust boundaries, evidence rules, architecture and threat-model review |
| Build | Workspace inspection and edits, dependency integration, build commands, reviewed diffs |
| Test | Fixture design, test execution, measured results and failure diagnosis |
| Review | Diff and requirement review, defensive security and privacy review, human disposition |
| Deploy | Deployment preparation, configuration review, authorized smoke checks |
| Operate and reflect | Redacted diagnostics, retry and outage walkthroughs, pilot results, retrospective |

Use higher reasoning effort when available for architecture, threat modeling and ambiguous failure analysis. Use standard effort for routine edits and focused execution. Capture the actual model and effort visible in the app for each session, the reason for selection, prompt reference, artifacts, observed results, and human decisions. Keep the product runtime model separate. Eight labels remain provisional pending the official rubric. [OpenAI Codex](https://openai.com/codex/)

**Codex session 005:** Reviewed public competitor, employer API, privacy and security documentation. Drafted the scoped requirements and proposed acceptance targets. Employer coverage, competitor behavior on shared fixtures, and user outcomes remain untested. Exact visible model and effort pending. Requirements approval pending. No implementation.

## Stage 1 · Understand

### Discovery update · Job verification pivot

The builder challenged the value of discovery because LinkedIn and Naukri already surface openings. The proposed focus is checking a job or recruiting message before a candidate shares sensitive information, pays, or follows a link. The earlier CareerPilot proposal below remains the discovery record. Requirements for the new direction are provisional.

**Problem worth testing:** Can an applicant quickly establish whether a claimed opening exists on an official employer source, whether the outreach channel has independent corroboration, and what to do with unresolved evidence?

Naukri publishes fraud guidance, India's National Career Service warns about phishing and advance fees, and Bitdefender Scamio already analyzes suspicious messages and links. The proposed differentiation is matching the specific requisition to an employer-controlled source, checking the contact channel independently, and citing both in a single result. [Naukri Security Centre](https://company.naukri.com/landing-page/fakejobtrend/new/index.html) · [National Career Service advisory](https://jan-sampark.nic.in/campaigns/2023/16-Aug/NCS3/index.html) · [Bitdefender Scamio](https://www.bitdefender.com/en-us/consumer/scamio)

**Proposed one-month boundary:** An India-focused pilot for a small employer allowlist. Accept pasted job text or a redacted recruiting message, with optional sender domain and requisition ID. Java 17 and Spring Boot handle official feed ingestion, source matching, rules and evidence presentation. AI extracts claims and highlights supporting text. Rule-based checks flag payment requests and discrepancies. Validate destination hostnames from pasted URLs without loading them. Keep raw messages out of persistent storage and logs by default. Use synthetic or consented, redacted material for demos.

**Evidence model:** Record opening corroboration, contact-channel corroboration and risk signals independently. An official job match cannot authenticate a sender. An unavailable feed or absent match leaves the opening unconfirmed. Stale, filled, privately recruited and intentionally misleading roles can look similar from public data. Offer a next step through an independently sourced employer contact.

**Feasibility:** Moderate for a curated demo. Broad verification is high complexity because of fragmented employer coverage, conflicting information, and limited visibility into recruiters and hiring intent. Originality is moderate and user value is potentially high before a costly or irreversible step. Validate with genuine postings, copied roles paired with impersonation, stale listings, and legitimate third-party or private postings. Track supported employer coverage, false reassurance, and time to find an official next step versus manual checking. No user or integration tests performed in this pass.

**Codex session 003:** Evaluated the builder's pivot and reviewed existing tools and public advisories. Proposed independent evidence checks and an abstention state. Updated this pack. Exact visible model and reasoning effort remain pending. No implementation. Scope choice pending builder feedback.

### Builder examples and proposed first demo

- **Lead scenario:** A LinkedIn post advertised a role for someone with 2+ years of experience and directed applicants to WhatsApp. The channel advertised paid packages for access to jobs at other companies. Flag the shift from a specific opening to a paid package and leave the opening and contact channel unconfirmed unless independently corroborated.
- **Second scenario:** After applying through Naukri, the builder received a shortlist message with an external interview link and a required platform fee. Flag the fee as a condition of attending the interview. Check the employer's official job source and any published confirmation of the interview provider. Treat a missing confirmation as unresolved.

These are builder-reported experiences. The companies, links, and underlying intent were not independently verified. Use fictionalized versions in the demo and add a genuine third-party interview invitation as a comparison case. Treat WhatsApp and external interview providers as context. The key signal in these examples is the request for payment. The result should cite the pasted evidence and point to an independently sourced employer channel for confirmation.

**Codex session 004:** Recorded the builder's discovery evidence and proposed demo order. Exact visible model and reasoning effort remain pending. No implementation.

**Status:** Discovery complete for this pass. Requirements are provisional pending the builder's answers and user validation.

### Problem and initial audience

Active applicants spread job discovery, application status, and learning across job boards, inboxes, and notes. The product hypothesis is that early-career backend developers juggling multiple applications will benefit from one short daily list of decisions alongside the evidence behind each item.

Start with Java/Spring Boot developers with roughly 1–4 years of experience in one market. This is a proposed segment, chosen for the builder's domain familiarity and the ability to curate a useful set of postings and learning resources. Validate the pain with 3–5 applicants. Ask them to walk through their last job search session, show how they tracked the most recent application status, and describe a follow-up or learning decision they delayed. Then test the same tasks with a mock daily view.

### Existing solutions and originality

| Product | Relevant overlap |
| --- | --- |
| Simplify | Job matches, tracking, and Gmail-based status suggestions. [Simplify tracker comparison](https://simplify.jobs/blog/best-job-application-trackers-2026) |
| Teal | Job tracking, match scoring, recruiter guidance, and stage-based next steps. [Teal job tracker](https://www.tealhq.com/tools/job-tracker) · [Stage guidance](https://help.tealhq.com/en/articles/9530119-job-tracker-guidance) |
| Jobscan | Resume-based job ranking, match-rate analysis, and tracking. [Job Matcher](https://www.jobscan.co/job-search) · [Job Tracker](https://www.jobscan.co/job-tracker) |

**Assessment:** The feature list has substantial overlap. User value is potentially high for people with several active applications, pending discovery. The strongest differentiation hypothesis is a daily queue that prioritizes apply, learn, and follow-up decisions together, with a posting requirement, recurring skill signal, or application event behind each suggestion. For example, show that Kafka appeared as a required skill in three recent target roles, link each role, and offer one curated exercise. Validate whether this changes what applicants do next compared with their current tools.

### Provisional requirements and feasibility

Assume one developer and four weeks. Java 17 and Spring Boot are a good fit for scheduled imports, application workflows, and consistent rule-based ranking. Use a modular monolith with PostgreSQL as a provisional architecture. AI can extract structured signals from job descriptions and candidate-selected messages and draft follow-ups. Application state, eligibility rules, and reminder timing should be governed by application logic and user decisions.

| Capability | Proposed boundary and acceptance example | Complexity |
| --- | --- | --- |
| Daily discovery | Refresh a curated set of employer boards once a day. Deduplicate and show the source, last checked time, match reasons, and explicit trade-offs for skills, experience, location, salary, and preferences. Unknown salary remains unknown. A failed refresh preserves the previous data and displays its age. | Medium. Feed coverage for the chosen market needs a sample. [Greenhouse Job Board API](https://docs.greenhouse.io/job-board) · [Lever Postings API](https://github.com/lever/postings-api) |
| Skill gaps and resources | Separate required and preferred skills, cite the relevant listing text, and show skills as unconfirmed when the profile has insufficient evidence. Prioritize recurring gaps and recommend only links from a curated catalog. | Medium. Skill aliases and ambiguous requirements need review. |
| Application status | Start with manual tracking and a candidate-selected recruiting email excerpt. Suggest a status with a supporting signal. If two applications fit the same message, ask the user. Apply status changes after confirmation and prevent duplicate events. | Medium for selected excerpts. High for live inbox authorization, sync, and event matching. The excerpt flow is a fallback and only partially fulfills the authorized integration goal. |
| Stale applications | Use a configurable waiting period based on the last meaningful event and respect promised reply dates, closed statuses, and snoozes. Label a stale record as having no update recorded. | Low to medium. Inbox coverage affects how much the label can tell the applicant. |
| Recruiter channels and drafts | Prefer the relevant application thread or an official careers/contact page. Show the source for any published professional contact and surface when no channel is available. Draft from confirmed role, company, and timeline details for the user to edit and send. | Medium with curated channels. High and unreliable for broad contact discovery. |
| Dashboard and notifications | Group matched roles, learning priorities, and follow-ups into a single daily in-app digest in the user's time zone. A repeated scheduled run produces one digest for the same day. | Low to medium. External delivery can follow scope confirmation. |

### Privacy and constraints

- Gmail read-only access is restricted. Public use requires verification as applicable, and server storage or transmission of restricted-scope data can trigger a security assessment. Microsoft Graph has delegated Mail.Read, which grants access to the signed-in user's mail, and a basic delegated scope that excludes the body. Confirm provider policies and the intended launch audience before committing to a live connector or passing its data to a model. [Gmail scopes](https://developers.google.com/workspace/gmail/api/auth/scopes) · [Microsoft Graph permissions](https://learn.microsoft.com/en-gb/graph/permissions-reference)
- Keep mailbox access opt-in with visible scope and disconnect controls. For selected excerpts, preview the exact data before any model transfer. Minimize and redact it, exclude attachments and unrelated text, and store derived events by default. Define retention and deletion for user records and integration data before build. Store credentials securely, isolate each user's records, and keep message content and secrets out of logs and evidence.
- Prefer employer-posted channels and role-relevant contacts explicitly published for recruiting. Account for missing contacts and unavailable or stale listings. Review feed usage terms before public deployment.
- Treat email and postings as untrusted input. Validate model output against the available sources and supported statuses. Preserve user control of transitions and outbound messages. Treat missing salary, unclear seniority, and ambiguous emails as unknown.

### Validation plan and stage exit

1. Confirm the first user segment, market, and deliverable with the builder.
2. Sample employer feeds in that market for matching roles, salary availability, duplicate postings, and official recruitment channels.
3. Run user interviews and a walkthrough against each candidate's usual workflow. Capture which recommended actions they would take and why.
4. Proposed MVP validation targets are at least three useful results in the top five where five are available, at least 90% correct suggested status changes on a labeled synthetic set with suggestion coverage reported separately, and a shorter time to choose the next action than in the user's current workflow. Test that ambiguous events stay pending, and check drafts for invented facts. These are proposed targets, with zero measured outcomes so far.

## Eight-stage evidence index

The labels below are a provisional working sequence. Align them to the challenge's official rubric when available. The public [GeeksforGeeks activation guide](https://media.geeksforgeeks.org/auth-dashboard-uploads/main.pdf#page=1) identifies the one-month challenge. The definitive eight labels for this submission are still to be confirmed.

| Stage | Status | Evidence planned |
| --- | --- | --- |
| 1. Understand | Locally completed | Problem, discovery inputs, competitor sources, approved requirements and decisions |
| 2. Plan | Locally completed | Prioritized backlog, schedule, dependencies, release gates and capacity adjustment |
| 3. Design | Locally completed | Architecture, data flows, threat model, decision records, AI boundaries and traceability |
| 4. Build | Locally completed | Prompt references, reviewed changes, commit references, feature demo |
| 5. Test | Locally completed | Frozen evaluations, regression results, dependency and privacy checks, performance, and pending real-user checklist |
| 6. Review | Locally completed | Review findings, accepted fixes, remaining risks and decisions |
| 7. Deploy | Locally completed | Deployment configuration, smoke checks, demo URL or recording |
| 8. Automate | Locally completed | Local automation, verification manifest, frozen replay and pending remote gates |

## Codex session log

| Field | Entry 001 |
| --- | --- |
| Stage and task | Understand. Evaluate the CareerPilot AI proposal and prepare discovery and requirements evidence without implementation. |
| Model selection | Codex session. Exact model picker label pending capture from the app. |
| Reasoning effort | App setting pending capture. Record the visible setting separately from the model label. |
| Codex actions | Checked workspace, reviewed competitor and provider sources, drafted this pack. |
| Candidate decisions and rationale | Narrow the segment and feed scope to make relevance measurable. Keep human confirmation for status changes. Design around user-selected email excerpts while the live connector decision is open. |
| Outcome and verification | Created a Markdown discovery and evidence record. Source claims were checked against linked documentation. User demand, data coverage, and integration behavior remain to be tested. |
| Human review and artifacts | Requirements pending builder feedback. Attach a redacted screenshot or chat reference for the prompt and result, and capture the model picker and effort if visible. |

For each later Codex session, append the stage, date, prompt or chat reference, exact visible model and effort, why they were selected, tools and resulting artifacts, human decisions, and verified outcome or blocker. Keep Codex authoring settings distinct from the product's runtime model. Record short decision rationales and redact credentials and personal data.

## Final local privacy, licensing and publication review

The owner selected Apache-2.0 for original code they can license and approved local preparation. Historical and effective Git identities were inspected privately. One historical non-noreply email would be disclosed by a public push. Identity configuration, history and milestone tags were preserved. The private inspection is outside the repository.

Added LICENSE, THIRD-PARTY-LICENSES.md, the upstream Maven Wrapper NOTICE, and LICENSE-AND-REDISTRIBUTION-REPORT.md. Updated README.md and PUBLICATION-READINESS.md. The runtime inventory and notices drove separate packaging of 0.1.0-rc.1-licensing.1 from the approved 0.1.0-rc.1, preserving original executable bytes and bundling legal materials and EPL source archives. Ownership and precise provenance of some embedded code remain open.

Observed commands and outcomes include Git history and identity inspection, Maven clean verify (144 passed), runtime dependency inventory (46 coordinates), scripts/security-check.ps1 (all four checks passed), node scripts/release-smoke.mjs with the licensing JAR (passed after correcting JAVA_HOME), ZIP integrity checks and scripts/verify-release.ps1 (passed). Checksums and detailed scope are in the redistribution report. Baseline application provenance remains 43eadfa and the approved local handoff commit remains b241c58. The licensing changes are uncommitted for owner review. No additional commit reference is available.

Codex supported repository inspection, inventory, packaging and verification. The exact user-visible model and reasoning-effort settings were unavailable. Neither hosted application integration was enabled. Public identity disclosure, repository creation, publication, deployment and submission remain pending.

## Privacy-preserving publication copy

Development evidence up to this point describes the separate private baseline. Commit citations were mapped to reconstructed commits where available. Historical screenshots, archived artifacts and the original presentation remain private. See FINAL-PRIVACY-VERIFICATION.md for checks on this copy.

The publication-only verification record is in [FINAL-PRIVACY-VERIFICATION.md](FINAL-PRIVACY-VERIFICATION.md). Codex reconstructed the approved history, audited vendored provenance, built the local release and ran the recorded checks. Exact visible Codex model and reasoning-effort settings were unavailable. The user approved local preparation and supplied an approved public Git identity privately. That approval did not authorize an upload, push or deployment.

## Owner-confirmed private GitHub verification

The owner manually pushed sanitized main at 049a843 to a private GitHub repository. Reported remote inventory was 28 commits and nine milestone tags. Engineering verification workflow #1 succeeded in 3 minutes 28 seconds. Verify succeeded in 3 minutes 24 seconds and Container in 2 minutes 17 seconds. Candidate packaging, ZIP and JAR integrity, container build and smoke, and the runtime image scanning step passed. One Node.js 20 deprecation warning was non-blocking. No scanner finding counts or scan report were provided. These results were supplied by the owner. Codex did not access the private workflow.

Codex reviewed the separately packaged Logback source in both local release formats. The comparison found exactly three path replacements across two files, with license and notice files unchanged. The unmodified upstream archive digest matches the source-availability notice. See PUBLICATION-READINESS.md for remaining approvals and distribution conditions. The original repository and application functionality were preserved. These evidence updates are local.

## Final source documentation review

The owner confirmed rights to publish original project code and included competition evidence. README was clarified to distinguish guided employer verification, disabled integrations, and the limits of rule-based signals. The private Actions page was inaccessible in this session. PUBLICATION-READINESS.md records a manual review procedure covering logs, annotations, artifacts and repository-side content before visibility changes. No application source, milestone tag or existing artifact was changed.

The final local source review verified the approved repository-local and effective Git identities without recording their values. Gitleaks passed for all refs and the pending documentation. The privacy scan found no matching private identifiers across 64,525 scanned payloads, including 238 reachable Git blobs and the reviewed local archives. Build and browser tests were not repeated for this documentation-only update.
