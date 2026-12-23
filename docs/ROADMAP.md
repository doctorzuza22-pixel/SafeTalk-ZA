# SafeTalk ZA — Product Roadmap

**Product promise:** A safer South African support platform for people facing gender-based violence, abuse, bullying, harassment, discrimination and other safety concerns.

This roadmap records the agreed feature scope. Features are not considered production-ready until the security, safeguarding, partner-verification and operational acceptance criteria below are met.

## Development principles

- Safety before speed: never imply that an SOS, report, counselling session or shelter referral has been delivered unless the service confirms it.
- Privacy by default: collect the minimum data, explain every permission, and make sensitive sharing opt-in and revocable.
- Survivor-centred design: avoid victim-blaming, provide discreet exits where appropriate, and do not expose survivor identities.
- Offline-first guidance: emergency instructions and saved safety plans should remain readable without mobile data.
- Human oversight: AI is supportive navigation, not a counsellor, clinician, investigator or emergency dispatcher.
- South African first: verify local numbers, providers, legal guidance and language translations before release.

## Agreed feature scope

1. Smart SOS system
2. Safe Shelter Finder
3. Anonymous AI Support
4. Professional Counselling
5. My Evidence Locker
6. School Safety
7. SafeWord
8. Offline Mode
9. Legal Help
10. African Languages
11. NGO Portal
12. SafeTalk Kids

## Phased implementation

### Phase 1 — Immediate safety foundations (current)

- Emergency dialler shortcuts for 112, SAPS 10111 and GBV Command Centre 0800 428 428.
- Trusted-contact SMS draft: the user reviews and sends it manually; no background sending or location sharing.
- SafeWord guidance and a session-only prototype field. The code word is not persisted or transmitted in this preview.
- Offline safety guidance bundled in the app.
- Interactive, session-only safety checklist with seven prompts and completion progress; it does not save sensitive answers.
- Help screen now explains the planned counselling, legal-help, NGO, school-safety and SafeTalk Kids pathways without pretending those services are live.
- Language selector scaffold for English, isiZulu, isiXhosa, Sesotho, Setswana, Sepedi, isiNdebele, Afrikaans, siSwati, Tshivenda and Xitsonga. Translation must be reviewed by fluent speakers before being advertised as available.
- Build and test the Android app on real devices.
- Encrypted written Evidence Locker is implemented locally using Android Keystore and AES-GCM; device testing and optional biometric/PIN protection remain outstanding.
- SafeTalk ZA branded in-app logo and Android launcher icon are now included.

**Acceptance:** emergency actions clearly disclose what happens; no silent SMS, GPS or SOS; no sensitive values stored in plaintext; offline guidance opens in airplane mode.

### Phase 2 — Secure user-controlled safety tools

- Smart SOS setup with trusted-contact verification, explicit consent, cancellation and delivery status.
- Optional location sharing with a clear preview, time limit and stop control.
- SafeWord setup with secure local storage, user-controlled reset and clear guidance that it is not a substitute for emergency services.
- Offline safety plan, saved resources and emergency instructions.
- Quick exit and discreet notification settings, with a warning that device history and operating-system surfaces may remain visible.

**Acceptance:** threat modelling, permission review, misuse testing, encrypted storage, audit trail for consent and independent safety testing. SOS delivery must be tested with real networks and never be described as guaranteed.

### Phase 3 — Shelter and professional support network

- Safe Shelter Finder prototype: province selector, optional town/city field, national 24-hour shelter helpline call action and link to the National Shelter Movement's shelter list. The selected location stays on-screen only and is not transmitted.
- Next: onboard and verify individual providers, safe contact preferences, service areas, eligibility, accessibility and intake availability before displaying individual shelter profiles.
- Professional Counselling directory and appointment requests with credential checks and clear availability.
- NGO Portal for approved organisations to maintain their own verified services and referral status.
- Legal Help directory with reviewed South African legal information, protection-order guidance and referral pathways.

**Acceptance:** provider identity and credentials verified; service information has an owner and review date; no invented availability, shelter capacity or referral confirmation; secure role-based access and referral consent.

### Phase 4 — AI, evidence and reporting

- Anonymous AI Support for emotional support, practical options and signposting to human help.
- High-risk conversation handling that prioritises immediate human/emergency options without claiming the AI can assess danger reliably.
- My Evidence Locker with client-side encryption, user-controlled export and deletion, metadata warnings and safe backup choices.
- Secure incident reporting with clear consent, minimal data collection, safe follow-up preferences and trained human triage.

**Acceptance:** AI safety evaluation and escalation policy; no diagnosis or legal determinations; encryption and key-recovery design reviewed; data retention and deletion controls tested; trained moderators and incident response process in place.

### Phase 5 — School Safety and SafeTalk Kids

- School Safety reporting and resource pathways for learners, parents and educators.
- SafeTalk Kids with age-appropriate language, child safeguarding, carefully designed guardian/professional pathways and clear limits on confidentiality.
- Verified child-protection referral partners and mandatory safeguarding escalation procedures where legally required.

**Acceptance:** child-safeguarding specialist review, legal review, age-appropriate privacy notices, vetted staff access, reporting and escalation procedures, and testing with appropriate child-safety experts before any pilot.

### Phase 6 — African language and regional expansion

- Complete reviewed translations for all 11 South African official languages.
- Add further African languages only with qualified translators and local safeguarding review.
- Prepare country-specific emergency contacts, legal content, provider verification and privacy compliance before entering another country.

**Acceptance:** translation sign-off by fluent reviewers; country-by-country legal and partner checks; no reuse of South African emergency numbers or legal advice in other jurisdictions.

## Security and compliance gates

Before public launch, complete a POPIA assessment and privacy notice, data-protection impact assessment for sensitive/high-risk processing, threat model, encryption design, access-control review, incident response plan, retention/deletion schedule, secure backups, penetration testing and safeguarding policies. Obtain qualified South African legal advice on applicable duties, child protection, counselling practice and referral workflows.

## Current implementation status

| Area | Status |
|---|---|
| Android app UI | 0.3.1 visual polish in progress; purple brand, five-tab navigation, Material icons, scrollable home and Quick Exit |
| Emergency dialler shortcuts | Prototype present |
| Trusted-contact SMS | Manual SMS draft prototype; user must send |
| SafeWord | Guidance/session-only field; not stored |
| Offline safety guidance | Bundled guidance plus interactive session-only safety checklist |
| Language selector | Selection scaffold; translations not yet complete |
| Shelter directory | Referral-first finder prototype with national helpline and official shelter-list link; individual listings and availability not integrated |
| Live counselling | Not connected |
| AI support | Not connected |
| Evidence Locker | Encrypted written notes stored locally; photo evidence and biometric/PIN protection not yet implemented |
| School Safety | Roadmap and clearly labelled planned-service information card |
| SafeTalk Kids | Roadmap and clearly labelled planned-service information card |
| NGO Portal | Roadmap and clearly labelled planned-service information card |
| Secure backend and accounts | Firebase project setup and integration pending |

## Release rule

A visual screen is not the same as a working service. Do not label any feature live until its backend, provider, safeguarding, privacy and operational checks have passed.
