# Bar op Kamp — Requirements Catalog

**Source:** [docs/vision.md](vision.md)  
**Glossary:** [docs/glossary.md](glossary.md)  
**Scope:** MVP core — platform foundations (public website, Activity Registration, accounts, notifications, privacy)
and the core bar system (roles, Participants, Wallets, Bar Sales, Approval Requests, Refunds). The optional modules
Groups, Rooms, Name Badges and Stock Management, and online Top-ups, are outside this catalog.

## Functional Requirements

### Activity Registration and Activity Setup

| ID     | Title                                 | User Story                                                                                                                                                                                                                   | Priority | Status |
|--------|---------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------|--------|
| FR-001 | Submit Public Registration Request    | As a Requester, I want to submit an Activity Registration Request on the public website without a User Account, giving activity name, planned dates, location, proposed Supervisor and a contact email address, so that I can ask for an activity without signing up first. | High     | Verified   |
| FR-002 | Submit Registration Request In App    | As a Staff User, I want to submit an Activity Registration Request from my dashboard with my known User Account details prefilled so that the Platform Host can review it with less back-and-forth.                       | Medium   | Verified
| FR-003 | No Participant Data In Request        | As a Requester, I want the Activity Registration Request form to ask for no Participant data so that no personal data of children is collected before an activity exists.                                                 | High     | Verified
| FR-104 | Confirm Request Email Address         | As a Platform Host, I want a public Activity Registration Request to enter my review queue only after the Requester confirmed the contact email address through a single-use confirmation link so that every request I review has a reachable contact. | High     | In Progress
| FR-116 | Remove Expired Registration Requests | As a Platform Host, I want an unconfirmed Activity Registration Request removed automatically once its 7-day confirmation link has expired, while confirmed and reviewed requests stay, so that no unconfirmed contact data is kept. | Medium | Open |
| FR-004 | Review Registration Requests          | As a Platform Host, I want to see all pending Activity Registration Requests, public and in-app alike, so that I can review them in one place.                                                                              | High     | Verified
| FR-005 | Approve Registration Request          | As a Platform Host, I want to approve an Activity Registration Request with a mandatory explanation so that the Requester knows why and what happens next.                                                                 | High     | Verified
| FR-006 | Reject Registration Request           | As a Platform Host, I want to reject an Activity Registration Request with a mandatory explanation so that the Requester understands the decision.                                                                         | High     | Verified
| FR-007 | Receive Registration Decision         | As a Requester, I want to receive the decision on my Activity Registration Request together with its explanation, by email and, when I have a User Account, in the Notification Centre, so that I know the outcome.        | High     | In Progress
| FR-008 | Create Activity Directly              | As a Platform Host, I want to create an Activity directly without a registration request so that I can set up activities I already agreed on.                                                                              | High     | Verified   |
| FR-009 | Appoint Primary Supervisor            | As a Platform Host, I want to appoint the Primary Supervisor of an Activity by linking an existing User Account or by sending an Invitation, promoting an unclaimed Pending Assignment of the same email address in the Activity instead of recording a second one, or replacing it at once by the role with a notification and email for an active User Account, so that every Activity has one named final responsible person.                  | High     | Verified   |
| FR-105 | Replace Primary Supervisor            | As a Platform Host, I want to replace the Primary Supervisor of an Activity and choose explicitly whether the former Primary Supervisor remains a Member or loses access so that responsibility can change without leftover access. | Medium   | Verified   |
| FR-115 | Keep Primary Supervisor Until Anonymisation | As a Platform Host, I want an Activity in status Active, Completed or Interrupted to keep its Primary Supervisor until Anonymisation, so that the current Primary Supervisor can lose the role or access only after I appointed a replacement, while a Cancelled Activity from Preparation may remain without one, so that every running or closing Activity has a final responsible person. | High | In Progress |
| FR-010 | Activity Available After Assignment   | As a Platform Host, I want an Activity to become available to its Supervisor only after the Primary Supervisor assignment is complete so that no Activity is operated without a responsible person.                        | High     | Verified   |
| FR-011 | Prepare Activity Without Personal Data | As a Supervisor, I want to prepare the general settings of an Activity in status Preparation without entering any Participant data so that setup work can start early without collecting personal data.                   | High     | Verified   |
| FR-012 | Configure Bar Session Duration        | As a Supervisor, I want to set the Bar Session duration of my Activity in minutes, starting from a default of 90 minutes, so that sessions match how the bar is run in practice. | High     | Verified
| FR-013 | Configure Multiple Units Setting      | As a Supervisor, I want to set whether more than one unit of a Product may be bought in one Sale so that the bar follows the rules of my Activity.                                                                         | Medium   | Verified   |
| FR-014 | Select End-of-Activity Policy         | As a Supervisor, I want to select the End-of-Activity Policy (refund remaining balance or encourage spending it) so that staff know how remaining money is handled.                                                         | Medium   | Verified   |
| FR-015 | Automatic Activity Status             | As a Supervisor, I want the Activity status to change from Preparation to Active on the start date and from Active to Completed after the planned end date, evaluated in the Activity's time zone, so that the status never depends on a manual step. | High     | Open   |
| FR-016 | Cancel Activity                       | As a Platform Host, I want to cancel an Activity in status Preparation that will not take place, with the product recording that I did so and when, so that its data follows the privacy cleanup rules from the cancellation date. | Medium   | Open   |
| FR-017 | Overlapping Assignment Warning        | As a Platform Host, I want a non-blocking informational warning when a Member is assigned to activities that overlap on more than one calendar day so that I can spot unrealistic staffing without blocking it.            | Low      | Open   |
| FR-102 | Cancel Activity As Primary Supervisor | As a Primary Supervisor, I want to cancel my Activity in status Preparation when it will not take place, with the product recording that I did so and when, so that its data follows the privacy cleanup rules from the cancellation date. | Medium   | Open   |
| FR-106 | Interrupt Activity                    | As a Platform Host, I want to interrupt an Active Activity that stops before its planned end, with the product recording that I did so and when, so that no new Sales, Top-ups or Approval Requests happen while Refunds and Corrections remain possible. | Medium   | Open   |
| FR-117 | Cancel Activity That Never Started | As a Platform Host, I want an Activity that never became Active set to Cancelled automatically once its planned end date has passed, with the Retention Period counted from the planned end date, so that its data follows the privacy cleanup rules without a manual step. | Medium | Open |
| FR-107 | Interrupt Activity As Primary Supervisor | As a Primary Supervisor, I want to interrupt my Active Activity when it stops before its planned end, with the product recording that I did so and when, so that the bar stops and the closing tasks can still be done. | Medium   | Open   |

### User Accounts and Sign-in

