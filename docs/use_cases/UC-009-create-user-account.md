# Use Case: Create User Account

## Overview

**Use Case ID:** UC-009  
**Use Case Name:** Create User Account  
**Primary Actor:** Platform Host  
**Secondary Actors:** Email Service  
**Goal:** Create a User Account in status invited for a new person and invite them to complete it; roles on the platform are granted to it in other use cases.  
**Trigger:** Platform Host decides that a new person needs access to the platform.  
**Status:** Approved  

**Requirements:** [FR-018, FR-099, NFR-009, NFR-021, C-012](../requirements.md)

## Preconditions

- Platform Host is signed in.

## Main Success Scenario

1. Platform Host chooses to create a User Account.
2. System asks for the name and email address of the person.
3. Platform Host enters the name and email address and confirms.
4. System checks that no User Account has that email address.
5. System creates the User Account in status invited and records the creation in the Security Audit Log.
6. System hands an Invitation for the email address to the Email Service at the hand-over moment (BR-004), in Dutch and English (BR-002), that asks the person to complete the User Account and states the moment its link stops being valid (BR-003, NFR-009).
7. Email Service accepts the Invitation, and System records the Invitation (BR-004).
8. System confirms with the message "User Account created and Invitation sent to <email address>" ("Gebruikersaccount aangemaakt en uitnodiging verstuurd naar <e-mailadres>").

## Alternative Flows

### A1: Email Address Already Used

**Trigger:** A User Account with that email address exists (step 4)  
**Flow:**

1. System shows the message "A User Account already exists for this email address: <name> (<email address>), status <status>." ("Er bestaat al een gebruikersaccount voor dit e-mailadres: <naam> (<e-mailadres>), status <status>."), where <status> is Invited, Active or Disabled (Uitgenodigd, Actief or Uitgeschakeld), and marks the email address with the message "This email address is already used" ("Dit e-mailadres wordt al gebruikt").
2. Use case ends.

### A2: Invalid Email Address

**Trigger:** The entered email address is missing, does not follow the email format of the entity model (USER_ACCOUNT.email, Format: Email), or is longer than 254 characters (step 3)  
**Flow:**

1. System refuses the entry and marks the email address with the message "Enter the email address of the person" ("Geef het e-mailadres van de persoon in") when it is missing, "Enter a valid email address" ("Geef een geldig e-mailadres in") when it is not valid, or "The email address is at most 254 characters" ("Het e-mailadres is maximaal 254 tekens") when it is too long. When the name is refused as well (A4), System marks both with their messages at once.
2. Use case continues at step 3.

### A3: Invitation Email Not Sent

**Trigger:** Email Service does not accept the Invitation when System hands it over (step 7)  
**Flow:**

1. System records no Invitation (BR-004), keeps the User Account in status invited and shows the message "The User Account of <email address> was created, but the Invitation email could not be sent. Resend it later." ("Het gebruikersaccount van <e-mailadres> is aangemaakt, maar de uitnodigingsmail kon niet verstuurd worden. Verstuur ze later opnieuw."), so that the Platform Host can resend the Invitation (UC-043).
2. Use case ends.

### A4: Invalid Name

**Trigger:** The entered name is missing or longer than 100 characters (step 3)  
**Flow:**

1. System refuses the entry and marks the name with the message "Enter the name of the person" ("Geef de naam van de persoon in") when it is missing, or "The name is at most 100 characters" ("De naam is maximaal 100 tekens") when it is too long. When the email address is refused as well (A2), System marks both with their messages at once.
2. Use case continues at step 3.

## Postconditions

### Success Postconditions

- A User Account in status invited exists for the email address.
- An Invitation for the email address, accepted by the Email Service, is recorded with its hand-over moment and its expiry moment 14 days later, the moment its email states.

### Failure Postconditions

- No second User Account exists for the same email address.
- A User Account that was created stays in status invited, also when its Invitation was not sent (A3), so that the Invitation can be resent (UC-043).
- No User Account is created from a name or email address that was refused (A2, A4).
- No Invitation is recorded for an email the Email Service did not accept (A3).

## Business Rules

### BR-001: Unique Email Address

Each email address belongs to at most one User Account, ignoring upper and lower case. No use case creates a second User Account for an address in use.

### BR-002: Invitation In Both Languages

The person has no language setting yet, so the Invitation email gives its text in Dutch first, then in English (C-012).

### BR-003: Exact Invitation Expiry

The expiry moment of an Invitation is exactly 14 days after its hand-over moment (BR-004). The Invitation is valid only before its expiry moment; from the expiry moment on, UC-010 refuses it (UC-010 BR-001). The Invitation email states the expiry moment that is recorded for the Invitation, with its date, its time to the second and the time zone Europe/Brussels, never as a date alone: "<day> <month> <year> om <hh:mm:ss> (Europe/Brussels)" in Dutch and "<day> <month> <year> at <hh:mm:ss> (Europe/Brussels)" in English, for example "11 januari 2027 om 14:30:12 (Europe/Brussels)" and "11 January 2027 at 14:30:12 (Europe/Brussels)".

### BR-004: Invitation Recorded After Hand-Over

The hand-over moment is the moment, in whole seconds, at which System hands the Invitation email to the Email Service; System takes it once, and the expiry moment in the email and the recorded one both come from it. A later moment at which the email reaches the person never changes the expiry. The Invitation is recorded, and becomes usable, only when the Email Service accepts the email; a refused hand-over records no Invitation and leaves the User Account in status invited, so that one can be resent (UC-043).
