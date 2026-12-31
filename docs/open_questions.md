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

## OQ-022: Is an email address the only contact method of a public request, and is it verified?

**Element:** UC-001 BR-003  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

FR-001 asks for a contact method without naming it.

**Answer:** A public registration request requires an email address. The Requester must verify it through a single-use confirmation link before the request enters the Platform Host review queue.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-001 BR-003, FR-001, FR-104  

## OQ-023: May the Platform Host replace a Primary Supervisor, and what happens to the former one?

**Element:** UC-004 BR-003  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

The requirements appoint a Primary Supervisor but say nothing about a replacement.

**Answer:** The Platform Host may replace the Primary Supervisor. The former person loses that role. Remaining access is decided explicitly during replacement; they do not automatically remain a Member or lose all access.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-004 A2, UC-004 BR-003, FR-105  

## OQ-024: Does a changed Bar Session duration affect the Bar Session that is open?

**Element:** UC-005 BR-002  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

FR-012 makes the duration configurable without saying when a change applies.

**Answer:** A Bar Session keeps the duration configured when it started. A changed duration applies from the next Bar Session.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-005 BR-002  

## OQ-025: What happens when an Activity reaches its start date without a Primary Supervisor?

**Element:** UC-006 A1  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

FR-010 and FR-015 do not cover this case.

**Answer:** An Activity without a Primary Supervisor remains in Preparation on its start date. All Platform Hosts receive an action-required notification.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-006 A1  

## OQ-026: Which time zone defines the day boundary for dates?

**Element:** UC-006 BR-001  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

Activity dates have no time; the vision names Belgium as first market.

**Answer:** The MVP uses Europe/Brussels as the default Activity time zone. The time zone must remain configurable for future Activities.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-006 BR-001, C-022, Glossary: Activity  

## OQ-027: Which operations remain possible after cancellation?

**Element:** UC-007 BR-003  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

FR-016 and FR-102 do not say.

**Answer:** An Activity may only be Cancelled before it becomes Active. If it stops after starting, it receives the status Interrupted. In Interrupted, no new Sales, Top-ups or Approval Requests are allowed. Refunds and Corrections remain possible until Anonymisation.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-007 A1, UC-007 BR-002, UC-007 BR-004, FR-106, FR-107, Glossary: Interrupted  

## OQ-028: How does the product match an added Member to an existing User Account?

**Element:** UC-008 BR-003  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

FR-034 speaks of entering details without naming them.

**Answer:** The system must not reveal or automatically confirm whether a User Account exists. A pending Member assignment is linked to the entered email address and is claimed when the person signs in or completes the Invitation with that email.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-008 BR-003, UC-011 BR-004, FR-035, FR-036, Glossary: Pending Assignment  

## OQ-029: How long is an Invitation valid?

**Element:** UC-010 BR-001  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

No requirement names a validity.

**Answer:** Invitations are single-use and valid for 14 days.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-010 BR-001  

## OQ-030: How long is a password reset link valid?

**Element:** UC-012 BR-001  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

FR-023 asks for a single-use link without a validity.

**Answer:** Password reset links are single-use and valid for 60 minutes.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-012 BR-001  

## OQ-031: May the last Platform Host be disabled?

**Element:** UC-013 BR-002  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

Disabling every Platform Host would leave the platform without administration of accounts.

**Answer:** The last active Platform Host cannot be disabled or lose the role while no replacement exists.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-013 BR-002, UC-015 A3  

## OQ-032: Are activity roles restored with a User Account?

**Element:** UC-014 BR-001  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

FR-026 restores access without saying which.

**Answer:** Restoring a disabled User Account restores sign-in only. Activity roles and access must be granted again explicitly.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-014 BR-001  

## OQ-033: Which data of a User Account remains after disabling for inactivity?

**Element:** UC-018 BR-003  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

C-018 keeps only data needed for security, audit or legal obligations without naming it.

**Answer:** After inactivity disabling, the email address and name may remain, together with necessary Security Audit Log references. Unnecessary profile data is removed.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-018 BR-003, FR-032, Glossary: User Account; superseded by OQ-059, which removed inactivity disabling  

## OQ-034: May an Activity have more than one Assistant Supervisor?

**Element:** UC-019 BR-002  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

The vision speaks of appointing an Assistant Supervisor without a number.

**Answer:** An Activity may have multiple Assistant Supervisors.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-019 BR-002  

## OQ-035: May a Category or Product that appears in a Sale be removed?

**Element:** UC-021 BR-006  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

FR-038 and FR-039 allow removing without a condition; FR-045 keeps Sales history.

**Answer:** Categories and Products referenced by historical Sales are never physically deleted. They can only be marked inactive. Unreferenced Categories and Products may be removed.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-021 BR-006  

## OQ-036: When is an imported row a duplicate?

**Element:** UC-022 BR-003  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

FR-048 marks invalid rows without defining duplicates.

**Answer:** Exact duplicate import rows are detected and excluded by default. Possible duplicates are marked for Supervisor review. The system never silently merges Participants.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-022 BR-003, UC-023 BR-004, FR-048  

## OQ-037: May a Participant with financial entries be removed?

**Element:** UC-023 BR-003  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

No requirement covers removing a Participant.

**Answer:** A Participant may be removed after confirmation, but all personal and financial references must first be anonymised. No identifiable financial history may remain linked to that Participant.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-023 A3, UC-023 BR-003, FR-108  

## OQ-038: What happens to the Family Wallet balance when a Participant is unlinked?

**Element:** UC-024 BR-002  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

FR-055 allows unlinking without saying.

**Answer:** A Participant cannot be unlinked from a Family Wallet while it has a balance or financial transactions.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-024 BR-002, FR-055  

## OQ-039: May a Correction make the Available Balance negative?

**Element:** UC-026 BR-003  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

FR-057, FR-070 and FR-086 allow Corrections without a limit; FR-064 forbids a negative balance for Sales.

**Answer:** A Correction may result in a negative Wallet balance when required to reverse an earlier financial event. The Platform Host does not approve this. New Sales remain blocked while funds are insufficient.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-026 BR-003, UC-028 BR-005, NFR-018, Glossary: Available Balance  

## OQ-040: Do the units of an approved Exception count toward the Purchase Limit of the Bar Session?

**Element:** UC-028 BR-003  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

OQ-002 sets the period but not what counts.

**Answer:** An approved Exception does not count towards the normal Purchase Limit of the Bar Session.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-028 BR-003, UC-031 BR-004, FR-040, Glossary: Purchase Limit  

## OQ-041: Does an Approval Request start a Bar Session when none is open?

**Element:** UC-030 step 6  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

A blocked Product can be the only Product of a first Sale, and a request can be decided only during an open Bar Session.

**Answer:** Creating an Approval Request starts a Bar Session when none is open.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-030 step 6  

## OQ-042: Which decision applies when several Supervisors decide the same Approval Request?

**Element:** UC-031 BR-003  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

Primary and Assistant Supervisors receive the same notification.

**Answer:** The first successfully stored decision on an Approval Request applies. Later decisions are rejected.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-031 BR-003  

## OQ-043: Who may cancel a waiting Approval Request?

**Element:** UC-033 BR-001  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

FR-080 names the Member without saying whether only the creator.

**Answer:** The Member who created the Approval Request and any Supervisor of the Activity may cancel it while it is open.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-033 BR-001, FR-080  

## OQ-044: In which Activity statuses may a Refund be recorded, and up to which amount?

**Element:** UC-034 BR-002  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

FR-085 names neither.

**Answer:** Refunds may be recorded in Active, Completed, Cancelled and Interrupted Activities, up to the Available Balance.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-034 BR-001, UC-034 BR-002, FR-085  

## OQ-045: At which date is the age for the Age Band trends calculated?

**Element:** UC-037 BR-003  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

FR-096 defines the Age Bands but not the reference date.

**Answer:** Age for Age Band product trends is calculated on the date of each Sale.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-037 BR-003, FR-096, Glossary: Age Band  

## OQ-046: Are warnings sent again after an Extension?

**Element:** UC-039 BR-002  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

FR-092 names 7 and 2 days before the Anonymisation date.

**Answer:** After an Extension, only the warning 2 days before the new Anonymisation deadline is sent. No new 7-day warning is sent for the extension.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-039 BR-002, FR-092  

## OQ-047: How long is the confirmation link of a public request valid, and what happens to unconfirmed requests?

**Element:** UC-001 BR-003  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

OQ-022 requires a single-use confirmation link without a validity or a cleanup of unconfirmed requests.

**Answer:** A public Activity Registration confirmation link is single-use and valid for 7 days. An unconfirmed request is removed after the link expires.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-001 BR-003, UC-001 A3  

## OQ-048: From which date is the Retention Period of an Interrupted Activity counted?

**Element:** UC-007 BR-003  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

OQ-027 introduces Interrupted without a retention start; a Cancelled Activity counts from the cancellation date.

**Answer:** The Retention Period of an Interrupted Activity starts on the interruption date, just like for a Cancelled Activity.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-007 BR-003, UC-037 BR-001, FR-090, C-017  

## OQ-049: Who may interrupt an Active Activity?

**Element:** UC-007 BR-001  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

OQ-027 says who may cancel (OQ-006) but not who may interrupt.

**Answer:** The Platform Host and the Primary Supervisor may interrupt an Active Activity. Assistant Supervisors may not.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-007 BR-001, FR-106, FR-107  

## OQ-050: When is an import row a possible duplicate?

**Element:** UC-022 BR-003  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

OQ-036 defines the handling of exact and possible duplicates but not what makes a row a possible duplicate.

**Answer:** An exact match on first name, surname and date of birth is an exact duplicate and is excluded automatically from an import. A possible duplicate is detected when first name and surname match but the date of birth is different or missing; this check applies to file imports and manual Participant entry. Possible duplicates are marked for Supervisor review; different Participants are never merged.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-022 BR-003, UC-023 BR-004, UC-023 A7, UC-023 A8, FR-048, FR-050  

## OQ-051: May a Participant be removed while their Wallet has a balance or while they are linked to a used Family Wallet?

**Element:** UC-023 BR-003  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

OQ-037 allows removal after anonymising references; OQ-038 forbids unlinking from a used Family Wallet; neither says what happens to a remaining balance.

**Answer:** Family relationships and Family Wallet membership are separate concepts: Participants may be linked as family members without sharing a Family Wallet, and a Family Wallet exists only when money was brought for several family members. A Participant may be removed from a Family Wallet while at least one other Participant stays linked; the Family Wallet and its balance stay with them. Removing the last Participant is blocked while the Family Wallet has a balance or financial transactions. OQ-037 remains the general removal rule. This refines OQ-038.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-023 A2, UC-023 A5, UC-023 BR-005, UC-023 BR-006, UC-024 BR-002, UC-024 BR-003, FR-054, FR-055, FR-109, Glossary: Family, Glossary: Family Wallet  

## OQ-052: Is a Wallet with a negative balance an open closing task?

**Element:** UC-035 BR-001  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

OQ-039 allows a negative balance after a Correction; FR-087 lists only Wallets with a remaining balance.

**Answer:** A Wallet with a negative balance appears in a separate list of the closing overview with its negative amount clearly visible, for the Supervisor's review. It is never shown as a refund task.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-035 BR-002, FR-110  

## OQ-053: Is an exact duplicate refused in manual entry as well as in an import?

**Element:** UC-023 BR-004  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

Only the import rule was decided (OQ-050).

**Answer:** An exact duplicate Participant, identified by matching first name, surname and date of birth, is refused in both file import and manual entry. Possible duplicates are shown for Supervisor review; Participants are never silently merged.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-022 BR-003, UC-023 A7, UC-023 BR-004, FR-048, FR-050  

## OQ-054: May a Participant with a non-zero Individual Wallet balance be removed?

**Element:** UC-023 BR-003  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

OQ-037 allows removal after anonymising references but says nothing about a remaining balance.

**Answer:** No. A positive balance is refunded or otherwise resolved, a negative balance corrected or otherwise resolved, and pending financial operations resolved first. Then the Participant may be removed with personal and financial references anonymised. No money is silently moved into Activity totals.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-023 A3, UC-023 A6, UC-023 BR-003, FR-108  

## OQ-055: Must Participants sharing a Family Wallet be linked as Family members?

**Element:** UC-024 BR-003  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

OQ-051 made Family relationships and Family Wallets separate concepts.

**Answer:** Yes. A Family Wallet may only be created for Participants linked as Family members. Not every Family uses a Family Wallet, but a Family Wallet requires the Family relationship first.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-024 step 4, UC-024 A2, UC-024 BR-003, UC-023 BR-005, FR-054, Glossary: Family Wallet  

## OQ-056: Which name fits UC-007 now that it covers cancelling and interrupting?

**Element:** UC-007  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

UC-007 was named Cancel Activity but also interrupts Active activities (OQ-027).

**Answer:** Manage Activity Termination: cancelling an Activity before it becomes Active, and interrupting it after it has started.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-007  

## OQ-057: Which wording replaces 'members of one household'?

**Element:** Glossary: Family  
**Raised by:** /use-case-spec, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

The vision used 'household', which the glossary avoided.

**Answer:** Participants linked as Family members; 'household' is not used in the product terminology or the glossary.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** Glossary: Family  

## OQ-058: May an Activity be without a Primary Supervisor?

**Element:** Glossary: Primary Supervisor  
**Raised by:** /spec-review, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

Disabling or removing the Primary Supervisor could leave an Activity without one.

**Answer:** An Active Activity may never exist without a Primary Supervisor; a Preparation Activity may temporarily have none. The Platform Host appoints a replacement before disabling, removing or replacing the Primary Supervisor of an Active Activity.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** Glossary: Primary Supervisor, UC-004 BR-001, UC-013 BR-003, UC-015 A1, UC-042 A1, UC-039 A1; extended to Completed and Interrupted activities by OQ-068  

## OQ-059: Are inactive User Accounts disabled automatically?

**Element:** FR-031  
**Raised by:** /spec-review, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

Automatic inactivity disabling conflicted with keeping the last Platform Host and with account emails.

**Answer:** Automatic inactivity disabling and the inactivity retention flows are removed. A Staff User may delete their own User Account; personal data and Activity access are removed while necessary anonymised audit records may remain.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** FR-031 (Rejected), FR-032 (Rejected), FR-111, C-018, UC-017 (Obsolete), UC-018 (Obsolete), UC-042  

## OQ-060: What happens when a role is assigned to a disabled User Account?

**Element:** UC-008 A3  
**Raised by:** /spec-review, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

Assigning a role to a disabled or invited account could create a second User Account.

**Answer:** No second User Account is created for an email address. A disabled User Account gets a Pending Assignment, every Platform Host is notified and no email is sent while it is disabled; restoring it sends the held Invitation or access notification. Sign-in methods stay stored but disabled. Invitations can be resent by the Supervisor or the Platform Host.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** FR-112, FR-113, FR-114, UC-004 A2, UC-004 A3, UC-008 BR-004, UC-013 BR-001, UC-014 BR-002, UC-043  

## OQ-061: May financial entries change when a Participant is removed or erased?

**Element:** NFR-017  
**Raised by:** /spec-review, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

Removing a Participant and processing an erasure changed financial records before Anonymisation.

**Answer:** Financial records remain available for totals and audit; only the Participant link may be anonymised or removed for erasure.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** NFR-017, UC-023 BR-003, UC-041  

## OQ-062: How are Refunds and split Sales corrected?

**Element:** UC-026 BR-002  
**Raised by:** /spec-review, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

A Refund correction by amount and a correction of a Sale paid from two Wallets were ambiguous.

**Answer:** Refunds cannot be edited to change their amount; they can only be fully reversed through a separate reversing entry. Split Sales are corrected by reversing the original wallet allocations exactly. Purchase Limits use corrected quantities.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** FR-086, UC-026 BR-002, UC-026 BR-005, UC-028 BR-003, UC-034 BR-004  

## OQ-063: When does a Bar Session start, and what blocks a negative Wallet?