| ID     | Title                              | User Story                                                                                                                                                                                         | Priority | Status |
|--------|------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------|--------|
| FR-018 | Create User Account                | As a Platform Host, I want to create a User Account and send an Invitation so that a new Staff User can complete their account and get access.                                                    | High     | In Progress   |
| FR-019 | Complete Account From Invitation   | As a Staff User, I want to complete my User Account from an Invitation by choosing a sign-in method so that I can sign in to the activities I was given access to.                               | High     | In Progress|
| FR-020 | Sign In With Identity Provider     | As a Staff User, I want to sign in through an external Identity Provider such as Google so that the product does not need to store a password for me.                                           | High     | Open   |
| FR-021 | Sign In With Passkey               | As a Staff User, I want to sign in with a Passkey so that I can sign in securely when I do not use an external Identity Provider.                                                                | High     | Verified|
| FR-022 | Sign In With Password And MFA      | As a Staff User, I want to sign in with a password, and with a second factor when I have set one up, so that I still have access when neither an Identity Provider nor a Passkey is available to me.                            | Medium   | Verified|
| FR-023 | Reset Password                     | As a Staff User who signs in with a password, I want to reset my password through an emailed single-use link so that I can regain access when I forget it.                                       | Medium   | Open   |
| FR-024 | Sign-in Notification               | As a Staff User, I want an email when my User Account is signed in from a new device or browser so that I notice unauthorised access.                                                             | Medium   | In Progress|
| FR-025 | Disable User Account | As a Platform Host, I want to disable a User Account with a mandatory reason, which removes its Platform Host role and all its Activity roles and access, withdraws its earlier Pending Assignments, hides its Platform-Level Notifications, restores none of them on restore, and sends the account holder an email with the reason, so that a person who no longer works with us loses all access at once. | High | Open |
| FR-026 | Restore User Account | As a Platform Host, I want to restore a disabled User Account, which enables its stored sign-in methods again without restoring the Platform Host role or any Activity role and always sends an account-restored email that claims no restored access, so that a former Staff User can return. | Medium | Open |
| FR-027 | Remove Activity Access             | As a Platform Host, I want to remove a Staff User's access to an Activity or to the platform so that access always matches responsibility.                                                       | High     | Open   |
| FR-126 | Grant Platform Host Role | As a Platform Host, I want to give the Platform Host role to an active or invited User Account, which takes effect from its next sign-in and sends the person an email, so that more than one person can run the platform. | Medium | In Progress |
| FR-127 | Sign In With A Recovery Code | As a Staff User who lost my Second Factor, I want to sign in with one of the single-use Recovery Codes I received when I set it up, and make a new set in my account, so that I get back in without help when my authenticator app is lost. | Medium | Verified|
| FR-128 | Reset Second Factor | As a Platform Host, I want to reset the Second Factor of another Staff User after checking who that person is, so that a Staff User who lost both the Second Factor and the Recovery Codes can sign in with the password again. | Medium | Verified|
| FR-111 | Delete Own User Account | As a Staff User, I want to delete my own User Account, which removes my personal data and all Activity access while necessary records stay anonymised, so that the platform keeps no personal data of mine after I stop. | Medium | Open |
| FR-112 | Resend Invitation | As a Supervisor or Platform Host, I want to resend an Invitation or access message as a new single-use link valid for 14 days, which makes every earlier Invitation link invalid at once, so that a person whose Invitation expired or got lost can still claim their access. | Medium | Open |
| FR-113 | Assignment To A Disabled Account | As a Platform Host, I want a role assigned to a disabled User Account kept as a Pending Assignment with a notification to me and no email to the person so that I decide whether the account is restored. | Medium | In Progress |
| FR-114 | Message On Restore | As a Staff User, I want restoring my User Account to send me the Invitation or access notification that was held back while it was disabled so that I can claim the access waiting for me. | Medium | Open |
| FR-028 | Contextual Roles                   | As a Staff User, I want my permissions evaluated for the selected Activity, so that I can be Platform Host on the platform, Supervisor in one Activity and Member in another with one User Account. | High     | Verified      |
| FR-029 | Switch Selected Activity           | As a Staff User with access to several activities, I want an always visible selector to switch the Selected Activity without signing out so that I can move between activities without delay.    | High     | Verified      |
| FR-030 | Activity-Scoped Information        | As a Staff User, I want every Participant, Wallet, Sale and Approval Request shown only in the context of the Selected Activity, while my account-wide Notification Centre may name other activities without showing their data, so that information of different activities is never mixed. | High     | In Progress   |
| FR-031 | Account Inactivity Check           | As a Staff User, I want an email asking whether to keep my User Account after one year without a sign-in, and a way to confirm it, so that my account is not kept longer than needed.           | Medium   | Rejected |
| FR-032 | Disable Inactive Account           | As a Platform Host, I want a User Account to be disabled 30 days after an unanswered inactivity email, keeping only its email address, name and necessary Security Audit Log references, so that staff personal data is not retained indefinitely. | Medium   | Rejected |

### Activity Team

| ID     | Title                          | User Story                                                                                                                                                                                                                                         | Priority | Status |
|--------|--------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------|--------|
| FR-033 | Appoint Assistant Supervisor   | As a Primary Supervisor, I want to appoint an Assistant Supervisor with the same operational and financial rights as mine (Top-ups, Refunds, Corrections, Approval Requests) so that the Activity can be run when I am not available. | High     | Open   |
| FR-034 | Add Member To Activity         | As a Supervisor, I want to add a Member to my Activity by entering their name and email address, without access to a directory of User Accounts, so that I can build my team without seeing other people's accounts.                           | High     | Open   |
| FR-035 | Claim Member Assignment        | As a Member, I want a Pending Assignment for my email address to become my Member role when I sign in or complete my Invitation with that email address so that I get access without the Supervisor learning whether I already had a User Account. | High     | In Progress|
| FR-036 | Message To The Entered Address | As a Supervisor, I want the product to send a message naming the Activity to the entered email address, a sign-in request or an Invitation, without telling me which, so that the person can claim the access while no account information is revealed. | High     | Open   |
| FR-037 | Remove Member From Activity    | As a Supervisor, I want to remove a Member's access to my Activity so that someone who leaves early or replaces a sick colleague only has access while needed.                                                                                   | High     | Open   |

### Product Catalogue and Purchase Rules

| ID     | Title                         | User Story                                                                                                                                                                                            | Priority | Status |
|--------|-------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------|--------|
| FR-038 | Manage Categories | As a Supervisor, I want to create, rename, set inactive and remove Categories, with a Category that a Sale refers to only set inactive, so that related Products are grouped at the bar. | High | Open |
| FR-039 | Manage Products               | As a Supervisor, I want to create and edit Products with a name, Category, price and active or inactive status so that the bar shows exactly what can be sold.                                     | High     | Open   |
| FR-118 | Inactive Category Not Sold | As a Supervisor, I want no Product of an inactive Category shown or sold at the bar, even when the Product itself is active, so that setting a Category inactive takes the whole group off sale at once. | High | Open |
| FR-119 | Bootstrap Platform Host | As a Deployment Operator, I want to name the first Platform Host of a new installation once, before any Platform Host exists, so that the platform can be managed without any way in the application to create a Platform Host. | High | In Progress|
| FR-120 | Set Up Second Factor | As a Staff User who signs in with a password, I want to set up a second factor at any time so that nobody can sign in with my password alone. | Medium | Verified|
| FR-121 | Sign Out | As a Staff User, I want to sign out of the operational application so that nobody else continues in my session on a shared device. | High | Open |
| FR-122 | Learn About The Platform              | As a Requester, I want a public home page that explains what the platform does for the Supervisors and Members of an Activity and leads to the Activity Registration and the sign-in so that I know whether the platform suits my Activity before I submit a request. | High     | Verified |
| FR-123 | Contact The Platform                  | As a Requester or Staff User, I want a contact email address of the platform on the public website so that I can ask the Platform Host about the platform and about my data. | Medium   | Verified |
| FR-124 | Manage Own Sign-In Methods | As a Staff User, I want to change my password, replace or remove my Second Factor, add, name or remove a Passkey and link or unlink an Identity Provider so that I keep control over how I sign in. | Medium | In Progress|
| FR-125 | Change Own Name And Email Address | As a Staff User, I want to change my own name and email address so that the platform reaches me at the right address. | Medium | Verified|
| FR-040 | Category Purchase Limit       | As a Supervisor, I want to set a Purchase Limit on a Category that caps the units of its Products a Participant buys during one Bar Session, not counting units sold through an approved Exception, so that I control how much a Participant buys per Bar Session. | High     | Open   |
| FR-041 | Product Purchase Limit        | As a Supervisor, I want to set a Purchase Limit per Bar Session on a single Product that is stricter than its Category limit so that individual Products can be limited further. | High     | Open   |
| FR-042 | Product Maximum Per Sale      | As a Supervisor, I want to set a Sale Quantity Maximum for a Product, separate from its Purchase Limit, so that a Product can deviate from the Activity's multiple-units setting within one Sale. | Medium   | Open   |
| FR-043 | Age Restriction               | As a Supervisor, I want to give a Product an Age Restriction with a minimum age so that Participants under that age cannot buy it without an Exception.                                            | High     | Open   |
| FR-044 | Stricter Rule Wins            | As a Supervisor, I want the strictest applicable Purchase Rule to apply when several rules apply to one Product so that the outcome is predictable.                                                | High     | Open   |
| FR-045 | Price Change Keeps History    | As a Supervisor, I want a price change to apply only to new Sales so that completed Sales keep the price that applied at the time.                                                               | High     | Open   |

