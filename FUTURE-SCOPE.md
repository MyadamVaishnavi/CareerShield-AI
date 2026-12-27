# CareerShield AI · Future scope

## Current MVP

CareerShield checks recruitment opportunities, corroborates an opening against official evidence where a supported source is authorized and available, and surfaces suspicious recruitment claims. It keeps opening evidence, recruiter authorization, and risk indicators independent. The current production configuration offers guided employer verification while automated source eligibility remains open. Local rules work independently of hosted AI.

The future product is a trusted recruitment ecosystem in which employers, recruiters, openings, and candidates can each present current evidence appropriate to their role. The current build does not implement marketplace registration, identity verification, authentication, job posting, or storage for that future platform.

## 1. Verified companies

- **Purpose and benefits.** Establish that an employer is a real legal entity and that its representative controls a company-authorized channel. Applicants gain an independent starting point and legitimate employers can distinguish themselves from impersonators.
- **Functionality.** Allow registration and publishing privileges only after an independent company review. Check approved registry data, domain ownership and a named authorized administrator. Record scope, jurisdiction, review date, expiry and revocation. Route exceptions to a human reviewer.
- **Dependencies and complexity.** High. Corporate and tax registry agreements, business identity checks, domain verification, employer account security, a reviewer console and appeals operations.
- **Privacy and security.** Minimize administrator documents, protect business contacts, require strong administrator authentication, audit privileges and expire access after material changes.
- **Limitations and priority.** Registry data vary by jurisdiction and may lag reorganizations. A verified company can still experience account compromise. **Priority: foundation for any employer publishing pilot.**

## 2. Verified recruiters

- **Purpose and benefits.** Confirm an individual's identity and their delegated authority to recruit for a company. Applicants can check whether a particular recruiter can represent the employer or requisition.
- **Functionality.** Combine consent-based identity verification with employer-backed delegation. Give agencies a separate, time-bounded mandate. Show the permitted scope and revocation date.
- **Dependencies and complexity.** High. Verified companies, identity proofing, roles and permissions, delegation records, employer confirmations and revocation workflows.
- **Privacy and security.** Avoid publishing identity documents, use role-based access and strong authentication, and remove authorization when employment or agency contracts change.
- **Limitations and priority.** Manual confirmation may be needed for vendors or confidential searches. A verified identity alone does not prove authority for a specific opening. **Priority: immediately after verified companies.**

## 3. Verified job openings

- **Purpose and benefits.** Give applicants a reliable source for an opening's employer, requisition and current publication state. Limit marketplace publishing to validated vacancies.
- **Functionality.** Validate each posting against permitted employer ATS evidence or documented employer attestation. Check who can publish, retain provenance, and expire or close stale listings. Provide reporting and corrections.
- **Dependencies and complexity.** High. Authorized employer feeds, employer and recruiter access controls, posting moderation, status monitoring and retention rules.
- **Privacy and security.** Store minimal posting evidence, isolate employer draft data, validate user-supplied text, audit changes and protect publishing permissions.
- **Limitations and priority.** An active listing cannot prove ongoing interviewing or hiring intent. Private and internal requisitions require a different evidence path. **Priority: before opening marketplace publishing.**

## 4. Verified experienced professionals

- **Purpose and benefits.** Help candidates reuse consented proof of identity and relevant experience, with fewer repeated document submissions.
- **Functionality.** Let candidates verify identity and selected employment credentials through authorized issuers or references, approve disclosure per recipient, and revoke sharing. Distinguish each credential's issuer, scope and date.
- **Dependencies and complexity.** Very high. Consent management, trusted identity providers, former-employer or credential issuer integrations, secure proof storage and dispute resolution.
- **Privacy and security.** Offer selective disclosure, document alternatives, retention limits and deletion. Encrypt confidential records and log access. Avoid revealing salary, unrelated employment history or government identifiers to employers.
- **Limitations and priority.** Employers may not respond, records may be incomplete, and informal work can lack conventional proof. Avoid excluding users solely because records are unavailable. **Priority: after employer and opening safeguards work.**

## 5. Verified students and freshers

- **Purpose and benefits.** Let students and recent graduates demonstrate relevant education without relying on employment history.
- **Functionality.** Verify identity and qualifications through educational issuers, supported digital credentials or documented manual review. Show the status and date for each item and support corrections.
- **Dependencies and complexity.** High. Institution integrations, consent tooling, document review, campus workflows and age-appropriate handling.
- **Privacy and security.** Protect transcripts, enrollment details and IDs. Use selective disclosure and account for minors where applicable. Retain verification outcomes with minimal underlying documents.
- **Limitations and priority.** Institution coverage is uneven. Verification must support alternative educational and training paths. **Priority: later candidate pilot, alongside experienced-professional verification.**

## 6. Cross-platform job verification

- **Purpose and benefits.** Help applicants corroborate a listing regardless of where they found it.
- **Functionality.** Expand verified source coverage to LinkedIn, Naukri, Indeed, other recruitment portals and official company careers sites through authorized APIs, feeds or documented partnerships. Reconcile job IDs, location, status and source freshness. Keep user-directed manual guidance available when a source cannot be integrated.
- **Dependencies and complexity.** High. Source agreements, documented reuse rights, integration adapters, access quotas, matching and monitoring for source changes.
- **Privacy and security.** Use approved destinations, request minimal metadata, respect retention and redistribution limits, and keep credentials separate from applicant data.
- **Limitations and priority.** Coverage depends on source permission and freshness. A reposted or similarly titled listing is insufficient to corroborate an exact opening. **Priority: near-term verification expansion after source permission.**

## 7. Trusted recruitment marketplace

- **Purpose and benefits.** Connect verified companies, authorized recruiters, validated openings and job seekers who can share verified credentials by consent. Reduce impersonation and repeated verification work across applications.
- **Functionality.** Enable reviewed employers to publish validated roles, let verified recruiters act within their mandate, and let applicants decide which credentials to disclose. Include trust indicators, abuse reporting and appeals.
- **Dependencies and complexity.** Very high. The preceding verification layers, secure accounts and authorization, reliable marketplace workflows, moderation, identity and privacy governance, and operational support.
- **Privacy and security.** Enforce least privilege, offer candidate-controlled visibility, protect communications and credentials, and audit privileged actions. Establish incident response, revocation, deletion and moderation procedures before launch.
- **Limitations and priority.** Verification decreases specific risks. It cannot guarantee fair hiring, recruiter conduct or any employment outcome. Adoption and ongoing human review affect quality. **Priority: last, after the individual verification layers are validated.**