**Element:** UC-028 BR-005  
**Raised by:** /spec-review, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

An Approval Request could start a Bar Session without a Sale, and a negative Individual Wallet could still pay through a Family Wallet.

**Answer:** A Bar Session starts with the first Sale or the first Approval Request. A negative Individual Wallet blocks new Sales and Approval Requests, including Family Wallet use.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** FR-067, FR-068, Glossary: Bar Session, Glossary: Available Balance, UC-028 BR-005, UC-029 BR-001, UC-030 BR-007  

## OQ-064: Who is the recorder of a Sale from an approved Approval Request?

**Element:** UC-031 BR-005  
**Raised by:** /spec-review, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

FR-069 requires the Staff User who recorded a Sale.

**Answer:** The Member who created the Approval Request is stored as recorder of the Sale; the approving Supervisor is stored separately as decision-maker.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** FR-069, UC-031 BR-005  

## OQ-065: What does Anonymisation remove, and how is a failed run retried?

**Element:** UC-037 BR-006  
**Raised by:** /spec-review, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

Top-ups and Refunds were missing from the removal, and a retry after a partial removal could recalculate the totals from incomplete data.

**Answer:** All Participant-level financial history is removed: Top-ups, Sales, Refunds, Reservations, Approval Requests, Exceptions, Corrections and Wallet links. Anonymisation is atomic or safely resumable and idempotent, with aggregates stored before personal data is removed. A failed Anonymisation cannot be extended after the deadline.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** FR-097, NFR-019, UC-037 BR-006, UC-037 BR-007, UC-038 BR-002  

## OQ-066: Which Wallet gets the money back when one line of a split Sale is reduced?

**Element:** UC-026 BR-005  
**Raised by:** /spec-review, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

Cancelling a split Sale returns each Wallet its own amount. For a reduction of part of a split Sale, the documents did not say whether the money goes back first to the Individual Wallet, first to the Family Wallet or in proportion to the amounts paid.

**Answer:** A partial reduction returns the money to the Family Wallet first, because the original payment used the Individual Wallet first and the Family Wallet second. A full cancellation reverses both original wallet allocations exactly.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-026 BR-005, FR-070, Glossary: Correction  

## OQ-067: Who receives the retention warning of a Cancelled Activity without a Primary Supervisor?

**Element:** UC-039 A1  
**Raised by:** /spec-review, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

Retention warnings go to the Primary Supervisor only, but an Activity Cancelled from Preparation may have none.

**Answer:** A Cancelled Activity from Preparation may have no Primary Supervisor; all Platform Hosts then receive the retention warnings before automatic Anonymisation.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-039 A1, UC-039 BR-001, FR-092, FR-101  

## OQ-068: Must an Activity keep its Primary Supervisor after it was Active?

**Element:** UC-004 BR-001  
**Raised by:** /spec-review, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

OQ-058 protected only Active activities; a Completed or Interrupted Activity could lose its Primary Supervisor before Anonymisation.

**Answer:** Active, Completed and Interrupted activities retain a Primary Supervisor until Anonymisation. The Platform Host appoints a replacement before the current Primary Supervisor can lose the role or access. A Cancelled Activity from Preparation may remain without a Primary Supervisor; its retention warnings go to all Platform Hosts.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** FR-115, Glossary: Primary Supervisor, UC-004 BR-001, UC-006 BR-004, UC-007 BR-005, UC-013 BR-003, UC-015 A1, UC-042 A1, UC-039 BR-001  

## OQ-069: What does delivering an Invitation again mean?

**Element:** UC-004 A2  
**Raised by:** /spec-review, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

'Delivers the Invitation again' could mean the original, possibly expired link.

**Answer:** A new single-use Invitation link valid for 14 days is created, the previous link becomes invalid immediately, and an expired or used link is never reused.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-004 A2, UC-008 A2, UC-043 BR-002, FR-112, Glossary: Invitation  

## OQ-070: Does disabling a User Account remove its roles, and is a reason recorded?

**Element:** UC-013 BR-004  
**Raised by:** /spec-review, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

UC-014 assumed removed roles and showed a reason that UC-013 never recorded.

**Answer:** Disabling removes all Activity roles and access, recorded in the Security Audit Log. A manual disabling needs a mandatory reason from the Platform Host; automatic security disabling was later excluded by OQ-076. The reason is available to the user where appropriate and stays in the Security Audit Log under its rules. Restoring restores sign-in methods only.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-013 BR-004, UC-013 BR-005, UC-014 step 2, FR-025, NFR-021  

## OQ-071: Which corrected values does a Correction refuse?

**Element:** UC-026 BR-006  
**Raised by:** /spec-review, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

Step 4 checked only the explanation.

**Answer:** A Correction that increases a Sale line, an invalid monetary amount or an amount with more than 2 decimals is refused; a negative balance is allowed only when an earlier financial entry is reversed.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-026 A4, UC-026 A5, UC-026 BR-006  

## OQ-072: Does one failed Activity stop the warning run?

**Element:** UC-039 A2  
**Raised by:** /spec-review, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

A1 ended the use case for one Activity.

**Answer:** Every selected Activity is processed; a failed Activity creates a technical notification and stays eligible for a later run.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-039 A1, UC-039 A2, FR-100  

## OQ-073: Which rules apply when a person's data is erased?

**Element:** UC-041 BR-003  
**Raised by:** /spec-review, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

Erasing a Participant or a User Account bypassed the removal and deletion protections.

**Answer:** Erasing a Participant reuses the Participant-removal rules: no non-zero balance, Reservation, open Approval Request or other unresolved financial operation; a positive balance is refunded or resolved, a negative one corrected first. Erasing a User Account respects the deletion protections for the Primary Supervisor and the last Platform Host.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-041 A3, UC-041 A4, UC-041 BR-003  

## OQ-074: Which use case removes expired unconfirmed requests?

**Element:** UC-001 BR-003  
**Raised by:** /spec-review, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

No step removed a request whose confirmation link was never opened.

**Answer:** A separate Scheduler use case removes unconfirmed public requests once their 7-day link has expired; confirmed and reviewed requests are never removed, and no Participant data is recorded.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-044, FR-116, UC-001 BR-003  

## OQ-075: What happens to an Activity that never became Active?

**Element:** UC-006 A2  
**Raised by:** /spec-review, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

An Activity without a Primary Supervisor stayed in Preparation indefinitely and was never anonymised.

**Answer:** An Activity that never becomes Active and reaches its planned end date is set to Cancelled automatically; its Retention Period starts at the planned end date. No separate status is introduced.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-006 A2, UC-006 BR-005, UC-037 BR-001, FR-117, C-017, Glossary: Cancelled  

## OQ-076: May the platform disable a User Account automatically for security reasons?

**Element:** UC-013 BR-004  
**Raised by:** /spec-review, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

OQ-070 mentioned a technical reason code for automatic disabling, but no flow disabled automatically.

**Answer:** Never. Repeated failed or suspicious sign-ins lead only to rate limiting, temporary blocking and monitoring. Only a Platform Host disables a User Account, always with a reason.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-013 BR-004, UC-011 BR-002, NFR-014  

## OQ-077: What does an inactive Category mean at the bar?

**Element:** UC-021 BR-007  
**Raised by:** /spec-review, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

A Category had an inactive status without a defined effect on its Products.

**Answer:** No Product of an inactive Category can be sold, even when the Product itself is active.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** FR-118, Glossary: Category, UC-021 BR-007, UC-028 BR-010, UC-031 A4  

## OQ-078: Who receives the Extension confirmation?

**Element:** UC-038 BR-004  
**Raised by:** /spec-review, 2026-12-27  
**Blocking:** No  
**Status:** Resolved  

FR-101 sends general Activity emails to the Primary Supervisor only.

**Answer:** The Supervisor who used the Extension, the Primary Supervisor when an Assistant Supervisor used it, and every Platform Host. This is an explicit exception to FR-101.  
**Answered by:** Maarten Casteels, 2026-12-27  
**Resolved in:** UC-038 BR-004, FR-093, FR-094, FR-101  

## OQ-079: What happens to an existing role when its User Account is appointed Primary Supervisor?

**Element:** UC-004 A6  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

A User Account holds one role per Activity, but appointing a Member or Assistant Supervisor of the same Activity as Primary Supervisor had no flow.

**Answer:** The existing Member or Assistant Supervisor role is replaced by the Primary Supervisor role, the old role is removed, and the role change is recorded in the Security Audit Log; an Activity keeps at most one Primary Supervisor.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-004 A6, UC-004 BR-005, Entity: ACTIVITY_ROLE  

## OQ-080: What happens to free text linked to a removed or erased Participant?

**Element:** UC-023 A3  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

Removing a Participant anonymised only the links, while notes, explanations and a Family Wallet name could still name the Participant.

**Answer:** Free-text notes and explanations linked to the Participant are removed or anonymised: Top-up and Refund notes, Correction explanations, Approval Request explanations and the relevant Family Wallet names. Amounts, Products and dates stay, all identifiable Participant links are removed, and the financial totals are kept.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-023 A3, UC-023 BR-003, UC-041 step 5, NFR-017, Entity: PARTICIPANT  

## OQ-081: What happens to an existing Pending Assignment when its email address is appointed Primary Supervisor?

**Element:** UC-004 A7  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

An email address has at most one Pending Assignment per Activity, but no flow covered an appointment while one was unclaimed.

**Answer:** The existing Pending Assignment is promoted to Primary Supervisor and no second one is created; every earlier Invitation link is made invalid, a new Invitation for the Primary Supervisor role is sent, the change is recorded in the Security Audit Log, and an Activity keeps at most one Primary Supervisor.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-004 A7, UC-004 BR-006, UC-008 BR-003, UC-010 step 6, FR-009, Glossary: Pending Assignment, Entity: PENDING_ASSIGNMENT; refined by OQ-092 for an active User Account  

## OQ-082: What happens to Family Wallet notes that name a removed or erased Participant?

**Element:** UC-023 A3  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

Only notes on the Individual Wallet were covered; a Family Wallet note could still name the removed Participant.

**Answer:** Family Wallet notes that identify the Participant are anonymised or replaced by a neutral text, as are Top-up and Refund notes, Correction explanations and Approval Request explanations or reasons linked to the Participant. Amounts, dates, Products and the Family Wallet balance stay unchanged, and notes or data of other Participants are not removed.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-023 A3, UC-023 BR-003, UC-024 BR-002, UC-041 step 5, NFR-017, Entity: WALLET; refined by OQ-093, which replaces a Family Wallet note only after confirmation  

## OQ-083: Do Sales of a removed Participant count in the Age Band trends and the Minimum Group Size?

**Element:** Entity: AGE_BAND_TREND  
**Raised by:** /entity-model, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

Sales of a removed Participant keep the age without a link to the Participant; the specification does not say whether they count toward the Age Band trends, nor how their distinct Participants count toward the Minimum Group Size.

**Answer:** Yes for the trends, no for the Minimum Group Size: Sales of a removed Participant count in the Age Band trend figures, but the removed Participant does not count as a distinct Participant toward the Minimum Group Size, so a band that is too small is dropped sooner, never kept wrongly.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** Entity: AGE_BAND_TREND

## OQ-084: How long are the contact details of a decided Activity Registration Request kept?

**Element:** Entity: ACTIVITY_REGISTRATION_REQUEST  
**Raised by:** /entity-model, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

No retention is defined for the contact email address and proposed Supervisor name of a confirmed, approved or rejected request, and UC-041 does not cover a Requester without a User Account.

**Answer:** The contact email address and the proposed Supervisor name of an approved or rejected request are kept 12 months after the decision and then removed; the activity name, the dates and the decision remain.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** Entity: ACTIVITY_REGISTRATION_REQUEST, UC-036 BR-003

## OQ-085: How long is the Security Audit Log kept?

**Element:** NFR-021  
**Raised by:** /entity-model, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

NFR-021 requires a documented retention period but sets no length.

**Answer:** Entries of the Security Audit Log are kept 12 months; older entries are removed every day.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** NFR-021, UC-036 BR-003

## OQ-086: Can a Top-up be corrected more than once?

**Element:** Entity: CORRECTION  
**Raised by:** /entity-model, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

Whether a Top-up can be corrected more than once, and whether a corrected amount then relates to the original or to the last corrected amount, is not specified.

**Answer:** Yes: a Top-up can be corrected more than once, and each Correction states the new amount compared to the amount after the previous Correction, so the history shows every step.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** Entity: CORRECTION

## OQ-087: Can one Family have more than one Family Wallet?

**Element:** Entity: WALLET  
**Raised by:** /entity-model, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

A Participant is linked to at most one Family Wallet, but whether one Family may have several Family Wallets is not specified.

**Answer:** No: a Family has at most one Family Wallet, which every Participant of the Family can use.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** Entity: WALLET.family_id

## OQ-088: Does a Family with a single Participant remain?

**Element:** Entity: FAMILY  
**Raised by:** /entity-model, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

Whether a Family left with one Participant after a removal or unlinking stays a Family is not specified.

**Answer:** No, it dissolves: when a Family is left with one Participant, the Family and its Family Wallet end, and the balance and history of the Family Wallet move to that Participant's Individual Wallet. UC-024 BR-001, UC-023 and the entity model change accordingly.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** UC-024 BR-001, UC-024 BR-002, UC-024 BR-006, UC-023 A2, UC-023 A3, UC-023 A5, UC-023 A14, UC-023 A15, UC-023 BR-005, UC-023 BR-006, UC-023 BR-008, Entity: FAMILY, Entity: WALLET, Entity: FAMILY_WALLET_MEMBERSHIP, Entity: FAMILY_WALLET_TRANSFER, Glossary: Family, Glossary: Family Wallet, Glossary: Family Wallet Transfer

## OQ-089: What happens to the catalogue, roles and Pending Assignments at Anonymisation?

**Element:** UC-037 step 3  
**Raised by:** /entity-model, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

FR-097 lists what Anonymisation removes; Categories, Products, Activity roles and Pending Assignments are not listed and are kept.

**Answer:** Categories, Products and Activity roles are kept, because they hold no Participant data and the closed Activity's history needs them; Pending Assignments that were never claimed are deleted at Anonymisation, because they hold an email address.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** UC-037 step 3

## OQ-090: Who grants the Platform Host role?

**Element:** Entity: USER_ACCOUNT.platform_host  
**Raised by:** /entity-model, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

No use case grants the Platform Host role; only removing it is specified (UC-015).

**Answer:** A Platform Host grants it: a new use case lets a Platform Host give the Platform Host role to an active or invited User Account, recorded in the Security Audit Log and announced to the person by email; a password without a Second Factor must get one at the next sign-in. The Platform Bootstrap (UC-000) stays the way to the first Platform Host.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** UC-049

## OQ-091: What happens when a Primary Supervisor is appointed for another email address while one is pending?

**Element:** UC-004 A4  
**Raised by:** /entity-model, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

A Pending Assignment as Primary Supervisor can exist for one email address while the Platform Host appoints a different email address; whether the new appointment withdraws the unclaimed one is not specified, and two claims could conflict with UC-004 BR-001.

**Answer:** The latest appointment counts: appointing a Primary Supervisor withdraws every unclaimed Pending Assignment as Primary Supervisor of the Activity for another email address. A later claim of the withdrawn one therefore never replaces the Primary Supervisor without a choice of the remaining access (BR-003).  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-004 BR-006

## OQ-092: What happens when an active User Account with an unclaimed Pending Assignment is appointed Primary Supervisor?

**Element:** UC-004 A8  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

UC-004 A7 covered invited and disabled User Accounts only; an active User Account can still hold an unclaimed Pending Assignment from UC-008.

**Answer:** The Primary Supervisor role is assigned at once, replacing the Pending Assignment and any previous Activity role; no second User Account, Pending Assignment or Invitation is created; the person receives an in-app notification and an email; the role change is recorded in the Security Audit Log; and an Activity keeps at most one Primary Supervisor.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-004 A8, UC-004 BR-006, UC-008 BR-003, UC-010 BR-003, UC-011 BR-003, FR-009, Glossary: Pending Assignment, Entity: PENDING_ASSIGNMENT  

