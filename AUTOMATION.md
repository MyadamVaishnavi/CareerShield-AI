# CareerShield engineering automation

## Local commands

Use Java 17, PowerShell 7 and the Maven Wrapper. Node 22+ is required for evaluation and smoke checks. Windows Edge is required for the existing browser runner. The CI workflow uses a Windows runner for parity. Linux can run Maven, Node production HTTP smoke, frozen evaluation and the Docker job with PowerShell 7. A Linux browser driver and browser lifecycle port are outside this milestone.

```powershell
.\mvnw.cmd spring-boot:run
.\mvnw.cmd --batch-mode --no-transfer-progress clean verify
node scripts/release-smoke.mjs
node scripts/ui-smoke.mjs
node scripts/evaluate.mjs
pwsh -NoProfile -File scripts/security-check.ps1
pwsh -NoProfile -File scripts/docker-smoke.ps1
pwsh -NoProfile -File scripts/build-release.ps1
pwsh -NoProfile -File scripts/verify-release.ps1 -Zip <candidate.zip>
```

Use `./mvnw` on Linux and macOS. Set `JAVA_HOME` to a Java 17 installation for scripts if Java is not on PATH. Set `CAREERSHIELD_EDGE_PATH` if Edge is installed outside its standard Windows path. Review the [deployment guide](DEPLOYMENT-GUIDE.md) for application port, TLS, privacy and shutdown settings.

Maven runs the existing privacy, redaction, consent, SSRF-prevention and disabled-remote regression fixtures without live provider access. Production HTTP smoke checks a packaged JAR in an isolated working directory and verifies health, report privacy, AI disablement, unresolved recruiter and employer evidence, and rate limiting. Browser smoke covers all four fictional demos, local-only requests, responsive widths, keyboard checks and scoped temporary-profile cleanup. The browser reports a failing stage and does not package screenshots from failed runs.

## Evaluation and gates

The evaluator checks datasets against their original Git snapshots before sending fictional cases to the local JAR. Each execution creates a separate `target/evaluation-*` directory with JSON and Markdown reports containing labels, outcomes, counts, metrics, date, build SHA-256 and gate decisions. Use an exact approved filename such as `node scripts/evaluate.mjs stage7-frozen-v4.tsv` to select a single set. All Stage 8 runs are regression replays. A fresh independent assessment requires a new authored dataset and labels committed before the first score.

The Stage 7 V4 baseline was 4/7 paid-access, 1/5 pressure, 3/4 misleading promises and 2/2 explicit fees. No detection rules changed. Broad deployment gates and external user validation remain open. No-positive or undersampled gates show `NOT_ASSESSED`. The release workflow checks the existing Stage 6 reference thresholds and refuses an observed failure in the supplementary V4 assessed gates.

## Security and CI

The security script checks tracked sensitive file types, production defaults, Gitleaks on Git history and tracked changes when installed and the OSV batch API for public Maven package coordinates. A confirmed finding fails with exit 1. An unavailable scanner, malformed or incomplete response, or failed scan produces exit 2 unless another check already failed. A clean result covers only the checks performed. Install a reputable Gitleaks binary on PATH for the full local check. The CI job pins GitHub Actions by commit and installs Gitleaks at a fixed version. The Linux container job builds the image, exposes only a random loopback port, checks fictional REST, logs, health and shutdown, and runs Trivy for high and critical vulnerabilities.

GitHub Actions runs on future pushes to main, pull requests and manual dispatch. The evidence artifact contains a safe summary of JUnit counts and actual subprocess statuses, evaluation reports, screenshots, checksums and a candidate bundle when Maven produced a JAR and the working tree, credential and sensitive-file checks allow packaging. Only use candidates from trusted commits for a release. There is no workflow step that publishes a release or deploys a service. GitHub execution depends on approved repository publication.

## Release and deployment preparation

The release script creates a unique `target/automation/release-*` directory. It runs Maven clean verification, the two smoke checks, frozen evaluation and security checks, and writes the verification manifest before packaging. A dirty Git worktree also leaves the candidate incomplete. Maven clean preserves `target/releases` and `target/automation` for reviewed artifacts and prior runs. Historical reports under `evaluation/results` remain tracked. The bundle includes the executable JAR, checksum, reproducible Docker build inputs, fictional demo guidance and observed results. `verify-release.ps1` checks both ZIP and JAR digests and returns nonzero for an incomplete candidate even if both digests match.

The inert `render.yaml` Blueprint points to the reviewed Dockerfile, runs the production profile, uses the platform PORT environment variable and checks `/healthz`. It selects Free and disables commit-triggered deployments. The Dockerfile supplies its Java startup command and memory policy. Render Free publishes a managed HTTPS URL after approved setup, sleeps after 15 minutes without traffic and has shared workspace allowances. Plan changes or overages require a separate decision. Roll back through Render to a previously verified deployment or source revision, then recheck health, a fictional report and the settings listed in the guide. Importing the Blueprint is a separate provisioning action. [Blueprint reference](https://render.com/docs/blueprint-spec) · [Free limits](https://render.com/docs/free) · [Deploy and rollback](https://render.com/docs/deploys)