### Participants

| ID     | Title                              | User Story                                                                                                                                                                                                                 | Priority | Status |
|--------|------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------|--------|
| FR-046 | Participant Entry Window           | As a Supervisor, I want the product to refuse Participant data until 14 days before the Activity start date so that personal data is never stored earlier than needed.                                                   | High     | Open   |
| FR-047 | Import Participants From File      | As a Supervisor, I want to import Participants from an Excel or CSV file so that I do not have to type every Participant.                                                                                                 | High     | Open   |
| FR-048 | Import Preview And Validation      | As a Supervisor, I want an Import Preview that marks invalid and incomplete rows, refuses exact duplicates and shows possible duplicates for my review, never merging Participants, so that bad data does not silently enter the Activity. | High     | Open   |
| FR-049 | Confirm Import Selection           | As a Supervisor, I want to confirm which rows of the Import Preview are imported so that I decide what data enters the Activity.                                                                                         | High     | Open   |
| FR-050 | Add Participant Manually           | As a Supervisor, I want to add a Participant manually with first name, surname and date of birth, with exact duplicates refused and possible duplicates shown for my review, so that late registrations can be handled without duplicate Participants. | High     | Open   |
| FR-051 | Edit Participant                   | As a Supervisor, I want to edit a Participant's first name, surname and date of birth so that mistakes can be corrected.                                                                                                  | High     | Open   |
| FR-052 | Complete Missing Date Of Birth     | As a Supervisor, I want Participants without a date of birth listed and excluded from Sales until I complete it so that age-restricted rules can always be evaluated.                                                    | High     | Open   |
| FR-108 | Remove Participant                 | As a Supervisor, I want to remove a Participant after confirmation, only once the Individual Wallet balance is 0.00 and no financial operation is pending, with all personal and financial references anonymised, so that no identifiable financial history stays linked to that person and no money is moved silently. | Medium   | Open   |
| FR-109 | Link Family Members                | As a Supervisor, I want to link Participants as members of one Family without them sharing a Family Wallet so that family relationships are recorded separately from shared money. | Low      | Open   |

### Wallets and Top-ups

| ID     | Title                        | User Story                                                                                                                                                                                                       | Priority | Status |
|--------|------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------|--------|
| FR-053 | Individual Wallet | As a Supervisor, I want every Participant to have an Individual Wallet from the moment they are added so that Top-ups can be recorded as soon as the Activity is Active. | High | Open |
| FR-054 | Create Family Wallet         | As a Supervisor, I want to create a Family Wallet only for Participants already linked as Family members, for whom money was brought together, so that money given for several family members does not have to be divided per child. | High     | Open   |
| FR-055 | Remove From Family Wallet    | As a Supervisor, I want to remove a Participant from a Family Wallet while at least one other Participant stays linked, the Family Wallet and its balance staying with them, and to have the removal of the last Participant refused while the Family Wallet has a balance or financial entries, so that a wrong link can be undone without losing money. | Medium   | Open   |
| FR-056 | Record Cash Top-up           | As a Supervisor, I want to record a cash Top-up on an Individual Wallet or Family Wallet with amount and optional note, with date, time and recorder added automatically, so that received money becomes spendable balance. | High     | Open   |
| FR-057 | Correct Top-up               | As a Supervisor, I want to correct or reverse a Top-up with a mandatory explanation while the original Top-up stays visible so that mistakes are fixed without losing history.                                | High     | Open   |
| FR-058 | View Wallet History          | As a Supervisor, I want to see a Wallet's balance, Available Balance and all its Top-ups, Sales, Reservations, Refunds and Corrections so that I can explain any balance.                                     | High     | Open   |

### Bar Sales

| ID     | Title                              | User Story                                                                                                                                                                                                                               | Priority | Status |
|--------|------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------|--------|
| FR-059 | Search Participant                 | As a Member or Supervisor, I want to search a Participant of the Selected Activity by first name, and as a Supervisor also by surname, so that I find the right Participant at the bar.                                                                                                                  | High     | Open   |
| FR-060 | Show Available Balance | As a Member, I want to see the selected Participant with their Available Balance, and the Family Wallet balance when linked, so that I know what they can spend. | High | Open |
| FR-061 | Show Products By Category | As a Member, I want to see the active Products of the active Categories grouped by Category with price and any Purchase Rule, and no Product of an inactive Category, so that I do not have to interpret hidden rules. | High | Open |
| FR-062 | Select Products And Quantities     | As a Member, I want to select one or more Products and change quantities within the configured limits so that I can register everything a Participant buys in one Sale.                                                              | High     | Open   |
| FR-063 | Show Total And Remaining Balance   | As a Member, I want to see the Sale total and the Available Balance after the Sale before confirming so that the Participant knows what remains.                                                                                     | High     | Open   |
| FR-064 | Confirm Sale                       | As a Member, I want to confirm a Sale, which is refused when it exceeds the Available Balance, so that no Wallet goes below zero.                                                                                                    | High     | Open   |
| FR-065 | Use Family Wallet With Confirmation | As a Member, I want the product to ask for explicit confirmation before a Sale uses the Family Wallet when the Individual Wallet is insufficient so that a Family Wallet is never used silently.                                     | High     | Open   |
| FR-066 | Block Restricted Sale              | As a Member, I want a Sale blocked, with the rule named, when the Participant is younger than the minimum age, has no date of birth, or would exceed a Purchase Limit, so that Purchase Rules are applied consistently.          | High     | Open   |
| FR-067 | Start Bar Session Automatically | As a Member, I want the first Sale or the first Approval Request of my Activity outside an open Bar Session to start a new Bar Session for all Members of the Activity so that nobody has to open the bar manually. | High | Open |
| FR-068 | Close Bar Session Automatically | As a Supervisor, I want a Bar Session to close automatically when its configured duration has passed since it started so that open Approval Requests are rejected and Purchase Limits start anew with the next Bar Session. | High | Open |
| FR-069 | Auditable Sale Record | As a Supervisor, I want every Sale recorded with Wallet, Products, quantities, unit prices, total, date, time and the Staff User who recorded it, and for a Sale from an approved Approval Request also the deciding Supervisor, so that every Sale can be traced. | High | Open |
| FR-070 | Correct Sale | As a Supervisor, I want to cancel or reduce a Sale with a mandatory explanation while the original Sale stays visible, with a cancelled split Sale returning each Wallet exactly what it paid and a reduced split Sale returning the money to the Family Wallet first, so that mistakes are fixed without losing history. | High | Open |
| FR-071 | No Sales After Completion          | As a Supervisor, I want new Sales refused once the Activity is Completed, Cancelled, Interrupted or Anonymised so that Wallets are only spent during the Activity. | High     | Open   |

### Approval Requests and Exceptions

