# Bar op Kamp — Product Vision

**Status:** Product vision for a new product from scratch

## 1. Problem and solution

### Problem

The platform is for youth activities that run a bar, such as
camps, courses, weekends, training activities, events or children's day
programmes. An activity may last one day or several days; what matters is that
participants receive real monetary value to spend during the activity and settle
remaining balance afterwards. Such activities often rely on paper bar cards, loose
lists with participant names and tick marks for consumptions, or physical cash
at the bar. This creates several recurring problems:

- bar sales are slow and prone to calculation errors;
- paper bar cards and tick lists can be lost, damaged or filled in
  inconsistently;
- physical cash makes a busy bar harder to operate and reconcile;
- it is difficult to know how much real money a participant or family still has
  available;
- refunds and corrections are hard to trace;
- room lists must be assembled manually and can become outdated;
- name badges require repeated manual preparation;
- a Supervisor cannot easily approve an exception when away from the bar;
- important account and privacy deadlines can be missed;
- personal data can remain in files and lists longer than necessary.

### Solution

Bar op Kamp digitises the core bar operation of an activity. It replaces paper
bar cards, loose consumption lists and cash handling during bar sessions with
real-value digital wallets and a clear sales flow.

The product reduces administrative work before and during an activity. It brings
the most important information together:

- which participants and wallets are active for the activity;
- how much money participants or families have available;
- which products are bought at the bar;
- how real money received before or during the activity is represented by
  digital wallet balance;
- which refunds and closing tasks still need to be completed.

This is not intended to be a general administration system. It is a simple and
reliable activity tool on one shared platform, usable for many different camps,
courses, weekends, training activities and events.

## 2. Who is the product for?

### Platform Host

The Platform Host manages access to the platform and platform-level
administration. This person creates user accounts, reviews activity registration
requests, approves or rejects them, can create activities directly, appoints
Supervisors and removes access when necessary. Every approval or rejection must
include an explanation that is visible to the person who submitted the request.

### Supervisor

The Supervisor is the final person responsible for an activity. This person:

- prepares the activities assigned to them;
- manages participants and, when enabled, groups;
- manages room assignments when the Rooms module is enabled;
- links participants to shared family wallets when needed;
- manages refunds;
- decides on exceptions to purchase rules;
- performs corrections with a mandatory explanation.

In this document, **Supervisor** means the primary Supervisor or an Assistant
Supervisor. Where only the primary Supervisor is meant, the text says so.

Each activity has one primary Supervisor appointed by the Platform Host. The
primary Supervisor remains the final responsible person. They may appoint an
Assistant Supervisor with the same operational rights. The Assistant Supervisor
can help run the activity, but does not replace the primary Supervisor as the
person appointed by the Platform Host.

Once an activity is Active, it keeps a primary Supervisor while it is Active,
Completed or Interrupted, until anonymisation. The Platform Host appoints a
replacement before the current primary Supervisor can lose the role or access.
Only an activity in Preparation, or one cancelled from Preparation, may be
without a primary Supervisor.

An Assistant Supervisor has the same operational and financial permissions as
the primary Supervisor, including recording and correcting top-ups, recording
and correcting refunds, correcting sales and deciding bar approval requests.
The primary Supervisor remains the named final responsible person. General
activity emails go to the primary Supervisor; the Assistant Supervisor receives
action-required notifications and in-app updates relevant to their permissions.

### Member

Member is the general term for activity staff who support the daily operation,
including registering bar sales.

Participants do not receive accounts. The product is for Platform Hosts,
Supervisors and Members, not for participant or parent self-service.

The Platform Host creates the Supervisor user and assigns that person to an
activity. The Supervisor can then add Members to the assigned activity by
entering the information needed to identify or invite them. The Supervisor does
not have access to a directory of all Members or existing platform accounts.

Roles are contextual rather than mutually exclusive. The same account can be a
Platform Host at platform level, a Supervisor for one activity and a Member for
another activity. The product evaluates permissions for the current platform
and activity context instead of assuming that one account has only one role.

## Public website and operational application

The product has two connected surfaces:

### Public website

The public website explains what the product does and provides an activity
registration form. A potential Supervisor does not need an account to submit a
request. The form collects only the general information needed to review the
request and does not ask for participant data.

