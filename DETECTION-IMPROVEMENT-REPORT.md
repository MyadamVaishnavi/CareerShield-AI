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