| ID     | Title                              | User Story                                                                                                                                                                                                   | Priority | Status |
|--------|------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------|--------|
| FR-072 | Create Approval Request            | As a Member, I want to submit a blocked Sale as an Approval Request with Participant, Product, applicable rule, amount and an optional explanation so that a Supervisor can allow an Exception.           | High     | Open   |
| FR-073 | Reserve Requested Amount           | As a Member, I want the amount of an Approval Request reserved in the Wallet while it waits for decision so that the same money cannot be spent twice.                                                    | High     | Open   |
| FR-074 | Keep Selling While Waiting         | As a Member, I want to continue selling to other Participants immediately after submitting an Approval Request so that the bar is not blocked.                                                             | High     | Open   |
| FR-075 | Notify Supervisor Of Request       | As a Supervisor, I want an actionable notification in the Notification Centre and an email for each new Approval Request so that I can decide without being at the bar.                                    | High     | Open   |
| FR-076 | Approve Request                    | As a Supervisor, I want to approve an Approval Request remotely, with a reason, so that the Sale is completed for the waiting Participant.                                                                  | High     | Open   |
| FR-077 | Reject Request                     | As a Supervisor, I want to reject an Approval Request remotely with a reason so that the Reservation is released and the Member can tell the Participant why.                                             | High     | Open   |
| FR-078 | Notify Member Of Decision          | As a Member, I want a notification in the Notification Centre with the decision and reason on the Approval Request I created so that I can help the waiting Participant.                                   | High     | Open   |
| FR-079 | Approval Request Queue             | As a Member, I want a queue of the open Approval Requests of the current Bar Session so that I can see which Participants are waiting.                                                                     | High     | Open   |
| FR-080 | Cancel Approval Request            | As a Member who created an Approval Request, I want to cancel it, as any Supervisor of the Activity also can, while it is open and the Participant is no longer waiting so that the Reservation is released. | Medium   | Open   |
| FR-081 | Prevent Duplicate Requests         | As a Member, I want the product to refuse a second open Approval Request for the same Participant and Product so that a Supervisor does not decide the same Sale twice.                                   | Medium   | Open   |
| FR-082 | Decide Only In Open Bar Session    | As a Supervisor, I want open Approval Requests rejected automatically and their Reservations released when their Bar Session closes so that no money stays reserved.                                     | High     | Open   |
| FR-083 | Reject Requests At Activity End    | As a Supervisor, I want any Approval Request still open at the end of the Activity rejected automatically so that no Reservation survives the Activity.                                                   | Medium   | Open   |
| FR-084 | Exception Record                   | As a Supervisor, I want every decided Approval Request recorded with reason, Participant, Product, applicable rule, decision-maker and decision time so that every Exception is accountable.             | High     | Open   |

### Refunds and Closing

| ID     | Title                         | User Story                                                                                                                                                                                     | Priority | Status |
|--------|-------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------|--------|
| FR-085 | Record Refund                 | As a Supervisor, I want to record a Refund on an Individual Wallet or Family Wallet in an Active, Completed, Cancelled or Interrupted Activity, up to the Available Balance, with amount and optional note, with date, time and Supervisor added automatically, so that returned money is documented. | High     | Open   |
| FR-086 | Reverse Refund | As a Supervisor, I want to reverse a Refund in full with a mandatory explanation through a separate reversing entry, while the original Refund stays visible and its amount is never edited, so that mistakes are fixed without losing history. | High | Open |
| FR-087 | Closing Overview | As a Supervisor, I want a list of the Wallets whose Available Balance is greater than zero, until their positive Available Balance has been fully refunded, so that I know which refund tasks remain. | High | Open |
| FR-110 | Negative Balances In Closing  | As a Supervisor, I want Wallets with a negative balance listed separately from the refund tasks, with the negative amount visible, so that I can review them before Anonymisation. | Medium   | Open   |

### Privacy and Retention

| ID     | Title                              | User Story                                                                                                                                                                                                                 | Priority | Status |
|--------|------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------|--------|
| FR-088 | Privacy Information                | As a Staff User, I want human-readable Privacy Information on the public website and in the application that states which personal data is collected, why, when Participants may be added, who has access, how long data is kept, how Extensions work and what remains after Anonymisation, so that I know what happens to the data. | High     | Verified|
| FR-089 | Automatic Anonymisation            | As a Platform Host, I want an Activity anonymised automatically and irreversibly 14 days after its planned end date, plus any Extensions, so that personal data is not kept longer than the platform's retention rules allow. | High     | Open   |
| FR-090 | Anonymisation Of Stopped Activity | As a Platform Host, I want a Cancelled or Interrupted Activity anonymised on the same schedule, counted from its cancellation or interruption date, or from its planned end date when it was cancelled automatically because it never started (FR-117), so that stopped activities do not keep personal data. | High | Open |
| FR-091 | Extend Retention Period            | As a Supervisor, I want to extend the Retention Period of my Activity by 7 days, at most twice, so that I can finish closing tasks before Anonymisation.                                                                 | High     | Open   |
| FR-092 | Anonymisation Warning | As a Primary Supervisor, I want an email and a notification in the Notification Centre 7 days and 2 days before the Anonymisation date, and after an Extension only 2 days before the new date, sent to me only, or to every Platform Host for a Cancelled Activity without a Primary Supervisor, so that an Extension can be used in time. | High | Open |
| FR-093 | Extension Confirmation | As a Supervisor, I want a confirmation with the new Anonymisation date when an Extension is used, sent by email and in the Notification Centre to the Supervisor who used it, to the Primary Supervisor when an Assistant Supervisor used it, and to every Platform Host, so that everyone responsible knows the new deadline. | Medium | Open |
| FR-094 | Extension Notice To Platform Host | As a Platform Host, I want to receive the Extension confirmation of FR-093 for every Activity so that I can follow retention across activities. | Medium | Open |
| FR-095 | Keep Aggregated Results            | As a Supervisor, I want general totals and product statistics of an Anonymised Activity kept so that I can still evaluate the bar afterwards.                                                                           | Medium   | Open   |
| FR-096 | Age Band Trends With Threshold     | As a Supervisor, I want product trends by Age Band (0 to under 3, 3 to under 6, 6 to under 9, 9 to under 12, 12 to under 16 (ages 12 through 15), 16 and older), using the Participant's age on the date of each Sale, kept after Anonymisation only for Age Bands with at least 10 distinct Participants so that no statistic identifies a single Participant. | Low      | Open   |
| FR-097 | Remove Participant-Level Data | As a Platform Host, I want Anonymisation to remove all Participant data and all Participant-level financial history (Top-ups, Sales and their lines, Refunds, Reservations, Approval Requests, Exceptions, Corrections and Wallet links), after the aggregated results are stored, so that no record shows that a person attended an earlier Activity. | High | Open |
| FR-103 | Process Erasure Request            | As a Platform Host, I want to process a valid erasure request for a person's data across the live database, generated exports and archives, and in backups where technically possible, so that erased personal data does not remain anywhere it can be removed. | High     | Open   |

### Notifications

| ID     | Title                              | User Story                                                                                                                                                                                                      | Priority | Status |
|--------|------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------|--------|
| FR-098 | Notification Centre                | As a Staff User, I want an account-wide Notification Centre, independent of the Selected Activity, in which actionable notifications stay visible until I have read and handled them, and opening one of another Activity first switches the Selected Activity when I have the needed role there, while notifications follow my current roles, so that an important decision never depends on email alone.                  | High     | Open   |
| FR-099 | Account Emails                     | As a Staff User, I want an email when my User Account is created, invited, disabled or restored so that I always know the state of my access.                                                                           | High     | In Progress   |
| FR-100 | Technical Problem Email            | As a Platform Host, I want an email when a technical error or problem occurs, such as a failed Anonymisation run, so that I can react before users are affected.                              | High     | In Progress|
| FR-101 | Notification Recipients By Role | As a Primary Supervisor, I want general Activity emails and retention warnings sent to me, or to every Platform Host when a Cancelled Activity has no Primary Supervisor, while an Assistant Supervisor receives only action-required notifications for their permissions, except the notification of their own appointment (UC-019 BR-003) and the Extension confirmation, which goes to the Supervisor who used it, the Primary Supervisor and every Platform Host (FR-093, FR-094), so that nobody gets messages they cannot act on. | Medium | Open |

## Non-Functional Requirements