### Operational application

The operational application is the secured environment used by Platform Hosts,
Supervisors and Members. Members sign in here to work on their assigned
activities, including starting a bar session and registering sales.

A Supervisor who already has an account may also submit an activity registration
request from the dashboard. This reuses their known account and activity
context, allowing the Platform Host to review and respond more quickly. A public
request and an authenticated request follow the same approval process.

### Authentication and account security

The product should not store account passwords. Users should preferably sign in
through a trusted external identity provider, such as Google or another
supported provider. Passkeys are the preferred direct authentication method
when external sign-in is not available.

If password-based sign-in is unavoidable, the product must store only a secure
password hash and must support multi-factor authentication. Account recovery,
sign-in notifications and access removal must be handled securely. Repeated
failed or suspicious sign-ins lead to rate limiting, temporary blocking and
monitoring, never to automatic disabling of the account; only the Platform Host
disables an account, always with a reason. A user can
use the same account across all activities and contexts for which they have
been granted access.

## 3. Communication and notifications

The product must keep users sufficiently informed about important account,
activity and privacy events. Email is the first communication channel.

Participants and parents do not receive emails from the product. Notifications
are intended only for Platform Hosts, Supervisors and Members.

At minimum, the product sends:

- an email when an account is created or invited;
- password-reset emails;
- an email when an account is disabled;
- an invitation or account-completion email when the Platform Host links or
  invites a Supervisor;
- a notification when a Member is added to an activity or receives an
  invitation to create an account;
- an advance warning before automatic anonymisation of an activity;
- confirmation when a Supervisor uses an anonymisation extension, sent to that
  Supervisor and, when an Assistant Supervisor used it, also to the primary
  Supervisor;
- a notification to the Platform Host when an activity receives an extension;
- an email to the Platform Host when a technical error or action-required
  problem occurs.

Notifications must clearly state what happened, which activity is involved and
whether action is required. Technical notifications should later be able to use
another channel, such as Slack or Telegram. That is not required for the first
version.

The product also has an in-app notification centre. Actionable notifications
remain visible there until they are read and handled. Email is a supplement and
must never be the only place where an important decision is available.

## 4. Activities

The product uses **activity** as the general term for a camp, training activity
or holiday period. The exact type is not important to the core product; the
activity's settings determine which optional features are active.

The product has a small core and optional modules. The MVP consists of this
core system: roles, participant records, wallets and bar functionality. Email,
in-app notifications, asynchronous approvals and privacy controls are also part
of the core because the bar must remain usable and accountable when decisions
are not made immediately.

Every activity uses the core system. Additional capabilities can be enabled only
when they are useful. These are future modules and are not required for the MVP:

- **Groups:** organise participants into groups and optionally give each group a
  visual marker;
- **Rooms:** assign participants to rooms and produce room lists, useful for
  activities with shared accommodation;
- **Name badges:** prepare and print badges when the activity needs them;
- **Stock management:** track stock when the activity needs operational
  inventory control.

Optional modules must not force an activity to collect data that it does not
need. A children's day programme may use the core bar functionality without
rooms, groups or name badges. An activity with shared accommodation may enable
Rooms. The exact
name-badge formats and workflow remain subject to further product design.

The public website, activity registration, privacy rules and notifications
support the platform and core system. They are platform foundations, not
optional activity modules.

The Platform Host creates the activity and appoints a Supervisor. That
Supervisor can then prepare the activity without entering personal data. General
information can already be prepared, such as:

- products and prices;
- purchasing and refund rules;
- the preferred end-of-activity policy.

When a future optional module is enabled, its settings can also be prepared
before participant data is added. For example, the Rooms module can prepare
rooms, the Groups module can prepare group labels and the Name Badges module can
prepare badge settings. None of these settings is required for the MVP.

Participants may only be added from 14 days before the activity start date. The
product must prevent personal data from being stored unnecessarily early.

### Activity registration

The product supports two ways to register an activity:

1. A Supervisor submits a request to register an activity, either through the
  public website without an account or from the operational application when
  already signed in.
2. The Platform Host reviews the request and approves or rejects it with a
   mandatory explanation.
