# Use Case: Delete User Account

## Overview

**Use Case ID:** UC-042  
**Use Case Name:** Delete User Account  
**Primary Actor:** Staff User  
**Secondary Actors:** Platform Host  
**Goal:** Delete one's own User Account, so that one's personal data and access are removed from the platform.  
**Trigger:** Staff User decides to stop using the platform.  
**Status:** Draft  

**Requirements:** [FR-111, FR-115, NFR-008, NFR-021, C-018](../requirements.md)

## Preconditions

- Staff User is signed in with an active User Account; an invited or disabled User Account cannot sign in and is deleted only through an erasure request (UC-041).

## Main Success Scenario

1. Staff User chooses to delete their User Account.
2. System checks the roles of the User Account and explains that personal data and all Activity access are removed, and that records they made stay without their name.
3. Staff User confirms the deletion.
4. System first adds every open Platform-Level Notification of the User Account that no other active Platform Host has for every remaining active Platform Host, then removes every role and Pending Assignment and every notification of the User Account, keeping no Platform-Level Notification content for it (UC-040 BR-007), and closes the open notification groups about restoring it as Not Applicable (UC-040 BR-008), and records the deletion in the Security Audit Log without personal data.
5. System removes the name, email address, sign-in methods and other personal data, replaces the person in records they made by an anonymous reference, and signs the Staff User out.

## Alternative Flows

### A1: Primary Supervisor Of An Active, Completed Or Interrupted Activity

**Trigger:** The User Account is Primary Supervisor of an Activity in status Active, Completed or Interrupted (step 2)  
**Flow:**

1. System refuses the deletion until the Platform Host has appointed another Primary Supervisor (UC-004).
2. Use case ends.

### A2: Last Platform Host

**Trigger:** The User Account is the last active User Account with the Platform Host role (step 2)  
**Flow:**

1. System refuses the deletion (UC-013 BR-002).
2. Use case ends.

### A3: Not Confirmed

**Trigger:** Staff User does not confirm (step 3)  
**Flow:**

1. System keeps the User Account unchanged.
2. Use case ends.

## Postconditions

### Success Postconditions

- The User Account and its personal data no longer exist; the Staff User has no access to any Activity.
- Records made by the Staff User and the necessary Security Audit Log entries remain with an anonymous reference.

### Failure Postconditions

- The User Account keeps its data and roles.
- No Activity in status Active, Completed or Interrupted is left without a Primary Supervisor.
- The platform always keeps at least one active Platform Host.

## Business Rules

### BR-001: What Remains

After deletion only anonymised records remain: Sales, Top-ups, Refunds, decisions and Security Audit Log entries keep their content with an anonymous reference instead of the person.

### BR-002: Blocking Roles

UC-013 BR-002 and UC-013 BR-003 apply to deleting a User Account: the last active Platform Host cannot be deleted until another active Platform Host exists; a Cancelled Activity may stay without a Primary Supervisor.