## OQ-093: How is decided that a Family Wallet note refers to a removed or erased Participant?

**Element:** UC-023 BR-008  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

The specification replaced Family Wallet notes that name the Participant without saying who or what decides that a note does.

**Answer:** System suggests possible matches using the Participant's first name or surname; the match is a suggestion only, never proof. The Supervisor confirms which notes refer to the Participant, only confirmed notes are replaced by a neutral text, and no note is changed without confirmation. Unrelated notes, amounts, dates and Products stay unchanged.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-023 A3, UC-023 BR-008, UC-024 BR-002, UC-041 step 3, NFR-017, Glossary: Possible Note Match, Entity: CORRECTION  

## OQ-094: How does the automatic Family Wallet note matching work?

**Element:** UC-023 BR-008  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

"Contains the first name or surname" did not say whether case, accents and parts of words count, so two implementations would suggest different notes.

**Answer:** Matching ignores upper and lower case and accents and matches whole words only, never a substring: "Jan" matches "Jan is mentioned" but not "January". A match is only a suggestion; the Supervisor confirms during a Participant removal and the Platform Host during an erasure, and only confirmed matches are replaced by a neutral text.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-023 BR-008, UC-041 step 3, NFR-017, Glossary: Possible Note Match, Entity: CORRECTION  

## OQ-095: Which notifications does a Platform Host see outside the Selected Activity?

**Element:** UC-040 step 2  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

Notifications were limited to the Selected Activity, while a Platform Host cannot select an Activity without an Activity role, which hid action-required notifications.

**Answer:** Platform Host notifications are platform-level and not limited by the Selected Activity. Without an Activity role, the Platform Host may open them and sees only the Activity name, notification type, deadline, retention status, Extensions used and the required platform-level action; never Participant data, Wallets, Sales or other operational details. The Platform Host can acknowledge or handle the notification but cannot use Supervisor-only operations without the Activity role.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-040 step 2, UC-040 A3, UC-040 BR-003, FR-030, NFR-015, Glossary: Platform-Level Notification, Entity: NOTIFICATION; refined by OQ-096 and OQ-097  

## OQ-096: Is the Notification Centre limited to the Selected Activity?

**Element:** UC-040 step 2  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

Notifications were listed for the Selected Activity only, so a removed Member, a Requester with a rejected request and a Staff User without any Activity never saw theirs.

**Answer:** The Notification Centre is account-wide. A Staff User sees the notifications of their account without a Selected Activity, after losing access to the Activity, after their role was removed and for a rejected Activity Registration Request. A notification may contain Activity context, but opening it never grants access to operational Activity data; without an Activity role it can be read and acknowledged only. Platform-Level Notifications stay visible to Platform Hosts whatever the Selected Activity.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-040 step 2, UC-040 A1, UC-040 BR-003, UC-011 A6, UC-016 BR-002, UC-020 step 4, FR-030, FR-098, NFR-009, NFR-015, Glossary: Notification Centre, Entity: NOTIFICATION; refined by OQ-099 for removed roles; its Notification Centre part moved to UC-040 A7 by OQ-222  

## OQ-097: Which metadata may a Platform-Level Notification show?

**Element:** UC-040 BR-004  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

The allowed metadata left out the email address and person that UC-008 A3, UC-008 A4 and UC-043 A2 name, so a Platform Host could not tell which account to restore.

**Answer:** A Platform Host may see the staff-account and Activity metadata needed for platform administration: the involved Staff User's name, the email address when needed to restore a disabled account, the involved Activity names, what happened, deadlines and required platform-level actions; never Participant data, Wallets, Sales or other operational details without an Activity role. The action is either performable by the Platform Host or acknowledgement-only when the Platform Host cannot perform the Activity operation.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-040 A3, UC-040 BR-004, UC-008 A3, UC-008 A4, UC-039 A1, NFR-015, Glossary: Platform-Level Notification, Entity: NOTIFICATION  

## OQ-098: What happens when an actionable notification of another Activity is opened?

**Element:** UC-040 step 4  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

With an account-wide Notification Centre, a Staff User could open an actionable notification of Activity B while Activity A is selected, and acknowledgement-only notifications had no place in the notification model.

**Answer:** The Selected Activity switches to Activity B before the task is shown or performed, Activity-B operational data is shown only then, and the action is allowed only with the required role in Activity B; the notification is handled by the existing rules. Without a suitable role, the notification is acknowledgement-only and does not switch the Activity. action_required is true for notifications that require a permitted action and false for acknowledgement-only ones; technical notifications follow whether the recipient can perform a meaningful action, and failed or delayed Anonymisation notifications state whether acknowledgement or action is required.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-040 step 4, UC-040 A1, UC-040 A4, UC-040 BR-005, UC-040 BR-006, UC-037 A1, UC-039 A2, FR-098, Glossary: Notification Centre, Glossary: Selected Activity, Entity: NOTIFICATION  

## OQ-099: What happens to notifications when a User Account loses a role, is disabled or is deleted?

**Element:** UC-040 BR-007  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

Platform-Level Notifications were tied to the Platform Host role while the Notification Centre stayed account-wide, so a former Platform Host would keep seeing staff email addresses and platform actions.

**Answer:** A User Account that loses the Platform Host role no longer sees or acts on its Platform-Level Notifications and gets no platform metadata; the notifications are not deleted from the trail, and the remaining active Platform Hosts get them when needed. A disabled User Account cannot reach the Notification Centre and receives no new Platform-Level Notifications, while pending ones stay available to the active Platform Hosts. A deleted User Account loses its notification-recipient links; only the minimum for audit or legal obligations stays, without sensitive Platform-Level Notification content. Activity-level notifications follow the Activity roles; a former Member may still see an acknowledgement-only notification that the access was removed, without operational Activity data.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-040 BR-003, UC-040 BR-007, UC-015 step 4, UC-015 step 5, UC-013 step 4, UC-020 step 4, UC-042 step 4, FR-098, Glossary: Platform-Level Notification, Entity: NOTIFICATION  

## OQ-100: Does disabling a User Account remove its Platform Host role?

**Element:** UC-013 step 4  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

Disabling removed every Activity role but did not say whether the Platform Host role stays, so restoring could bring back platform rights and Platform-Level Notifications.

**Answer:** Disabling removes the Platform Host role, every Activity role and all Activity access, and hides all Platform-Level Notifications; only the audit information NFR-021 requires is kept. Sign-in methods are enabled again only on restore, and neither the Platform Host role nor any Activity role is restored automatically. The last active Platform Host cannot be disabled or lose the role; a replacement Platform Host must exist first.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-013 step 4, UC-013 BR-002, UC-013 BR-005, UC-014 step 6, UC-014 BR-001, UC-015 A3, UC-042 BR-002, FR-025, FR-026, Glossary: User Account, Entity: USER_ACCOUNT  

## OQ-101: Which message does a restored User Account receive when nothing was held back?

**Element:** UC-014 step 5  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

Disabling removes every role, so a restored User Account often has no Pending Assignment, while step 5 always sent an access notification naming them.

**Answer:** Restoring always sends a plain account-restored email. With Pending Assignments it includes the normal access notification; without them it states: “Your account has been restored. Your previous roles and Activity access have not been restored automatically. Contact the Platform Host if you need access again.” No message claims that Activity or Platform Host access was restored unless a new role was explicitly granted.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-014 step 5, UC-014 BR-002, FR-026  

## OQ-102: What happens to Pending Assignments that existed before a User Account is disabled?

**Element:** UC-013 step 4  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

Disabling removed every Activity role, but Pending Assignments recorded before the disabling stayed and would become roles at the first sign-in after a restore.

**Answer:** Disabling removes all Activity roles and access and withdraws every Pending Assignment that existed before the disabling, each recorded as Assignment Withdrawn in the Security Audit Log; none is restored automatically, and the account-restored email stays as decided. Pending Assignments created after the disabling stay pending and can be claimed after the restore.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-013 step 2, UC-013 step 4, UC-013 BR-005, UC-014 BR-001, UC-011 BR-003, FR-025, Glossary: Pending Assignment, Entity: PENDING_ASSIGNMENT  

## OQ-103: When are Platform-Level Notifications closed, and which Invitation does a restore send?

**Element:** UC-040 BR-008  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

Copies of a Platform-Level Notification could stay actionable after their action was completed elsewhere or became impossible, the moment of closing a "no Primary Supervisor" notification was unclear, and a restore could send an expired Invitation.

**Answer:** Restoring an invited User Account always creates a new single-use Invitation valid for 14 days, invalidates all earlier links and includes it in the account-restored email. A Platform-Level Notification whose action is completed elsewhere or becomes impossible is not left open: every copy becomes non-actionable and handled with an outcome such as Completed Elsewhere or Not Applicable, and stays only as history. The notification that an Activity has no Primary Supervisor closes only when the role is actually assigned: assigning an active User Account or claiming the Pending Assignment closes it; recording a Pending Assignment or sending an Invitation does not.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-014 step 4, UC-014 step 5, UC-014 BR-002, UC-040 A3, UC-040 A6, UC-040 BR-008, UC-004 step 5, UC-004 A6, UC-004 A8, UC-006 A1, UC-006 A2, UC-007 step 4, UC-010 step 6, UC-011 step 6, UC-042 step 4, Entity: NOTIFICATION, Entity: INVITATION  

## OQ-104: Can the Platform Host search User Accounts when appointing a Primary Supervisor?

**Element:** UC-004 step 2  
**Raised by:** Maarten Casteels, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

UC-004 identified the person only by the name and email address the Platform Host entered. The Platform Host role is platform-wide, so finding an existing User Account by searching is a product decision.

**Answer:** The Platform Host can search all User Accounts of the platform when appointing a Primary Supervisor, and can still enter the name and email address of a new person.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-004 step 2, UC-004 step 3, UC-004 step 4, UC-004 BR-007  

## OQ-105: How does the first Platform Host User Account come to exist?

**Element:** UC-009  
**Raised by:** /use-case-implement, 2026-12-28  
**Blocking:** No  
**Status:** Withdrawn  

UC-009 starts with a signed-in Platform Host, and only a Platform Host creates User Accounts or grants the Platform Host role. No use case or requirement says how the very first Platform Host account is created on a new installation. Readings: (a) an installation setting names the email address of the first Platform Host, and the system creates that invited User Account with the Platform Host role on first start; (b) an operator runs a one-time command; (c) the first User Account that completes an Invitation becomes Platform Host. UC-009 is implemented and restricted to the Platform Host role; it cannot be reached until sign-in (UC-011) and this question are settled.

**Answer:** An installation setting names the email address of the first Platform Host; on first start the system creates that User Account in status invited with the Platform Host role and sends its Invitation. This is new behaviour outside UC-009 and needs a requirement (/requirements) before it is resolved.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Withdrawn:** Replaced by OQ-109: the Platform Host role is granted only when the first Platform Host completes the Invitation, not when the User Account is created; UC-000 specifies the Platform Bootstrap.  

## OQ-106: In which language is the Invitation email of UC-009 sent?

**Element:** UC-009 step 6  
**Raised by:** /use-case-implement, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

C-012 requires emails in Dutch and English, but the invited person has no language setting yet. Readings: (a) both languages in one email, Dutch first; (b) the language the Platform Host uses at that moment; (c) a language chosen per Invitation, which would be a new input.

**Answer:** Both languages in one email: Dutch first, then English.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-009 step 6, UC-009 BR-002  

## OQ-107: What happens when the Invitation email of UC-009 cannot be sent?

**Element:** UC-009 step 6  
**Raised by:** /use-case-implement, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

UC-009 has no alternative flow for a failure of the Email Service at step 6, after the User Account was created at step 5. Readings: (a) the User Account stays invited and the Platform Host sees that the email was not sent and can resend it later (UC-043); (b) the creation is undone; (c) as (a), and every Platform Host also receives a technical problem notification (FR-100).

**Answer:** The User Account stays invited; the Platform Host sees that the Invitation email was not sent and can resend it later through UC-043.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-009 A3  

## OQ-108: Which messages does the Platform Host see in UC-009?

**Element:** UC-009  
**Raised by:** /vaadin-flow-ui, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

UC-009 states the outcomes but words no message, so the view showed English texts of its own, while C-012 requires Dutch and English.

**Answer:** The texts the view showed, each with a Dutch version: the confirmation of step 7, the message of A1, the message of A2, and the message of A3 when the Invitation email cannot be sent.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-009 step 7, UC-009 A1, UC-009 A2, UC-009 A3  

## OQ-109: How does a new installation get its first Platform Host?

**Element:** UC-000  
**Raised by:** Maarten Casteels, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

No use case created the first Platform Host (OQ-105), and only a Platform Host creates User Accounts.

**Answer:** A Deployment Operator, who is no role of the application, names the first Platform Host once, only while no Platform Host exists; the platform creates or invites that person, who completes the account with the existing sign-in methods; the Platform Host role is granted only after that completion; the bootstrap is one-time, recorded in the Security Audit Log on completion, cannot be repeated during normal operation, and no entry point of the application creates a Platform Host afterwards; failed or repeated attempts are refused safely; afterwards the normal Platform Host account management applies and the last active Platform Host cannot be disabled or removed.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-000, UC-000 BR-001, UC-000 BR-002, UC-000 BR-003, UC-000 BR-004, UC-000 BR-005, UC-010 step 6, FR-119, NFR-021, Glossary: Deployment Operator, Glossary: Platform Bootstrap, Entity: PLATFORM_BOOTSTRAP; its UC-010 step 6 part moved to UC-000 A7 by OQ-221  

## OQ-110: May a Platform Bootstrap start again when its Invitation expired or was not sent?

**Element:** UC-000 A3  
**Raised by:** /use-case-spec, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  
**Assumed:** Yes: a started Platform Bootstrap without a valid Invitation is closed, and a new start sends a new Invitation, to the same User Account or to a new email address.  

The decision refuses repeated attempts, but no Platform Host exists to resend an expired Invitation (UC-043), so without a new start the installation would stay without a Platform Host.

**Answer:** Yes: a started Platform Bootstrap without a valid Invitation is closed, and a new start sends a new Invitation, to the same User Account or to a new email address.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-000 A3, UC-000 BR-002

## OQ-111: Does the Platform Bootstrap refuse an email address that already has a User Account?

**Element:** UC-000 A5  
**Raised by:** /use-case-spec, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  
**Assumed:** Yes: the Platform Bootstrap never grants the role to an existing User Account other than the one of its own earlier, closed start.  

A new installation normally has no User Accounts; an existing one could belong to someone else, and granting it the role without a new Invitation would skip the account verification.

**Answer:** Yes: the Platform Bootstrap never grants the role to an existing User Account other than the one of its own earlier, closed start.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-000 A5, UC-000 BR-002

## OQ-112: Does UC-009 A3 also cover an Invitation that bounces later?

**Element:** UC-009 A3  
**Raised by:** /use-case-spec, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  
**Assumed:** No: A3 covers only an Invitation the Email Service does not accept when System hands it over; a later report that the address is unreachable is not part of UC-009.  

A3 named both "cannot deliver" and "could not be sent". Only the Platform Host's current screen can show the A3 message, so a bounce reported later would need another way to reach a Platform Host.

**Answer:** No: A3 covers only an Invitation the Email Service does not accept when System hands it over; a later report that the address is unreachable is not part of UC-009.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-009 A3

## OQ-113: How does the operational application choose between Dutch and English?

**Element:** C-012  
**Raised by:** /use-case-implement, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

C-012 requires the UI in Dutch and English, and UC-009 words every message in both, but no requirement says how a screen picks its language. Readings: (a) the language the browser prefers, Dutch when it prefers Dutch and English otherwise; (b) a language switch on the screen; (c) Dutch only for now.

