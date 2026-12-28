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
