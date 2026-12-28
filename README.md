# CareerShield AI

CareerShield helps job seekers in India assess recruitment messages, interview invitations, job links and payment requests. Reports show evidence for each warning and recommend a next step. Opening verification and recruiter authorization are separate. An unresolved report still calls for independent verification. Finding no supported warning does not establish that an opportunity is safe or genuine.

## Run locally

Install Java 17 and run the Maven Wrapper. Initial dependency resolution requires network access.

```powershell
.\mvnw.cmd clean verify
java -jar target/careershield-ai-0.1.0-SNAPSHOT.jar --spring.profiles.active=prod
```

On Linux or macOS use `./mvnw clean verify`. Open [the local app](http://127.0.0.1:8080/) and try a fictional example for a WhatsApp package, an interview-platform fee, an ordinary interview or ambiguous wording. Check [local health](http://127.0.0.1:8080/healthz) for a plain `ok` response.

## REST API

```http
POST /api/v1/checks
Content-Type: application/json

{"source":"NAUKRI","messageText":"You must pay an interview fee before attending.","employer":"Accenture"}
```

Illustrative response excerpt, with other fields omitted:

```json
{
  "mode": "RULES_ONLY",
  "checks": [
    {"check": "OPENING", "state": "UNRESOLVED"},
    {"check": "CONTACT", "state": "UNRESOLVED"}
  ]
}
```

The response includes `checks` for the opening, recruiter contact and risk findings. For this fictional example, look for `PAY-001` under the risk indicators and unresolved opening and recruiter checks. Each indicator includes supporting text, severity, explanation and recommended action. The input can also include `recruiterDomain`, `jobUrl` and `requisitionId`. Invalid input returns a structured 400 response, oversized requests return 413 and rate-limited requests return 429. The optional AI preview and extraction endpoints are documented in the design and remain disabled for this release.

Spring MVC serves Thymeleaf and REST on one JVM. Both routes use the same verification service and local rules. The release provides guided official links for Accenture, Amazon, Walmart, CGI and Infosys. Automated employer verification is disabled. Hosted AI is disabled, and the baseline rules work without it. Paid-access schemes, pressure tactics and misleading promises may escape the supported rules. No database is required. Submitted URLs are parsed locally. Avoid pasting names, credentials or document identifiers when the check can be done without them.

See the [automation guide](AUTOMATION.md), [deployment guide](DEPLOYMENT-GUIDE.md), [architecture and API design](CAREERSHIELD-DESIGN.md), [testing](TEST-REPORT.md), [engineering review](REVIEW-REPORT.md), [future scope](FUTURE-SCOPE.md), [contributor instructions](AGENTS.md) and [Codex evidence](CODEX-EVIDENCE.md).

For the versioned local candidate, see the [final project report](FINAL-PROJECT-REPORT.md), [judge demo](COMPETITION-DEMO.md) and [publication readiness checklist](PUBLICATION-READINESS.md).

## License

The original CareerShield AI project code that the owner has the right to license is available under the [Apache License 2.0](LICENSE). Bundled libraries and the Maven Wrapper retain their own terms. See the [third-party inventory](THIRD-PARTY-LICENSES.md) for distribution scope, notices and source availability. Public release remains subject to the publication gates.