3. The Platform Host may also create an activity directly and appoint its
  Supervisor.
4. Once approved, the Supervisor manages the activity and its operational setup.

An activity registration request should contain enough general information for a
decision, such as the activity name, planned dates, location and proposed
Supervisor. It must not require participant data at this stage. A
public request must include a contact email address so the Platform Host can
respond. The requester confirms it through a single-use confirmation link before
the request enters the Platform Host's review queue. The link is valid for 7 days;
an unconfirmed request is removed automatically when it expires. This contact information
belongs to the request and is not participant data.

After approval, the Platform Host can link the request to an existing Supervisor
account or send an invitation so the proposed Supervisor can complete an
account. The activity becomes operationally available to the Supervisor only
after this assignment is complete.

An activity has a clear lifecycle:

- **Preparation:** general activity settings can be prepared, but participant
  data is not yet available;
- **Active:** the activity is running and daily operations are allowed;
- **Completed:** the planned activity has ended and the retention period is
  running;
- **Cancelled:** the activity will not take place; only an activity in
  Preparation can be cancelled, by the Platform Host or the primary Supervisor,
  and the product records who did so and when; any participant data follows the
  same privacy cleanup rules using the cancellation date. An activity that never
  became Active, for example because it never received a primary Supervisor, is
  cancelled automatically once its planned end date has passed, and its retention
  period counts from the planned end date;
- **Interrupted:** an active activity stopped before its planned end; the
  Platform Host or the primary Supervisor interrupts it, and the product records
  who did so and when. No new sales, top-ups or approval requests are allowed;
  refunds and corrections remain possible until anonymisation, which is counted
  from the interruption date;
- **Anonymised:** personal data has been removed or anonymised and the activity
  can only show permitted aggregated results.

### Activity membership and switching

User accounts are platform-wide, but access is assigned per activity. The
Platform Host assigns a Supervisor to an activity. The Supervisor assigns
Members to the activity by entering their details. The Supervisor cannot search
or browse a directory of existing Members.

The entered email address receives a pending assignment for the activity and a
message that names it. The assignment is claimed when the person signs in, or
completes an invitation, with that email address. The product never reveals or
confirms to the Supervisor whether a user account exists for the address.

A Member may be assigned to more than one activity, including activities whose
calendar dates overlap. An overlap on only one calendar day is allowed without
a warning because one activity may end on the same day that another activity
starts. If activities overlap on multiple calendar days, the product shows a
non-blocking informational warning only to the Platform Host. Supervisors must
not see that another Supervisor has assigned the same Member to another
activity. The product does not store times or try to determine whether a Member
is available.

Members may participate in only part of an activity, for example when they
replace someone who is ill or leave early. The MVP does not schedule shifts or
track attendance. The Supervisor can add or remove a Member's access to the
activity manually. This changes access only; it does not record when the Member
was actually present.

When a user has access to multiple activities, the dashboard always has a
clearly visible active-activity selector. The user can switch between assigned
activities without logging out. Every participant, wallet, room, sale,
notification and approval request is shown in the context of the selected
activity, so information cannot accidentally be mixed between activities.

## 5. Participants and groups (optional module)

The Groups module is not part of the MVP. It can be enabled for an activity
that needs group information.

When the Groups module is enabled, every participant belongs to exactly one
group within an activity. The group is a property of the participant. If the
module is disabled, participants can be managed without group information.

Rooms are not linked to one specific group. Participants from different groups
may share one room.

Participant data normally arrives through an Excel or CSV file, but the
Supervisor must also be able to add or edit participants manually.

An import is first shown as a preview and validation list. Invalid or incomplete
rows are clearly marked and must not silently become valid participants. An
exact duplicate (same first name, surname and date of birth) is refused, in an
import and in manual entry alike. A possible duplicate (same first name and surname with a
different or missing date of birth) is shown for the Supervisor's review in both cases. The product never merges participants. The
Supervisor confirms which data is finally imported.

Minimum participant data is:

- first name;
- surname;
- date of birth.

A date of birth may be missing in the initial import, but the Supervisor must
complete it before the participant can be used operationally. Age-restricted
sales cannot proceed while the participant's age cannot be determined.

