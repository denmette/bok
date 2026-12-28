# Glossary

| Term | Definition | Avoid |
|------|------------|-------|
| Active | Activity status from the start date until the planned end date, in which daily operations such as Sales are allowed. |  |
| Activity | A camp, course, weekend, training activity, children's day programme or similar period with a bar, run on the platform; the unit to which data and access belong. Its dates are evaluated in its time zone, Europe/Brussels by default. | Project |
| Activity Registration Request | A request to run an Activity on the platform, with name, planned dates, location, proposed Supervisor and a contact email address; a public request enters the review queue only after its email address is confirmed. Contains no Participant data. | Booking |
| Age Band | A non-overlapping age range used only for aggregated product trends after Anonymisation, by the Participant's age on the date of each Sale: 0 to under 3, 3 to under 6, 6 to under 9, 9 to under 12, 12 to under 16 (ages 12 through 15), 16 and older. |  |
| Age Restriction | A Purchase Rule on a Product that sets a minimum age, checked against the Participant's age on the date of the Sale. |  |
| Anonymisation | The automatic, irreversible removal of all personal data of an Activity, keeping only aggregated results that cannot be linked to a person; backups follow the same objective through expiry and isolation. | Purge |
| Anonymised | Final Activity status after Anonymisation, in which only permitted aggregated results can be shown. |  |
| Approval Request | A blocked Sale that a Member submits to a Supervisor for a decision; it reserves its amount while waiting for decision and is approved, rejected or cancelled. |  |
| Assistant Supervisor | A Supervisor appointed by the Primary Supervisor, with the same operational and financial permissions (Top-ups, Refunds, Corrections, Approval Requests), who does not replace the Primary Supervisor as the final responsible person. |  |
| Available Balance | The balance of a Wallet minus all open Reservations; the amount that can still be spent. It can be negative only after a Correction, and a negative Individual Wallet then blocks new Sales and Approval Requests for its Participant, including payment from a Family Wallet. |  |
| Bar Session | A period of bar operation within an Activity that starts with its first Sale or first Approval Request and closes automatically after the duration the Supervisor configures (default 90 minutes); it is the period of a Purchase Limit, and its close rejects open Approval Requests. |  |
| Cancelled | Activity status for an Activity in Preparation that will not take place, set by the Platform Host or the Primary Supervisor and recorded with who cancelled and when, or set automatically when an Activity that never became Active passes its planned end date; Anonymisation is counted from the cancellation date, or from the planned end date when set automatically. |  |
| Category | A named group of related Products in the catalogue of an Activity, such as Snacks or Drinks, with active or inactive status; no Product of an inactive Category is shown or sold, even when the Product is active; it can carry a Purchase Limit. |  |
| Completed | Activity status after the planned end date, in which no new Sales are allowed and the Retention Period is running. |  |
| Correction | A financial entry that cancels, reverses or reduces an earlier Top-up or Sale, or fully reverses an earlier Refund; a reduced Sale paid from two Wallets returns the money to the Family Wallet first, with a mandatory explanation, leaving the original entry visible. | Adjustment |
| End-of-Activity Policy | The Supervisor's choice of how remaining Wallet balance is handled at the end of an Activity: refund it, or encourage Participants to spend it. |  |
| Erasure Request | A valid request to erase a person's personal data, processed across the live database, generated exports, archives and, where technically possible, backups. |  |
| Exception | An approved Approval Request: a recorded, justified deviation from a Purchase Rule for one Participant and Product; its units do not count toward the normal Purchase Limit. | Override |
| Extension | A 7-day postponement of Anonymisation that a Supervisor can use at most twice per Activity. |  |
| Family | Participants of one Activity whom a Supervisor linked as Family members; a Participant belongs to at most one Family; a Family relationship moves no money, does not by itself create a Family Wallet, and is required before its members can share one. |  |
| Family Wallet | A Wallet shared by Participants linked as Family members for whom money was brought together; used in a Sale only after explicit confirmation when the Individual Wallet is insufficient, and kept with its balance as long as one Participant stays linked. | Shared Wallet |
| Identity Provider | A trusted external service, such as Google, through which a Staff User signs in without a password stored by the product. | IdP |
| Import Preview | The validation list shown after a Participant file is uploaded, marking invalid and incomplete rows, refusing exact duplicates and showing possible duplicates for review, from which the Supervisor confirms the rows to import. |  |
| Individual Wallet | The Wallet that belongs to exactly one Participant. |  |
| Interrupted | Activity status for an Active Activity that stops before its planned end, set by the Platform Host or the Primary Supervisor and recorded with who interrupted and when; no new Sales, Top-ups or Approval Requests, while Refunds and Corrections remain possible until Anonymisation, counted from the interruption date. |  |
| Invitation | An email with a single-use link, valid for 14 days, that lets a person create or complete a User Account for the access granted to them; a resent Invitation has a new link and makes every earlier one invalid. |  |
| Member | A Staff User who supports the daily operation of an Activity, such as registering Sales, without the rights of a Supervisor. | Volunteer, Bartender |
| Minimum Group Size | The smallest number of distinct Participants an Age Band must contain before a product trend for it is kept after Anonymisation. |  |
| Notification Centre | The in-app list of notifications of a Staff User, in which actionable notifications stay visible until read and handled. | Inbox |
| Participant | A person taking part in an Activity, with first name, surname and date of birth; has no User Account and belongs to exactly one Activity. | Attendee, Camper |
| Passkey | A device-bound public-key credential (WebAuthn) with which a Staff User signs in without a password. |  |
| Pending Assignment | A role in an Activity recorded for an email address and not yet claimed; it becomes an active role when the User Account with that email address signs in or completes its Invitation, never while that User Account is disabled. |  |
| Platform Host | The Staff User who manages the platform: creates User Accounts, decides Activity Registration Requests, creates activities and appoints Primary Supervisors. | Admin, Administrator |
| Preparation | Activity status before the Activity becomes Active, from its creation until its start date or, without a Primary Supervisor, until its planned end date passes, in which general settings can be prepared and Participant data is accepted only from 14 days before the start date. |  |
| Primary Supervisor | The Supervisor appointed by the Platform Host as the final responsible person of an Activity; an Activity has at most one, and an Activity in status Active, Completed or Interrupted always has one until Anonymisation; only an Activity in Preparation, or Cancelled from Preparation, may have none. |  |
| Privacy Information | The human-readable explanation, shown on the public website and in the application, of which personal data is collected, why, by whom it is seen and how long it is kept. | Privacy Policy |
| Product | A sellable good in the catalogue of an Activity, with a name, Category, price and active or inactive status. | Item, Article |
| Purchase Limit | A Purchase Rule on a Category or Product that caps the number of units a Participant may buy during one Bar Session; units sold through an approved Exception do not count, and a new Bar Session starts a new limit period. | Quota |
| Purchase Rule | Any rule that can block a Sale: a Purchase Limit or an Age Restriction; the strictest applicable one wins. |  |
| Refund | An administrative record by a Supervisor that money from a Wallet was returned to a Participant or Family. | Payout, Reimbursement |
| Requester | The person who submits an Activity Registration Request, on the public website without a User Account or from the application with one. | Applicant |
| Reservation | An amount set aside in a Wallet for an Approval Request while it waits for decision; released when the request is rejected or cancelled. | Hold |
| Retention Period | The time between the planned end, cancellation or interruption date of an Activity and its Anonymisation: 14 days plus any Extensions. |  |
| Sale | The recorded purchase of one or more Products by a Participant, paid from a Wallet, with quantities, prices, total, time and the Staff User who recorded it. | Order, Consumption |
| Sale Quantity Maximum | The maximum number of units of one Product in a single Sale, set by the Activity's multiple-units setting or per Product; separate from a Purchase Limit. |  |
| Scheduler | The platform's clock that starts the time-triggered use cases: daily status runs, removal of expired Activity Registration Requests, Bar Session closing, warnings and Anonymisation. |  |
| Security Audit Log | The record of sign-ins, failed sign-ins, User Account creation, password changes, role changes, Pending Assignments, account disabling, restoring and deletion, and access removals, kept only as long as necessary for security, incident investigation and legal obligations. | Audit Trail |
| Selected Activity | The Activity a Staff User has chosen in the activity selector; every screen shows data of this Activity only. | Current Activity |
| Staff User | A person with a User Account who holds a role on the platform or in an Activity: Platform Host, Supervisor or Member. |  |
| Supervisor | A Staff User responsible for an Activity, either the Primary Supervisor or an Assistant Supervisor; manages Participants, catalogue, Wallets, Refunds, Corrections and Exceptions. | Leader |
| Top-up | The recording of real money received and verified by a Supervisor as balance added to a Wallet. | Deposit, Recharge |
| User Account | The platform-wide account of a Staff User, one per email address, used for all activities and roles to which access was granted; it is invited, active or disabled, and its holder can delete it. |  |
| Wallet | The digital record of real money held for a Participant or Family within one Activity; either an Individual Wallet or a Family Wallet. | Bar Card, Credit |