| ID      | Title                         | Requirement                                                                                                                                                                                       | Category        | Priority | Status |
|---------|-------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-----------------|----------|--------|
| NFR-001 | Bar Response Time             | 95% of Participant searches and Sale confirmations respond within 1 second, measured at the server, at the initial scale of NFR-004. | Performance     | High     | Open   |
| NFR-002 | Page Load Time                | 95% of page loads of the operational application complete within 2 seconds on a 4G mobile connection.                                                                                            | Performance     | Medium   | Open   |
| NFR-003 | Concurrent Staff Users        | No fixed concurrency target applies to the MVP; the product does not deliberately limit the number of Staff Users working at the same time, and capacity is measured and increased based on real usage. | Scalability     | Medium   | Rejected |
| NFR-004 | Initial Scale                 | As an initial planning target, not a contractual limit, the product supports about 10 activities in status Active at the same time, each with up to about 250 Participants, without breaking NFR-001; verified by a load test at that size. | Scalability     | Medium   | Open   |
| NFR-005 | Availability                  | No formal uptime or SLA percentage applies to the MVP.                                                                                                                                            | Availability    | Medium   | Rejected |
| NFR-006 | Single Product Sale Effort    | Design target, not a hard limit: a Sale of one Product to a Participant takes 4 interactions after the Participant is found (select Product, review, confirm, optional Family Wallet confirmation); a design that needs more is reviewed before release. | Usability       | High     | Open   |
| NFR-007 | Responsive Layout             | Every screen of the platform, the public website included, is usable without horizontal scrolling at viewport widths from 360 px to 1920 px.                                                   | Usability       | High     | Verified |
| NFR-008 | Accessibility                 | The public website and the operational application target WCAG 2.1 level AA (no formal certification); automated axe-core checks report no violation of impact serious or critical on any view, in every state a use case shows in it (each step, dialog, form and toast). The outcome of an action is a toast: a success closes by itself after 8 seconds, a warning or a refusal stays until it is closed, a refusal is announced at once, and every toast closes with its cross or Esc and takes no focus. | Usability       | Medium   | In Progress|
| NFR-009 | Notification Content          | Every notification and email names what happened, the Activity concerned when relevant, and whether action is required, with the deadline when there is one.                                                  | Usability       | High     | In Progress   |
| NFR-010 | Email Delivery Time           | No fixed email delivery time applies to the MVP; every actionable notification is also available in the Notification Centre (FR-098).                                                                  | Performance     | Medium   | Rejected |
| NFR-011 | Transport Encryption          | All traffic to the public website and the operational application uses HTTPS with TLS 1.2 or higher; plain HTTP requests are redirected.                                                         | Security        | High     | Open   |
| NFR-012 | Password Storage              | When password sign-in is used, passwords are stored only as an Argon2id hash with at least the parameters recommended by the OWASP Password Storage Cheat Sheet; no plaintext or reversible form exists. | Security        | High     | In Progress|
| NFR-013 | Second Factor For Platform Hosts | 100% of password sign-ins of a User Account with the Platform Host role require a second factor (TOTP); every password sign-in of another User Account without a second factor is followed by a reminder to set one up. | Security        | High     | In Progress   |
| NFR-014 | Brute-Force Protection | Password sign-in for an email address is blocked for 15 minutes after 5 failed attempts less than 15 minutes old, counted per email address entered whether or not it belongs to a User Account; every block of an address that belongs to a User Account is reported to every Platform Host (FR-100); repeated failed or suspicious sign-ins never disable a User Account automatically; a test with repeated wrong passwords is refused. | Security | High | Verified|
| NFR-015 | Activity Isolation            | No request returns or changes data of an Activity in which the Staff User has no role; the Platform Host role is platform-wide and reaches the data of any Activity only through the Platform Host use cases (UC-002, UC-003, UC-004, UC-007, UC-009, UC-013, UC-014, UC-015, UC-041, UC-043), and through Platform-Level Notifications, which show only the involved Staff User's name, the email address when it is needed to restore a disabled User Account, the names of the Activities involved, what happened, the deadline, the retention status and Extensions used, and the required platform-level action (UC-040 BR-004); opening any notification never grants access to operational data of an Activity (UC-040 BR-003), while the activity selector, the Activity screens and Supervisor-only operations follow the Activity roles (UC-016, UC-011 A6); verified by automated authorization tests on every endpoint and view.                                 | Security        | High     | In Progress   |
| NFR-016 | No Account Enumeration        | Adding a Member gives the Supervisor the same response, content and timing within 100 ms, whether or not the entered details match an existing User Account.                                    | Security        | High     | Open   |
| NFR-017 | Immutable Financial Records | Amounts, dates and Products of Top-ups, Sales, Refunds, Corrections and Exceptions are never updated or deleted before Anonymisation, and every change is a new Correction entry linked to the original; the only permitted change before Anonymisation is removing or anonymising the link to a Participant, and replacing by a neutral text the notes, explanations and reasons linked to that Participant, and the Family Wallet notes and Correction explanations confirmed as referring to the Participant after an automatic match suggested them (UC-023 BR-008), without changing any balance, when a Participant is removed (FR-108) or an erasure request is processed (FR-103). | Security | High | Open |
| NFR-018 | No Double Spending | Under concurrent Sales and Approval Requests on the same Wallet, no Sale or Reservation makes the Available Balance drop below zero; only a Correction can make a balance negative; verified by a concurrency test with 10 parallel Sales and Approval Requests on one Wallet. | Security | High | Open |
| NFR-019 | Anonymisation Timeliness | Anonymisation starts automatically on the Anonymisation date without manual action and completes as soon as reasonably possible (under normal circumstances within 24 hours, an expectation rather than a hard limit); a run is atomic or safely resumable, so that a repeated run after a failure gives the same result as one successful run; a failed or delayed run notifies the Platform Host (FR-100). | Security | High | Open |
| NFR-020 | Backup Privacy                | Backups follow the same privacy objectives as the live system with a documented, short retention and expiry; a documented procedure isolates backups that cannot be changed and prevents a restore from reintroducing erased or anonymised personal data, verified by a restore test. | Security        | High     | Open   |
| NFR-021 | Security Audit Log | Sign-ins, failed sign-ins, User Account creation, password changes, Second Factor setups and resets, Recovery Code uses and new sets, role changes, Pending Assignments and their withdrawal, account disabling with its reason, restoring and deletion, access removals and the completion of the Platform Bootstrap are recorded in the Security Audit Log with Staff User, time and Activity; entries are kept only as long as necessary for security, incident investigation and legal obligations, for 12 months, after which they are removed. | Security | Medium | In Progress |
| NFR-022 | Monetary Precision            | All monetary amounts are stored and calculated as exact decimals with 2 fraction digits; no floating-point arithmetic is used for money.                                                         | Maintainability | High     | Open   |
| NFR-023 | No Permanent Generated Files  | Print files and exports containing Participant data are deleted from the server automatically at most 1 hour after they are generated and are never treated as permanent storage. | Security        | High     | Open   |
| NFR-024 | Erasure Procedure Documented  | A written erasure procedure exists that covers the live database, generated exports, archives and backups, including how non-modifiable backups are isolated and expire; it is reviewed before each release that changes data storage. | Maintainability | High     | Open   |
| NFR-026 | Leaked Password Check | A new password is checked against the passwords known from data leaks at the Leaked Password Service, which receives neither the password nor its full hash, only the first 5 characters of its SHA-1 hash; when the service gives no answer within 2 seconds, the check is skipped and the skip is written to the application log. | Security | High | In Progress|
| NFR-025 | Sign-out After Inactivity | A session of the operational application ends 30 minutes after the last action of the Staff User; what an open screen sends by itself does not count, and the next action needs a new sign-in. | Security | High | Open |

## Constraints

