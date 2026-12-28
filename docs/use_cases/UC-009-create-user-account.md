# Use Case: Create User Account

## Overview

**Use Case ID:** UC-009  
**Use Case Name:** Create User Account  
**Primary Actor:** Platform Host  
**Secondary Actors:** Email Service  
**Goal:** Create a User Account for a new person and invite them to complete it, so that access can be granted to them.  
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
6. Email Service delivers an Invitation to the email address, in Dutch and English (BR-002), that asks the person to complete the User Account and states the date until which the link is valid, 14 days after sending (NFR-009, UC-010 BR-001).
7. System confirms with the message "User Account created and Invitation sent to <email address>" ("Gebruikersaccount aangemaakt en uitnodiging verstuurd naar <e-mailadres>").

## Alternative Flows

### A1: Email Address Already Used

**Trigger:** A User Account with that email address exists (step 4)  
**Flow:**

1. System shows the message "A User Account already exists for this email address: <name> (<email address>), status <status>." ("Er bestaat al een gebruikersaccount voor dit e-mailadres: <naam> (<e-mailadres>), status <status>."), and marks the email address with the message "This email address is already used" ("Dit e-mailadres wordt al gebruikt").
2. Use case ends.

### A2: Invalid Email Address

**Trigger:** The entered email address is missing, not a valid email address, or longer than 254 characters (step 3)  
**Flow:**

1. System refuses the entry and marks the email address with the message "Enter the email address of the person" ("Geef het e-mailadres van de persoon in") when it is missing, "Enter a valid email address" ("Geef een geldig e-mailadres in") when it is not valid, or "The email address is at most 254 characters" ("Het e-mailadres is maximaal 254 tekens") when it is too long.
2. Use case continues at step 3.

### A3: Invitation Email Not Sent

**Trigger:** Email Service does not accept the Invitation when System hands it over (step 6)  
**Flow:**

1. System keeps the User Account in status invited and shows the message "The User Account of <email address> was created, but the Invitation email could not be sent. Resend it later." ("Het gebruikersaccount van <e-mailadres> is aangemaakt, maar de uitnodigingsmail kon niet verstuurd worden. Verstuur ze later opnieuw."), so that the Platform Host can resend the Invitation (UC-043).
2. Use case ends.

### A4: Invalid Name

**Trigger:** The entered name is missing or longer than 100 characters (step 3)  
**Flow:**

1. System refuses the entry and marks the name with the message "Enter the name of the person" ("Geef de naam van de persoon in") when it is missing, or "The name is at most 100 characters" ("De naam is maximaal 100 tekens") when it is too long.
2. Use case continues at step 3.

## Postconditions

### Success Postconditions

- A User Account in status invited exists for the email address.
- An Invitation was sent to the email address.

### Failure Postconditions

- No second User Account exists for the same email address.
- A User Account that was created stays in status invited, also when its Invitation was not sent (A3), so that the Invitation can be resent (UC-043).
- No User Account is created from a name or email address that was refused (A2, A4).

## Business Rules

### BR-001: Unique Email Address

Each email address belongs to at most one User Account, ignoring upper and lower case. No use case creates a second User Account for an address in use.

### BR-002: Invitation In Both Languages

The person has no language setting yet, so the Invitation email gives its text in Dutch first, then in English (C-012).
