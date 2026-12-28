# CareerShield AI competition demo

## Set up the local run

Unzip the versioned release and run the JAR with Java 17. The production profile binds to loopback by default. Use a separate port if the development instance is already running.

```powershell
java -jar careershield-ai-0.1.0-rc.1.jar --spring.profiles.active=prod --server.port=8091
```

Open http://127.0.0.1:8091/ and check http://127.0.0.1:8091/healthz for `ok`. Use the fictional messages built into the application. Confirm that the page shows hosted AI disabled and that no job or recruiter is independently confirmed by these examples.

## Three-minute walkthrough

| Time | Show | Explain |
| --- | --- | --- |
| 0:00–0:30 | Landing page and privacy instructions | An applicant needs to decide what to check before paying or sharing information. Paste only redacted text. |
| 0:30–1:20 | Load **Naukri shortlist**, then check the message | Open the evidence link for `PAY-001`. Show the interview fee, next step and unresolved recruiter authorization. |
| 1:20–2:00 | Load **Email invitation** and check the message | The ordinary third-party interview returns no suspicious indicators. The report still advises official verification. |
| 2:00–2:35 | Submit only employer **Accenture** | The report explicitly says no message was assessed and offers guided official links. It leaves opening and recruiter authorization unresolved. |
| 2:35–3:00 | Show the deck's evidence slide | Explain the frozen 134-case comparison, the three older V4 misses, and the deferred independent validation. |

Optional judge question: paste the fictional mixed identity-and-credential request from `src/test/resources/manual-uat-02.tsv` (UAT-008 in the repository). Show the two rule IDs and their distinct next steps linked to one evidence excerpt.

Fallback: use slides 3 and 5 and the reviewed desktop and mobile screenshots. The local release includes the deck and screenshot examples. Retain the distinction between developer-led UAT, fictional scenarios and deferred external-user sessions. Leave both remote features disabled.

## Submission copy

CareerShield AI helps India-based job seekers assess recruitment messages before paying or sharing personal data. The Java 17 and Spring Boot application highlights local rule matches, quotes supporting text and recommends an independent verification step. It reports unsupported opening and recruiter checks as unresolved. Editable presentation, runnable release and Codex Evidence Pack are prepared locally. Public repository, demo URL and final competition requirements remain pending.