| ID    | Title                          | Constraint                                                                                                                                                                       | Category    | Source                          | Priority | Status |
|-------|--------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------|---------------------------------|----------|--------|
| C-001 | Runtime Platform               | The backend runs on Java 25 LTS.                                                                                                                                                 | Technical   |                                 | High     | Open   |
| C-002 | Application Framework          | The application is built with Spring Boot.                                                                                                                                       | Technical   |                                 | High     | Open   |
| C-003 | User Interface Framework       | The public website and the operational application are built with Vaadin Flow.                                                                                                  | Technical   |                                 | High     | Open   |
| C-004 | Persistence                    | Database access uses jOOQ.                                                                                                                                                       | Technical   |                                 | High     | Open   |
| C-005 | Schema Migrations              | Database schema changes are applied with Flyway versioned migrations.                                                                                                            | Technical   |                                 | High     | Open   |
| C-006 | Database Platform              | The product uses PostgreSQL in a version supported by the PostgreSQL community.                                                                                                 | Technical   |                                 | High     | Open   |
| C-007 | Responsive Web Only            | The product is a responsive web application, optionally with Progressive Web App capabilities; no native mobile app is built.                                                    | Technical   |                                 | High     | Open   |
| C-008 | Browser Support                | The UI supports the latest 2 major versions of Chrome, Firefox, Safari and Edge, on desktop and on iOS and Android.                                                              | Technical   |                                 | High     | Open   |
| C-009 | Email As Notification Channel  | Email is the only external notification channel in the MVP; Slack, Telegram and other channels are out of scope.                                                                | Technical   |                                 | Medium   | Verified |
| C-010 | Cash-Only Top-ups              | In the MVP, Top-ups are recorded manually after cash is received and verified; no online payment is integrated, and the bar handles no cash during a Bar Session.               | Business    |                                 | High     | Open   |
| C-011 | Currency                       | In the MVP, all Wallet amounts and prices are in euro (EUR).                                                                                                                      | Business    |                                 | High     | Open   |
| C-012 | User Interface Languages       | The UI, emails and Privacy Information are in Dutch; every text of the screens and emails is kept in translation files, so that English or another language can be added later without changing the code. | Business    |                                 | High     | In Progress|
| C-013 | No Participant Self-Service    | Participants and parents get no User Account, no portal and no emails from the product.                                                                                         | Business    |                                 | High     | Verified|
| C-014 | Supervisor Owns Purchase Rules | The product does not interpret legislation; the Supervisor of each Activity sets minimum ages and Purchase Limits and is responsible for them.                                    | Business    |                                 | High     | Open   |
| C-015 | Out Of Scope Functions         | The product offers no bookkeeping, shift scheduling, attendance tracking or location tracking.                                                                                  | Business    |                                 | High     | Open   |
| C-016 | Late Collection Of Participant Data | Participant data is accepted no earlier than 14 days before the Activity start date.                                                                                       | Regulatory  | Vision §13 (legal review pending) | High     | In Progress|
| C-017 | Participant Data Retention     | Participant data is anonymised 14 days after the planned end, cancellation or interruption date (for an Activity cancelled automatically because it never started, the planned end date), extendable twice by 7 days to at most 28 days.                                    | Regulatory  | Vision §13 (legal review pending) | High     | In Progress|
| C-018 | Staff Account Data | Personal data of a Staff User is kept only while the User Account exists; when the Staff User deletes it, only anonymised records needed for security, audit or legal obligations remain. | Regulatory  | Vision §13 (legal review pending) | High     | In Progress|
| C-019 | No Cross-Activity Tracking     | Participant data belongs to one Activity and is never linked across activities or years.                                                                                         | Regulatory  | Vision §13 (legal review pending) | High     | In Progress|
| C-020 | Transparency                   | The product provides the information on processing of personal data in concise, plain language.                                                                                 | Regulatory  | Vision §13 (legal review pending) | High     | Verified|
| C-021 | Data Location                  | All personal data is stored and processed inside the European Economic Area: application, databases, backups and relevant external services where technically and contractually applicable. | Regulatory  | Vision §13 (legal review pending) | High     | Verified|
| C-022 | Activity Time Zone             | Every Activity has a time zone in which its dates are evaluated; it is Europe/Brussels by default in the MVP and stays configurable per Activity for future activities.            | Technical   |                                 | Medium   | In Progress
| C-023 | Readable Use Case Tests        | The tests of a use case are scenarios in plain language that a person can read without knowing the code, that name the use case, alternative flow and business rule they check, and that run in every build. | Technical   |                                 | Medium   | Open   |
| C-024 | Encrypted Second Factor Secrets | The secret of a Second Factor is stored only encrypted with AES-256-GCM under a key that is read from the server settings, never from code, the database or backups; a copy of the database without the key reveals no secret. | Technical | | High | Verified|
| C-025 | Consent Before Measuring       | The product sets only the cookies it needs to work and measures no visit; any analytics or other measuring comes with its own use case and starts only after the visitor agreed, and the Privacy Information lists every cookie with its purpose and lifetime. | Regulatory  | Cookie rules (legal review pending) | High     | Verified|
| C-026 | Participant Data For Members   | A Member who is not a Supervisor of the Activity sees a Participant only by first name and the first letter of the surname, and never sees the date of birth or the age; only Supervisors see the full surname and the date of birth. | Regulatory  | Vision §13 (legal review pending) | High     | In Progress|

## Decision Traceability

Decisions taken on the open questions of [docs/open_questions.md](open_questions.md) and the requirements that contain
them.

