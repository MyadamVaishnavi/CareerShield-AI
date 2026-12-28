# CareerShield AI · Revised user validation

## Status

Developer-led user acceptance testing and scenario-based usability evaluation are complete for this local round. The five-person external validation objective is deferred. The project developer is the only human user available. The five scenarios below are fictional test cases. They do not represent participants or participant feedback.

| Evidence type | What was observed |
| --- | --- |
| Developer-led UAT | The developer previously reported an unexpected no-indicators result on a fictional recruitment message. The complete original request was unavailable and the result could not be reproduced with the exact message. A metadata-only control exposed a separate wording defect that was fixed and retested. The developer reviewed the seven manual cases before Improvement 02 and approved Improvement 03 after functional verification and visual review. No additional human responses, times or ratings were collected for this report. |
| Automated usability checks | Native Edge submissions verified input values, report wording, rule IDs, evidence and actions, unresolved states, report focus, privacy guidance connected to the message field, and horizontal fit at the sampled widths. Improvement 03's existing keyboard, accessibility-tree and seven-width checks remain separate supporting evidence. |
| Fictional scenario evaluation | Codex used the tasks and perspectives below to inspect what the current UI communicates and what action it offers. Each result describes visible application behavior. No participant comprehension or satisfaction was measured. |

[Manual testing history and test evidence](TEST-REPORT.md) · [Improvement 03 visual review](UI-UX-IMPROVEMENT-REPORT.md)

## Fictional usability scenarios

Ran an isolated production-profile Java JAR on loopback and used a temporary Edge profile. Used the project smoke runner's setup and cleanup in a scoped diagnostic copy under ignored build output. The browser submitted the actual form and the check confirmed that the submitted values matched the fictional inputs. All five cases passed their task-specific assertions.

| Case and perspective | Intended task | Observed findings and next step |
| --- | --- | --- |
| F01 · Fresher · 360 px | Decide what to do about an INR 850 interview fee. | The report surfaced `PAY-001` and the fee excerpt. The action said to pause payment and verify through the employer's official careers channel. |
| S01 · Student · 390 px | Decide what to share when asked for Aadhaar and an OTP for an internship. | `DATA-001` and `DATA-002` appeared separately. The report warned against sharing passwords, OTPs or payment-card credentials and directed the reader to verify the employer and purpose before sharing documents. |
| P01 · Experienced professional · 1280 px | Assess a fee-free interview on a third-party video platform with an ordinary deadline. | No rule matched. The summary advised official verification before acting and the action section directed the reader to confirm the sender independently. |
| M01 · Job seeker receiving a purported official link · 768 px | Distinguish an alleged official portal from a reviewed employer channel. | `URL-003` cited the example hostname. The suspicious destination appeared as evidence rather than a report link. Employer guidance linked to Accenture's reviewed careers hostname. |
| M02 · Job seeker with only employer information · 360 px | Find out what was assessed without a message. | The report explicitly said no recruitment message was assessed and invited the reader to paste one. The no-indicators summary was absent. The report offered guided opening verification. |

Before each submission, privacy instructions were visible beneath the message box and connected to it by `aria-describedby`. They told the reader to remove names, phone numbers, ID numbers, passwords and payment details, and the input exposed its 8,000-character limit. All reports kept both the job opening and recruiter authorization unresolved. The assessed no-indicators control retained the verification caveat, and the metadata-only control did not imply that the message passed. The report focus moved to the result and there was no horizontal page overflow in the five sampled layouts.

The browser requested only local resources. The independent official links were inspected without opening them. Hosted AI and automated employer verification stayed disabled. The run completed and the isolated Edge profile was removed. The already-running user application was left alone. Actual browser observations were written to `target/automation/user-validation/observations.json`.

## Deferred external validation

Retain the original protocol for five consenting external India-based participants and its acceptance targets. At least four of five should distinguish opening publication from recruiter authorization. The median time to a correct official next step should be at least 30% lower than a comparable manual search while preserving accuracy. Use fictional material and disclose simulated official-match evidence. Collect actual comprehension, times, ease ratings and observations only when the sessions occur. [Original protocol](TEST-REPORT.md#user-acceptance-checklist--deferred-external-objective)

This round verifies that relevant cues and recommended actions are present and checks for misleading wording in the tested reports. It cannot establish whether independent users notice, understand or follow them. The developer already knows the product, and automated browser observations do not measure human reaction, task speed, assistive-technology experience or real-world detection accuracy. The five-person requirement remains open.
