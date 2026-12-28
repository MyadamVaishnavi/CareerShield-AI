# Publication readiness

## Private GitHub verification

The project owner reported a successful manual push to the [private CareerShield-AI repository](https://github.com/MyadamVaishnavi/CareerShield-AI). The remote branch is main at 049a843, with 28 commits and all nine milestone tags. The results below are owner-confirmed. Codex did not independently authenticate to the private repository.

| Engineering verification workflow #1 | Owner-confirmed result |
| --- | --- |
| Workflow | Success in 3 minutes 28 seconds |
| Verify job | Success in 3 minutes 24 seconds |
| Container job | Success in 2 minutes 17 seconds |
| Candidate verification and packaging | Passed |
| ZIP and JAR checksum verification | Passed |
| Container build and smoke test | Passed |
| Runtime image scanning step | Passed |
| Node.js 20 deprecation | One non-blocking warning |

The image scanning step passed under the workflow's configuration. The scan report, scanner finding counts and image digest were not supplied. This record establishes no vulnerability count. CI validated its own candidate and checksums. The separately prepared local privacy candidate is the intended binary distribution and has its own checksums.

## Public source

The sanitized branch is the source candidate for owner review. Before changing visibility, confirm that the exact refs intended for disclosure remain privacy-cleared and that the GitHub repository has no private issues, attachments, artifacts or other material intended to stay private. Confirm redistribution rights for original source and any included documentation, datasets and other competition material. Keep the Apache-2.0 license, third-party inventory and Maven Wrapper NOTICE. The original-to-sanitized mapping, baseline media, raw logs and historical archives stay private. Public release requires a separate owner decision. [Apache License 2.0, section 4](https://www.apache.org/licenses/LICENSE-2.0)

## Public binaries

Use the checked 0.1.0-rc.1-privacy.1 JAR and ZIP with their SHA-256 sidecars, subject to the owner's binary release approval. Preserve the included project license, dependency license texts and attribution, source-availability instructions and corresponding EPL source. Keep the pinned Logback source link available and verify the download and digest at release time. Treat any replacement package as a new candidate with new checksums. If publishing a container image separately, review that image's component licenses, source obligations and actual scan findings for the exact image digest. [Eclipse Public License 2.0, section 3](https://www.eclipse.org/legal/epl-2.0/)

The bundled Logback source is identified as path-redacted. A local comparison of the JAR and ZIP confirmed that only two source files differ from the archived upstream source, with three path replacements and unchanged license and notice files. The included source-availability note gives the exact upstream tag and its matching SHA-256. The third-party review documents the applicable EPL option and the scope of the change. [Logback licensing](https://logback.qos.ch/license.html) · [Licensing and redistribution report](LICENSE-AND-REDISTRIBUTION-REPORT.md)

Deployment and external-user validation remain pending. Hosted AI and automated employer verification remain disabled. The Node.js warning is a CI maintenance item.

## Manual GitHub privacy review

The private Actions page was not accessible from this session. Local scans cover Git and the reviewed local distribution. Before switching visibility, use an authenticated browser to review the following:

1. In the repository, open **Actions → Engineering verification → run #1**. Confirm the run targets main at 049a843. Expand every step in **Verify** and **Container**, including setup, failures or warnings, package verification, container smoke, image scanning and post-job cleanup. Open each job's annotations and the run summary. If helpful, use **Download log archive** from the run menu and search the extracted logs locally.
2. Look for personal addresses, local usernames, absolute personal filesystem paths, contact details or raw recruitment input, credential values, sensitive environment or command output, and links to private files or infrastructure. Inspect **Artifacts**, linked reports and attachments, including images, archives and metadata. Keep any items with unresolved findings private. Preserve the redacted run number, tested commit, outcome and warning in the verification evidence.
3. Check repository description and About links, commit and tag views, releases and attachments, issues, pull requests, Discussions, wiki and any package or deployment links that exist. Review content before making it visible. Consult **Settings → General → Danger Zone → Change repository visibility** to review the effects. Leave visibility unchanged until the review passes and the owner approves.

The owner has confirmed rights to publish the original project code and the included competition evidence. The tested source remains the sanitized baseline. This local follow-up records the owner-confirmed CI outcome and privacy checklist. Binary release clearance and public visibility are separate decisions.