**Answer:** The language the browser prefers: Dutch when the browser prefers Dutch, otherwise English.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** C-012  

## OQ-114: How does the Invitation email of UC-009 state until when its link is valid?

**Element:** UC-009 step 6  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

Step 6 said the email states "the date until which the link is valid", while the Invitation expires at an exact moment, 14 days after it was sent, and the User Account belongs to no Activity whose time zone could apply. A person opening the link later on the stated date would be refused by UC-010.

**Answer:** The Invitation is valid until exactly 14 days after it was sent. The email shows that exact moment, the one the system uses when it checks the link, with its date, its time and the time zone Europe/Brussels; never a calendar date alone.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-009 step 6, UC-009 BR-003  

## OQ-115: Which Dutch words does UC-009 A1 use for the status of a User Account?

**Element:** UC-009 A1  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

The Dutch message of A1 contains "status <status>", but no document gave Dutch words for the User Account statuses (C-012).

**Answer:** Invited = Uitgenodigd, Active = Actief, Disabled = Uitgeschakeld, the same in the screens, the emails and the test scenarios.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-009 A1  

## OQ-116: When is the Invitation of UC-009 recorded?

**Element:** UC-009 A3  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

No step said when the Invitation is recorded, so a hand-over the Email Service refuses could leave an Invitation whose sent_at records an email that was never sent. Readings: (a) record the Invitation only after the Email Service accepted its email; (b) record it before the hand-over and record its failed status when the Email Service refuses it.

**Answer:** Reading (a): the Invitation is recorded only after the Email Service accepted its email; a refused hand-over leaves the User Account in status invited without an Invitation.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-009 step 7, UC-009 A3, UC-009 BR-004  

## OQ-117: Is an Invitation still valid at its expiry moment?

**Element:** UC-009 BR-003  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

UC-009 BR-003 said UC-010 refuses the link at the stated moment, while UC-010 A3 refused only an Invitation "older than 14 days" and UC-010 BR-001 allowed it "within 14 days", so the two use cases disagreed at the expiry moment itself.

**Answer:** An Invitation is valid strictly before its expiry moment (now < expires_at); at the expiry moment UC-010 refuses it.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-009 BR-003, UC-010 A3, UC-010 BR-001  

## OQ-118: From which moment is the expiry of an Invitation calculated?

**Element:** UC-009 BR-004  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

"At the moment of that hand-over" did not say whether the send time is when System starts the hand-over or when the Email Service accepts it, so the expiry in the email could differ from the recorded one.

**Answer:** The application takes one hand-over moment (handover_at) when it hands the email to the Email Service, and expires_at = handover_at + 14 days; the email states that same expiry moment. The Invitation becomes usable only when the Email Service accepts the hand-over; a refused hand-over stores no Invitation. A later delivery moment of the provider never sets the expiry.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-009 step 6, UC-009 BR-003, UC-009 BR-004  

## OQ-119: When does UC-011 block password sign-in, and for how long?

**Element:** UC-011 BR-002  
**Raised by:** /use-case-spec, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

NFR-014 asked for a temporary block after repeated failed password sign-ins without a number of attempts, a time window or a duration.

**Answer:** 5 failed password sign-ins for one User Account within 15 minutes block its password sign-in for 15 minutes; every block is reported to every Platform Host.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 A7, UC-011 BR-002, NFR-014  

## OQ-120: Which messages does UC-011 show when a sign-in is refused?

**Element:** UC-011 A3  
**Raised by:** /use-case-spec, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

A3, A4 and A6 only paraphrased their messages, so a scenario could not quote them (ADR-001).

**Answer:** "Sign-in failed. Check your details and try again." ("Aanmelden mislukt. Controleer je gegevens en probeer opnieuw.") for a wrong password or second factor, a User Account that is not active and an identity without a User Account alike; "Too many failed attempts. Try again in 15 minutes." ("Te veel mislukte pogingen. Probeer opnieuw over 15 minuten.") while blocked; "No Activity is assigned to you yet." ("Er is je nog geen activiteit toegewezen.") without an Activity.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 A3, UC-011 A4, UC-011 A6, UC-011 A7, UC-011 BR-005  

## OQ-121: What happens when the Identity Provider or the Passkey does not confirm the identity in UC-011?

**Element:** UC-011 step 4  
**Raised by:** /use-case-spec, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

No flow covered a person who cancels at the Identity Provider or does not confirm the Passkey.

**Answer:** System shows "Sign-in was not completed. Choose a sign-in method." ("Aanmelden is niet voltooid. Kies een manier om aan te melden.") and continues at step 2; nothing is recorded and it does not count toward the block.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 A8, UC-011 BR-002  

## OQ-122: In which language is the sign-in notification of UC-011 sent?

**Element:** UC-011 A5  
**Raised by:** /use-case-spec, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

A User Account has no language setting, and A5 did not say in which language the new-device email is written.

**Answer:** Dutch first, then English, like the Invitation (UC-009 BR-002); it names the moment with date, time and Europe/Brussels, the device or browser, and asks to contact a Platform Host when it was not them.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 A5  

## OQ-123: What does UC-011 do when the Staff User must choose among several Activities?

**Element:** UC-011 BR-004  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

BR-004 said System asks the Staff User to choose when there are several Activities and none was selected last, but no flow covered it, and UC-016 starts only on the Staff User's own wish.

**Answer:** System shows the Activities to choose from, with the account-wide Notification Centre available; the chosen one becomes the Selected Activity and is remembered as selected last, and the use case continues at step 7.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 A9, UC-011 BR-004; its Notification Centre part moved to UC-040 A7 by OQ-222  

## OQ-124: How are failed password sign-ins of UC-011 counted?

**Element:** UC-011 BR-002  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

BR-002 counted per User Account, so the block message showed whether an account exists (against BR-005), and it said neither whether attempts during a block count nor what resets the count; the entity model kept a consecutive counter on USER_ACCOUNT.

**Answer:** Count per email address entered, also for an unknown address or a User Account that is not active; attempts during a block do not count; a successful sign-in resets the count; Platform Hosts are notified only when the address belongs to a User Account.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 A7, UC-011 BR-002, UC-011 BR-005, Entity: PASSWORD_SIGN_IN_FAILURE, Entity: PASSWORD_SIGN_IN_BLOCK  

## OQ-125: When is a device known in UC-011, and what if a sign-in email is refused?

**Element:** UC-011 A5  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

No step recorded a device as known, "not used before" was not defined, and no flow covered the Email Service refusing the new-device email or the block email.

**Answer:** A device becomes known at every successful sign-in and when the User Account is completed (UC-010). A refused new-device email lets the sign-in go on and leaves the device unknown, so the email is sent again next time; a refused block email leaves the in-app Platform-Level Notification standing.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 step 6, UC-011 A5, UC-011 A7, UC-011 A10, UC-011 BR-006, UC-010 step 6  

## OQ-126: What does the block report of UC-011 tell the Platform Hosts?

**Element:** UC-011 A7  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

A7 reported a block to every Platform Host without its content or language, while UC-040 BR-004 limits what a Platform-Level Notification may show.

**Answer:** Dutch first, then English; it names the Staff User by name without the email address, the moment of the block with date, time and Europe/Brussels, that password sign-in is blocked for 15 minutes and ends by itself, and that disabling is a separate decision (UC-013); acknowledgement only.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 A7  

## OQ-127: Which sign-in resets the failed password sign-ins of UC-011, and does a failure exactly 15 minutes old count?

**Element:** UC-011 BR-002  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

No step applied the reset, BR-002 did not say whether a sign-in through an Identity Provider or a Passkey resets the count, and "within 15 minutes" left the boundary open.

**Answer:** Every successful sign-in of the User Account, by any method, resets the count of its email address at step 6; only failures less than 15 minutes old count.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 step 6, UC-011 BR-002, NFR-014, Entity: PASSWORD_SIGN_IN_FAILURE  

## OQ-128: How does the sign-in notification of UC-011 name the device?

**Element:** UC-011 A5  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

The email named "the device or browser" while KNOWN_DEVICE held only an identifier.

**Answer:** The browser and operating system as the browser reports them, for example "Firefox on macOS", kept as KNOWN_DEVICE.device_description.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 A5, Entity: KNOWN_DEVICE  

## OQ-129: What does UC-011 do with an email address that is not valid at password sign-in?

**Element:** UC-011 A2  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

The email address entered for password sign-in was never checked for format, while BR-002 counts every address entered and PASSWORD_SIGN_IN_FAILURE.email_address must be a valid email address.

**Answer:** System marks the email address with "Enter a valid email address" ("Geef een geldig e-mailadres in"), as UC-009 A2 does, checks no password, records nothing, and does not count the attempt toward a block.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 A11  

## OQ-130: Which messages does UC-011 show for a missing or too long email address at password sign-in?

**Element:** UC-011 A11  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

A11 checked the address "as UC-009 A2 checks it", which also refuses a missing address and one longer than 254 characters with messages of their own, while A11 named only one message.

**Answer:** A missing, invalid or too long address all get "Enter a valid email address" ("Geef een geldig e-mailadres in"); no password is checked, nothing is recorded and nothing counts toward a block.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 A11  

## OQ-131: What is the exact text of the sign-in notification of UC-011?

**Element:** UC-011 A5  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

A5 named the content of the new-device email but neither its wording nor the format of the moment, so a scenario could not quote it (ADR-001).

**Answer:** The subject, the Dutch and English texts and the moment format of UC-011 BR-007, the moment written as in the Invitation (UC-009 BR-003).  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 A5, UC-011 BR-007  

## OQ-132: What is the exact text of the block report of UC-011?

**Element:** UC-011 A7  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

A7 named the content of the block report but not its wording or the format of the moment.

**Answer:** The Dutch and English texts and the email subject of UC-011 BR-008; the email gives Dutch first, the in-app notification the language of the screen.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 A7, UC-011 BR-008  

## OQ-133: Is the Activity that sign-in selects without a choice remembered as selected last?

**Element:** UC-011 BR-004  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

BR-004 picked the only Activity when no valid last-selected one existed, without saying whether it is remembered.

**Answer:** Yes: every Activity that sign-in selects, by the rule or by the choice of A9, is remembered as selected last.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 step 7, UC-011 BR-004  

## OQ-134: In which languages are the screens and emails offered for now?

**Element:** C-012  
**Raised by:** /use-case-spec, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

C-012 asked for the UI, emails and Privacy Information in Dutch and English, with the screen language taken from the browser, and every use case worded its messages in both languages.

**Answer:** Dutch only for now, everywhere: screens, emails and Privacy Information. Every text is kept in translation files so that English can be added later without code changes; the specifications keep only the Dutch texts.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** C-012, UC-009 step 6, UC-009 A1, UC-009 BR-002, UC-009 BR-003, UC-011 BR-007, UC-011 BR-008, UC-000 step 6, UC-036 step 2, UC-036 BR-002  

## OQ-135: What is the exact text of the Invitation email of UC-009?

**Element:** UC-009 BR-002  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

BR-002 said only that the Invitation is written in Dutch, so a scenario could not check its subject or text.

**Answer:** Subject "Uitnodiging voor Bar op Kamp", text "Dag <naam>, er is een gebruikersaccount voor je aangemaakt op Bar op Kamp. Vervolledig je gebruikersaccount via deze link. De link kan één keer gebruikt worden en is geldig tot <moment>: <link>", the moment as in BR-003 with the day without a leading zero.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-009 BR-002, UC-009 BR-003  

## OQ-136: How does UC-043 resend an Invitation after UC-009 A3, and what do the other sending use cases do with a refused hand-over?

**Element:** UC-043  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

UC-009 A3 lets the Platform Host resend the Invitation later (UC-043), but UC-043 starts when "a person reports" a problem and sends an Invitation naming an Activity, which an account created in UC-009 does not have. UC-009 BR-003 and BR-004 apply to every Invitation through the entity model, yet UC-004, UC-008 and UC-043 neither cite them nor say what happens when the Email Service refuses the hand-over. Readings: (a) UC-043 gains a resend the Platform Host starts on its own, with an Invitation without an Activity, and every sending use case gets a flow like UC-009 A3; (b) the rules of UC-009 stay local to UC-009 and the other use cases define their own.

**Answer:** Reading (a): UC-043 gains a resend the Platform Host starts himself, with an Invitation without an Activity, and every use case that sends an Invitation gets a flow like UC-009 A3 for a refused hand-over.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** UC-043, UC-008 A8, UC-008 BR-007, UC-004 A9, UC-004 BR-008

## OQ-137: How does the sign-in notification name the device?

**Element:** UC-011 BR-007  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

"Firefox on macOS" put an English word into the Dutch email, and the raw text a browser sends may exceed the 100 characters of KNOWN_DEVICE.device_description.

**Answer:** "<browser> op <besturingssysteem>", for example "Firefox op macOS", at most 100 characters, with "onbekende browser" or "onbekend besturingssysteem" for a name the browser does not report.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 BR-007, Entity: KNOWN_DEVICE  

## OQ-138: What makes a sign-in come from a known device?

**Element:** UC-011 BR-006  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

BR-006 said when a device becomes known but not how it is recognised; browser and operating system alone would let an intruder with the same kind of browser sign in without a notification.

**Answer:** An identifier stored in the browser for one year when the device becomes known, of which only a hash is kept; a private window, cleared browser data or another browser is a new device.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 BR-006, Entity: KNOWN_DEVICE  

## OQ-139: Is the identifier of a known device renewed at every sign-in?

**Element:** UC-011 BR-006  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

The identifier was stored for one year when the device became known, but no step said whether a later sign-in renews it.

**Answer:** Yes: every successful sign-in from a known device stores it for another year and records the moment as KNOWN_DEVICE.last_seen_at.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 step 6, UC-011 BR-006, Entity: KNOWN_DEVICE  

## OQ-140: Does opening a notification during the Activity choice count as the choice?

**Element:** UC-011 A9  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

While A9 waits for the choice, the Notification Centre is available, and opening an actionable notification switches the Selected Activity (UC-040 BR-005).

**Answer:** Yes: it chooses the Activity of the notification, which is remembered as selected last (BR-004), and A9 continues at step 7.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 A9; moved to UC-040 A7 by OQ-222  

## OQ-141: Does non-disclosure at sign-in also cover the answer time?

**Element:** UC-011 BR-005  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

BR-005 covered only the screen; an address without a User Account can be refused without checking a password and so answer faster.

**Answer:** Yes: a password sign-in takes the same time within 100 ms whether or not the address belongs to an active User Account with a password.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 BR-005  

## OQ-142: Does a browser hold one known-device identifier or one per User Account?

**Element:** UC-011 BR-006  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

With one identifier replaced at each sign-in, two Staff Users taking turns on a browser would each be a new device every time.

**Answer:** One identifier per browser, shared by every User Account that signs in on it and known per User Account (KNOWN_DEVICE).  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 BR-006  

## OQ-143: Which names does the sign-in notification use for the browser and operating system?

**Element:** UC-011 BR-007  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

"The names the browser reports" gave no mapping a scenario could check, and a longer name had no rule.

**Answer:** Edge, Chrome, Firefox or Safari, checked in this sequence, and Windows, macOS, iOS, iPadOS, Android or Linux; anything else is "onbekende browser" or "onbekend besturingssysteem".  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 BR-007  

## OQ-144: How is the equal answer time of UC-011 BR-005 measured?

**Element:** UC-011 BR-005  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

"Within 100 ms" did not say whether one attempt, an average or a percentile is compared.

**Answer:** The median of 20 password sign-ins for an address without a User Account differs by less than 100 ms from the median of 20 with a wrong password for an active User Account.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 BR-005  

## OQ-145: How are the browser and operating system names read from what the browser reports?

**Element:** UC-011 BR-007  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

Browsers on iOS report other names, other Chromium browsers also report Chrome, and an iPad may report itself as a Mac.

**Answer:** The table of UC-011 BR-007, checked from top to bottom; Opera and Samsung Internet are an unknown browser, an iPad reporting a Mac is macOS.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 BR-007  

