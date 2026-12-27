# Open Questions

Questions about the specification that the specification does not answer yet. A question is `Resolved` only when
the answer is in the specification itself; **Resolved in** names where. Resolved and withdrawn questions stay as
history.

## OQ-001: Does the Assistant Supervisor have every Supervisor right, including Top-ups?

**Element:** Glossary: Supervisor  
**Raised by:** /requirements, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

The vision gives the Assistant Supervisor the same operational permissions including approvals, Corrections and Refunds, but sections 7 and 12 say "only the Supervisor" records Top-ups and Refunds.

**Answer:** The Assistant Supervisor has the same operational and financial permissions as the Primary Supervisor: recording and correcting Top-ups and Refunds, correcting Sales, deciding Approval Requests and every other operational Supervisor action. The Primary Supervisor remains the named final responsible person appointed by the Platform Host.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** Glossary: Assistant Supervisor, Glossary: Supervisor, FR-033  

## OQ-002: Over which period does a Purchase Limit count?

**Element:** FR-040  
**Raised by:** /requirements, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

The vision example ("no more than two bags of crisps") names no period. Readings: (a) per Bar Session; (b) per day; (c) per Activity.

**Answer:** Purchase Limits apply per Bar Session; a new Bar Session starts a new limit period. The maximum units in one Sale stays a separate concept. No Activity-level or daily limits.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** FR-040, FR-041, FR-042, Glossary: Purchase Limit, Glossary: Sale Quantity Maximum  

## OQ-003: What are the default and the allowed range of the Bar Session duration?

**Element:** FR-012  
**Raised by:** /requirements, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

The vision says a session usually lasts one to one and a half hours and is configurable per Activity.

**Answer:** The Supervisor configures the duration per Activity; the default is 90 minutes. No business-defined minimum or maximum. The duration determines when the Bar Session closes, when pending Approval Requests are rejected and when their Reservations are released.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** FR-012, FR-068, Glossary: Bar Session  

## OQ-004: When are Anonymisation warnings sent?

**Element:** FR-092  
**Raised by:** /requirements, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

The vision asks for timely warnings before Anonymisation but names no moment.

**Answer:** Warnings are sent only to the Primary Supervisor, 7 days and 2 days before the Anonymisation deadline. The Assistant Supervisor does not receive these general retention warnings.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** FR-092, FR-101  

## OQ-005: Which Age Bands and Minimum Group Size apply to retained trends?

**Element:** FR-096  
**Raised by:** /requirements, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

The vision asks for a minimum group-size threshold but names no number.

**Answer:** Non-overlapping Age Bands: 0 to under 3, 3 to under 6, 6 to under 9, 9 to under 12, 12 to under 16 (ages 12 through 15), 16 and older. Corrected on 2026-12-27 from an earlier split into 12 to under 15 and 15 to under 16. A trend is kept only when the Age Band contains at least 10 distinct Participants. No Participant-level sales history or group statistics are kept.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** FR-096, Glossary: Age Band  

## OQ-006: Who may cancel an Activity?

**Element:** FR-016  
**Raised by:** /requirements, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

The vision defines the status Cancelled but not who sets it.

**Answer:** Both the Platform Host and the Primary Supervisor may cancel an Activity. The cancellation records who performed it; retention is counted from the cancellation date.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** FR-016, FR-102, Glossary: Cancelled  

## OQ-007: Which availability target applies?

**Element:** NFR-005  
**Raised by:** /requirements, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

The vision states no availability figure.

**Answer:** No formal uptime or SLA percentage for the MVP.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** NFR-005  

## OQ-008: How many activities and Participants must be supported at the same time?

**Element:** NFR-004  
**Raised by:** /requirements, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

The vision states no volume figures.

**Answer:** Initial planning target, not a contractual limit: about 10 Active activities with up to about 250 Participants each. No Product-count target.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** NFR-004  

## OQ-009: How many interactions may a single-product Sale take?

**Element:** NFR-006  
**Raised by:** /requirements, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

The vision asks for a simple sales flow without a measurable threshold.

**Answer:** No strict maximum number of interactions; 4 interactions is a design target, not a hard limit.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** NFR-006  

## OQ-010: Which accessibility level applies?