The product does not track participants across activities or years. Participant
data belongs to one activity and is not used to build a long-term participant
profile.

## 6. Family members and shared wallets

Participants can be linked as Family members. This
is useful when parents give money for several children but the money is not
divided per child.

There are two options:

- each participant has an individual wallet;
- several participants use one shared family wallet.

Family relationships and family wallets are separate in purpose. Participants
can be linked as Family members without sharing a wallet; a shared family
wallet exists only when money was brought for several family members together,
and only for Participants already linked as Family members.

Only the Supervisor decides which participants may be linked to a shared family
wallet. A participant can be removed from a family wallet while at least one
other participant stays linked; the wallet and its balance stay with them.
Removing the last participant is blocked while the wallet has a balance or
financial transactions.

A shared family wallet is never used silently. When one participant does not
have enough individual balance, the product explicitly asks for confirmation
during the sale before using the shared family wallet.

## 7. Money and wallets

In the first version, real money is received and verified manually before it is
added to a digital wallet. The bar itself should not need to handle physical
cash during a bar session. Online payments are a possible future payment
channel, not a separate QR-only feature. Cash and online payments are both ways
of adding real value to the same wallet.

The wallet represents real money owed to or held for a participant or family.
Development and testing may use fictitious amounts, but the product rules and
records must treat wallet balances as real monetary value.

Only the Supervisor records a cash top-up. The product records:

- the activity;
- the participant or family wallet;
- the amount;
- the date and time;
- the person who recorded the top-up;
- an optional note.

An incorrect top-up can only be corrected or reversed by the Supervisor. The
original entry remains visible, and the correction requires a mandatory note or
explanation.

For a future online payment flow, Belgium is the first market to consider. Wero
may be investigated as a possible provider or payment method, including a
one-time or day-limited payment code. The product must not add money to a wallet
until the payment has been explicitly confirmed. The exact payment method
remains a product decision outside the first cash-only version.

The available balance must always be understandable to staff. A purchase may not
exceed the available balance, except when an explicitly permitted shared family
wallet is used. A correction that reverses an earlier financial event may leave
a wallet with a negative balance; new sales from that wallet stay blocked until
the balance covers them.

## Product catalogue and purchase rules

The bar catalogue is organised into categories. For example, a **Snacks**
category can contain Mars, crisps and sweets, while a **Drinks** category can
contain cola and beer.

The Supervisor manages the catalogue for an activity:

- categories group related products;
- each product has a name, price and active/inactive status;
- a category can be set inactive; then none of its products can be sold, even
  when a product itself is still active;
- a category can define a purchase limit that applies to its products during
  one bar session;
- an individual product can define a stricter limit than its category;
- a product can have an age restriction and minimum age;
- changing a product price does not change completed sales.

The stricter applicable rule always wins. The catalogue should remain
understandable at the bar: Members should see the category, product, price and
any relevant purchase restriction without needing to interpret hidden rules.

## 8. Bar sales

The bar is the most frequently used daily function, so the sales flow must be
fast and simple.

An activity can have multiple **bar sessions**. A bar session starts
automatically when a Member makes the first sale or the first approval request
for that session. From that start, a configurable duration starts; the default is 90 minutes. The
product sets no business minimum or maximum for the duration. The active bar session applies to all Members
working on the same activity.

When the duration expires, the bar session closes automatically. The next new
sale or approval request starts a new bar session. The Supervisor configures the duration per
activity to match what works in practice.

When a bar session closes, open approval requests are automatically rejected and
reserved amounts are released. A Member can also cancel a request earlier when
the participant is no longer waiting.

The normal sales flow is:

1. A Member searches for a participant.
2. The product shows the participant and available balance.
3. Products are shown by category.
4. The Member selects one or more products.
5. Quantities can be changed within the configured limits.
6. The product shows the total and the balance after purchase.
7. The Member confirms the sale.

There is a general activity setting that determines whether multiple units of a
product may be bought. An individual product can have a different maximum, such
as a maximum of two units.

Every sale must remain auditable with at least:

- participant or family wallet;
- selected products;
- quantities;
- total amount;
- date and time;
- staff member who recorded the sale.

A later price change must not alter historical sales.

