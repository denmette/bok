# Use Case: Submit Activity Registration Request

## Overview

**Use Case ID:** UC-001  
**Use Case Name:** Submit Activity Registration Request  
**Primary Actor:** Requester, Staff User  
**Secondary Actors:** Email Service  
**Goal:** Ask the Platform Host to run a new Activity on the platform, without entering any Participant data.  
**Trigger:** A Requester asks to run a new Activity on the platform.  
**Status:** Implemented  

**Requirements:** [FR-001, FR-002, FR-003, FR-104, NFR-008, NFR-009, C-012](../requirements.md)

## Preconditions

_None — the public website is open to everyone._

## Main Success Scenario

1. Requester opens the activity registration form on the public website.
2. System displays the form under the text "Vraag de Platform Host om een nieuwe activiteit op het platform. We vragen geen gegevens over deelnemers.", for activity name, planned start date, planned end date, location, proposed Supervisor and contact email address, and asks for no Participant data (BR-001).
3. Requester enters the details and submits the Activity Registration Request.
4. System checks that every detail is present and not too long, that the contact email address is valid and that the dates are valid (BR-002).
5. System hands the confirmation email of BR-004, with a single-use confirmation link, for the contact email address to the Email Service; when the Email Service accepts it, System stores the Activity Registration Request as unconfirmed and shows "Bedankt. We hebben een bevestigingslink gestuurd naar <e-mailadres>. Open de link binnen 7 dagen om je aanvraag te bevestigen.", with <e-mailadres> the contact email address as entered (BR-005).
6. Requester opens the confirmation link.
7. System checks that the link is valid and unused (BR-003), marks the Activity Registration Request as pending, records the moment of the confirmation, and shows "Je aanvraag is bevestigd. De Platform Host bekijkt ze en antwoordt per e-mail."

## Alternative Flows

### A1: Request From The Operational Application

**Trigger:** A signed-in Staff User, with or without a role in an Activity, opens the form from the dashboard instead of the public website (step 1)  
**Flow:**

1. System prefills the proposed Supervisor with the name and the contact email address with the email address of the Staff User's User Account; the Staff User may change both (BR-006).
2. Staff User completes the details and submits the Activity Registration Request.
3. System checks the details as in step 4; when one is refused, it marks the details as in A2 and the Staff User corrects them and submits again.
4. When the contact email address is the email address of the User Account, ignoring upper and lower case, System stores the request as pending, as submitted in the application, with the Staff User's User Account as its Requester and without a confirmation link, because that address is already confirmed, and shows "Je aanvraag is ingediend. De Platform Host bekijkt ze en antwoordt per e-mail."; the use case ends. Otherwise the request, still submitted in the application with that Requester, continues at step 5 and needs the confirmation link like a public request (BR-003, BR-005, BR-006).

### A2: Missing Or Invalid Details

**Trigger:** A detail is missing or too long, the contact email address is not valid, or a date is invalid (step 4)  
**Flow:**

1. System stores nothing, sends nothing and marks every refused detail at once with its message: "Vul dit veld in" for a missing detail; "De naam van de activiteit is maximaal 100 tekens", "De locatie is maximaal 200 tekens", "De naam van de voorgestelde verantwoordelijke is maximaal 100 tekens" or "Het e-mailadres is maximaal 254 tekens" for a detail that is too long; "Geef een geldig e-mailadres in" for a contact email address that does not follow the email format, as UC-009 A2 checks it; "De startdatum mag niet in het verleden liggen" for a planned start date before today; and "De einddatum mag niet voor de startdatum liggen" for a planned end date before the planned start date (BR-002).
2. Use case continues at step 3.

### A3: Confirmation Link Expired Or Used

**Trigger:** The confirmation link is expired or already used (step 7)  
**Flow:**

1. System shows "Deze link is niet meer geldig." and changes nothing; an unconfirmed request never enters the review queue and is removed by the first daily run after its link expired (UC-044).
2. Use case ends.

### A4: Confirmation Email Not Sent

**Trigger:** Email Service does not accept the confirmation email (step 5)  
**Flow:**

1. System stores no Activity Registration Request and shows "De bevestigingsmail kon niet verstuurd worden. Probeer het later opnieuw."
2. Use case continues at step 3.

### A5: Too Many Unconfirmed Requests

**Trigger:** The contact email address already has 3 unconfirmed Activity Registration Requests whose confirmation link has not expired (step 5) (BR-005)  
**Flow:**

1. System stores nothing, sends no email, and shows the same message as step 5: "Bedankt. We hebben een bevestigingslink gestuurd naar <e-mailadres>. Open de link binnen 7 dagen om je aanvraag te bevestigen."
2. Use case ends.

## Postconditions

### Success Postconditions

- The Activity Registration Request is pending, with a confirmed contact email address, and appears in the review queue of the Platform Host (UC-002).
- The Activity Registration Request contains no Participant data.

### Failure Postconditions

- No unconfirmed Activity Registration Request appears in the review queue.
- No Participant data is stored.
- No Activity Registration Request that needs a confirmation link is stored without a confirmation email that the Email Service accepted, and no contact email address has more than 3 unconfirmed requests whose confirmation link has not expired.

## Business Rules

### BR-001: No Participant Data

The form asks for no data about Participants: no names, dates of birth or counts of named persons.

### BR-002: Valid Dates

The planned start date is today or later, today being the date in the time zone Europe/Brussels at the moment of submitting, and the planned end date is on or after the planned start date.

### BR-003: Confirmed Contact Email Address

Every Activity Registration Request contains a contact email address, to which the Platform Host's decision is sent. A public request enters the review queue only after the Requester confirmed the address through a single-use confirmation link. The link expires exactly 7 days after the moment, in whole seconds with any fraction dropped, at which System handed the confirmation email to the Email Service; it is valid only before that expiry moment, and only once. An unconfirmed request, public or from the application, is removed automatically by the first daily run after its link expired (UC-044). The address belongs to the request and is not Participant data.

### BR-004: Confirmation Email Text

The confirmation email is written in Dutch (C-012), with the subject "Bevestig je aanvraag bij Bar op Kamp" and the text "Hallo, bevestig je aanvraag voor de activiteit <activiteit> via deze link. De link kan één keer gebruikt worden en is geldig tot <moment>: <link> Heb je niets aangevraagd? Dan mag je deze e-mail negeren.", where <activiteit> is the activity name as entered and <moment> is the expiry moment of BR-003, written as in the Invitation (UC-009 BR-003), for example "11 januari 2027 om 14:30:12 (Europe/Brussels)" (NFR-009).

### BR-005: Limit Per Contact Email Address

A contact email address, ignoring upper and lower case, has at most 3 unconfirmed Activity Registration Requests at a time. A further request for it that needs a confirmation link stores nothing and sends nothing, and shows the same message as a request that was sent, so the screen never reveals how many requests an address has. Only unconfirmed requests whose confirmation link has not expired yet count (BR-003): one whose link expired no longer counts, also before UC-044 removes it, and neither does a confirmed request.

### BR-006: Prefilled Details In The Application

In the application, any signed-in Staff User may submit an Activity Registration Request and is recorded as its Requester. The proposed Supervisor and the contact email address are prefilled from the User Account and may be changed. A request whose contact email address is the email address of the User Account, ignoring upper and lower case, is pending at once; a request with another contact email address is unconfirmed until that address is confirmed through the confirmation link, like a public request.
