# Use Case: Complete User Account

## Overview

**Use Case ID:** UC-010  
**Use Case Name:** Complete User Account  
**Primary Actor:** Staff User  
**Secondary Actors:** Identity Provider  
**Goal:** Turn an Invitation into an active User Account with a sign-in method, and get the access the Invitation grants.  
**Trigger:** Staff User receives an Invitation and decides to accept it.  
**Status:** Draft  

**Requirements:** [FR-019, FR-020, FR-021, FR-022, FR-035, FR-119, FR-120, NFR-012, NFR-013, NFR-021](../requirements.md)

## Preconditions

- An Invitation was sent to the Staff User (UC-004, UC-008, UC-009, UC-014 or UC-043).

## Main Success Scenario

1. Staff User opens the link of the Invitation.
2. System checks that the Invitation is valid, unused and not replaced by a resent Invitation, and that the User Account is not disabled, shows the name and email address of the User Account, and offers the sign-in methods: Identity Provider, Passkey, or password.
3. Staff User chooses to sign in through an Identity Provider.
4. Identity Provider confirms the identity of the Staff User.
5. System links the identity to the User Account, sets the User Account to active and marks the Invitation as used.
6. System activates every Pending Assignment of the User Account, where a Pending Assignment as Primary Supervisor replaces the current Primary Supervisor of that Activity with the remaining access chosen at the appointment (UC-004 BR-003) and closes the open notification group that the Activity has no Primary Supervisor as Completed Elsewhere (UC-040 BR-008), grants the Platform Host role when the User Account is the one of a started Platform Bootstrap and completes that Platform Bootstrap (UC-000 BR-003), records the sign-in, the role changes and the completion of a Platform Bootstrap in the Security Audit Log, and signs the Staff User in, and records the device or browser as known (UC-011 BR-006).

## Alternative Flows

### A1: Passkey

**Trigger:** Staff User chooses a Passkey (step 3)  
**Flow:**

1. Staff User registers a Passkey on the device.
2. Use case continues at step 5.

### A2: Password

**Trigger:** Staff User chooses a password (step 3)  
**Flow:**

1. Staff User chooses a password, and System offers to set up a Second Factor as in UC-046 steps 1 to 4 and A1, with the setup stored and recorded as in UC-046 step 5, recommended for every User Account and required when completing the Invitation of a Platform Bootstrap (BR-002).
2. Staff User sets up the Second Factor, or, except for a Platform Bootstrap, chooses "Later".
3. System stores the password securely, with the Second Factor when one was set up.
4. Use case continues at step 5.

### A3: Invitation No Longer Valid

**Trigger:** The expiry moment of the Invitation has been reached, the Invitation is already used, or replaced by a resent Invitation (step 2)  
**Flow:**

1. System states that the Invitation is no longer valid and that the Supervisor or Platform Host who invited the Staff User can resend it (UC-043); for the Invitation of a Platform Bootstrap, that the Deployment Operator can start the Platform Bootstrap again (UC-000 A3).
2. Use case ends.

### A4: Identity Not Confirmed

**Trigger:** Identity Provider does not confirm the identity or the Staff User stops (step 4)  
**Flow:**

1. System keeps the Invitation unused.
2. Use case continues at step 3.
### A5: Disabled User Account

**Trigger:** The User Account of the Invitation is disabled (step 2)  
**Flow:**

1. System refuses the Invitation, keeps it unused and the User Account disabled, and states that a Platform Host decides whether the User Account is restored (UC-014).
2. Use case ends.

## Postconditions

### Success Postconditions

- The User Account is active and has at least one sign-in method.
- Every Pending Assignment of the User Account is an active role.
- The Invitation is used and cannot be used again.

### Failure Postconditions

- No role is activated without an active User Account.
- An unused Invitation stays unused.

## Business Rules

### BR-001: Invitation Validity

An Invitation can be used once, and only before its expiry moment, 14 days after its hand-over moment (UC-009 BR-003, BR-004): at the expiry moment and later it is refused. Resending it (UC-043) makes the earlier link invalid.

### BR-002: Second Factor For Passwords

A password sign-in method may be completed without a Second Factor; System recommends one and reminds the Staff User of it at every password sign-in (UC-011 BR-009). Completing the Invitation of a Platform Bootstrap (UC-000) with a password requires a Second Factor, so that the User Account of a Platform Host always has one (NFR-013).

### BR-003: Pending Assignments Claimed On Completion

Completing the Invitation turns every Pending Assignment of the email address into an active role, also one promoted to Primary Supervisor while the User Account was invited (UC-004 A7). A User Account that is already active claims no Primary Supervisor appointment here: it receives the role at once (UC-004 A8).
