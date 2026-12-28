# Final privacy verification

The reconstructed baseline at b241c58 contains 27 replayed commits and nine milestone tags. This report is added in a separate publication-preparation commit. The original repository retains the original 27 commits, all nine tags and the original competition evidence, including screenshots, archived distributions and checksums. The previously approved JAR and ZIP hashes were verified against their recorded SHA-256 values.

## Privacy and provenance

Author and committer identities, both timestamp fields and time offsets, parent relationships, and the nine milestone targets were checked against the private mapping. Every author and committer uses the approved public Git identity. No original commit object, remotes, private reports or mapping were imported. The application source and POM match the original baseline.

The privacy scan examined 221 reachable Git blobs and 64480 payloads, including Git metadata, paths, release contents, nested JARs and source archives. It found zero matches for the original address, Windows account or targeted machine-path patterns after the package correction. Gitleaks passed. These results apply to the checked patterns and the specified package.

The reconstructed history omits all 27 historical image paths. The old slide deck, its notes and any embedded files are excluded in full. Fresh browser screenshots were used only for local verification and were kept out of Git and the release. This was an exclusion decision rather than a claim that every old screenshot or slide was visually cleared. Original evidence and mappings remain private. Historical reports describe historical checks, and the published evaluation script uses the reconstructed commits for frozen fixtures.

## Third-party redistribution

The package includes the canonical Apache-2.0 license for original code, upstream notices and the applicable dependency terms. Spring's patched ASM derives from 9.9.1, and CGLIB provenance is recorded at the shipped Spring Core 7.1.1 source and upstream 3.3 series. Jackson's tagged build pins FastDoubleParser 2.0.1. Jackson's exact distributed Schubfach source cites the upstream revision and a jsoniter-scala port, whose MIT notice is also included. The Logback EPL correspondence copy removes three upstream machine-path examples and points to the exact upstream archive with its digest. Jakarta Annotations source and its license are bundled. This is a package-level engineering review. Rights to license original material remain with the owner.

## Local checks

| Check | Observed outcome |
| --- | --- |
| Maven clean verification | 144 tests passed, zero failures, errors or skips |
| Production smoke of the exact packaged JAR | Passed, including disabled hosted AI, unresolved opening and recruiter evidence, and rate limiting |
| Native browser smoke | Passed |
| Frozen evaluations | V3, V4 and V5 completed with 15 passing gates and zero failing gates |
| Security | Sensitive files, production defaults, credential scan and runtime dependency checks passed |
| JAR and ZIP | Archive integrity and SHA-256 verification passed |

Both remote integrations remain disabled. The CI configuration retains verification and omits automatic evidence uploads. The owner subsequently reported a private GitHub push and successful Engineering verification workflow #1 on main at 049a843, with all nine milestone tags. See PUBLICATION-READINESS.md for the reported durations, checks and warning. The runtime image scan step passed. No vulnerability count was supplied. External-user validation, deployment verification, automated employer source approval and hosted AI approval remain pending. Public release requires a separate owner decision.

## Runnable artifacts

The release label is 0.1.0-rc.1-privacy.1. These filenames are relative to target/publication-release.

| Artifact | SHA-256 |
| --- | --- |
| careershield-ai-0.1.0-rc.1-privacy.1.jar | 35e47e8a414184f8ff61bf4165455c6c278abd196dda150bc3a8a7d504f642ca |
| careershield-ai-0.1.0-rc.1-privacy.1.zip | a9bf07a88922037b0205aeb0544423a942db38165f175c42006fda0ba8815eb7 |
