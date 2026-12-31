# Use Case: Grant Platform Host Role

## Overview

**Use Case ID:** UC-049  
**Use Case Name:** Grant Platform Host Role  
**Primary Actor:** Platform Host  
**Secondary Actors:** Email Service  
**Goal:** Give another Staff User the Platform Host role, so that more than one person can run the platform.  
**Trigger:** Platform Host decides that another Staff User shares the platform work.  
**Status:** Implemented  

**Requirements:** [FR-126, NFR-008, NFR-009, NFR-013, NFR-021, C-009, C-012](../requirements.md)

## Preconditions

- Platform Host is signed in.

## Main Success Scenario

1. Platform Host selects a User Account and chooses to grant it the Platform Host role.
2. System checks that the User Account is active or invited and does not have the Platform Host role yet, and asks for confirmation with the text "<naam> (<e-mailadres>) wordt Platform Host en krijgt toegang tot alle platformfuncties."
3. Platform Host confirms.
4. System grants the Platform Host role, records the Role Change in the Security Audit Log, adds for an active User Account a copy of every open Platform-Level Notification to its Notification Centre (BR-004), and hands the email of BR-003 to the Email Service.
5. System shows the message "<naam> is nu Platform Host."

## Alternative Flows

### A1: Invited User Account

**Trigger:** The selected User Account is in status invited (step 2)  
**Flow:**

1. System adds to the confirmation the sentence "De rol gaat pas in wanneer <naam> het account vervolledigt via de uitnodiging." (BR-001); in step 4 System adds no Platform-Level Notification yet, because the copies of BR-004 follow when the role takes effect (UC-010), and the email of step 4 is the one of BR-003 for an invited User Account.
2. Use case continues at step 3.

### A2: Disabled Or Deleted User Account

**Trigger:** The selected User Account is in status disabled or deleted (step 2)  
**Flow:**

1. System refuses with the message "Dit account kan geen Platform Host worden, omdat het uitgeschakeld of verwijderd is."
2. Use case ends.

### A3: Already Platform Host

**Trigger:** The selected User Account already has the Platform Host role (step 2)  
**Flow:**

1. System shows the message "<naam> is al Platform Host." and changes nothing.
2. Use case ends.

### A4: Platform Host Cancels

**Trigger:** Platform Host does not confirm (step 3)  
**Flow:**

1. System changes nothing.
2. Use case ends.

### A5: Email Not Sent

**Trigger:** Email Service does not accept the email when System hands it over (step 4)  
**Flow:**

1. System keeps the Platform Host role granted and the Role Change recorded, and shows the message "<naam> is nu Platform Host, maar de e-mail kon niet verstuurd worden."
2. Use case ends.

## Postconditions

### Success Postconditions

- The User Account has the Platform Host role, which gives access from its next sign-in (BR-002).
- The Role Change is recorded in the Security Audit Log with the Platform Host who granted it.
- The person received the email of BR-003, unless the Email Service refused it (A5).
- An active User Account has a copy of every open Platform-Level Notification (BR-004); an invited one receives them when the role takes effect (UC-010).

### Failure Postconditions

- The roles of the User Account remain unchanged.
- No disabled or deleted User Account has the Platform Host role.

## Business Rules

### BR-001: Who Can Receive The Role

Only a User Account in status active or invited can receive the Platform Host role. The role of an invited User Account takes effect when the person completes the Invitation (UC-010).

### BR-002: Effect From The Next Sign-in

The Platform Host role gives access from the next sign-in of the User Account, never in a session that started before the grant. A Platform Host who signs in with a password and has no Second Factor must set one up (UC-046) before continuing; "Later" is not offered, neither at that sign-in (UC-011) nor when completing an Invitation (UC-010), so that every password sign-in of a Platform Host has a Second Factor (NFR-013).

### BR-003: Email To The New Platform Host

The email has the subject "Je bent Platform Host" and the text "<naam Platform Host> heeft je de rol Platform Host gegeven. Je krijgt toegang tot alle platformfuncties bij je volgende aanmelding. Herken je dit niet? Neem dan contact op via <contactadres van het platform>." For an invited User Account (A1), the second sentence is "Je krijgt toegang tot alle platformfuncties zodra je je account vervolledigt via de uitnodiging." The email names what happened and the action required (NFR-009).

### BR-004: Open Platform-Level Notifications For The New Platform Host

When the Platform Host role takes effect, at the grant in step 4 for an active User Account and on completing the Invitation for an invited one (UC-010 step 6), the new Platform Host receives a copy of every open Platform-Level Notification, so that every Platform-Level Notification goes to every active Platform Host (UC-040 BR-007), as UC-015 step 4 hands them on when the role is removed. Handled ones are not copied.
