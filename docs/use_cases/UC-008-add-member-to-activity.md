# Use Case: Add Member To Activity

## Overview

**Use Case ID:** UC-008  
**Use Case Name:** Add Member To Activity  
**Primary Actor:** Supervisor  
**Secondary Actors:** Email Service, Platform Host  
**Goal:** Give a person Member access to the Selected Activity without revealing anything about other User Accounts.  
**Trigger:** Supervisor chooses to add a Member to the Selected Activity.  
**Status:** Approved  

**Requirements:** [FR-017, FR-034, FR-035, FR-036, FR-113, NFR-008, NFR-009, NFR-015, NFR-016, NFR-021, C-012](../requirements.md)

## Preconditions

- Supervisor is signed in and the Selected Activity is in status Preparation or Active.

## Main Success Scenario

1. System asks for the name and email address of the person.
2. Supervisor enters the name and email address and confirms.
3. System records a Pending Assignment with the Member role in the Activity for the entered email address and records it in the Security Audit Log.
4. System finds an active User Account with that email address, and Email Service delivers a message that names the Activity, addresses the person with the name of their User Account, not the entered name (BR-006), and asks them to sign in (BR-007).
5. System confirms to the Supervisor with the message "<naam> is toegevoegd aan het team van <activiteit>.", where <naam> is the entered name, on every path (BR-002).

## Alternative Flows

### A1: No User Account

**Trigger:** No User Account has the entered email address (step 4)  
**Flow:**

1. System creates a User Account in status invited with the entered name and the email address (BR-006) and records the creation in the Security Audit Log.
2. Email Service delivers the Invitation of BR-007, which names the Activity.
3. Use case continues at step 5.

### A2: Invited User Account

**Trigger:** A User Account in status invited has the entered email address (step 4)  
**Flow:**

1. Email Service delivers a new single-use Invitation of BR-007 that names the Activity, addresses the person with the name of their User Account, not the entered name (BR-006), and is valid for 14 days, and System makes every earlier Invitation link of that User Account invalid at once (UC-043 BR-002).
2. Use case continues at step 5.

### A3: Disabled User Account

**Trigger:** A disabled User Account has the entered email address (step 4)  
**Flow:**

1. System sends no email and adds the Platform-Level Notification "<naam> krijgt toegang tot <activiteit> zodra het uitgeschakelde account hersteld is. Herstel het account in Gebruikersbeheer om de toegang te geven." as an action-required notification (NFR-009) to the Notification Centre of every Platform Host, naming the person with the name of their User Account (BR-006, UC-040 BR-004).
2. Use case continues at step 5.

### A4: Overlapping Activities

**Trigger:** The entered email address has overlapping activities that share more than one calendar day with this Activity (BR-005) (step 3)  
**Flow:**

1. System adds the informational, non-blocking Platform-Level Notification "<naam> zit ook in het team van <andere activiteiten>, die meer dan één kalenderdag samenvallen met <activiteit>." to the Notification Centre of every Platform Host, with <naam> the name of their User Account (BR-006) and <andere activiteiten> the names of the overlapping activities separated by commas, without the email address (UC-040 BR-004, NFR-015).
2. Use case continues at step 4, which still sends the message of step 4, A1 or A2 by the state of the User Account (BR-005).

### A5: Already Invited To The Team

**Trigger:** A Pending Assignment in this Activity already exists for the entered email address (step 3)  
**Flow:**

1. System records nothing, shows "Dit e-mailadres is al uitgenodigd voor het team van <activiteit>." and offers the choice "Opnieuw versturen", which resends the message (UC-043).
2. Use case ends.

### A6: Invalid Email Address

**Trigger:** The entered email address is missing, does not follow the email format of the entity model (USER_ACCOUNT.email, Format: Email), or is longer than 254 characters (step 2)  
**Flow:**

1. System refuses the entry and marks the email address with the message "Geef het e-mailadres van de persoon in" when it is missing, "Geef een geldig e-mailadres in" when it is not valid, or "Het e-mailadres is maximaal 254 tekens" when it is too long, as in UC-009 A2. When the name is refused as well (A7), System marks both with their messages at once.
2. Use case continues at step 2.

### A7: Invalid Name

**Trigger:** The entered name is missing or longer than 100 characters (step 2)  
**Flow:**

1. System refuses the entry and marks the name with the message "Geef de naam van de persoon in" when it is missing, or "De naam is maximaal 100 tekens" when it is too long, whatever the state of a User Account with the email address (BR-006). When the email address is refused as well (A6), System marks both at once.
2. Use case continues at step 2.

### A8: Email Not Accepted

**Trigger:** Email Service does not accept the message of step 4, or the Invitation of A1 or A2, when System hands it over (step 4)  
**Flow:**

