# CareerShield AI final project report

**Disposition.** Local competition release candidate `0.1.0-rc.1` is ready for review and a local demonstration. The application source was frozen at the approved tree tested from `43eadfa`. This final cycle reused the approved developer-led UAT and five fictional usability scenarios. The separately referenced accelerated brief was unavailable in the accessible workspace, so the listed local completion tasks governed the run.

## Final engineering and security review

The Java 17 Spring Boot service shares one verification service between Thymeleaf and REST. Reports show suspicious indicators and preserve unresolved employer and recruiter checks when corroboration is absent. The final phase changed documentation and packaging only.

- **Request and evidence boundary.** The request guard applies a 32 KiB cap, rate limiting and no-store to submissions. Thymeleaf escapes excerpts and the browser uses local assets. The production profile disables forwarded headers. On a future proxy-based deployment, validate the trusted forwarding boundary and per-visitor rate limiting because the app currently limits by socket peer.
- **Outbound boundary.** The baseline parses submitted URLs locally. Approved adapter transport has fixed destinations, bounded I/O and redirect denial. The production registry remains guided, and no submitted URL was fetched in the loopback regression.
- **Privacy.** Production request detail logging is disabled. Seeded markers were absent from the checked browser responses and application logs. The consent workflow was tested using fixtures, with exact preview and explicit consent checks. The production AI endpoint stayed disabled. Hosted logs and provider retention require separate verification before any live use.
- **Dependency and repository review.** Gitleaks, sensitive-file and production-default checks passed. OSV returned HTTP 200 with zero matches across 46 resolved Maven runtime coordinates. This point-in-time result covers the checked packages. The JRE, operating-system image and real ingress require separate verification. Git history includes a non-noreply email, which needs owner review before publication. [Publication readiness](PUBLICATION-READINESS.md) · [Apache Tomcat advisories](https://tomcat.apache.org/security-11.html) · [OSV batch query](https://google.github.io/osv.dev/post-v1-querybatch/)

## Final automated verification

| Check | Observed result |
| --- | --- |
| Maven clean verification | 144 tests passed on Java 17, with zero failures, errors or skips. |
| Packaged application | Production profile started in an isolated working directory. Health, landing, REST, privacy headers, disabled AI and the rate-limit check passed. |
| Native Edge | All seven UAT fixtures matched REST for rule IDs, evidence, severity and actions. Fee-free and metadata-only controls passed. Layouts at 360, 390, 768, 1024, 1280, 1440 and 1920 px passed the measured checks. The temporary profile was removed. |
| Frozen evaluation | Final V3 64/64, V4 21/24 and V5 134/134 exact label matches. Dataset hashes, rows, category metrics and gates matched the saved Improvement 02 reports. These are fictional replays. |
| Docker | Smoke script returned exit 2 because the Docker CLI is unavailable. Image build, runtime and scan remain unverified. |
| Release checksums | Verified the ZIP and embedded JAR with the existing release verifier. The versioned standalone JAR used the same tested bytes. |

Commands included `pwsh -NoProfile -File scripts/build-release.ps1 -OfflineMaven`, `node scripts/evaluate.mjs improvement02-frozen-v5.tsv`, `pwsh -NoProfile -File scripts/docker-smoke.ps1` and `scripts/verify-release.ps1`. The release manifest records command outcomes and the source commit. The verifier labels the bundle `LOCAL_CHECKS_PASSED_PUBLIC_GATES_OPEN`.

## Competition evidence and handoff

The [Codex Evidence Pack](CODEX-EVIDENCE.md) records the eight provisional lifecycle stages. Understand through Design cover the original problem and boundaries. Build through Review cover the implementation, frozen evaluation, debugging and targeted fixes. Deploy and Automate cover the pilot packaging, projected hosting, local evidence and future CI. Exact visible Codex model and reasoning-effort settings were unavailable. The [demo script](COMPETITION-DEMO.md) gives a three-minute walkthrough and screenshot fallback, and the local PowerPoint deck includes editable text and evidence slides. The official challenge rubric and submission details still need confirmation.

## Release artifacts

| Artifact | Workspace location | SHA-256 |
| --- | --- | --- |
| Runnable ZIP | `target/releases/careershield-ai-0.1.0-rc.1.zip` | `32a00634ebdf6371727dad923d3d716a8969e177fba5794023766b9facc6f013` |
| Standalone JAR | `target/releases/careershield-ai-0.1.0-rc.1.jar` | `2b5f3117b9e95203d607cbc2a6cc39162f2f4729e83ad663a8bb7934b75c8fbf` |
| Competition deck | `target/releases/CareerShield-AI-Competition.pptx` | `ab587c17afb16371829b78c13f3faaeebe5b578632150348e7686c46d726f1f4` |

Read `START-HERE.md` inside the ZIP for the Java 17 launch command. The manifest identifies source `43eadfa`. The distribution version labels the packaged artifact, while Maven retains its snapshot coordinate. Full deck rendering and package validation were performed locally with the bundled presentation tooling. Deployment and submission were not attempted.

## Open validation and publication gates

- Five external participants, comprehension and time targets remain deferred. Developer-led UAT and five fictional usability scenarios are recorded separately. Real-world accuracy and formal accessibility conformance remain unmeasured.
- Three V4 paid-access or pressure cases remain misses. Hosted AI requires provider, privacy, retention and cost approval. Automated employer checks require documented reuse permission and the original two-day gate. Both integrations remain disabled.
- Docker, remote CI, HTTPS, trusted ingress, rate limiting and log handling need platform verification. Public repository visibility, author metadata, licensing, deployment and competition submission await owner decisions.
- Existing commits, milestone tags, frozen datasets, evidence and archived release hashes were preserved. The frozen app and this documentation handoff are separate Git revisions. The handoff commit contains the release notes and local publication readiness materials.