An incorrect sale can only be cancelled or corrected by the Supervisor. The
original sale remains visible, and the correction requires a mandatory note or
explanation.

### Financial lifecycle

The product distinguishes the following states and transitions:

- **Top-up recorded:** real money has been received and added to a wallet;
- **Sale pending approval:** a sale is waiting for a Supervisor decision and its
  amount is reserved;
- **Sale completed:** the sale is accepted and the wallet balance is reduced;
- **Sale rejected or cancelled:** the sale is not completed and any reservation
  is released;
- **Refund recorded:** a Supervisor has recorded money being returned to a
  participant or family;
- **Correction recorded:** an original top-up, sale or refund remains visible
  and a correcting entry explains what changed; a refund is never edited, only
  reversed in full by a separate entry.

The product must never silently overwrite a financial record. Corrections add an
explanation and preserve the original event.

## 9. Restricted purchases and exceptions

Some products can be age-restricted, and categories or products can have
purchase limits. A purchase limit applies per bar session; a new bar session
starts a new limit period, and units sold through an approved exception do not
count toward it. It is separate from the maximum number of units of a product
in one sale. The minimum age and purchase limits are configured per product
and per activity.

Age is calculated from the date of birth and the date on which the purchase
takes place.

The normal rule is to block a sale when the participant is too young or when a
purchase limit would be exceeded. For example, a participant may normally buy
no more than two bags of crisps during one bar session, while a Supervisor may
approve an exception
for five bags when there is a valid reason.

Only the Supervisor or Assistant Supervisor can approve an exception. Every
exception must record the reason, participant, product, applicable rule,
decision-maker and time of the decision.

The product does not interpret legislation on its own. The Supervisor of the
activity is responsible for setting and checking the correct rules and ages.

### Asynchronous approval

An exception to a restricted purchase does not have to be decided while the
Supervisor is at the bar. When a Member wants to submit a blocked sale for
approval:

1. the Member creates an approval request containing the participant, product,
  applicable rule, amount and optional explanation;
2. the request receives the status **waiting for decision**;
3. the required amount is temporarily reserved so that the balance cannot be
  spent twice;
4. the Supervisor receives an actionable in-app notification and an email;
5. the Member can immediately continue selling for other participants; the bar
  flow is not blocked;
6. the Supervisor can approve or reject the request remotely;
7. the Member who created the request receives an in-app notification when a
  decision is made;
8. after approval, the sale is completed and the Member can help the waiting
  participant;
9. after rejection, the reservation is released and the Member can see the
  reason;
10. the decision, time, decision-maker and reason are recorded.

The Member sees open approval requests in a clear queue. Reserved amounts are
included when calculating available balance, so another sale cannot spend the
same money. The product prevents duplicate requests for the same participant and
purchase.

An approval request can only be decided during the active bar session. Requests
still open when that bar session closes are automatically rejected and release
their reservations. The end of the activity is only a final safety boundary for
exceptional requests that remain open.

Use of a shared family wallet remains a direct confirmation during the sale and
is not a separate asynchronous approval workflow in the MVP. The Supervisor
decides in advance which participants may use that wallet.

## 10. Room assignments and room lists (optional module)

The Rooms module is not part of the MVP. It can be enabled for an activity that
needs room planning.

The product must create a clear room plan without bed positions. The goal is to
show which participants share a room.

The Supervisor assigns participants to rooms. A room can contain participants
from different groups.

A room can contain:

- room name or number;
- capacity;
- building or floor;
- notes;
- multiple room supervisors.

The room-supervisor feature is optional per activity. It can be enabled for a
camp and disabled for a training activity where participants arrange their own
rooms.

A room supervisor is a Member linked to a room. Within the Rooms module, that
person's name is only shown on the room list. More capabilities may be added
later; this is not a separate technical role.

### Room list

A room list is designed to be printed and displayed. When room supervisors are
enabled, it contains:

- room name;
- participants in the room;
- each participant's group when the Groups module is enabled;
- room supervisors.

The product shows warnings for over-capacity or participants without a room. It
never moves participants automatically.

## 11. Name badges (optional module)

The Name Badges module is not part of the MVP. Its exact formats and workflow
remain subject to further product design.