1. System keeps the Pending Assignment and a User Account created in A1. For a refused Invitation of A1 or A2, System records no Invitation, leaves every earlier Invitation link of the User Account as it was (UC-009 BR-004), and adds the Platform-Level Notification "De uitnodiging voor <naam> voor het team van <activiteit> kon niet verstuurd worden. Verstuur de uitnodiging later opnieuw." as an action-required notification (NFR-009) to the Notification Centre of every Platform Host, naming the person with the name of their User Account (BR-006, UC-040 BR-004), so that a Platform Host can resend it (UC-043 A1). For a refused message of step 4 to an active User Account, System adds no Platform-Level Notification: the Member reaches the Activity at their next sign-in anyway (BR-003). In both cases the Supervisor can resend the message from the team of the Activity (UC-043).
2. Use case continues at step 5, with the same confirmation as without the refusal (BR-002).

### A9: Already A Role In The Activity

**Trigger:** The User Account with the entered email address already has a role in this Activity (step 3)  
**Flow:**

1. System records nothing and shows "Deze persoon heeft al een rol in <activiteit>."; nothing changes.
2. Use case ends.

## Postconditions

### Success Postconditions

- A Pending Assignment with the Member role in the Activity exists for the email address, unless the Platform Host promotes it or, for an active User Account, replaces it by the Primary Supervisor role (UC-004 A7, A8); it becomes an active role when the person signs in (UC-011) or completes the Invitation (UC-010) with that email address.
- The Supervisor received the same confirmation whatever the state of a User Account with that address.
- The Pending Assignment is recorded in the Security Audit Log.
- A User Account created in A1 carries the entered name; an existing User Account keeps its own name.
- After A8 the Pending Assignment and a User Account created in A1 are in place as without the refusal, and no Invitation is recorded for the refused hand-over; every Platform Host has the Platform-Level Notification of a refused Invitation, and no Platform-Level Notification is added for a refused message of step 4 to an active User Account.

### Failure Postconditions

- No role is granted.
- No second Pending Assignment is recorded for the same email address and Activity.
- No second User Account is created for an email address.
- No expired or used Invitation link becomes valid again.
- The Supervisor learns nothing about whether a User Account exists or in which state it is, beyond the team of the Activity.

## Business Rules

### BR-001: No Directory

A Supervisor cannot search or browse User Accounts; a person is identified only by the details the Supervisor enters.

### BR-002: Same Response

The confirmation of step 5 is identical in content and timing, within 100 ms, whatever the state of a User Account with the email address. The system never reveals or confirms to the Supervisor whether a User Account exists.

### BR-003: Pending Assignment By Email Address

A Pending Assignment is linked to the entered email address, ignoring upper and lower case, and is claimed by the User Account with that email address at its next sign-in or when it completes its Invitation. While unclaimed, the Platform Host can promote it to Primary Supervisor (UC-004 A7); it then stays the one Pending Assignment of that email address in the Activity. When the User Account is active, that appointment replaces it at once by the Primary Supervisor role (UC-004 A8).

### BR-004: Disabled User Account

For a disabled User Account the Pending Assignment is kept and every Platform Host is notified; no email is sent while the User Account is disabled. Restoring it (UC-014) sends the account-restored email of UC-014 BR-002, which names the Activity of the Pending Assignment, not the message of step 4.

### BR-005: Overlap Warning

The overlapping activities are the other activities in status Preparation or Active in which the entered email address has a claimed role or a Pending Assignment, whatever the state of its User Account. An overlap of exactly one calendar day raises no warning. An overlap of more than one calendar day raises a warning for the Platform Host only; Supervisors never see it, it never blocks the assignment, and the message of step 4, A1 or A2 is still sent.

### BR-006: Entered Name

The entered name is required and at most 100 characters, whatever the state of a User Account with the email address. It is used only to create a new User Account in status invited (A1); an existing User Account keeps its own name, and every message and notification names the person with that name, except the confirmation to the Supervisor of step 5, which uses the entered name so that it is the same whatever the state of a User Account (BR-002).

### BR-007: Emails

The emails of this use case are written in Dutch (C-012) and name the Activity. The message of step 4 has the subject "Je bent toegevoegd aan <activiteit>" and the text "Dag <naam>, je bent nu lid van het team van <activiteit> op Bar op Kamp. Meld je aan via <link> om de activiteit te openen." The Invitation of A1 and A2 is the Invitation of UC-009 BR-002, with the expiry moment of UC-009 BR-003 and recorded only after the Email Service accepted it (UC-009 BR-004), with the subject "Uitnodiging: team van <activiteit>" and with the sentence "Je wordt lid van het team van <activiteit>." after its first sentence.