## OQ-146: What does the notification say that tells a former Primary Supervisor their access was removed?

**Element:** UC-004 BR-003  
**Raised by:** /use-case-implement, 2026-12-28  
**Blocking:** Yes  
**Status:** Resolved  

UC-004 BR-003 gives a former Primary Supervisor who loses all access an acknowledgement-only notification that the access was removed, and UC-011 step 6 makes that replacement at sign-in, but no specification gives the text of that notification (C-012 asks for a Dutch text). Sign-in removes the access and hides the former Primary Supervisor's other notifications of the Activity, and sends no such notification until its text is given.

**Answer:** "Je bent niet langer hoofdleiding van <activiteit> en hebt geen toegang meer. Is dit een vergissing? Neem contact op met de Platform Host."  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-004 BR-003

## OQ-147: Which Dutch texts does UC-001 show on the screen?

**Element:** UC-001 A2  
**Raised by:** /use-case-implement, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

UC-001 stated no texts for the thanks after submitting, the confirmation, an expired link or the refused details, while C-012 asks for Dutch texts.

**Answer:** "Bedankt. We hebben een bevestigingslink gestuurd naar <e-mailadres>. Open de link binnen 7 dagen om je aanvraag te bevestigen.", "Je aanvraag is bevestigd. De Platform Host bekijkt ze en antwoordt per e-mail.", "Deze link is niet meer geldig.", and the field messages "Vul dit veld in", "De startdatum mag niet in het verleden liggen", "De einddatum mag niet voor de startdatum liggen" and "Geef een geldig e-mailadres in".  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-001 step 5, UC-001 step 7, UC-001 A2, UC-001 A3  

## OQ-148: What does the confirmation email of UC-001 say?

**Element:** UC-001 BR-004  
**Raised by:** /use-case-implement, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

Step 5 sends a confirmation link, but no subject, text or expiry wording was given.

**Answer:** Subject "Bevestig je aanvraag bij Bar op Kamp", text "Hallo, bevestig je aanvraag voor de activiteit <activiteit> via deze link. De link kan één keer gebruikt worden en is geldig tot <moment>: <link> Heb je niets aangevraagd? Dan mag je deze e-mail negeren.", with the moment written as in the Invitation.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-001 BR-003, UC-001 BR-004  

## OQ-149: How often may the public form send a confirmation email to one address?

**Element:** UC-001 BR-005  
**Raised by:** /use-case-implement, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

The public form sends an email to any address entered, so anyone could flood an address with confirmation emails.

**Answer:** At most 3 unconfirmed requests per contact email address at a time; a further one shows the same thanks, but stores and sends nothing.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-001 BR-005, UC-001 A5  

## OQ-150: Which signed-in Staff User may submit an Activity Registration Request from the dashboard?

**Element:** UC-001 A1  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

A1 named "a signed-in Supervisor", while Supervisor is a role per Activity, and a new Staff User has no Activity yet.

**Answer:** Any signed-in Staff User, recorded as the Requester.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-001 A1, UC-001 BR-006  

## OQ-151: May the prefilled details of a request in the application be changed?

**Element:** UC-001 BR-006  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

A1 skipped the confirmation because the address of the User Account is confirmed, which holds only while the address is unchanged.

**Answer:** Both the proposed Supervisor and the contact email address may be changed; another contact email address needs the confirmation link like a public request.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-001 A1, UC-001 BR-006, Entity: ACTIVITY_REGISTRATION_REQUEST  

## OQ-152: Does an expired request that is not removed yet count toward the limit of UC-001 BR-005?

**Element:** UC-001 BR-005  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

UC-044 removes expired requests once a day, so a request can be expired and still stored.

**Answer:** No; only unconfirmed requests whose link has not expired yet count.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-001 BR-005  

## OQ-153: What happens to a refused confirmation email, to details that are too long, and which day is today?

**Element:** UC-001 A4  
**Raised by:** /use-case-implement, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

UC-001 did not say what a refused confirmation email leaves behind, gave no messages for details over the lengths of the entity model, and did not name the time zone of "today".

**Answer:** A refused confirmation email stores nothing and shows "De bevestigingsmail kon niet verstuurd worden. Probeer het later opnieuw."; the length messages follow UC-009; today is the date in Europe/Brussels.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-001 A2, UC-001 A4, UC-001 BR-002  

## OQ-154: Must every password sign-in have a second factor?

**Element:** NFR-013  
**Raised by:** Maarten Casteels, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

NFR-013 required a second factor for 100% of password sign-ins; the product owner would not enforce it, but push it.

**Answer:** A Second Factor is required only for Platform Hosts; for every other Staff User it is optional and recommended.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** NFR-013, FR-022, UC-010 A2, UC-010 BR-002, UC-011 BR-001, UC-000 BR-003, UC-012, Glossary: Second Factor, Entity: SIGN_IN_METHOD; its Platform Bootstrap part moved to UC-000 BR-003 by OQ-221  

## OQ-155: How does the platform push a Staff User to set up a second factor?

**Element:** UC-011 BR-009  
**Raised by:** /use-case-spec, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

With an optional Second Factor, the platform has to encourage it.

**Answer:** A reminder after every password sign-in without a Second Factor, and a message on the dashboard until one is set up; a new use case sets it up.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 A12, UC-011 BR-009, UC-046, FR-120  

## OQ-156: Does the password sign-in ask for the code before or after checking the password?

**Element:** UC-011 BR-005  
**Raised by:** /use-case-spec, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

With an optional Second Factor, only accounts with one see the code screen, so hiding whether the password was right no longer works.

**Answer:** The usual flow: the password is checked first, and only after the right password does a User Account with a Second Factor get asked for the code; a wrong password and a wrong code give the same message and both count toward the block.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 A2, UC-011 A3, UC-011 A7, UC-011 BR-005  

## OQ-157: How does a Staff User sign out?

**Element:** UC-045  
**Raised by:** /use-case-spec, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

No specification described signing out or the end of a session.

**Answer:** "Afmelden" on every screen after sign-in, and an automatic sign-out after 30 minutes without activity.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-045, FR-121, NFR-025  

## OQ-158: Which Dutch texts do the Second Factor and sign-out screens show?

**Element:** UC-046 step 2  
**Raised by:** /use-case-spec, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

The reminder, the dashboard message, the code label, the setup and the sign-out needed Dutch texts.

**Answer:** Flemish texts with "tweestapsverificatie" and "account": the reminder "Beveilig je account met tweestapsverificatie. Zo kan niemand zich aanmelden met alleen je wachtwoord.", the dashboard "Je hebt tweestapsverificatie nog niet ingeschakeld.", the label "Verificatiecode", the setup instruction and help text naming authenticator apps and password managers with verification codes, "Tweestapsverificatie is ingeschakeld. Voortaan vragen we je bij het aanmelden naast je wachtwoord ook om een verificatiecode.", "De verificatiecode is ongeldig. Probeer het opnieuw.", "Je bent afgemeld." and "Je bent automatisch afgemeld omdat je 30 minuten niet actief was."; password managers that generate verification codes are supported explicitly.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** UC-011 A2, UC-011 BR-009, UC-046 step 2, UC-046 step 5, UC-046 A1, UC-046 BR-003, UC-045 step 3, UC-045 A1  

## OQ-159: How is the secret of a Second Factor stored?

**Element:** UC-046 BR-002  
**Raised by:** /spec-review, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

The secret must stay readable to check codes, so it cannot be hashed like a password.

**Answer:** Encrypted with a key that lives only in the server settings, never in code or the database.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** C-024, UC-046 BR-002, Entity: SIGN_IN_METHOD.second_factor_credential  

## OQ-160: Which Dutch names do the roles and the new controls get on the screens?

**Element:** UC-016 step 2  
**Raised by:** /use-case-implement, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

The activity selector shows each Activity with the role of the Staff User in it, and the selector, the code step of the sign-in, the setup of the Second Factor and the sign-out need labels; the specifications name the roles only in English.

**Answer:** Primary Supervisor is shown as "Hoofdleiding", Assistant Supervisor as "Assistent" and Member as "Leiding", never "Lid", because every Member is a leader. The selector is labelled "Activiteit", the button of the code step "Aanmelden", the button that confirms the setup "Inschakelen" and the sign-out "Afmelden".  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** C-012

## OQ-161: Which Dutch word do the screens, messages and emails use for a User Account?

**Element:** C-012  
**Raised by:** /use-case-implement, 2026-12-28  
**Blocking:** No  
**Status:** Resolved  

The texts of UC-009 and UC-011 say "gebruikersaccount", while the texts of UC-046 say "account"; the platform should use one word.

**Answer:** Every Dutch text uses "account", never "gebruikersaccount": in labels, messages, notifications and emails. The answer to OQ-135 for the Invitation email is read with "account" as well.  
**Answered by:** Maarten Casteels, 2026-12-28  
**Resolved in:** C-012

## OQ-162: Does UC-016 get a rule BR-003, or does OQ-098 point to the wrong rule?

**Element:** UC-016  
**Raised by:** /use-case-coverage, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

OQ-098 says it was resolved in UC-016 BR-003, but UC-016 has only BR-001 and BR-002; the answer of OQ-098 (opening a notification of another Activity switches the Selected Activity first) is written in UC-040. Either UC-016 gains a rule that a switch can also come from opening a notification (UC-040 step 4), or the reference in OQ-098 is a slip and UC-040 alone holds the rule. Recommended: UC-040 alone holds it, and UC-016 stays as it is, because UC-016 describes the switch the Staff User makes in the selector.

**Answer:** UC-040 alone holds it, and UC-016 stays as it is, because UC-016 describes the switch the Staff User makes in the selector.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-040 step 4

## OQ-163: Does UC-011 link the browser support constraint C-008?

**Element:** UC-011  
**Raised by:** /use-case-coverage, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

UC-011 links C-008 on its Requirements line, but browser support holds for the whole user interface and no step of UC-011 realizes it; the device table of BR-007 names browsers for the sign-in notification, which is a rule of its own. Recommended: UC-011 stops linking C-008, and C-008 is treated as system-wide, verified by the browser tests of the test cases.

**Answer:** UC-011 stops linking C-008, and C-008 is treated as system-wide, verified by the browser tests of the test cases.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-011

## OQ-164: Is the Activity selector behind the menu button on a narrow screen "always visible" (FR-029)?

**Element:** UC-016 step 1  
**Raised by:** /use-case-coverage, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

On a screen narrower than 760 pixels the side navigation, with the Activity selector, folds behind the menu button of the top bar, following the design system, so switching takes one tap more. Recommended: this counts as always visible, because the selector is reachable from every screen in one tap and the top bar always shows the menu; the alternative is a second, compact selector in the top bar.

**Answer:** this counts as always visible, because the selector is reachable from every screen in one tap and the top bar always shows the menu; the alternative is a second, compact selector in the top bar.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-016 step 1

## OQ-165: Does the comment above the dropped constraint in migration V003 stay?

**Element:** UC-011 BR-001  
**Raised by:** /use-case-coverage, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

Migration V003 carries the marker "UC-011 BR-001: A password always comes with a second factor." above a constraint that V004 dropped when BR-001 changed; a committed migration is never edited. Recommended: the comment stays as history, since the database already follows the current rule through V004.

**Answer:** the comment stays as history, since the database already follows the current rule through V004.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-011 BR-001

## OQ-166: Are several units of one Product allowed in one Sale of a new Activity?

**Element:** Entity: ACTIVITY.multiple_units_allowed  
**Raised by:** /use-case-implement, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

UC-002 step 6 and UC-003 step 5 create an Activity, which needs a value for the multiple-units setting, but neither the entity model nor UC-005 gives the value a new Activity starts with (UC-005 BR-001 gives one only for the Bar Session duration). Recommended: off, so that a Sale holds one unit of each Product until a Supervisor allows more (UC-005); built that way until answered.

**Answer:** A new Activity allows one unit of each Product per Sale, until a Supervisor allows more (UC-005).  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-003 BR-003, UC-002

## OQ-167: Which End-of-Activity Policy does a new Activity start with?

**Element:** Entity: ACTIVITY.end_of_activity_policy  
**Raised by:** /use-case-implement, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

UC-002 step 6 and UC-003 step 5 create an Activity, which needs an End-of-Activity Policy, but no specification gives the policy a new Activity starts with. Recommended: Refund, so that remaining balance goes back to the families unless a Supervisor chooses otherwise (UC-005); built that way until answered.

**Answer:** A new Activity starts with the End-of-Activity Policy Refund, until a Supervisor chooses otherwise (UC-005).  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-003 BR-003, UC-002

## OQ-168: Which Dutch texts does UC-003 show?

**Element:** UC-003 step 2  
**Raised by:** /use-case-implement, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

UC-003 gives no texts, while C-012 asks for Dutch ones. Recommended, and built until answered: the title and button "Activiteit aanmaken"; the labels of UC-001 ("Naam van de activiteit", "Geplande startdatum", "Geplande einddatum", "Locatie"); the messages of UC-001 A2 for a missing, too long or invalid detail (UC-003 BR-001 takes over UC-001 BR-002); and after step 5 "Activiteit <naam> aangemaakt in status Voorbereiding."

**Answer:** the title and button "Activiteit aanmaken"; the labels of UC-001 ("Naam van de activiteit", "Geplande startdatum", "Geplande einddatum", "Locatie"); the messages of UC-001 A2 for a missing, too long or invalid detail (UC-003 BR-001 takes over UC-001 BR-002); and after step 5 "Activiteit <naam> aangemaakt in status Voorbereiding.".  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-003 step 2, UC-003 step 3, UC-003 step 5, UC-003 A1

## OQ-169: Which Dutch texts does UC-002 show?

**Element:** UC-002 step 2  
**Raised by:** /use-case-implement, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

UC-002 gives no texts, while C-012 asks for Dutch ones. Recommended, and built until answered: the title "Aanvragen van activiteiten"; the columns "Ingediend op", "Activiteit", "Periode" and "Locatie"; the details with the labels of UC-001; the field "Toelichting" and the choices "Goedkeuren" and "Afwijzen"; "Er wacht geen aanvraag op een beslissing." for A3; "Geef een toelichting" for A2 and "De toelichting is maximaal 1000 tekens" for a longer one; "Aanvraag goedgekeurd. De activiteit <naam> is aangemaakt in status Voorbereiding." and "Aanvraag afgewezen." after the decision; and "Deze aanvraag is al beslist." when another Platform Host decided it first (BR-003).

**Answer:** the title "Aanvragen van activiteiten"; the columns "Ingediend op", "Activiteit", "Periode" and "Locatie"; the details with the labels of UC-001; the field "Toelichting" and the choices "Goedkeuren" and "Afwijzen"; "Er wacht geen aanvraag op een beslissing." for A3; "Geef een toelichting" for A2 and "De toelichting is maximaal 1000 tekens" for a longer one; "Aanvraag goedgekeurd. De activiteit <naam> is aangemaakt in status Voorbereiding." and "Aanvraag afgewezen." after the decision; and "Deze aanvraag is al beslist." when another Platform Host decided it first (BR-003).  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-002 step 2, UC-002 step 4, UC-002 A1, UC-002 A2, UC-002 A3, UC-002 BR-003

## OQ-170: What do the decision email and notification of UC-002 say?

**Element:** UC-002 step 7  
**Raised by:** /use-case-implement, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

UC-002 step 7 and A1 send the decision with its explanation, but give no text; C-012 and NFR-009 ask for a Dutch text that names what happened, the Activity and whether action is required. Recommended, and built until answered: the subject "Je aanvraag voor <activiteit> is goedgekeurd" or "Je aanvraag voor <activiteit> is afgewezen"; the text "Hallo, de Platform Host heeft je aanvraag voor de activiteit <activiteit> goedgekeurd. Je hoeft niets te doen." (with "afgewezen" for a rejection), followed by "Toelichting:" and the explanation on lines of their own; and as the notification the same sentence without the greeting, followed by "Toelichting: <toelichting>", shortened with "…" to the 500 characters a notification holds (Entity: NOTIFICATION.message), since the explanation may have 1000.