**Element:** NFR-008  
**Raised by:** /requirements, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

The vision states no accessibility standard.

**Answer:** WCAG 2.1 AA is the quality and design target, not a formal certification; automated accessibility testing with axe-core.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** NFR-008  

## OQ-011: How fast must notification emails be sent?

**Element:** NFR-010  
**Raised by:** /requirements, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

The vision states no delivery time.

**Answer:** No strict delivery-time requirement; emails are sent as soon as reasonably possible and important actions are also available in the Notification Centre.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** NFR-010, FR-098  

## OQ-012: Which brute-force protection applies to sign-in?

**Element:** NFR-014  
**Raised by:** /requirements, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

The vision requires secure sign-in but no lockout rule.

**Answer:** Password sign-in has rate limiting, temporary blocking and monitoring; no exact attempt counts or timeouts are prescribed.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** NFR-014  

## OQ-013: How long may backups with personal data be kept?

**Element:** NFR-020  
**Raised by:** /requirements, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

Backups extend the life of personal data beyond Anonymisation; the vision does not mention them.

**Answer:** Backups follow the same privacy objectives as the live system and are kept as briefly as reasonably possible; no fixed period. A documented erasure process covers the live database, generated exports, archives and, where technically possible, backups, and describes how unchangeable backups are isolated, expire and are kept from reintroducing erased data on restore.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** NFR-020, NFR-024, FR-103, Glossary: Erasure Request  

## OQ-014: How long is the security audit log kept?

**Element:** NFR-021  
**Raised by:** /requirements, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

The vision allows minimum data for security and audit obligations but names no period.

**Answer:** Security audit logs are kept only as long as reasonably necessary for security, incident investigation and legal obligations; no fixed period.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** NFR-021, Glossary: Security Audit Log  

## OQ-015: Which currency do Wallets use?

**Element:** C-011  
**Raised by:** /requirements, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

The vision names Belgium as first market but no currency.

**Answer:** The MVP uses euro (EUR); other currencies may be considered later.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** C-011  

## OQ-016: In which languages are the UI, emails and Privacy Information offered?

**Element:** C-012  
**Raised by:** /requirements, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

The vision names Belgium as first market but no language. Readings: (a) Dutch and English; (b) Dutch only; (c) Dutch, French and English.

**Answer:** Dutch and English, for the user interface, emails and Privacy Information.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** C-012  

## OQ-017: Must personal data stay inside the European Economic Area?

**Element:** C-021  
**Raised by:** /requirements, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

The vision states privacy goals but no hosting location.

**Answer:** All personal data is stored and processed within the EEA: application, databases, backups and relevant external services where technically and contractually applicable.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** C-021  

## OQ-018: Which legal articles are the source of the retention constraints?

**Element:** C-017  
**Raised by:** /requirements, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

The vision states the privacy rules as product goals without naming a law; C-016 to C-020 cite GDPR articles chosen by /requirements.

**Answer:** No specific GDPR article numbers as authoritative requirements; the privacy behaviour is described in plain language and a legal review follows later.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** C-016, C-017, C-018, C-019, C-020, C-021  

## OQ-019: Which concurrency target applies to the MVP?

**Element:** NFR-003  
**Raised by:** /requirements, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

NFR-003 set a fixed target of 30 concurrent Staff Users, which no decision confirmed.

**Answer:** No fixed concurrency target for the MVP. The product supports a reasonable initial number of Staff Users without deliberately limiting normal use; capacity is measured and increased later based on real usage.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** NFR-003, NFR-001  

## OQ-020: Must Anonymisation complete within a fixed time?

**Element:** NFR-019  
**Raised by:** /requirements, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

NFR-019 required completion within 24 hours as a hard limit, which no decision confirmed.

**Answer:** No strict completion time. Anonymisation starts automatically and completes as soon as reasonably possible; completion within 24 hours is expected under normal circumstances. A failed or delayed run notifies the Platform Host.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** NFR-019  

## OQ-021: How long may print files and exports with Participant data stay on the server?

**Element:** NFR-023  
**Raised by:** /requirements, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

NFR-023 set 1 hour, which no decision confirmed.

**Answer:** At most one hour; they are deleted automatically afterwards and are never treated as permanent storage. This is a firm requirement.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** NFR-023  
