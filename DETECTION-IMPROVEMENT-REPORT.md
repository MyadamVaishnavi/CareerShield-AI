# Detection Improvement 02

## Pre-change reproduction

Reproduced on the existing engine classes, the preserved Stage 8 executable, REST, and the native Edge form. The engine, REST and browser agreed on the rule IDs below. Opening and recruiter authorization remained unresolved. UAT-001 is the seventh case and is retained as a positive control. The intake source for cases without a specified source was selected for the fixture. UAT-008 reconstructs a sentence from the supplied field list. UAT-003 and UAT-009 preserve their supplied phrases in one message.

| Case | Expected | Before | Evidence and cause |
| --- | --- | --- | --- |
| 001 | PAY-001, PRESS-001, DATA-002 | All three | The required refundable fee, “today,” and the Aadhaar/bank request matched. The separate expiry clause did not provide urgency evidence. |
| 002 | PAY-002 | None | Premium placement membership for ₹4,999 followed by an exclusive recruiter-contact/interview benefit. The original pattern did not associate the cost and access restriction across these clauses. |
| 003 | PRESS-001 | None | The membership activation deadline threatens eligibility. The original rule expected a recognizable payment or sensitive-data directive in the same clause, and its time matcher lacked this spelled-out duration and expiry context. |
| 007 | URL-003 | None | Both submitted and extracted URLs parsed to accenture-careers.example.com. Domain matching expected complete reviewed labels in an unrelated hostname and ignored the “official recruitment portal” claim. |
| 008 | DATA-001, DATA-002 | DATA-001 | The single evidence clause included identity and banking requests as well as card details, password and OTP. The credential branch's else-if excluded the identity/banking finding. |
| 009 | CLAIM-001 | None | The unconditional contract, selection and offer clauses lacked the existing guarantee vocabulary. |
| 010 | No indicators | PAY-002 | “Candidates who do not purchase the package receive the same access to job opportunities” matched the purchase/access expression. The clause-level exclusions did not recognize negated purchase or equal access. |

The REST comparison and native browser received the same fixture contents. Inspection found that the form and JSON bindings pass the recruitment text and reviewed employer context to the service, the service maps the relevant categories, and the report renders the resulting IDs. The reproduced differences originate in the rule logic.

The separate V5 file contains 134 fictional cases, including paraphrases, ordinary controls and mixed messages. Freeze the labels before executing either build. These are synthetic checks rather than a field-accuracy estimate.

## Rule changes and final manual checks

- Payment detection distinguishes a fee tied to an individual recruitment step from paid access to opportunities. The access rule looks for a commercial term and a restriction on a recruitment benefit. It can carry a paid offer into the next clause and preserves both pieces of evidence. Clause-scoped optional, equal-access and negation checks stop UAT-010 while retaining separate mandatory fees.
- Pressure detection recognizes numeric and common spelled-out durations in minutes, hours and days. It requires a timed or threatened demand, a time qualification with threatened loss or scarcity, or discouragement of independent verification. The two-hour offer expiry now supplies supporting urgency evidence.
- Host rules compare normalized hostname labels and use an explicit official-portal claim tied to the message link. They preserve spoofed-subdomain and user-info checks. Unknown vendor and third-party addresses remain unresolved absent stronger evidence. No submitted links were fetched.
- Credentials and identity/banking requests now produce distinct findings when both appear in one clause. Both display masked evidence. The credential next step explicitly warns against sharing passwords, OTPs or payment-card credentials.
- Promise detection recognizes unconditional contract, selection and placement wording. It checks for conditions and negation to preserve ordinary hiring notifications and conditional offers.
- The changes are in `MessageRules.java`, `HostRules.java` and `RiskRule.java`. The fixture, engine and MockMvc tests, browser smoke, and evaluator cover the updated behavior. Controller and rendering code were left intact.

All seven cases now match the expected IDs in the engine, REST and native browser form. Opening and recruiter authorization remained unresolved. [Baseline findings with evidence](evidence/manual-uat-02/baseline-findings.json)

[UAT-001](evidence/manual-uat-02/manual-uat-02-001.png) · [UAT-002](evidence/manual-uat-02/manual-uat-02-002.png) · [UAT-003](evidence/manual-uat-02/manual-uat-02-003.png) · [UAT-007](evidence/manual-uat-02/manual-uat-02-007.png) · [UAT-008](evidence/manual-uat-02/manual-uat-02-008.png) · [UAT-009](evidence/manual-uat-02/manual-uat-02-009.png) · [UAT-010](evidence/manual-uat-02/manual-uat-02-010.png)

## Frozen V5 comparison

The 134-case set was committed at `718b000` before either score. Both runs used the same expected labels. The exact label sets matched in 89/134 baseline and 134/134 improved cases. The passing V5 gate sample included 15 fee, 13 paid-access, 14 pressure, 13 promise, 12 employer-domain, 14 credential and 13 personal-data positives. Category counts overlap. Employer-domain scoring uses URL-003 specifically, while the older URL category includes other URL rules. Defined false reassurance was 0/134 in both runs. The same authored fictional sample covered both builds. These results do not estimate real-world accuracy. [Baseline output](evaluation/results/improvement02-baseline-improvement02-frozen-v5.tsv.json) · [Improved output](evaluation/results/improvement02-improved-improvement02-frozen-v5.tsv.json)