Name badges are prepared before the activity. The room is not printed on the
badge because room assignments may only be decided during the activity.

A name badge contains:

- first name;
- an additional surname initial only when needed to distinguish identical first
  names;
- a visual marker for the participant's group when the Groups module is enabled.

The Supervisor can configure the group marker using a colour, icon, image or
combination.

Badges can be generated for all participants, one group when the Groups module
is enabled, or a manual selection. The user must be able to preview the result
first.

The product must support both a printable PDF and output for a label or badge
printer.

Name badges and print files are temporary output. They must not be stored as
permanent personal data on the server.

## 12. Refunds and closing an activity

The end-of-activity policy can differ:

- during a camp, remaining money is normally refunded;
- during a training activity, participants are encouraged to spend the remaining
  amount.

The Supervisor selects the policy for the activity.

Only the Supervisor can record a refund for a participant or family wallet. A
refund records:

- amount;
- date and time;
- Supervisor;
- optional note.

A refund is an administrative confirmation. After the activity is completed, the wallet does not need to be used for new sales.

A wallet with a negative balance after a correction is shown in a separate list
of the closing overview with its negative amount, for the Supervisor to review;
it is never a refund task.

## 13. Privacy as a product goal

The product must retain personal data for as little time as possible. We, as the
makers of this application, are responsible for designing, enforcing and clearly
documenting this privacy behaviour. Privacy documentation is part of the
product, not an instruction that is left to Supervisors to create later.

The product must include clear, human-readable privacy information that
explains:

- which personal data is collected;
- why each type of data is needed;
- when participants may be added;
- who can access the information;
- how long the information is retained;
- how extensions work;
- what is anonymised and what aggregated information may remain.

The privacy rules must be visible to the people operating the product and must
be reflected in the product behaviour. The application must not rely on
Platform Hosts or Supervisors to discover or define its privacy safeguards.

The privacy behaviour is described here in plain language. Legal references are
not part of this vision; they follow from a later legal review.

### Retention rules

- An activity without participant data may be created in advance.
- Participants may only be added from 14 days before the start date.
- Participant data remains available during the activity.
- Automatic anonymisation starts 14 days after the planned end date of the
  activity.
- The Supervisor may extend this period twice by 7 days.
- The maximum retention after the activity is therefore 28 days.
- After that, personal data is anonymised automatically and irreversibly.

This process is automatic and must not depend on someone manually closing the
activity. Anonymisation completes as soon as reasonably possible; because an
activity holds a limited amount of data, completion within 24 hours is expected
under normal circumstances. A failed or delayed anonymisation notifies the
Platform Host. The primary Supervisor receives warnings 7 days and 2 days before the
anonymisation deadline, and a Supervisor can use the two 7-day extensions before
the deadline. After an extension, only the warning 2 days before the new
deadline is sent. The Assistant Supervisor does not receive these general retention
warnings. When a cancelled activity has no primary Supervisor, every Platform
Host receives the warnings instead.

When the relevant future modules are enabled, the same privacy rules apply to
temporary name badges, room sheets, room lists and other documents containing
participant information. These documents are not stored as permanent files.

Participant-related print files and exports are temporary: they are deleted
automatically at most one hour after they are generated.

### Staff account retention

Staff accounts follow a separate retention rule from participant data:

- an account remains available until its holder deletes it or the Platform Host
  disables it; there is no automatic disabling after inactivity;
- a Staff User can delete their own account; their personal data and all
  activity access are removed, while necessary records, such as sales they
  recorded and security audit entries, remain with an anonymous reference;
- a disabled account keeps its sign-in methods stored but unusable; a role
  assigned to it waits as a pending assignment, the Platform Host is notified
  and no email is sent to the person;
- every email address belongs to at most one account.

The Platform Host can restore a disabled account when a former staff member
needs to return. Restoring it sends the invitation or access notification that
was held back while it was disabled.

### What may remain after anonymisation

The product may retain only results that cannot reasonably be linked back to
individuals, such as:

- general totals;
- product statistics;
- optional product trends by broad age band, based on each participant's age
  on the date of each sale, when the age band contains at least 10 distinct
  participants.