**Answer:** the subject "Je aanvraag voor <activiteit> is goedgekeurd" or "Je aanvraag voor <activiteit> is afgewezen"; the text "Hallo, de Platform Host heeft je aanvraag voor de activiteit <activiteit> goedgekeurd. Je hoeft niets te doen." (with "afgewezen" for a rejection), followed by "Toelichting:" and the explanation on lines of their own; and as the notification the same sentence without the greeting, followed by "Toelichting: <toelichting>", shortened with "…" to the 500 characters a notification holds (Entity: NOTIFICATION.message), since the explanation may have 1000.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-002 BR-004

## OQ-171: When does the Requester of a request have a User Account?

**Element:** UC-002 step 7  
**Raised by:** /use-case-implement, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

Step 7 adds the decision to the Notification Centre "when the Requester has a User Account". It can mean a request submitted in the application (requester_id is set), or also a public request whose contact email address belongs to a User Account. Recommended: only a request submitted in the application, because the contact email address of a public request was confirmed by whoever filled in the form, not by the User Account; built that way until answered.

**Answer:** only a request submitted in the application, because the contact email address of a public request was confirmed by whoever filled in the form, not by the User Account; built that way until answered.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-002 step 7, UC-002 BR-005

## OQ-172: What happens when the Email Service does not accept the decision email?

**Element:** UC-002 step 7  
**Raised by:** /use-case-implement, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

UC-002 has no flow for a decision email that is not accepted, while UC-001 A4 and UC-009 A3 have one for their emails. Recommended, and built until answered: the decision and the Activity stay, because the Activity may already be needed, and the Platform Host sees "De beslissing is opgeslagen, maar de e-mail aan <e-mailadres> kon niet verstuurd worden. Laat het de aanvrager zelf weten."

**Answer:** the decision and the Activity stay, because the Activity may already be needed, and the Platform Host sees "De beslissing is opgeslagen, maar de e-mail aan <e-mailadres> kon niet verstuurd worden. Laat het de aanvrager zelf weten.".  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-002 A4

## OQ-173: At which addresses do the public website and the operational application live?

**Element:** FR-122  
**Raised by:** Maarten Casteels, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

The operational application used the root address for its dashboard, so the public website had no place of its own.

**Answer:** The public website lives at the root address: the home page at "/", the public Activity Registration form at "/aanvragen" and the Privacy Information at "/privacy". The operational application moves to "/app", with its dashboard there; the sign-in stays at "/sign-in".  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** FR-122, UC-047 step 1

## OQ-174: Which sections does the home page of the public website have?

**Element:** FR-122  
**Raised by:** Maarten Casteels, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

The vision says that the public website explains what the product does, but not how.

**Answer:** A hero with the choices "Activiteit aanvragen" and "Aanmelden", how it works in three steps, what the platform offers the Supervisors and Members, a short privacy promise with a link to the Privacy Information, and a few frequently asked questions. The website addresses the Supervisors and Members of an Activity only: it says nothing about families or parents, because they are no part of the platform.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** FR-122, UC-047 step 2, UC-047 BR-001

## OQ-175: With which line does the home page lead?

**Element:** FR-122  
**Raised by:** Maarten Casteels, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

The home page needs a short line that says what the platform is.

**Answer:** "Jij draait het kamp, wij de bar", with a sub-line that speaks to the Supervisors and Members only and does not mention parents.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-047 BR-001

## OQ-176: How is the Privacy Information written for the first version?

**Element:** FR-088  
**Raised by:** Maarten Casteels, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

UC-036 was Draft and no text of the Privacy Information existed.

**Answer:** The Dutch text is drafted from what the specifications already decide, and the product owner approves UC-036 and the text before the page goes live.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** FR-088, UC-036 BR-001

## OQ-177: Which part of a Participant's surname does a Member see?

**Element:** C-026  
**Raised by:** Maarten Casteels, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

Reading the Privacy Information, the product owner asked that leaders see only what they need; a Member at the bar does not need the full surname.

**Answer:** The full surname is stored, and Supervisors see it; a Member who is not a Supervisor sees only the first name and the first letter of the surname ("Lotte V."), and searches by first name only, so a search reveals no surname.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** C-026, UC-028 BR-011, UC-036 BR-003

## OQ-178: Does a Member see a Participant's date of birth or age?

**Element:** C-026  
**Raised by:** Maarten Casteels, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

The date of birth drives the Age Restrictions and the Age Band trends, but a Member does not need to know how old a Participant is.

**Answer:** The date of birth is always collected. Only Supervisors see it. A Member never sees the date of birth or the age: at a Sale a Product an Age Restriction blocks shows only "Nog geen <minimum age>", and without Age Restrictions the Member sees nothing about age.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** C-026, UC-028 BR-011, UC-036 BR-003

## OQ-179: How does someone contact the Platform Host from the public website?

**Element:** FR-123  
**Raised by:** Maarten Casteels, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

The Privacy Information told the reader to contact the Platform Host without saying how.

**Answer:** One contact email address of the platform, set in the server settings, shown as a "Contact" link in the footer of the public website and in the questions section of the Privacy Information. No personal address of a Platform Host is published.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** FR-123, UC-047 BR-001, UC-036 BR-003

## OQ-180: Does the platform use cookies or analytics, and does it ask for consent?

**Element:** C-025  
**Raised by:** Maarten Casteels, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

The product owner runs a consent banner on another site and asked whether the platform needs one.

**Answer:** Now the platform sets only the cookies it needs and measures nothing, so it asks for no consent; the Privacy Information lists these cookies with purpose and lifetime. Analytics will come later, with its own use case, and only with the visitor's consent.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** C-025, UC-036 BR-003

## OQ-181: Which texts does the screen of UC-004 show?

**Element:** UC-004 step 2  
**Raised by:** /use-case-implement, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

The use case names what the Platform Host chooses and what happens, but no labels or result messages.

Recommended: the navigation item and title "Hoofdleiding aanstellen"; the field "Activiteit" with the Activities in status Preparation, Active, Completed or Interrupted; for A4 "Huidige hoofdleiding: <naam> (<e-mailadres>)" and the required choice "Wat blijft <naam>?" with "Leiding van de activiteit" and "Geen toegang meer tot de activiteit", without a default; the search field "Zoek een account op naam of e-mailadres" with the columns Naam, E-mailadres and Status (Uitgenodigd, Actief, Uitgeschakeld), where choosing a row fills "Naam" and "E-mailadres"; the button "Aanstellen"; for "Naam" and "E-mailadres" the field messages of UC-009, so A5 shows "Geef een geldig e-mailadres in"; and as result "<naam> is nu hoofdleiding van <activiteit>." (step 5, A6, A8), "<naam> heeft een uitnodiging gekregen en wordt hoofdleiding van <activiteit> zodra het account klaar is." (A1, A2, A7 invited), and "Het account van <naam> is uitgeschakeld. <naam> wordt hoofdleiding van <activiteit> zodra het account hersteld is; dan krijgt <naam> bericht." (A3, A7 disabled).

**Answer:** the navigation item and title "Hoofdleiding aanstellen"; the field "Activiteit" with the Activities in status Preparation, Active, Completed or Interrupted; for A4 "Huidige hoofdleiding: <naam> (<e-mailadres>)" and the required choice "Wat blijft <naam>?" with "Leiding van de activiteit" and "Geen toegang meer tot de activiteit", without a default; the search field "Zoek een account op naam of e-mailadres" with the columns Naam, E-mailadres and Status (Uitgenodigd, Actief, Uitgeschakeld), where choosing a row fills "Naam" and "E-mailadres"; the button "Aanstellen"; for "Naam" and "E-mailadres" the field messages of UC-009, so A5 shows "Geef een geldig e-mailadres in"; and as result "<naam> is nu hoofdleiding van <activiteit>." (step 5, A6, A8), "<naam> heeft een uitnodiging gekregen en wordt hoofdleiding van <activiteit> zodra het account klaar is." (A1, A2, A7 invited), and "Het account van <naam> is uitgeschakeld. <naam> wordt hoofdleiding van <activiteit> zodra het account hersteld is; dan krijgt <naam> bericht." (A3, A7 disabled).  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-004 step 1, UC-004 step 2, UC-004 A4, UC-004 step 7

## OQ-182: What do the email and notification of UC-004 say?

**Element:** UC-004 step 6  
**Raised by:** /use-case-implement, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

Step 6, the Invitations of A1, A2 and A7, and the Platform-Level Notification of A3 must name the Activity, but their texts are not given.

Recommended: the notification "Je bent nu hoofdleiding van <activiteit>."; the email with subject "Je bent hoofdleiding van <activiteit>" and text "Dag <naam>, je bent nu hoofdleiding van <activiteit> op Bar op Kamp. Meld je aan via <link> om de activiteit voor te bereiden."; the Invitation with subject "Uitnodiging: hoofdleiding van <activiteit>" and the text of the UC-009 Invitation with "Je wordt hoofdleiding van <activiteit>." after its first sentence; and the Platform-Level Notification "<naam> wordt hoofdleiding van <activiteit> zodra het uitgeschakelde account hersteld is.".

**Answer:** the notification "Je bent nu hoofdleiding van <activiteit>."; the email with subject "Je bent hoofdleiding van <activiteit>" and text "Dag <naam>, je bent nu hoofdleiding van <activiteit> op Bar op Kamp. Meld je aan via <link> om de activiteit voor te bereiden."; the Invitation with subject "Uitnodiging: hoofdleiding van <activiteit>" and the text of the UC-009 Invitation with "Je wordt hoofdleiding van <activiteit>." after its first sentence; and the Platform-Level Notification "<naam> wordt hoofdleiding van <activiteit> zodra het uitgeschakelde account hersteld is.".  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-004 step 6, UC-004 BR-008

## OQ-183: What happens when the Email Service refuses an email of UC-004?

**Element:** UC-004 step 6  
**Raised by:** /use-case-implement, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

The use case has no flow for a refused email in step 6, A1, A2 or A7.

Recommended: as in UC-009 A3 and OQ-172, the appointment or Pending Assignment is kept; a refused Invitation is not recorded and the earlier Invitation links stay as they were, so the Platform Host can resend it (UC-043); the result message adds "De e-mail kon niet verstuurd worden; probeer het later opnieuw.".

**Answer:** as in UC-009 A3 and OQ-172, the appointment or Pending Assignment is kept; a refused Invitation is not recorded and the earlier Invitation links stay as they were, so the Platform Host can resend it (UC-043); the result message adds "De e-mail kon niet verstuurd worden; probeer het later opnieuw.".  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-004 A9

## OQ-184: What happens when the Platform Host appoints the person who already is the Primary Supervisor?

**Element:** UC-004 step 4  
**Raised by:** /use-case-implement, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

A4 replaces the current Primary Supervisor, but the use case does not say what happens when the same User Account is chosen again.

Recommended: nothing changes, no email is sent, and the screen states "<naam> is al hoofdleiding van <activiteit>.".

**Answer:** nothing changes, no email is sent, and the screen states "<naam> is al hoofdleiding van <activiteit>.".  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-004 A10

## OQ-185: Does the responsive layout of NFR-007 cover the public website?

**Element:** NFR-007  
**Raised by:** /use-case-coverage, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

NFR-007 named only the operational application, while UC-047 linked it for the public website, which OQ-173 keeps apart from that application.

**Answer:** NFR-007 covers every screen of the platform, the public website included. It is a property of all screens, so no single use case links it.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** NFR-007, UC-047

## OQ-186: Can a Staff User manage their own User Account?

**Element:** FR-124  
**Raised by:** /use-case-spec, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

No requirement or use case let a signed-in Staff User change the password, replace or remove the Second Factor, manage Passkeys, link an Identity Provider, or change the name or email address.

**Answer:** Yes, in one use case: the password, replacing and removing the Second Factor, Passkeys and Identity Providers, and the name and email address, the email address confirmed through a link to the new address. The last sign-in method cannot be removed, and every change needs a sign-in less than 10 minutes ago or a confirmation with a current method. Every change of a sign-in method or email address sends an email and is recorded in the Security Audit Log.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** FR-124, FR-125, UC-048

## OQ-187: Which rule does a new password meet?

**Element:** UC-048 BR-004  
**Raised by:** /use-case-spec, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

No requirement or use case states a password rule; UC-010 and UC-012 choose a password without one.

Recommended: at least 12 characters and different from the current password, the same rule for UC-010 and UC-012.

**Answer:** at least 12 characters and different from the current password, the same rule for UC-010 and UC-012.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-048 BR-004, UC-010 A2, UC-012 A3

## OQ-188: How long is the confirmation link of a new email address valid, and who is told?

**Element:** UC-048 BR-005  
**Raised by:** /use-case-spec, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

The answer of OQ-186 confirms a new email address through a link, but gives no validity and does not say who hears of the change.

Recommended: single-use, valid for 24 hours; once opened, the change notification goes to the previous address.

**Answer:** single-use, valid for 24 hours; once opened, the change notification goes to the previous address.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-048 BR-005, UC-048 A12

## OQ-189: Which Dutch texts does UC-048 show?

**Element:** UC-048 step 2  
**Raised by:** /use-case-spec, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

Only the menu entry "Mijn account" is given; the labels, messages and the change notification email have no text yet.

Recommended: the texts follow UC-046 and UC-011 BR-007, and are proposed with the implementation for approval.

**Answer:** the texts follow UC-046 and UC-011 BR-007, and are proposed with the implementation for approval.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-048 BR-006

## OQ-190: Which pages, drawings and interactions does the public website have, and who tops up in its demo?

**Element:** UC-047  
**Raised by:** /use-case-spec, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

The public website was one page with text only; the product owner asked for a fuller website with visuals and interactions.

**Answer:** Four pages, Home, Hoe het werkt, Voor de leiding and Vragen, with a menu that stays at the top and folds on a phone, drawings in the house colours without people, gentle motion on scroll that stops for reduced motion, clickable steps, a Wallet demo and questions that open and close, as in the approved design. In the demo and the texts, a Top-up is made by a Supervisor of any role, the Hoofdleiding or an Assistent; every Staff User sells.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-047

## OQ-191: What does each page of the public website tell search engines and social media?

**Element:** UC-047  
**Raised by:** /use-case-spec, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

The pages of the public website had no icon, no preview for social media and no linked data.

**Answer:** Every page has the icon of Bar op Kamp, a title and a description of its own, its own address as the canonical one, a preview image for social media, and linked data that names the page as part of the website Bar op Kamp, published by Maarten Casteels as the same person his website casteels.dev describes; the questions page adds its questions and answers.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-047

## OQ-192: Does typing in a search field that shows its results while typing count as an action?

**Element:** UC-045 BR-001  
**Raised by:** /use-case-implement, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

UC-045 BR-001 counted typing in a field that has not been left as no action, so the account search of UC-004 ran only once the field was left, which felt slow to the Platform Host.

**Answer:** Typing in a search field that shows its results while the Staff User types counts as an action; typing in any other field that has not been left still does not.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-045 BR-001

## OQ-193: Does a new Assistant Supervisor get the notification of their appointment?

**Element:** UC-019 step 3  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

FR-101 let an Assistant Supervisor receive only action-required notifications, while UC-019 sent an appointment notification.

**Answer:** Yes: the appointment notification is an acknowledgement-only exception to FR-101.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-019 step 3, UC-019 BR-003, FR-101

## OQ-194: Does completing a User Account count as a successful sign-in?

**Element:** UC-010 step 7  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

UC-010 signs the Staff User in after completion without saying whether the effects of a sign-in of UC-011 apply.

**Answer:** Yes: the failed password sign-ins are reset, the last sign-in moment is set and the device is recorded as known, as in UC-011.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-010 step 7, UC-010 step 8

## OQ-195: How many Participants does a new Family Wallet need?

