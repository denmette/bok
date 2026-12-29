# Use Case: Complete User Account

## Overview

**Use Case ID:** UC-010  
**Use Case Name:** Complete User Account  
**Primary Actor:** Staff User  
**Secondary Actors:** Identity Provider  
**Goal:** Turn an Invitation into an active User Account with a sign-in method, and get the access the Invitation grants.  
**Trigger:** Staff User receives an Invitation and decides to accept it.  
**Status:** Draft  

**Requirements:** [FR-019, FR-020, FR-021, FR-022, FR-035, FR-119, FR-120, NFR-012, NFR-013, NFR-021, C-012, C-024](../requirements.md)

## Preconditions

- An Invitation was sent to the Staff User (UC-000, UC-004, UC-008, UC-009, UC-014 or UC-043).

## Main Success Scenario

1. Staff User opens the link of the Invitation.
2. System checks that the Invitation is valid, unused and not replaced by a newer Invitation, and that the User Account is not disabled, shows the name and email address of the User Account, and offers the sign-in methods: Identity Provider, Passkey, or password.
3. Staff User chooses to sign in through an Identity Provider.
4. Identity Provider confirms the identity of the Staff User.
5. System checks again that the Invitation is valid, unused and not replaced by a newer Invitation (BR-001), then links the identity to the User Account, sets the User Account to active, sets the moment its Invitation was completed (completed_at, as the state table of the entity model names it) and marks the Invitation as used.
6. System activates every Pending Assignment of the email address of the User Account (BR-003), where a Pending Assignment as Primary Supervisor replaces the current Primary Supervisor of that Activity with the remaining access chosen at the appointment (UC-004 BR-003) and closes the open notification group that the Activity has no Primary Supervisor as Completed Elsewhere (UC-040 BR-008), grants the Platform Host role when the User Account is the one of a started Platform Bootstrap and completes that Platform Bootstrap (UC-000 BR-003), and records in the Security Audit Log the sign-in, every activated role, for a replaced Primary Supervisor the role change to Member or the removal of their access (Access Removed), as UC-011 step 6 does, and the completion of a Platform Bootstrap (NFR-021).
7. System treats the completion as a successful sign-in, as UC-011 step 6 does: it sets the moment of the last sign-in of the User Account, sets the count of failed password sign-ins for the email address of the User Account back to zero (UC-011 BR-002), and records the device or browser as known (UC-011 BR-006).
8. System signs the Staff User in and shows the dashboard of the Selected Activity (UC-011 BR-004); with no Activity, System shows what UC-011 A6 shows, and with several Activities to choose from, System asks for the choice as in UC-011 A9.

## Alternative Flows

### A1: Passkey

**Trigger:** Staff User chooses a Passkey (step 3)  
**Flow:**

1. Staff User registers a Passkey on the device.
2. Use case continues at step 5.

### A2: Password

**Trigger:** Staff User chooses a password (step 3)  
**Flow:**

1. Staff User chooses a password that meets the password rule of UC-048 BR-004; System marks a password that does not with the reason and lets the Staff User choose again. System then offers to set up a Second Factor as in UC-046 steps 1 to 4 and A1, except that "Later" is not offered during a Platform Bootstrap, with the setup stored and recorded as in UC-046 step 5, recommended for every User Account and required when completing the Invitation of a Platform Bootstrap (BR-002).
2. Staff User sets up the Second Factor, or, except for a Platform Bootstrap, chooses "Later".
3. System stores the password securely, with the Second Factor when one was set up.
4. Use case continues at step 5.

### A3: Invitation No Longer Valid

**Trigger:** The expiry moment of the Invitation has been reached, the Invitation is already used, or replaced by a newer Invitation, and the User Account is not disabled (A5) (step 2), or the Invitation is no longer valid when System checks it again (step 5)  
**Flow:**

1. System links nothing, keeps no sign-in method chosen in A1 or A2, keeps the Invitation unused and the User Account in status invited, and activates no role.
2. System states that the Invitation is no longer valid and that the Supervisor or Platform Host who invited the Staff User can resend it (UC-043); for an Invitation of a Platform Bootstrap that reached its expiry moment unused, System states instead that the Deployment Operator can start the Platform Bootstrap again (UC-000 A3).
3. Use case ends.

### A4: Identity Not Confirmed

**Trigger:** Identity Provider does not confirm the identity or the Staff User stops (step 4), or the Staff User does not complete the registration of the Passkey (A1)  
**Flow:**

1. System keeps the Invitation unused and activates no role.
2. Use case continues at step 3.

### A5: Disabled User Account

**Trigger:** The User Account of the Invitation is disabled (step 2)  
**Flow:**

1. System refuses the Invitation, keeps it unused and the User Account disabled, and states that a Platform Host decides whether the User Account is restored (UC-014).
2. Use case ends.

### A6: Unknown Invitation Link

**Trigger:** The link matches no Invitation, for example because the invited User Account was erased (UC-041) (step 2)  
**Flow:**

1. System shows no name or email address and states, as in A3, that the Invitation is no longer valid and that the Supervisor or Platform Host who invited the Staff User can resend it (UC-043).
2. Use case ends.

### A7: Identity Already Linked

**Trigger:** The identity that the Identity Provider confirmed is already linked to another User Account (step 5)  
**Flow:**

1. System links nothing, keeps the Invitation unused and the User Account in status invited, activates no role, and states that this identity is already linked to another User Account and that the Staff User can choose another sign-in method.
2. Use case continues at step 3.

## Postconditions

### Success Postconditions

- The User Account is active and has at least one sign-in method.
- Every Pending Assignment of the User Account is an active role.
- The Invitation is used and cannot be used again.
- For the User Account of a started Platform Bootstrap, the Platform Host role is granted and the Platform Bootstrap completed (UC-000 BR-003).
- The sign-in, the role changes and the completion of a Platform Bootstrap are recorded in the Security Audit Log.
- The Staff User is signed in, the moment of the last sign-in of the User Account is set, the count of failed password sign-ins for its email address is zero, and the device or browser is known (UC-011 BR-006).

### Failure Postconditions

- No role is activated without an active User Account.
- An unused Invitation stays unused.
- No identity of an Identity Provider is linked to more than one User Account.

## Business Rules

### BR-001: Invitation Validity

An Invitation can be used once, and only before its expiry moment, 14 days after its hand-over moment (UC-009 BR-003, BR-004): at the expiry moment and later it is refused. Every new Invitation for the User Account (UC-000 A3, UC-004, UC-008, UC-014, UC-043) makes the links of the earlier ones invalid.

### BR-002: Second Factor For Passwords

A password sign-in method may be completed without a Second Factor; System recommends one and reminds the Staff User of it at every password sign-in (UC-011 BR-009). Completing the Invitation of a Platform Bootstrap (UC-000) with a password requires a Second Factor, so that the User Account of a Platform Host always has one (NFR-013).

### BR-003: Pending Assignments Claimed On Completion

Completing the Invitation turns every Pending Assignment of the email address into an active role, also one promoted to Primary Supervisor while the User Account was invited (UC-004 A7). A User Account that is already active claims no Primary Supervisor appointment here: it receives the role at once (UC-004 A8).