The age bands are non-overlapping: 0 to under 3, 3 to under 6, 6 to under 9,
9 to under 12, 12 to under 16 (ages 12 through 15), and 16 and older.

Raw sales lines and participant-level sales history are not retained after
anonymisation. Small groups must not produce a statistic that effectively
identifies one participant, so an age band with fewer than 10 distinct
participants keeps no trend. No group statistics are retained.

Room assignments are deleted because they have no lasting value after the
activity. The product must not retain a history showing that a specific
participant attended an earlier activity.

### Backups, erasure and data location

Backups follow the same privacy objectives as the live system and are retained
for as little time as reasonably possible.

The product supports a documented process for valid erasure requests that
covers the live database, generated exports, archives and, where technically
possible, backups. When backup data cannot be changed immediately, the
documentation describes how it is isolated, how it expires and how a restore is
prevented from reintroducing erased personal data.

Security audit logs are retained only as long as reasonably necessary for
security, incident investigation and applicable legal obligations.

All personal data is stored and processed within the European Economic Area.
This applies to the application, databases, backups and relevant external
services where technically and contractually applicable.

## 14. MVP goals

The first version succeeds when:

1. a Supervisor can submit an activity registration request;
2. the Platform Host can approve or reject the request with a mandatory
   explanation, or create an activity directly;
3. the Platform Host can appoint the primary Supervisor for an activity;
4. the Supervisor can prepare the activity without personal data;
5. the Supervisor can import or manually enter participants from 14 days before
  the start;
6. the Supervisor can validate participant data and dates of birth;
7. the Supervisor can configure the product catalogue, prices and purchase
   rules;
8. the Supervisor can configure family relationships and shared wallets;
9. the Supervisor can record cash top-ups;
10. Members can sign in to assigned activities, start a bar session and run bar
  sales safely;
11. the Supervisor can manage purchase rules and asynchronous exception
  requests;
12. the Supervisor can record remaining money as refunded;
13. the activity is anonymised automatically according to the privacy policy;
14. users are kept informed about accounts, privacy deadlines and important
  problems.

These MVP goals intentionally exclude the Groups, Rooms, Name Badges and Stock
Management modules. Those modules are described in this vision to define the
product direction, but they must not delay or be treated as prerequisites for
the first usable version of the core bar system.

## 15. Explicit no-goals

The following are deliberately outside the product, not merely postponed MVP
features:

- automatic room assignment;
- bed positions;
- a participant portal;
- native mobile apps;
- advanced or general bookkeeping;
- permanent participant history across activities;
- participant tracking, attendance tracking or location tracking beyond what is
  needed for the current activity;
- permanent storage of name badges or room sheets.

The product is a responsive web application. Progressive Web App capabilities
are welcome where they improve practical use, but a separate native mobile
application is not a goal.

## 16. Possible future extensions

These are possible extensions, but are not part of the first cash-only version:

- online wallet top-ups, with Wero as one candidate for the Belgian market;
- the optional Groups module;
- the optional Rooms module;
- the optional Name Badges module;
- technical notifications through Slack, Telegram or another channel;
- stock management if it later proves to be needed.

Optional modules can later be activated independently per activity. The product
may eventually support different service levels or paid modules as a SaaS
offering, but pricing, packaging and monetisation are
deliberately not part of this vision or the MVP.

## 17. Product principles

- **Keep it simple:** staff should not have to think about the interface during
  a busy moment.
- **Make responsibility clear:** sensitive actions have a clearly responsible
  person.
- **Privacy by default:** collect personal data as late as possible and remove
  or anonymise it as soon as possible.
- **No silent decisions:** shared wallets, purchase-rule exceptions and refunds
  require explicit confirmation.
- **Keep history trustworthy:** historical sales retain the information that
  mattered at the time.
- **Keep print useful:** when a future print module is enabled, room and group
  information must also work away from a screen.
- **Keep the Supervisor in control:** the Supervisor of each activity defines
  its purchase rules and end-of-activity policy and, when optional modules are
  enabled, its group markers; the retention rules themselves are fixed by the
  platform.
- **Inform people in time:** users receive notifications when their account,
  activity or privacy deadline requires attention.
- **Do not track people unnecessarily:** the product must never turn activity
  data into a long-term participant tracking system.