| Decision | Topic                          | Requirements                                       |
|----------|--------------------------------|----------------------------------------------------|
| OQ-001   | Assistant Supervisor rights    | FR-033; glossary Supervisor, Assistant Supervisor   |
| OQ-002   | Purchase Limit period          | FR-040, FR-041, FR-042, FR-068                     |
| OQ-003   | Bar Session duration           | FR-012, FR-068                                     |
| OQ-004   | Anonymisation warnings         | FR-092, FR-101                                     |
| OQ-005   | Age Band trends                | FR-096                                             |
| OQ-006   | Activity cancellation          | FR-016, FR-102                                     |
| OQ-007   | Availability                   | NFR-005 (Rejected)                                 |
| OQ-008   | Initial scale                  | NFR-004                                            |
| OQ-009   | Sale interaction count         | NFR-006                                            |
| OQ-010   | Accessibility                  | NFR-008                                            |
| OQ-011   | Email delivery                 | NFR-010 (Rejected), FR-098                         |
| OQ-012   | Brute-force protection         | NFR-014                                            |
| OQ-013   | Backups and erasure            | NFR-020, NFR-024, FR-103                           |
| OQ-014   | Security audit-log retention   | NFR-021                                            |
| OQ-015   | Currency                       | C-011                                              |
| OQ-016   | Languages                      | C-012                                              |
| OQ-017   | Data location                  | C-021                                              |
| OQ-018   | Legal references               | C-016, C-017, C-018, C-019, C-020, C-021           |
| OQ-019   | Concurrent Staff Users         | NFR-003 (Rejected), NFR-001                        |
| OQ-020   | Anonymisation completion time  | NFR-019                                            |
| OQ-021   | Temporary print and export files | NFR-023                                          |
| OQ-022   | Request email confirmation     | FR-001, FR-104                                     |
| OQ-023   | Primary Supervisor replacement | FR-105                                             |
| OQ-024   | Bar Session duration change    | FR-012                                             |
| OQ-025   | Start without Primary Supervisor | FR-010, FR-015                                   |
| OQ-026   | Activity time zone             | FR-015, C-022                                      |
| OQ-027   | Cancelled and Interrupted      | FR-016, FR-102, FR-106, FR-107, FR-071, FR-090, C-017 |
| OQ-028   | Pending Member assignment      | FR-034, FR-035, FR-036, NFR-016                    |
| OQ-029   | Invitation validity            | FR-019                                             |
| OQ-030   | Password reset link validity   | FR-023                                             |
| OQ-031   | Last Platform Host             | FR-025, FR-027                                     |
| OQ-032   | Restoring a User Account       | FR-026                                             |
| OQ-033   | Data kept after inactivity     | FR-032 (Rejected), C-018                           |
| OQ-034   | Several Assistant Supervisors  | FR-033                                             |
| OQ-035   | Removing Categories and Products | FR-038, FR-039                                   |
| OQ-036   | Duplicate import rows          | FR-048                                             |
| OQ-037   | Removing a Participant         | FR-108                                             |
| OQ-038   | Unlinking from a Family Wallet | FR-055                                             |
| OQ-039   | Negative balance after Correction | FR-057, FR-070, FR-086, NFR-018                 |
| OQ-040   | Exceptions and Purchase Limits | FR-040, FR-041                                     |
| OQ-041   | Request starts a Bar Session   | FR-072, FR-067                                     |
| OQ-042   | First decision applies         | FR-076, FR-077                                     |
| OQ-043   | Who cancels a request          | FR-080                                             |
| OQ-044   | Refund statuses and amount     | FR-085                                             |
| OQ-045   | Age at Sale date               | FR-096                                             |
| OQ-046   | Warning after an Extension     | FR-092                                             |
| OQ-047   | Confirmation link validity     | FR-104                                             |
| OQ-048   | Interrupted retention start    | FR-090, C-017                                      |
| OQ-049   | Who may interrupt              | FR-106, FR-107                                     |
| OQ-050   | Exact and possible duplicates  | FR-048, FR-050                                     |
| OQ-051   | Family relationship and Family Wallet | FR-054, FR-055, FR-108, FR-109              |
| OQ-052   | Negative balance in closing    | FR-087, FR-110                                     |
| OQ-053   | Exact duplicates refused       | FR-048, FR-050                                     |
| OQ-054   | Removal with a Wallet balance  | FR-108                                             |
| OQ-055   | Family Wallet needs a Family   | FR-054, FR-109                                     |
| OQ-056   | UC-007 name                    | FR-016, FR-102, FR-106, FR-107                     |
| OQ-057   | Family terminology             | FR-109; glossary Family                            |
| OQ-058   | Primary Supervisor always present | Glossary Primary Supervisor, FR-115           |
| OQ-059   | Inactivity disabling removed   | FR-031 (Rejected), FR-032 (Rejected), FR-111, C-018 |
| OQ-060   | Disabled accounts and invitations | FR-112, FR-113, FR-114, NFR-021               |
| OQ-061   | Financial links on erasure     | NFR-017                                            |
| OQ-062   | Refund and split Sale corrections | FR-086                                          |
| OQ-063   | Bar Session start, negative Wallet | FR-067, FR-068, NFR-018                       |
| OQ-064   | Sale recorder after approval   | FR-069                                             |
| OQ-065   | Complete and safe Anonymisation | FR-097, NFR-019                                   |
| OQ-066   | Partial correction of split Sales | FR-070                                          |
| OQ-067   | Warning without Primary Supervisor | FR-092, FR-101                                 |
| OQ-068   | Primary Supervisor after Active | FR-105, FR-115, FR-025, FR-027, FR-111            |
| OQ-069   | Resent Invitation link         | FR-112                                             |
| OQ-070   | Disabling removes roles, reason | FR-025, NFR-021                                   |
| OQ-071   | Correction values               | FR-057, FR-070                                    |
| OQ-072   | Warning run per Activity        | FR-092, FR-100                                    |
| OQ-073   | Erasure follows removal rules   | FR-103, FR-108, FR-111, FR-115                    |
| OQ-074   | Expired registration requests  | FR-104, FR-116                                     |
| OQ-075   | Activity that never started    | FR-117, FR-089, C-017                              |
| OQ-076   | No automatic security disabling | NFR-014, FR-025                                   |
| OQ-077   | Inactive Category              | FR-038, FR-118                                     |
| OQ-078   | Extension confirmation recipients | FR-093, FR-094, FR-101                          |
| OQ-079   | Existing role on appointment   | FR-009, FR-105, FR-115, NFR-021                    |
| OQ-080   | Free text on Participant removal | FR-108, FR-103, NFR-017                          |
| OQ-081   | Existing Pending Assignment promoted | FR-009, FR-035, FR-115, NFR-021              |
| OQ-082   | Family Wallet free text        | FR-108, FR-103, NFR-017                            |
| OQ-091   | Two pending Primary Supervisors | FR-009, FR-105                                     |
| OQ-092   | Pending Assignment of an active account | FR-009, FR-035, FR-105, NFR-021           |
| OQ-093   | Family Wallet note matching    | FR-108, FR-103, NFR-017                            |
| OQ-094   | Note matching method           | FR-108, FR-103, NFR-017                            |
| OQ-095   | Platform-Level Notifications   | FR-030, FR-098, FR-100, NFR-015                    |
| OQ-096   | Account-wide Notification Centre | FR-007, FR-030, FR-098, NFR-009, NFR-015         |
| OQ-097   | Platform Host notification metadata | FR-017, FR-100, FR-113, NFR-015               |
| OQ-098   | Notification context and actionability | FR-030, FR-098, FR-100, NFR-015            |
| OQ-099   | Notification lifecycle on role and account changes | FR-025, FR-098, FR-111, NFR-015, NFR-021 |
| OQ-100   | Disabling removes the Platform Host role | FR-025, FR-026, NFR-021                    |
| OQ-101   | Account-restored email         | FR-026, FR-099, FR-114                             |
| OQ-103   | Closing Platform-Level Notifications | FR-009, FR-026, FR-098, FR-100, FR-113          |
| OQ-102   | Pending Assignments on disabling | FR-025, FR-113, NFR-021                          |
| OQ-104   | Search User Accounts when appointing | FR-009                                       |
| OQ-106   | Invitation email languages     | FR-018, C-012                                      |
| OQ-107   | Invitation email not sent      | FR-018                                             |
| OQ-108   | Create User Account messages   | FR-018, C-012                                      |
| OQ-109   | Platform Bootstrap             | FR-119, NFR-021                                    |
| OQ-113   | Language of the screens        | C-012                                              |
| OQ-114   | Invitation expiry in the email | FR-018, NFR-009                                    |
| OQ-115   | Dutch User Account statuses    | C-012                                              |
| OQ-116   | Invitation after hand-over     | FR-018                                             |
| OQ-117   | Invitation valid before expiry | FR-018                                             |
| OQ-118   | Invitation hand-over moment    | FR-018                                             |
| OQ-119   | Password sign-in block         | NFR-014                                            |
| OQ-120   | Sign-in refusal messages       | FR-020, FR-021, FR-022                             |
| OQ-121   | Identity not confirmed         | FR-020, FR-021                                     |
| OQ-122   | Sign-in notification language  | FR-024, C-012                                      |
| OQ-123   | Activity choice at sign-in     | FR-030                                             |
| OQ-124   | Counting failed sign-ins       | NFR-014                                            |
| OQ-125   | Known devices                  | FR-024                                             |
| OQ-126   | Sign-in block report           | FR-100, C-012                                      |
| OQ-127   | Resetting failed sign-ins      | NFR-014                                            |
| OQ-128   | Device in sign-in email        | FR-024                                             |
| OQ-129   | Invalid address at sign-in     | FR-022                                             |
| OQ-130   | Sign-in address messages       | FR-022                                             |
| OQ-131   | Sign-in notification text      | FR-024, C-012                                      |
| OQ-132   | Block report text              | FR-100, C-012                                      |
| OQ-133   | Remembered Activity            | FR-030                                             |
| OQ-134   | Dutch only, translatable       | C-012                                              |
| OQ-135   | Invitation email text          | FR-018, FR-099, NFR-009                            |
| OQ-137   | Device name in the email       | FR-024, C-012                                      |
| OQ-138   | Known device recognition       | FR-024                                             |
| OQ-139   | Known device renewal           | FR-024                                             |
| OQ-140   | Choice by notification         | FR-030                                             |
| OQ-141   | Sign-in answer time            | NFR-013                                            |
| OQ-142   | Identifier per browser         | FR-024                                             |
| OQ-143   | Browser and system names       | FR-024, C-008                                      |
| OQ-144   | Answer time measure            | NFR-013                                            |
| OQ-145   | Browser name table             | FR-024, C-008                                      |
| OQ-147   | Screen texts of a request      | FR-001                                             |
| OQ-148   | Confirmation email text        | FR-104                                             |
| OQ-149   | Unconfirmed requests limit     | FR-104                                             |
| OQ-150   | Who submits in the application | FR-002                                             |
| OQ-151   | Prefilled request details      | FR-002, FR-104                                     |
| OQ-152   | Expired requests in the limit  | FR-104                                             |
| OQ-153   | Refused email, lengths, today  | FR-001, C-012                                      |
| OQ-154   | Optional Second Factor         | NFR-013, FR-022                                    |
| OQ-155   | Reminder for a Second Factor   | FR-120, NFR-013                                    |
| OQ-156   | Password before the code       | FR-022                                             |
| OQ-157   | Sign-out and inactivity        | FR-121, NFR-025                                    |
| OQ-158   | Second Factor and sign-out texts | FR-120, FR-121, C-012                            |
| OQ-159   | Encrypted Second Factor secrets | C-024                                             |
| OQ-160   | Dutch role names and labels    | FR-029, C-012                                      |
| OQ-161   | Dutch word for User Account    | FR-018, FR-020, C-012                              |
| OQ-166   | Units per Sale of a new Activity | FR-008                                           |
| OQ-167   | Policy of a new Activity       | FR-008                                             |
| OQ-173   | Public website addresses       | FR-122, FR-001, FR-088                             |
| OQ-174   | Home page sections             | FR-122                                             |
| OQ-175   | Home page tagline              | FR-122, C-012                                      |
| OQ-176   | Drafting the Privacy Information | FR-088                                           |
| OQ-084   | Request contact data retention | FR-088, C-020                                      |
| OQ-085   | Security Audit Log retention   | NFR-021                                            |
| OQ-146   | Access removal notification    | FR-009, C-012                                      |
| OQ-177   | Participant surname for Members | C-026                                             |
| OQ-178   | Participant age for Members    | C-026                                              |
| OQ-179   | Contacting the Platform Host   | FR-123                                             |
| OQ-180   | Cookies and analytics          | C-025, FR-088                                      |
| OQ-185   | Responsive public website      | NFR-007                                            |
| OQ-186   | Managing one's own account     | FR-124, FR-125                                     |
| OQ-190   | Public website pages           | FR-122                                             |
| OQ-191   | Public website for search      | FR-122                                             |
| OQ-192   | Typing in a live search        | NFR-025                                            |
| OQ-110   | Restarting the Platform Bootstrap | FR-119                                             |
| OQ-111   | Existing account at bootstrap  | FR-119, FR-018                                     |
| OQ-112   | Invitation bounced later       | FR-018, FR-099                                     |
| OQ-162   | Notification switch rule owner | FR-098                                             |
| OQ-163   | Browser support is system-wide | C-008                                              |
| OQ-164   | Selector behind the menu button | FR-029                                             |
| OQ-165   | Comment in migration V003      | FR-020                                             |
| OQ-168   | UC-003 texts                   | FR-008, C-012                                      |
| OQ-169   | UC-002 texts                   | FR-004, C-012                                      |
| OQ-170   | Decision email text            | FR-007, NFR-009, C-012                             |
| OQ-171   | Requester with a User Account  | FR-007                                             |
| OQ-172   | Decision email not sent        | FR-007                                             |
| OQ-181   | UC-004 texts                   | FR-009, C-012                                      |
| OQ-182   | Appointment email text         | FR-009, NFR-009, C-012                             |
| OQ-183   | Appointment email not sent     | FR-009                                             |
| OQ-184   | Appointing the same person     | FR-009                                             |
| OQ-187   | New password rule              | FR-124, FR-023, NFR-012                            |
| OQ-188   | Email confirmation link        | FR-124                                             |
| OQ-189   | Own account texts              | FR-124, C-012                                      |
| OQ-193   | Assistant Supervisor appointment notice | FR-033, FR-101                                     |
| OQ-194   | Completion is a sign-in        | FR-018, FR-020                                     |
| OQ-195   | Family Wallet size             | FR-054                                             |
| OQ-196   | Open Reservations block removal | FR-055                                             |
| OQ-197   | Entered name for an existing account | FR-036                                             |
| OQ-198   | Overlapping activities         | FR-017, FR-036                                     |
| OQ-199   | Supervisors register Sales     | FR-059, C-026                                      |
| OQ-200   | Available Balance blocks a Sale | FR-063                                             |
| OQ-201   | Combining Purchase Limits      | FR-040, FR-041                                     |
| OQ-202   | Product limit is stricter      | FR-041                                             |
| OQ-203   | Removing a Category with Products | FR-039                                             |
| OQ-204   | Neutral Family Wallet name     | FR-108                                             |
| OQ-205   | Settings after the end         | FR-011, FR-012, FR-013                             |
| OQ-206   | Same person in an import       | FR-050                                             |
| OQ-207   | Overdue Bar Session            | FR-082                                             |
| OQ-208   | Supervisors request Exceptions | FR-076                                             |
| OQ-209   | Overdue close fails            | FR-082                                             |
| OQ-210   | Close before balance checks    | FR-082                                             |
| OQ-211   | Supervisor decides own request | FR-076                                             |
| OQ-212   | Dutch texts of the review      | C-012                                              |
| OQ-213   | Product taken off sale         | FR-060                                             |
| OQ-214   | End date edge cases            | FR-021                                             |
| OQ-215   | Nothing stored before valid    | NFR-021                                            |
| OQ-216   | Drafted Dutch texts            | C-012                                              |
| OQ-217   | Exact duplicate import         | FR-046                                             |
| OQ-218   | Dates in Dutch                 | C-012                                              |
| OQ-219   | Identity Provider moved        | FR-020                                             |
| OQ-220   | Identity Provider moved        | FR-020                                             |
| OQ-221   | Platform Bootstrap moved       | FR-119                                             |
| OQ-222   | Notification Centre moved      | FR-030                                             |
| OQ-223   | Own Identity Provider moved    | FR-124                                             |
| OQ-224   | Password never removed         | FR-124                                             |
| OQ-225   | Add password and 2FA           | FR-124                                             |
| OQ-226   | Must be signed in              | FR-124                                             |
| OQ-227   | Email first, same screen       | FR-021                                             |
| OQ-228   | Requesting device named        | FR-124                                             |
| OQ-229   | Account failures counted       | NFR-014                                            |
| OQ-230   | Leaked password check          | NFR-026, FR-124                                    |
| OQ-231   | Lost Second Factor             | FR-127, FR-128, NFR-021                            |
| OQ-234   | Passkey names                  | FR-124                                             |
| OQ-232   | Identity check left to host    | FR-128                                             |
| OQ-233   | Lone Platform Host advice      | FR-128                                             |
| OQ-235   | Passkey rename unlogged        | FR-124                                             |
| OQ-236   | Removals always confirmed      | FR-124                                             |
| OQ-237   | Accessible pages and toasts    | NFR-008                                            |
| OQ-238   | Every view state checked       | NFR-008                                            |
| OQ-239   | Audit entries removed daily    | NFR-021                                            |
| OQ-240   | Save after the Activity ended  | FR-011                                             |
| OQ-241   | Settings screen texts          | FR-011                                             |
| OQ-242   | Another Activity selected      | NFR-015                                            |
| OQ-083   | Removed Participants in trends | FR-096                                             |
| OQ-086   | Repeated Top-up Corrections    | FR-057                                             |
| OQ-087   | One Family Wallet per Family   | FR-054                                             |
| OQ-089   | Kept at Anonymisation          | FR-097                                             |
| OQ-090   | Platform Host grants the role  | FR-126, NFR-013, NFR-021                           |
| OQ-088   | Family dissolves               | FR-054, FR-055, FR-108, FR-109, NFR-017            |
| OQ-136   | Refused Invitation email       | FR-018, FR-036, FR-112, NFR-009                    |
