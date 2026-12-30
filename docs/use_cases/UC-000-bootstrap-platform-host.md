# Use Case: Bootstrap Platform Host

## Overview

**Use Case ID:** UC-000  
**Use Case Name:** Bootstrap Platform Host  
**Primary Actor:** Deployment Operator  
**Secondary Actors:** Email Service  
**Goal:** Give a new installation its first Platform Host, once, so that the platform can be managed through the normal Platform Host use cases.  
**Trigger:** Deployment Operator starts the platform with the name and email address of the first Platform Host in the installation settings.  
**Status:** Draft  

**Requirements:** [FR-119, FR-018, NFR-013, NFR-021, C-012](../requirements.md)  
**Layers:** Service

## Preconditions

- The platform is installed and the Deployment Operator can change its installation settings.

## Main Success Scenario

1. Deployment Operator enters the name and email address of the first Platform Host in the installation settings and starts the platform.
2. System checks that no User Account has the Platform Host role and that no Platform Bootstrap was completed or is still waiting for its Invitation (BR-001, BR-002).
3. System checks that the name is given and that the email address is a valid email address.
4. System checks that no User Account has that email address (UC-009 BR-001).
5. System creates the User Account in status invited, without the Platform Host role, starts the Platform Bootstrap for it, and records the creation in the Security Audit Log.
6. Email Service delivers an Invitation to the email address, in Dutch (UC-009 BR-002).
7. System reports to the Deployment Operator that the Platform Bootstrap is started and that the Invitation was sent, with the date until which it is valid.

## Alternative Flows

### A1: Platform Already Bootstrapped

**Trigger:** A User Account has the Platform Host role, or a Platform Bootstrap was completed (step 2)  
**Flow:**

1. System refuses the Platform Bootstrap, changes nothing, and reports to the Deployment Operator that the platform already has a Platform Host and that User Accounts are managed by a Platform Host (UC-009, UC-013, UC-014).
2. Use case ends.

### A2: Platform Bootstrap Waiting For Its Invitation

**Trigger:** A started Platform Bootstrap has an Invitation that is still valid (step 2)  
**Flow:**

1. System refuses the new Platform Bootstrap, changes nothing, and reports to the Deployment Operator the email address of the started Platform Bootstrap and the date until which its Invitation is valid.
2. Use case ends.

### A3: Started Platform Bootstrap Without Valid Invitation

**Trigger:** A started Platform Bootstrap has no valid Invitation, because its Invitation expired unused or could not be sent (step 2)  
**Flow:**

1. System closes the started Platform Bootstrap without granting a role; its User Account stays in status invited without the Platform Host role (BR-002).
2. Use case continues at step 3.

### A4: Invalid Installation Settings

**Trigger:** The name is missing, or the email address is not a valid email address (step 3)  
**Flow:**

1. System refuses the Platform Bootstrap, creates nothing, and reports to the Deployment Operator which setting is missing or not valid.
2. Use case ends.

### A5: Email Address Already Used

**Trigger:** A User Account has the email address (step 4)  
**Flow:**

1. When that User Account is the one of a closed Platform Bootstrap, System starts a new Platform Bootstrap for it, makes every earlier Invitation link of that User Account invalid (UC-043 BR-002), and continues at step 6 (BR-002).
2. Otherwise System refuses the Platform Bootstrap, creates no User Account, starts no Platform Bootstrap, grants no role to that User Account, and reports to the Deployment Operator that the email address belongs to an existing User Account.
3. Use case ends.

### A6: Invitation Not Sent

**Trigger:** Email Service cannot deliver the Invitation (step 6)  
**Flow:**

1. System keeps the User Account in status invited without the Platform Host role, keeps the Platform Bootstrap started without a valid Invitation, and reports to the Deployment Operator that the Invitation could not be sent and that starting the platform again sends a new one (A3).
2. Use case ends.

### A7: Invitation Of The Platform Bootstrap Completed

**Trigger:** The invited person completes the Invitation of the started Platform Bootstrap through UC-010, once UC-010 step 5 has run (step 7)  
**Flow:**

1. In UC-010 step 6, System grants the Platform Host role when the User Account is the one of a started Platform Bootstrap and completes that Platform Bootstrap (BR-003), and records in the Security Audit Log the completion of a Platform Bootstrap (NFR-021).
2. Use case ends; UC-010 continues at step 7.

### A8: Invitation Of The Platform Bootstrap Expired

**Trigger:** The invited person opens the Invitation of the started Platform Bootstrap and UC-010 A3 refuses it, because it reached its expiry moment unused (step 7)  
**Flow:**

1. For an Invitation of a Platform Bootstrap that reached its expiry moment unused, System shows instead "Deze uitnodiging is niet meer geldig. De Deployment Operator kan de Platform Bootstrap opnieuw starten." (A3).
2. Use case ends.

## Postconditions

### Success Postconditions

- A User Account in status invited exists for the email address, without the Platform Host role.
- One started Platform Bootstrap exists for that User Account, and an Invitation was sent to its email address.
- The creation of a new User Account is recorded in the Security Audit Log.
- The Platform Host role is granted, the Platform Bootstrap completed and its completion recorded in the Security Audit Log only when the person completes the Invitation (A7).

### Failure Postconditions

- No User Account receives the Platform Host role through this use case before the Invitation is completed.
- No second Platform Bootstrap is completed, and none starts while the platform has a Platform Host.
- No second User Account exists for the same email address.
- A User Account that existed before the start is invited again only when it is the one of a closed Platform Bootstrap.

## Business Rules

### BR-001: Only Without A Platform Host

The Platform Bootstrap is available only while no User Account has the Platform Host role and no Platform Bootstrap was completed. Afterwards User Accounts and the Platform Host role are managed only through the Platform Host use cases (UC-009, UC-013, UC-014, UC-015); a further Platform Host is granted the role only through UC-049.

### BR-002: One Time Only

The platform completes at most one Platform Bootstrap in its life. While a started Platform Bootstrap has a valid Invitation, no other one starts. The Platform Bootstrap is started only from the installation settings at start-up; no screen, link or other entry point of the application starts it or creates a Platform Host. A started Platform Bootstrap whose Invitation expired unused or could not be sent is closed by the next start, which sends a new Invitation, to the User Account of a closed Platform Bootstrap or to a new email address. The Platform Bootstrap never invites an existing User Account other than the one of a closed Platform Bootstrap.

### BR-003: Role After Completion

The person becomes Platform Host only by completing the Invitation (UC-010, A7) with a Passkey or a password, which UC-010 offers, or an Identity Provider, which UC-050 offers. Completing with a password the Invitation of a Platform Bootstrap requires a Second Factor, and UC-010 A2 offers no "Later" for it, so that the User Account of a Platform Host always has one (NFR-013). Completing it grants the Platform Host role, completes the Platform Bootstrap and records the completion in the Security Audit Log in one operation.

### BR-004: No Application Role For The Deployment Operator

The Deployment Operator acts only through the installation settings and the reports of the platform's start-up. The Deployment Operator has no role in the application and needs no User Account.

### BR-005: Last Platform Host Protected

After the Platform Bootstrap the platform keeps a Platform Host: the last active Platform Host cannot be disabled, lose the role, delete the User Account or be erased (UC-013 BR-002, UC-042 A2, UC-041 A4).
