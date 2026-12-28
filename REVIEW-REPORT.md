# CareerShield AI · Stage 6 engineering review

## Review decision

Advance the **guided, rules-only MVP** to Stage 7 planning after builder review. Public release remains conditional on packaging, hosting safeguards and the outstanding validation gates. Keep hosted AI and automated employer verification disabled. This review does not authorize deployment.

Reviewed the Java implementation, MVC and REST paths, Thymeleaf and static assets, Maven and CI settings, source and provider boundaries, dated test evidence, and approved design. The Stage 5 release candidate remains at `d331e30` with tag `milestone-testing`.

## Engineering findings

| Priority | Finding | Disposition |
| --- | --- | --- |
| High for public launch | No Dockerfile, dedicated health endpoint or observed deployment configuration. GitHub Actions defines an ordinary Maven check, and no remote CI run has been verified. | Build and test the runtime image and health contract in Stage 7. Define HTTPS, trusted reverse-proxy forwarding, safe logging, no-store behavior and resource limits before any public exposure. |
| High for verification quality | V2 G01 contains an explicit candidate-paid assessment charge. The singular obligation “needs to” was missing from the fee requirement expression, while the amount/fee terms and assessment context were present. | Fixed the missing inflection and the analogous “has to” form. Added a negation guard and a development regression. V1 and V2 stay frozen. Use only the fresh V3 results as post-change detection evidence. |
| Medium | An invalid browser form returned its bound user input, which could repopulate sensitive text in the error page. This was response reflection, with escaped rendering. | Reset the form on rejected submissions while retaining the field-specific error. Added a fictional-marker response regression with `no-store`. The trade-off is that users re-enter redacted details after an error. |
| Medium, dormant | When all preview slots were occupied, a returning session could be rejected before replacing its own receipt. | Expire and replace the session receipt before checking overall capacity. Retain the existing bound and single-use semantics. |
| Medium | An empty findings list benefits from a direct next step. A copied opening, unfamiliar third-party platform or missing ID can still require verification. | Added an official-source next step in the no-indicator state. Guided and unresolved states retain their own labels. |
| Medium, dormant | `OpeningCache.read` holds a single lock during upstream I/O. If several sources are enabled, an outage on one board can stall unrelated cache reads. The bounded timeout and cooldown limit individual attempts. | Retain current simple design with live integration disabled. Before enabling multiple providers, measure contention and consider per-source coordination. Expired data is excluded when consulted, while memory remains bounded by the entry cap. |
| Low | MVC and REST share the verification service, but problem responses are assembled in controller-specific handlers and the request guard. Current fixed messages and statuses are readable. | Keep current behavior. Consider a common problem formatter only if response parity begins to drift. |

## Architecture and maintainability

The single Spring Boot service fits the MVP. Page controllers bind inputs and render views, API controllers enforce request contracts, and the verification service coordinates the rule engine and employer outcome. Constructor injection keeps dependencies explicit. The employer registry selects checked sources, while its adapter boundary and test fixtures isolate parsing and I/O. A separate provider workflow handles model calls, making the baseline independent of hosted credentials and availability. Do not add infrastructure to address deferred marketplace features.

The rule engine uses compiled sub-patterns and stable IDs rather than mixing phrase detection into presentation logic. Monitor clause-level scope, adjacent sentence context, and negation exceptions as pattern coverage grows. Broadening every phrase variation would make contradictory instructions harder to interpret. Existing test-only feeds and model transports keep coverage repeatable. Maintain a clear distinction between fixtures, holdout scoring, and live source evidence.

## Security and privacy boundaries

- Thymeleaf escapes text, the client uses text-based DOM updates for AI excerpts, and the request filter supplies CSP, frame denial, no-sniff and a no-referrer policy. Outbound links in the evidence report come from reviewed configuration or the normalized adapter model. Input URLs are parsed locally. Provider requests target fixed reviewed destinations on disconnected paths with no redirect following.
- Case-insensitive hostname comparisons normalize IDN labels and match domain boundaries. Unicode visual confusables, equally plausible brand spellings, and unknown third-party hosts remain unresolved. This is a text analysis boundary, with no DNS or trust inference from a submitted link.
- POST controls apply body and field limits, per-client limits and no-store. The bounded client table and fixed-minute window suit a single process, but proxy IP sharing can affect users and limit behavior can reset at minute boundaries. Define ingress rate limits and trusted proxy configuration in Stage 7. Verify proxy, exception-handler and observability settings with fictional markers before release.
- Consent accepts a literal boolean, ties the exact excerpt digest to the session and CSRF token, and checks expiry and one-time use. Limits bound outstanding previews, model concurrency and outbound responses. The AI adapter receives structured quotes, with no tools or verdict field. Applicant instructions remain data and unsupported or fabricated quotes are discarded. Browser configuration and enablement are separate operator gates.
- The baseline works without a persistent store. New form responses clear inputs. The AI path holds a bounded receipt with digest and session metadata, and this metadata can persist in memory until an opportunistic cleanup or restart. Raw input is handled transiently. Reviewable reply snippets can still contain free-form names and unusual identifiers because redaction is heuristic. User preview is necessary before transmission. Check reverse proxy logs, request-dump settings, crash diagnostics, telemetry and provider retention independently at deployment.
- Stage 5's runtime advisory records are retained. The pinned Spring Boot 4.2.1 build resolves Tomcat 11.0.30. OSV returned zero matches across 46 runtime coordinates on the recorded run. That evidence covers only the checked Maven artifacts, date and sources. It is not evidence of complete application security. [Before](evaluation/results/stage5-dependency-before.json) · [After](evaluation/results/stage5-dependency-after.json) · [Apache Tomcat advisories](https://tomcat.apache.org/security-11.html)

