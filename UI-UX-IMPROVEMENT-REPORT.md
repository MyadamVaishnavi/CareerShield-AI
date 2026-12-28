# CareerShield AI · Improvement 03 UI/UX report

## Before and design decisions

The previous landing page used a tall headline and gave the intake form and examples similar visual weight. The report appeared below the form and placed limitations and verification status before suspicious indicators. UAT-008 showed the same excerpt twice under different sensitive-information findings. The refreshed page keeps the form and privacy guidance together and adds three short steps explaining how to use the result. The more compact headline, navy and blue palette, shield mark and shared card styles give the intake and report one visual identity. Inputs preserve native controls, labels, server validation and the existing character limits. JavaScript adds the character count, submission state and focus management.

After form submission, the report appears first. The summary distinguishes flagged findings, an assessed message with no indicators, and an unassessed message. It counts findings by severity, sorts the cards by severity, then presents actions, confirmed and unresolved information, official guidance and limitations. Individual cards link to numbered excerpts and rule-specific actions. The page-only presentation model displays identical excerpt text once and preserves the finding associations. REST still returns the full original evidence, including source and offsets.

## Screenshots

| Width | Before intake | After intake | After report |
| --- | --- | --- | --- |
| 360 px | [Mobile](evidence/ui-ux-03/before-landing-360.png) | [Mobile](evidence/ui-ux-03/landing-360.png) | [Mobile report](evidence/ui-ux-03/after-report-360.png) |
| 768 px | [Tablet](evidence/ui-ux-03/before-landing-768.png) | [Tablet](evidence/ui-ux-03/landing-768.png) | [Tablet report](evidence/ui-ux-03/after-report-768.png) |
| 1280 px | [Desktop](evidence/ui-ux-03/before-landing-1280.png) | [Desktop](evidence/ui-ux-03/landing-1280.png) | [Desktop report](evidence/ui-ux-03/after-report-1280.png) |

The report screenshots use UAT-008 for a direct comparison with the [previous desktop report](evidence/manual-uat-02/manual-uat-02-008.png).

## Files modified

- `home.html`, `home.css`, and `home.js` for the intake, shared styles, verification report and progressive enhancements.
- `HomeController.java` and `ReportPresentation.java` for the server-rendered view model.
- `ui-smoke.mjs` and `CareerShieldApplicationTest.java` for regression checks.
- UI/UX report, Test Report, Codex Evidence Pack and screenshot evidence.

## Verification results

- `mvnw.cmd --offline --batch-mode --no-transfer-progress clean verify` passed **144 tests**, with zero failures, errors or skips on Java 17. The initial run identified a startup assertion tied to the old headline. Updated it to assert the new headline and primary action.
- `node scripts/ui-smoke.mjs` passed all seven UAT cases and the legacy demo flows, including the fee-free interview and optional paid-service controls. Wire POST values matched native form inputs. Browser rulings matched REST IDs, severity, explanations, evidence text and next actions. Counts, sorting, metadata-only wording and shared-evidence links passed. Opening and recruiter authorization stayed unresolved.
- Edge layout checks passed at **360, 390, 768, 1024, 1280, 1440 and 1920 px** for intake and reports, with no horizontal page overflow or clipping in measured panels and evidence blocks. The independent `target/automation/ui03/independent.mjs` probe exercised the multi-finding report at all seven widths. Visual review found the offscreen skip link appearing in a full-page mobile capture. The final CSS clips it until focus. A new capture and keyboard check verified the correction.
- Keyboard tab order and visible focus, field labels, one landing H1, reduced-motion behavior and blank-form error rendering passed. Sample contrasts were **6.09:1** for intake copy, **7.58:1** for the primary button and **6.54:1** for the header link. The independent Edge accessibility-tree check found the expected headings, controls and rule-specific evidence/action links. The native form produced the same two findings and one shared excerpt with enhancement scripts blocked.
- `node scripts/release-smoke.mjs` passed in the production profile from a separate directory. Existing Maven tests passed for empty, invalid and oversized inputs, output escaping, consent and seeded-value redaction. The loopback fixture observed zero requests to the submitted destination, the browser requested only local resources, the production AI endpoint stayed disabled, and no seeded values appeared in the checked outputs or logs.
- `scripts/security-check.ps1` passed credentials, sensitive-file, production-default and runtime dependency checks. OSV returned HTTP 200 with zero matches across 46 runtime Maven coordinates. [Security result](evidence/ui-ux-03/security.json)
- `scripts/evaluate.mjs` replayed all five frozen evaluation sets. A comparison with the Improvement 02 outputs matched every case, category metric, dataset hash and acceptance gate. Exact label sets remained **71/72, 63/64, 64/64, 21/24 and 134/134**. Detection rules and the REST API were unchanged.

## Remaining limitations and Git references

Accessibility evidence covers automated and browser inspection, including Edge's accessibility tree. Testing with a screen reader, formal accessibility conformance and real-user evaluation remain open. Existing detection misses and public release gates remain documented. Hosted AI and automated employer verification remain disabled. No deployment or publication occurred.

Implementation commit: `56c5ba4` (`Redesign recruitment intake and evidence reports`). This report and screenshots are recorded in the following evidence commit. Commits `7ea8d64` and `94ce423`, milestone tags, frozen datasets and earlier reports remain preserved. The Stage 7 and Stage 8 archive checksums were rechecked. Exact visible Codex model and reasoning-effort settings were unavailable.
