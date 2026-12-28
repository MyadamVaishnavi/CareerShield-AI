# CareerShield AI

## Scope and workflow

- Follow the approved requirements and design in CODEX-EVIDENCE.md and CAREERSHIELD-DESIGN.md. Work one approved milestone at a time.
- Use Java 17, Spring Boot MVC, Thymeleaf, HTML, CSS, Bootstrap and Maven. Use JavaScript only for progressive enhancement. Keep one service and defer persistent storage and other infrastructure until justified.
- Keep controller logic small and share application logic between pages and REST endpoints. Put rules in risk, adapters in employer, evidence coordination in verification, and optional extraction in ai under com.careershield. Add packages as code needs them.
- Use readable names, small cohesive classes, and Boot-managed dependency versions where available. Add a dependency only for a current requirement.
- Review changes before committing. Keep commits focused. Do not push or publish without approval. Do not purchase services without explicit approval.

## Verification, security and privacy

- Treat a published job and recruiter authorization as independent checks. Distinguish fresh, cached and unavailable employer evidence and display source retrieval time.
- Give each rule a stable unique ID, an explanation, supporting evidence and a next step. Use fictional demo inputs. AI suggestions must never override independently verified evidence.
- Baseline checks must work without hosted AI. Preview the exact redacted payload and require explicit consent before every hosted extraction.
- Never fetch or resolve user-submitted URLs. Construct approved source calls from reviewed configuration, disable redirects, and apply timeouts. Apply request, input, payload and usage limits when adding intake or outbound features.
- Render external and user content as escaped text. Restrict official links to validated sources. Keep credentials server-side and out of Git. Exclude sensitive recruitment input from persistence, logs, telemetry and test artifacts.

## Tests and evidence

- Run Maven verify for each implementation milestone. Use JUnit, Mockito as needed and MockMvc for MVC behavior. Include negative cases for evidence, privacy and fallback behavior when those features are added.
- For the Windows browser smoke, build the JAR and run `node scripts/ui-smoke.mjs` with Node 22+ and Edge. The runner owns and cleans a unique temporary profile and writes screenshots under target/browser-evidence.
- Record actual commands, observed results, changed files, decisions, blockers and commit references in CODEX-EVIDENCE.md. Record the visible Codex model and reasoning effort with rationale when available. Label missing settings and unrun checks explicitly.
- Preserve the discovery, planning and design history. Track model settings for Codex separately from any product runtime model.
- For a local release, run `node scripts/release-smoke.mjs` against the packaged JAR. Keep public deployment and both remote features behind their approval gates.
- Use the local release script in AUTOMATION.md for staged verification evidence. An incomplete check keeps the bundle marked as a candidate.