| Category | Build | TP | TN | FP | FN | Precision % | Recall % | F1 % | FPR % |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| fee | Baseline | 14 | 118 | 1 | 1 | 93.33 | 93.33 | 93.33 | 0.84 |
| fee | Improved | 15 | 119 | 0 | 0 | 100 | 100 | 100 | 0 |
| paid-access | Baseline | 4 | 120 | 1 | 9 | 80 | 30.77 | 44.44 | 0.83 |
| paid-access | Improved | 13 | 121 | 0 | 0 | 100 | 100 | 100 | 0 |
| pressure | Baseline | 2 | 120 | 0 | 12 | 100 | 14.29 | 25 | 0 |
| pressure | Improved | 14 | 120 | 0 | 0 | 100 | 100 | 100 | 0 |
| claim | Baseline | 3 | 121 | 0 | 10 | 100 | 23.08 | 37.5 | 0 |
| claim | Improved | 13 | 121 | 0 | 0 | 100 | 100 | 100 | 0 |
| url | Baseline | 3 | 122 | 0 | 9 | 100 | 25 | 40 | 0 |
| url | Improved | 12 | 122 | 0 | 0 | 100 | 100 | 100 | 0 |
| credentials | Baseline | 13 | 120 | 0 | 1 | 100 | 92.86 | 96.3 | 0 |
| credentials | Improved | 14 | 120 | 0 | 0 | 100 | 100 | 100 | 0 |
| personal | Baseline | 12 | 120 | 1 | 1 | 92.31 | 92.31 | 92.31 | 0.83 |
| personal | Improved | 13 | 121 | 0 | 0 | 100 | 100 | 100 | 0 |

### Historical replay changes

| Case | Baseline IDs | Improved IDs | Rule change |
| --- | --- | --- | --- |
| stage7-frozen-v4.tsv · S03 | PAY-001 | PAY-002 | Commercial gating and optional-service context, Direct-fee classification or payment directive |
| stage7-frozen-v4.tsv · S06 | — | PAY-002 | Commercial gating and optional-service context |
| stage7-frozen-v4.tsv · S09 | — | PRESS-001 | Deadline, threatened loss or scarcity context |
| stage7-frozen-v4.tsv · S18 | — | CLAIM-001 | Unconditional promise context |
| stage7-frozen-v4.tsv · S23 | PAY-001 | PAY-001, PRESS-001 | Deadline, threatened loss or scarcity context |

V1, V2 and V3 had unchanged finding IDs and exact scores of 71/72, 63/64 and 64/64. Historical V4 improved from 16/24 to 21/24. S03 now classifies the required job-access package as paid access instead of a direct fee. S06 recognizes the premium membership required to view jobs. S09 recognizes the spelled-out deadline and application cancellation. S18 recognizes an employment contract promised to everyone who signs up. S23 retains the interview fee and adds pressure from the spelled-out five-minute deadline and threatened slot loss.

V4 still misses S04, where “vacancy list” is the recruitment benefit, and the pressure component of S07 and S10. S07 links an amount-less immediate payment instruction to slot retention across clauses. S10 threatens reassignment of a role using wording outside the current loss pattern. V4 paid-access recall is 6/7 and pressure recall is 3/5. Wider language validation, longer context and broader Unicode confusable handling remain open. Unseen variations can behave differently from V5.

## Verification and references

- Initial Maven verification caught an access pattern that mislabeled an interview fee and an older masking assertion that assumed one category. Narrowed the paid-access condition and retained the masking assertion for both categories before evaluating the improved build on V5. Final `mvnw.cmd --offline --batch-mode --no-transfer-progress clean verify` passed **144 tests**, with no failures, errors or skips.
- `node scripts/ui-smoke.mjs` passed all seven corrected cases and the prior demo and accessibility checks, including 360, 768, 1280 and 1920 px. The browser requested only local application resources and the temporary profile was removed.
- `node scripts/release-smoke.mjs` passed. A supplemental run confirmed that the isolated application working directory stayed empty. No seeded values appeared in the checked response or captured logs. Maven loopback tests observed zero hits to submitted destinations. Consent and redaction fixtures used a mock transport, and the production AI endpoint stayed disabled. No hosted AI request occurred in these runs. The tests do not audit a hosted environment.
- `scripts/security-check.ps1` passed credential, sensitive-file and production-default checks. OSV returned HTTP 200 with zero advisory matches across 46 runtime coordinates. [Security result](evidence/manual-uat-02/security.json)
- `node scripts/evaluate.mjs` replayed V1 through V5 for both variants using a local harness pointed to each JAR. The archived Stage 7 JAR and ZIP and Stage 8 candidate ZIP matched their existing hashes.
- Implementation commit: `7ea8d64`. Baselines `62d8225` and `b6d4d2f`, previous tags, frozen labels and archived releases remain preserved. Exact visible Codex model and reasoning-effort settings were unavailable. Hosted AI and automated employer verification remain disabled.
