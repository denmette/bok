# Use Case: Decide Activity Registration Request

## Overview

**Use Case ID:** UC-002  
**Use Case Name:** Decide Activity Registration Request  
**Primary Actor:** Platform Host  
**Secondary Actors:** Email Service  
**Goal:** Approve or reject a pending Activity Registration Request with an explanation the Requester receives.  
**Trigger:** Platform Host decides to review the Activity Registration Requests.  
**Status:** Tested  

**Requirements:** [FR-004, FR-005, FR-006, FR-007, FR-012, NFR-008, NFR-009, C-012, C-022](../requirements.md)

## Preconditions

- Platform Host is signed in.

## Main Success Scenario

1. Platform Host opens the list of pending Activity Registration Requests.
2. System shows the page "Aanvragen van activiteiten" and lists every pending Activity Registration Request, public and in-app alike, with the columns "Ingediend op" for its submission date, "Activiteit", "Periode" and "Locatie" (BR-006).
3. Platform Host selects a request.
4. System displays the details of the request, one below the other, with the labels of UC-003 step 2: first the activity name under "Naam van de activiteit", the location under "Locatie", the planned start date under "Geplande startdatum" and the planned end date under "Geplande einddatum", then the proposed Supervisor under "Voorgestelde verantwoordelijke", the contact email address under "E-mailadres voor contact" and the submission date under "Ingediend op" (BR-006). Below the details, System displays the field "Toelichting" and the choices "Goedkeuren" and "Afwijzen".
5. Platform Host enters an explanation in "Toelichting" and approves the request with "Goedkeuren".
6. System creates the Activity in status Preparation from the request details, with the settings of UC-003 BR-003, marks the request as approved and shows "Aanvraag goedgekeurd. De activiteit <naam> is aangemaakt in status Voorbereiding.", with <naam> the activity name of the request.
7. Email Service delivers the decision email of BR-004 to the contact email address of the request; when the request was submitted in the application, so that it records the Requester's User Account (UC-001 A1), System also adds the notification of BR-004 to that Requester's Notification Centre, unless that User Account is Deleted (UC-042), because a Deleted User Account has no notifications (entity model, USER_ACCOUNT); a public request gets no notification (BR-005).
8. System offers the Platform Host to appoint the Primary Supervisor of the new Activity (UC-004).

## Alternative Flows

### A1: Reject The Request

**Trigger:** Platform Host enters an explanation and rejects the request with "Afwijzen" (step 5)  
**Flow:**

1. System marks the request as rejected, creates no Activity and shows "Aanvraag afgewezen."
2. Email Service delivers the decision email and System adds the notification as in step 7, under the same conditions; when the Email Service does not accept the email, System keeps the decision and the notification, as in A4, and shows the message of A4.
3. Use case ends.

### A2: Explanation Missing

**Trigger:** Platform Host approves or rejects without an explanation, or with one longer than 1000 characters (step 5)  
**Flow:**

1. System refuses the decision and marks "Toelichting" with "Geef een toelichting" when the explanation is missing, or with "De toelichting is maximaal 1000 tekens" when it is longer.
2. Use case continues at step 5.

### A3: No Pending Requests

**Trigger:** No Activity Registration Request is pending (step 2)  
**Flow:**

1. System shows "Er wacht geen aanvraag op een beslissing."
2. Use case ends.

### A4: Decision Email Not Sent

**Trigger:** Email Service does not accept the decision email (step 7)  
**Flow:**

1. System keeps the decision, the Activity and the notification that step 7 added for a request submitted in the application, because the Activity may already be needed, and shows "De beslissing is opgeslagen, maar de e-mail aan <e-mailadres> kon niet verstuurd worden. Laat het de aanvrager zelf weten.", with <e-mailadres> the contact email address of the request.
2. Use case continues at step 8.

### A5: Request Already Decided

**Trigger:** Platform Host approves or rejects a request that another Platform Host decided first (step 5)  
**Flow:**

1. System refuses the decision and keeps the first one (BR-003): it creates no Activity, sends no decision email, adds no notification and shows "Deze aanvraag is al beslist."
2. System lists the pending requests again, without the decided one.
3. Use case continues at step 2.

## Postconditions

### Success Postconditions

- The request is approved and carries the explanation and the deciding Platform Host.
- An Activity in status Preparation exists, not yet available to any Supervisor.
- The decision and its explanation were sent to the contact email address of the request, or A4 recorded that the Email Service refused the email; and they were added to the Notification Centre of the Requester of a request submitted in the application whose User Account is not Deleted.

### Failure Postconditions

- No request is decided without an explanation.
- No Activity exists for a request that is not approved.
- A decision whose email the Email Service did not accept stays recorded, with its Activity after an approval, and the Platform Host was told which contact email address was not reached (A4).
- A request decided by another Platform Host keeps that first decision, and the later attempt leads to no Activity, email or notification (A5).

## Business Rules

### BR-001: Mandatory Explanation

Every approval and every rejection carries an explanation that the Requester receives.

### BR-002: Available Only After Assignment

UC-004 BR-002 applies to an Activity created from an approved request.

### BR-003: One Decision Per Request

A request is decided once; an approved or rejected request cannot be decided again. When another Platform Host decided the request first, System refuses the decision and shows "Deze aanvraag is al beslist."

### BR-004: Decision Email And Notification Text

The decision email is written in Dutch (C-012), with the subject "Je aanvraag voor <activiteit> is goedgekeurd" or "Je aanvraag voor <activiteit> is afgewezen" and the text "Hallo, de Platform Host heeft je aanvraag voor de activiteit <activiteit> goedgekeurd. Je hoeft niets te doen.", with "afgewezen" instead of "goedgekeurd" for a rejection, followed by "Toelichting:" and the explanation, each on a line of its own; <activiteit> is the activity name of the request. It names what happened, the Activity and that no action is required (NFR-009). The notification contains the same sentence without the greeting, followed by "Toelichting: <toelichting>", with <toelichting> the explanation; when the notification is longer than the 500 characters a notification can contain, it is shortened to 500 characters ending in "…", since the explanation may have 1000.

### BR-005: Notification Only For A Request From The Application

The Requester has a User Account for this use case only when the request was submitted in the application (UC-001 A1). The contact email address of a public request was confirmed by whoever filled in the form, not by a User Account, so a public request never leads to a notification, also when its contact email address is the email address of a User Account.

### BR-006: Dates In Dutch

A date is written in Dutch as the day without a leading zero, the month written out and the year ("2 november 2026"); the "Periode" of a request is its planned start date and planned end date joined by " – " ("25 oktober 2027 – 29 oktober 2027") (C-012).