**Element:** UC-024 step 4  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

The entity model asked for at least one membership, while a Family Wallet is meant for several family members.

**Answer:** At least two at creation; a Family Wallet with one Participant left stays.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-024 step 4, UC-024 A9, UC-024 BR-002, Entity: WALLET

## OQ-196: Which Reservations block removing a Family Wallet?

**Element:** UC-024 A5  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

UC-024 spoke of an open Reservation, the entity model of any Reservation, while released Reservations stay as records.

**Answer:** Only an open Reservation blocks; a released one does not.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-024 A5, UC-024 BR-002, Entity: WALLET, Entity: FAMILY_WALLET_MEMBERSHIP, Entity: RESERVATION

## OQ-197: What happens to the name a Supervisor enters for a person who already has a User Account?

**Element:** UC-008 step 4  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

PENDING_ASSIGNMENT has no name, and an existing account could have been renamed by the entry.

**Answer:** The entered name is used only to create a new invited User Account; an existing account keeps its own name.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-008 BR-006, UC-008 A1, UC-008 A4

## OQ-198: Which activities count as overlapping, and is the email still sent?

**Element:** UC-008 A4  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

A4 skipped the email of the main flow and did not say which activities count.

**Answer:** Activities in Preparation or Active with a claimed role or a Pending Assignment of the email address count, for any account state; the email is still sent.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-008 A4, UC-008 BR-005

## OQ-199: May a Supervisor register Sales?

**Element:** UC-028 step 1  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

UC-028 named only the Member as actor while step 1 and BR-011 spoke of a Supervisor.

**Answer:** Yes: Primary and Assistant Supervisors register Sales too and may also search by surname.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-028 step 1, UC-028 BR-011, FR-059

## OQ-200: Which figure blocks a Participant from buying?

**Element:** UC-028 A9  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

A9 checked the balance, while the Available Balance can be negative after a Correction.

**Answer:** A negative Available Balance blocks; a split Sale takes only a positive Available Balance of the Individual Wallet first.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-028 A9, UC-028 BR-005, UC-028 BR-006

## OQ-201: How do a Category limit and a Product limit combine?

**Element:** UC-021 BR-003  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

The rule said the limit that allows the fewest units, without saying whether configured or remaining units are compared.

**Answer:** Each limit counts the units still allowed under it; the smallest remainder wins.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-021 BR-003

## OQ-202: May a Product Purchase Limit be equal to or higher than its Category limit?

**Element:** UC-021 BR-008  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

Such a limit never takes effect, while FR-041 calls it stricter.

**Answer:** No: it must be lower and is refused otherwise.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-021 A4, UC-021 BR-008

## OQ-203: Can a Category with Products be removed?

**Element:** UC-021 A7  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

PRODUCT.category_id is required, so the Products would be removed with it or the removal refused.

**Answer:** No: its Products are removed or moved first.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-021 A7, UC-021 BR-009

## OQ-204: Which neutral name does a Family Wallet get when a Participant is removed?

**Element:** UC-023 BR-003  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

The rule asked for a neutral name without saying which.

**Answer:** "Gezinsportemonnee <n>", with a number unique among the Family Wallets of the Activity; the Supervisor may rename it.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-023 A3, UC-023 BR-003, UC-024 A10, Entity: WALLET

## OQ-205: In which statuses can the settings of an Activity change, and is a save partial?

**Element:** UC-005 BR-006  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

A Supervisor still works in a Completed, Cancelled or Interrupted Activity, and a refused change could leave other changes stored.

**Answer:** Settings change only in Preparation or Active and are shown only otherwise; a save stores all changes or none.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-005 A4, UC-005 BR-006, UC-005 BR-007

## OQ-206: What happens to a possible duplicate the Supervisor judges to be the same person?

**Element:** UC-022 BR-003  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

Only a different person had a path; the same person had none.

**Answer:** It is not imported, like an exact duplicate; the existing Participant is corrected through UC-023 when needed.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-022 A3, UC-022 BR-003

## OQ-207: What does a Sale or Approval Request do when the open Bar Session is overdue?

**Element:** UC-028 step 11  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

A Bar Session whose duration has passed counts as closed (UC-029 BR-001), but a failed close leaves it open in the records, and an Activity has at most one open Bar Session.

**Answer:** It first closes the overdue Bar Session as UC-029 steps 2 to 4 do, in a transaction of its own, and then starts a new one.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-028 step 11, UC-028 A5, UC-028 BR-007, UC-030 step 6, UC-030 BR-007, UC-031 A3, UC-031 BR-002

## OQ-208: May a Supervisor request a Purchase Exception?

**Element:** UC-030  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

Supervisors register Sales (OQ-199), so a Purchase Rule can block a Product in their Sale too.

**Answer:** Yes: Supervisor is a primary actor of UC-030 next to Member.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-030, UC-031 step 2

## OQ-209: What happens when closing an overdue Bar Session fails during a Sale or Approval Request?

**Element:** UC-028 BR-007  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

An Activity has at most one open Bar Session, so no new one can start while the close fails (UC-029 A1).

**Answer:** The Sale or Approval Request is refused and nothing is recorded; the Staff User is asked to try again and every Platform Host is told, as in UC-029 A1.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-028, UC-030

## OQ-210: When is an overdue Bar Session closed during a Sale or Approval Request?

**Element:** UC-028 step 4  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

Closing it after the balance checks lets its Reservations cause a needless refusal.

**Answer:** Before any balance check: at UC-028 step 4 and at the start of UC-030 step 4.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-028, UC-030

## OQ-211: May a Supervisor decide an Approval Request they created themselves?

**Element:** UC-031 BR-005  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

Supervisors may request a Purchase Exception (OQ-208).

**Answer:** Yes, always: a Supervisor may decide any Approval Request of their Activity, their own included.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-031 BR-005

## OQ-212: Which Dutch texts do the new reasons, name checks and emails use?

**Element:** UC-006 step 4  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

The review found English literals and missing Dutch texts (C-012).

**Answer:** Reasons "Activiteit afgelopen", "Barsessie gesloten", "Activiteit onderbroken"; Participant names "Geef de voornaam in", "Geef de achternaam in", "De voornaam is maximaal 100 tekens", "De achternaam is maximaal 100 tekens"; UC-008 sign-in message and Invitation texts as written in UC-008 BR-007; UC-004 A3 adds "Herstel het account in Gebruikersbeheer om de aanstelling te voltooien."  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-004 A3, UC-006, UC-007, UC-008 BR-007, UC-023 A11, UC-028 BR-007, UC-029

## OQ-213: What happens when a Product is taken off sale while a Sale is being put together?

**Element:** UC-028 step 10  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

The Product list is shown at step 5, the Sale is confirmed at step 10.

**Answer:** The Sale is refused with "<Product> wordt niet meer verkocht" and the current Products, as in UC-031 A4 (UC-028 A13). A Sale belongs to the Bar Session that was open at step 4.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-028 step 10, A5, A13, BR-007, BR-010

## OQ-214: What about an appointment on the planned end date, and interrupting an Activity past its end date?

**Element:** UC-006 BR-005  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

The daily run happens at 00:00.

**Answer:** Keep it simple: an appointment on the planned end date is too late and the Activity is cancelled; an Activity past its planned end date counts as Completed and can no longer be interrupted (UC-007 A4).  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-006 BR-005, UC-007 A4, UC-007 BR-002

## OQ-215: What is stored when the Invitation expires before step 5?

**Element:** UC-010 step 5  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

A1 and A2 choose a sign-in method and a Second Factor before step 5 checks the Invitation again.

**Answer:** Nothing: the Passkey, password and Second Factor are kept aside and stored, with their audit entries, only after the check of step 5 passes.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-010 BR-004, step 5, A1, A2, A3

## OQ-216: Who writes the missing Dutch texts of UC-008, UC-010 and the email footer?

**Element:** UC-008 step 5  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

The review found messages without a Dutch text (C-012).

**Answer:** Claude drafts them in the style of UC-004 and UC-011; the product owner reviews them in the diff and changes any he does not like.  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-008, UC-010, email footer

## OQ-217: Can an exact duplicate row refused in step 3 still be imported?

**Element:** UC-022 BR-003  
**Raised by:** /spec-review, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

Step 3 refuses it automatically; A3 refuses a selected exact duplicate.

**Answer:** Only after the Supervisor corrects it so it is no longer an exact duplicate; selected unchanged, the import is refused (A3).  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-022 BR-003

## OQ-218: How does UC-002 write a date and the period of a request?

**Element:** UC-002 step 2  
**Raised by:** /cucumber-use-case-test, 2026-12-29  
**Blocking:** No  
**Status:** Resolved  

Step 2 names the columns "Ingediend op" and "Periode" and step 4 the labels "Geplande startdatum", "Geplande einddatum" and "Ingediend op", but UC-002 does not say how a date is written or how the planned start and end date form the value of "Periode". The application shows "2 november 2026" and "25 oktober 2027 – 29 oktober 2027"; the scenarios do not check these values until the format is specified.

**Answer:** As the application shows it: the day without a leading zero, the Dutch month written out and the year; a period is the start and end date joined by " – ".  
**Answered by:** Maarten Casteels, 2026-12-29  
**Resolved in:** UC-002 BR-006

## OQ-219: Identity Provider in UC-010 built by the product owner

**Element:** UC-010 step 3  
**Raised by:** /use-case-implement, 2026-12-30  
**Blocking:** No  
**Status:** Resolved  

The product owner connects the Identity Provider himself (ADR-004), so this implementation of UC-010 leaves out the choice of an Identity Provider in steps 2 and 3, steps 3 and 4, linking the identity in step 5, the Identity Provider trigger of A4, and A7. They are built and tested with his Identity Provider work.

**Answer:** "you can move social logins to another usecase and keep and finish those 2"  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** UC-010, UC-011, UC-050  

## OQ-220: Identity Provider in UC-011 built by the product owner

**Element:** UC-011 step 3  
**Raised by:** /use-case-coverage, 2026-12-30  
**Blocking:** No  
**Status:** Resolved  

The product owner connects the Identity Provider himself (ADR-004), so this implementation of UC-011 leaves out the choice of an Identity Provider in step 2, steps 3 and 4, finding the User Account linked to the identity in step 5, and the Identity Provider triggers of A4 and A8. They are built and tested with his Identity Provider work, together with OQ-219 for UC-010.

**Answer:** "you can move social logins to another usecase and keep and finish those 2"  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** UC-010, UC-011, UC-050  

## OQ-221: Does completing the Invitation of a Platform Bootstrap belong in UC-010?

**Element:** UC-010 step 6  
**Raised by:** Maarten Casteels, 2026-12-30  
**Blocking:** No  
**Status:** Resolved  

UC-010 held the Platform Host grant, the completion and its Security Audit Log entry of a Platform Bootstrap in step 6, the second message of A3 for an expired Platform Bootstrap, the Platform Bootstrap part of BR-002 and the matching postconditions, while UC-000 is not built yet.

**Answer:** Move to UC-000: everything about completing a Platform Bootstrap moves into UC-000, as flows that run when the Invitation of a Platform Bootstrap is completed through UC-010, with the messages verbatim; UC-010 keeps the plain Invitation and one pointer sentence to UC-000, the same pattern as moving the Identity Provider to UC-050.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** UC-000 A7, UC-000 A8, UC-000 BR-003, UC-010 step 6, UC-010 A3, UC-010 BR-002, UC-050 A1, UC-050 A4  

## OQ-222: Does the Notification Centre without a Selected Activity belong in UC-011?

**Element:** UC-011 A6  
**Raised by:** Maarten Casteels, 2026-12-30  
**Blocking:** No  
**Status:** Resolved  

UC-011 A6 and A9 showed the account-wide Notification Centre (UC-040 BR-003), and A9 let the Staff User choose the Activity by opening a notification (UC-040 BR-005) and opened its task, while that behaviour belongs to the notifications.

**Answer:** Move to UC-040: A6 shows its message, and what it already shows besides the Notification Centre, and A9 the Activity choice; showing the Notification Centre, choosing an Activity by opening a notification and opening its task move into UC-040, with the Notification Centre part of Success Postcondition 1.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** UC-040 A7, UC-011 A6, UC-011 A9  

## OQ-223: Does linking an Identity Provider belong in UC-048?

**Element:** UC-048 A6  
**Raised by:** Maarten Casteels, 2026-12-30  
**Blocking:** No  
**Status:** Resolved  

UC-048 held linking an Identity Provider (A6), Identity Not Linkable (A7), unlinking an Identity Provider in A8, the linked Identity Providers in step 2, and counted a linked Identity Provider as a sign-in method in BR-001 and BR-002, while the Identity Provider is described in UC-050 and built with the product owner's Identity Provider work (ADR-004).

**Answer:** "move social logins to another usecase": linking and unlinking an Identity Provider from "Mijn account" move to UC-050 as alternative flows, texts and messages verbatim; UC-048 keeps the password, Second Factor, Passkeys, name and email, and its BR-001 counts the password and Passkeys, with one sentence that UC-050 adds a linked Identity Provider as a sign-in method.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** UC-048 step 2, UC-048 A6, UC-048 A7, UC-048 A8, UC-048 BR-001, UC-048 BR-002, UC-050 A6, UC-050 A7, UC-050 A8, UC-050 BR-004  

## OQ-224: Can a Staff User remove their password?

**Element:** UC-048 A8  
**Raised by:** /use-case-spec, 2026-12-30  
**Blocking:** No  
**Status:** Resolved  

UC-048 A8 let a Staff User remove the password while a Passkey remained, taking its Second Factor with it, while the failure postconditions promised that a Platform Host never loses the Second Factor of their password.

**Answer:** The password can never be removed, only changed. A Staff User can remove a Passkey while another sign-in method remains, and the Second Factor, except a Platform Host, who can only replace it.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** UC-048 A8, BR-001, failure postconditions


## OQ-225: Can a Staff User add a password and a Second Factor on "Mijn account"?

**Element:** UC-048 step 2  
**Raised by:** /spec-review, 2026-12-30  
**Blocking:** No  
**Status:** Resolved  

UC-048 step 2 showed the password "with or without a Second Factor", but offered no way to set a first password on a Passkey-only User Account, nor to set up a Second Factor for a password without one; steps 3 to 5 assumed a password.

**Answer:** A Passkey-only User Account can set a first password on "Mijn account": the password rule BR-004, the recent confirmation BR-002 with its Passkey, recorded as Sign-in Method Added, with the change notification BR-003. A password without a Second Factor can get one there through the setup of UC-046 steps 1 to 4, recorded as UC-046 records it, with the change notification. Step 2 says what it shows for an account without a password and offers these actions; main steps 3 to 5 apply when the account has a password.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** UC-048 step 2, UC-048 A14, UC-048 A15, UC-048 BR-001, UC-048 BR-002

## OQ-226: Must the Staff User be signed in to confirm a new email address?

**Element:** UC-048 A10 step 4  
**Raised by:** /spec-review, 2026-12-30  
**Blocking:** No  
**Status:** Resolved  

UC-048 A10 step 4 let the Staff User open the confirmation link, but did not say whether that requires being signed in, nor what happens when another User Account is signed in.

**Answer:** Opening the email confirmation link requires being signed in; only the same User Account can confirm. Opening it signed out asks for a sign-in first (UC-011) and then confirms; signed in as another User Account, it is refused like A12.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** UC-048 A10, UC-048 A12, UC-048 BR-005, failure postconditions

## OQ-227: Email first on the sign-in screen

**Element:** UC-011 step 2  
**Raised by:** /use-case-spec, 2026-12-30  
**Blocking:** No  
**Status:** Resolved  

The product owner knows sign-in screens that ask for the email address first and then offer a Passkey or another way. Offering the Passkey only when that email has one would tell anyone which email addresses have an account, against UC-011 BR-005. Recommended reading: the email address first, then always the same screen with the Passkey and the password, whatever the address, with Passkey autofill on the email field. To decide after UC-048.