## Detection and UX

V2 J08 promises a signed contract to everyone without an interview. The unsupported authenticity claim matters to the applicant, but distinguishing an implausible employment guarantee from references to existing contracts and non-interview workflows requires context beyond the current category patterns. Treat it as a known recall limitation with a manual next step. No inference of legitimacy or fraud is warranted. Retain J08 unaltered in V2.

The landing page identifies its purpose, supports recruiters from unknown employers and includes fictional samples with fee, legitimate and ambiguous paths. Optional details retain labels and errors direct the user to the affected field. Separate sections explain opening verification, recruiter authorization, and suspicious indicators. A matched posting cannot authorize an invitation. A missing listing remains unresolved. A payment finding cites evidence and offers an official confirmation route. Consent preview and opt-in stay separate from the baseline check.

Recheck the desktop and mobile browser flow with the existing keyboard focus and sampled contrast checks. Treat real comprehension, discoverability, consent usability with assistive technology and first-time user confidence as pending until the Stage 5 checklist has actual participants.

## Traceability and competition evidence

| Requirement | Classification | Review basis |
| --- | --- | --- |
| Java 17 modular monolith, Spring MVC and responsive UI | Implemented and verified | Build configuration, prior Stage 5 browser smoke, shared service and Stage 6 integration tests. |
| Guided evidence for reviewed employers and rules-only support for unknown employers | Implemented and verified | Official navigation, unresolved recruiter finding, disabled registry bindings and mixed-evidence fixtures. |
| Local detection and evidence explanations | Partially implemented | Targeted regressions and synthetic recall checks. Real-world coverage and broader language remain unvalidated. |
| Five-participant comprehension/time improvement | Implemented but not independently validated | Product flows and UAT checklist exist. No participant sessions were performed. |
| Automated employer evidence | Blocked | Source reuse authority and two-day eligibility gate remain open. |
| Consent-gated optional hosted AI | Pending approval | Preview, session, exact-text consent, replay rejection and fallback tested against fixtures. Provider approval and live behavior are pending. |
| Deployment and public competition submission | Partially implemented | Reproducible executable JAR and local evidence exist. Docker, health/readiness, public repository, displayable release and remote CI evidence are pending. |
| Verified companies, recruiters, openings, professionals and students, cross-platform verification and marketplace | Future scope | All remain documented in [FUTURE-SCOPE.md](FUTURE-SCOPE.md) with no new implementation. |

The Evidence Pack covers understanding through testing and review with dated decisions, original misses and corrective runs, code and fixture references, images and local commits. Exact historical model and effort settings remain unavailable, and official eight-stage rubric naming remains unconfirmed. Before submission, add verified release and CI evidence, final competition artifact links, and any actual model evidence visible to the builder. Preserve previous reports and every frozen dataset.

## Stage 7 entry checklist

1. Package the Java 17 executable JAR in a reproducible non-root container, decide Java memory limits after measurements, and verify clean startup and graceful stop.
2. Add narrowly scoped readiness/liveness checks with no environment, configuration, or personal-data output. Verify them through the actual ingress.
3. Verify TLS, secure session cookie handling where needed, proxy client-IP policy, logs, request limits and metrics without request payload collection. Keep both remote features disabled.
4. Check provider and hosting terms separately before any approvals, verify legal and operational requirements, and complete UAT and acceptance evidence. Local Stage 5 workload and working-set samples are reference points only.

## Stage 6 verification

- Maven clean verification on Java 17.0.21.1 and Spring Boot 4.2.1 succeeded with 122 tests, zero failures, zero errors and zero skips. The Spring Boot executable JAR was packaged.
- The 64 fresh fictional cases were frozen at `eb9e213` before scoring. The runner matched 64/64 expected label sets, detected 20/20 mandatory fees, flagged fees in 0/21 fee-free controls and reported 0/64 defined false-reassurance outcomes. The set includes five misleading claims, five sensitive requests and ten URL inconsistencies. It has no positive paid-access or pressure examples. The broader category gate and real-user validation remain open. [Frozen cases](evaluation/stage6-frozen-v3.tsv) · [Detection results](evaluation/results/stage6-v3-detection.json)
- The packaged local run recorded sequential p95 of 16.64 ms and concurrent p95 of 56.43 ms at eight clients. All 180 measured requests returned 200. The request-limit probe returned 200, 200 and 429 with Retry-After 60. The fictional log marker was absent and the environment endpoint returned 404. Local Windows measurements are a sizing input. [Local validation](evaluation/results/stage6-local-validation.json)- The Stage 6 Edge smoke encountered DevTools timeouts at Page.navigate and Page.enable. Both observed failures reported temporary profile cleanup. Keep the historical Stage 5 browser evidence and repeat the Stage 6 browser gate in a working Edge environment before a release.