**Answer:** The safe way: the email address first, with Passkey autofill on that field, then always the same screen with the Passkey and the password, whatever the address.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** UC-011 step 2, A2, A11, BR-010

## OQ-228: Which device does the notification of an email change name?

**Element:** UC-048 BR-003  
**Raised by:** /use-case-implement, 2026-12-30  
**Blocking:** No  
**Status:** Resolved  

BR-003 names "the device that requested the change". For an email change (A10) the Staff User requests the change on one device and opens the confirmation link, perhaps on another; the change happens when the link is opened. EMAIL_CHANGE_REQUEST in the entity model keeps no device, so the device of the request is not known when the notification is sent.

Readings: (a) the device that opened the link and so made the change, which the implementation does now; (b) the device that requested the change, which needs a device description on EMAIL_CHANGE_REQUEST in the entity model; (c) both.

**Answer:** The device that requested the change on "Mijn account" (A10), stored with the request.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** UC-048 BR-003, EMAIL_CHANGE_REQUEST.device_description


## OQ-229: Does a wrong current password on "Mijn account" count toward the password sign-in block?

**Element:** UC-048 A1  
**Raised by:** /use-case-implement, 2026-12-30  
**Blocking:** No  
**Status:** Resolved  

A1 refuses a wrong current password or code, and A11 a wrong recent confirmation, without saying whether those attempts count as failed password sign-ins toward the block of UC-011 BR-002, or are recorded in the Security Audit Log. A Staff User who is already signed in proves less by a wrong password than a stranger does, but a hijacked session could guess the password without limit.

Readings: (a) they do not count and are not recorded, which the implementation does now; (b) they count toward the block of UC-011 BR-002 and are recorded as Failed Sign-in; (c) a limit of their own for "Mijn account".

**Answer:** Count and log: a wrong password or code on "Mijn account" counts toward the block of UC-011 BR-002 and is recorded as a Failed Sign-in.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** UC-048 A1, A11

## OQ-230: Is a new password checked against passwords known from data leaks?

**Element:** UC-048 BR-004  
**Raised by:** Maarten Casteels, 2026-12-30  
**Blocking:** No  
**Status:** Resolved  

BR-004 asked only for 12 characters and a change from the current password. Current practice (NIST, OWASP) also refuses passwords known from data leaks and shows the rule while the password is chosen. Readings: (a) show the rule only; (b) show the rule and check new passwords at a leaked password service, accepting the password when the service does not answer.

**Answer:** (b): show "Minstens 12 tekens." under every new-password field and refuse a password known from a data leak, checked at the Have I Been Pwned range service with only 5 characters of the SHA-1 hash; without an answer within 2 seconds the password is accepted on the other rules and the skip is logged.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** UC-048 BR-004, NFR-026, glossary Leaked Password Service, UC-010, UC-012

## OQ-231: How does a Staff User who lost the Second Factor get back in?

**Element:** FR-127  
**Raised by:** Maarten Casteels, 2026-12-30  
**Blocking:** No  
**Status:** Resolved  

A password sign-in with a Second Factor succeeds only with its code (UC-011 BR-001). The specification had no way back for a Staff User who lost the authenticator app, other than a Passkey. Readings: (a) single-use recovery codes; (b) a reset by a Platform Host; (c) both.

**Answer:** (c). First, 10 single-use Recovery Codes, shown once when the Second Factor is set up (UC-046 and the setups of UC-010 A2, UC-011 A13 and UC-048 A15) or replaced (UC-048 A3), with copy and download, stored only securely; one is entered at sign-in in place of the verification code, a used or unknown code counts as a wrong code toward UC-011 BR-002, each works once, and every use sends an email to the account naming moment and device and records an event in the Security Audit Log; "Mijn account" shows how many unused codes remain and makes a new set, which voids the old one, with the recent confirmation and the change notification; removing the Second Factor voids the codes; after a code no new Second Factor is forced. Second, a new use case UC-051 Reset Second Factor: a Platform Host turns off the Second Factor of another Staff User, and voids the Recovery Codes, after checking who that person is; never their own; the Second Factor of a Platform Host is reset only by another Platform Host, and UC-011 A13 then requires a new one at the next password sign-in; an email to the account and an event in the Security Audit Log. How the identity is checked is OQ-232; the only Platform Host is OQ-233.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** FR-127, FR-128, NFR-021, Glossary: Recovery Code, Glossary: Second Factor, Entity: RECOVERY_CODE, Entity: SECURITY_AUDIT_LOG_ENTRY.event_type, UC-046 BR-004, UC-010 step 5, UC-010 step 8, UC-011 A14, UC-011 BR-011, UC-048 A3, UC-048 A4, UC-048 A17, UC-051  

## OQ-232: How does a Platform Host check the identity of a Staff User before resetting the Second Factor?

**Element:** UC-051 BR-002  
**Raised by:** Maarten Casteels, 2026-12-30  
**Blocking:** No  
**Status:** Resolved  

UC-051 step 3 records only that the Platform Host confirms having checked the identity; the method is not decided. Whoever convinces a Platform Host to reset can sign in with the password alone, so the check decides how strong the Second Factor is. Readings: (a) left to the Platform Host, who knows the person and checks in person or by a video call, as now written; (b) a fixed check named in the use case, such as a call back on a phone number known beforehand; (c) the platform first sends a confirmation link to the email address of the User Account, and the reset takes effect only once the person opens it; (d) a Supervisor of an Activity of the person confirms who it is.

**Answer:** (a): left to the Platform Host, by a call, in person or otherwise; the reset takes effect at once after the confirmation of having checked it.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** UC-051 BR-002


## OQ-233: What happens when the only Platform Host loses the Second Factor and the Recovery Codes?

**Element:** UC-051 BR-001  
**Raised by:** Maarten Casteels, 2026-12-30  
**Blocking:** No  
**Status:** Resolved  

A Platform Host never resets their own Second Factor (UC-051 BR-001). A Platform Host with a Passkey still signs in and can replace the Second Factor in "Mijn account" (UC-048 A3, with the recent confirmation of a Passkey). Without a Passkey, the only Platform Host cannot sign in. UC-000 does not cover it: the Platform Bootstrap runs once in the life of the platform and only while no User Account has the Platform Host role (UC-000 BR-001, BR-002), and the Deployment Operator acts only through the installation settings and the reports of the start-up (UC-000 BR-004). Readings: (a) not covered by the application: the platform recommends a second Platform Host (UC-049) or a Passkey, and the Deployment Operator restores access outside the application; (b) a new installation setting with which the Deployment Operator resets the Second Factor of a named Platform Host at start-up, recorded in the Security Audit Log and announced by email, without a screen or a public entry point; (c) the platform requires at least two Platform Hosts, or a Passkey for the only one.

**Answer:** (a): handled outside the application by the Deployment Operator; "Mijn account" advises a lone Platform Host without a Passkey to add one or to ask for a second Platform Host. No new screen, role or endpoint.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** UC-048 step 2


## OQ-234: Which name does a Passkey get, and what does the list of Passkeys show?

**Element:** UC-048 step 2  
**Raised by:** Maarten Casteels, 2026-12-30  
**Blocking:** No  
**Status:** Resolved  

UC-048 step 2 showed the name the device gave a Passkey, or "Passkey", and the date it was added. Devices often give no name, so several Passkeys could not be told apart.

**Answer:** A new Passkey (UC-048 A5, UC-010 steps 3 and 4) gets as suggested name the device description as UC-011 BR-007 names devices, such as "Firefox op macOS". The Staff User can change it when adding and later in "Mijn account" with "Naam wijzigen". The name is trimmed, not empty, and at most 50 characters. The list shows per Passkey its name, the date added and the date last used, which a Passkey sign-in (UC-011) sets.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** FR-124, UC-048 step 2, UC-048 A5, UC-048 A18, UC-048 BR-007, UC-010 step 4, UC-011 step 6, Entity: SIGN_IN_METHOD.passkey_label, Entity: SIGN_IN_METHOD.passkey_last_used_at  

## OQ-235: Does renaming a Passkey need the recent confirmation and send the change notification?

**Element:** UC-048 A18  
**Raised by:** Maarten Casteels, 2026-12-30  
**Blocking:** No  
**Status:** Resolved  

UC-048 BR-002 asks the recent confirmation for "every change of a sign-in method", and BR-003 sends the change notification and UC-048 records an event for every such change. A new name changes no credential and grants no access, but the wording covers it. Readings: (a) renaming is not a change of a sign-in method in the sense of BR-002 and BR-003: no recent confirmation, no change notification, no Security Audit Log event, and both rules say so; (b) renaming is such a change: recent confirmation, change notification and an event, like every other change of a sign-in method; (c) no recent confirmation, but an event in the Security Audit Log.

**Answer:** (a): renaming is no change of a sign-in method in the sense of BR-002 and BR-003: no recent confirmation, no change notification and no Security Audit Log event.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** UC-048 A18, BR-002, BR-003

## OQ-236: Does removing a sign-in method or the Second Factor ask for the confirmation within 10 minutes of signing in?

**Element:** UC-048 BR-002  
**Raised by:** Maarten Casteels, 2026-12-30  
**Blocking:** No  
**Status:** Resolved  

UC-048 BR-002 skips the confirmation when the Staff User signed in less than 10 minutes ago, also for removing the Second Factor (A4) or a Passkey (A8). Readings: (a) keep the 10 minutes for every change; (b) a removal always asks for the confirmation, every other change keeps the 10 minutes; (c) every change always asks; (d) a shorter window.

**Answer:** (b): removing a sign-in method or the Second Factor always asks for the confirmation with a current sign-in method, however recently the Staff User signed in; every other change of BR-002 keeps the 10 minutes.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** UC-048 BR-002, A4, A8

## OQ-237: How do the toasts behave, and which use cases link NFR-008?

**Element:** NFR-008  
**Raised by:** /use-case-test, 2026-12-30  
**Blocking:** No  
**Status:** Resolved  

The product owner asked that the outcome of every action is a toast that stacks with the others and closes with a cross, accessible to WCAG 2.1 AA. The implementation shows a success for 8 seconds, keeps a warning or a refusal until it is closed, announces a refusal at once, closes a toast with its cross or Esc, and names the cross "Melding sluiten" (drafted, as OQ-189 does for texts). No use case states this, and no **Requirements:** line links NFR-008, so the scenarios of UC-009 that check it cannot carry the tag @NFR-008.

Recommended: record the toast behaviour above in NFR-008 or a shared rule, approve the text "Melding sluiten", and link NFR-008 on the Requirements line of every use case with a screen.

**Answer:** NFR-008 applies to every page and every component of the public website and the operational application, so every use case with a screen links NFR-008. The outcome of an action is a toast: a success closes by itself after 8 seconds, a warning or a refusal stays until it is closed, a refusal is announced at once, every toast closes with its cross or Esc and takes no focus. Every view is checked with axe-core in a real browser in the end-to-end build (ADR-006). The close label "Melding sluiten" stays a drafted text, as OQ-189 does for texts.  
**Answered by:** Maarten Casteels, 2026-12-30  
**Resolved in:** NFR-008; the Requirements line of every use case with a screen; ADR-006

## OQ-238: Does the accessibility check of NFR-008 cover only a page as it opens, or every state a use case shows in it?

**Element:** NFR-008  
**Raised by:** /use-case-coverage, 2026-12-31  
**Blocking:** No  
**Status:** Resolved  

The coverage audits of the Tested use cases found that the axe-core check of ADR-006 opens each page in its first state only. Steps shown later on the same page, dialogs, forms and toasts (the Recovery Codes of UC-046, the confirmation dialog of UC-048, steps 2 and 3 of UC-004) are never checked. The answer to OQ-237 says NFR-008 applies to every page and every component, but the NFR-008 row says "on any view" and holds none of the toast behaviour of OQ-237.

Recommended: check every state a use case shows, and write the toast behaviour of OQ-237 into the NFR-008 row.

**Answer:** The axe-core check covers every state a use case shows in a view: each step, dialog, form and toast, not only the page as it opens. The toast behaviour of OQ-237 is part of the NFR-008 row. The activity selector of UC-016, which lives in the shared layout, gets an axe-core check of its own with its list open.  
**Answered by:** Maarten Casteels, 2026-12-31  
**Resolved in:** NFR-008

## OQ-239: Who removes Security Audit Log entries older than 12 months?

**Element:** NFR-021  
**Raised by:** /use-case-coverage, 2026-12-31  
**Blocking:** No  
**Status:** Resolved  

NFR-021 keeps Security Audit Log entries for 12 months, after which they are removed, and UC-036 BR-003 tells Staff Users so. No use case and no code removes them: the application only adds entries. The removal can be a scheduled job of the system (a use case with the Layers line Service, or an architecture decision), or a task of the Deployment Operator.

Recommended: a daily scheduled job of the system that removes the entries older than 12 months, specified as a use case with the Layers line Service.

**Answer:** A use case of the Scheduler removes them: every day, at the start of the calendar day in Europe/Brussels, it removes every Security Audit Log entry older than 12 months and records the run without the content of the removed entries, like UC-044 does for expired requests.  
**Answered by:** Maarten Casteels, 2026-12-31  
**Resolved in:** UC-052

## OQ-240: What does a save do when the Activity ended after the settings were opened?

**Element:** UC-005 step 4  
**Raised by:** /use-case-implement, 2026-12-31  
**Blocking:** No  
**Status:** Resolved  

BR-006 allows changes only in status Preparation or Active, and A4 handles an ended Activity when the settings are opened (step 2). No alternative flow covers an Activity that becomes Completed, Cancelled or Interrupted while a Supervisor has the settings open and then saves (step 4). Readings: refuse the save as BR-006 says, with the A4 message, and show the settings read-only; or accept the save.

**Answer:** The save is refused and stores none of the changed settings (BR-006, BR-007); System shows the message of A4 and then displays the settings without allowing them to be changed.  
**Answered by:** Maarten Casteels, 2026-12-31  
**Resolved in:** UC-005 A5

## OQ-241: Which Dutch texts does the settings screen show?

**Element:** UC-005 step 2  
**Raised by:** /use-case-implement, 2026-12-31  
**Blocking:** No  
**Status:** Resolved  

UC-005 states no labels or messages for the settings, the confirmation of step 5 or the refusals of A1 to A4.

**Answer:** Drafted texts, to approve later as OQ-189 does: menu section "Leiding", title "Instellingen van de activiteit"; fields "Duur van een barsessie (minuten)", "Meerdere stuks van een product per verkoop toestaan", "Na de activiteit" with "Resterend tegoed terugbetalen" and "Aanmoedigen om het tegoed op te maken", "Tijdzone"; button "Opslaan"; step 5 "De instellingen zijn opgeslagen."; A2 "Geef een geheel aantal minuten groter dan 0 in."; A3 "Geef een geldige tijdzone in, zoals Europe/Brussels."; A1, and in status Active next to the time zone, "De tijdzone kan alleen gewijzigd worden tijdens de voorbereiding."; A4 "De activiteit is afgelopen; de instellingen kunnen niet meer gewijzigd worden."  
**Answered by:** Maarten Casteels, 2026-12-31  
**Resolved in:** UC-005 BR-008

## OQ-242: What does a save do when another Activity was selected since the settings were opened?

**Element:** UC-005 step 4  
**Raised by:** /ponytail-review, 2026-12-31  
**Blocking:** No  
**Status:** Resolved  

The Selected Activity is kept once per session, so for every tab of the Staff User. When the settings are open in one tab and another Activity is selected in a second tab, a save in the first tab could store the settings shown for one Activity on the other, keep saving to the Activity shown, or be refused.

**Answer:** The save is refused with a message that another Activity was selected, and none of the changed settings is stored. The message is drafted with the texts of BR-008: "Er is intussen een andere activiteit gekozen; de instellingen zijn niet opgeslagen."  
**Answered by:** Maarten Casteels, 2026-12-31  
**Resolved in:** UC-005 A6
