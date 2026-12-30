# Use Case: Sign In With Identity Provider

## Overview

**Use Case ID:** UC-050  
**Use Case Name:** Sign In With Identity Provider  
**Primary Actor:** Staff User  
**Secondary Actors:** Identity Provider, Email Service  
**Goal:** Sign in to the operational application, or complete an Invitation, through an Identity Provider, and link or unlink an Identity Provider in "Mijn account".  
**Trigger:** Staff User chooses to sign in through an Identity Provider, on the sign-in screen (UC-011 step 2) or on the screen of an Invitation (UC-010 step 2), or chooses to link or unlink an Identity Provider in "Mijn account" (UC-048 step 3).  
**Status:** Draft  

**Requirements:** [FR-019, FR-020, FR-024, FR-035, FR-119, FR-124, FR-126, NFR-008, NFR-009, NFR-021, C-012](../requirements.md)

## Preconditions

- The platform offers sign-in through Identity Providers.

## Main Success Scenario

1. Staff User chooses to sign in through an Identity Provider, which System offers next to Passkey and password on the sign-in screen (UC-011 step 2) and on the screen of an Invitation (UC-010 step 2) once this use case is built.
2. Identity Provider confirms the identity of the Staff User.
3. System checks that a User Account is linked to the identity and that it is active.
4. System treats the sign-in as a successful sign-in with every effect of UC-011 step 6, nothing left out (among them the Pending Assignments, the Security Audit Log entries of NFR-021 and the count of failed password sign-ins); for a device or browser that is not known, System sends the sign-in notification through the Email Service as in UC-011 A5 and A10.
5. System signs the Staff User in and shows the dashboard of the Selected Activity (UC-011 BR-004), as UC-011 step 7 does, or what UC-011 A6 or A9 shows; System shows no reminder of UC-011 BR-009 (BR-003).

## Alternative Flows

### A1: Completing An Invitation

**Trigger:** The Staff User chose the Identity Provider on the screen of an Invitation (UC-010 step 2), once the Identity Provider has confirmed the identity (step 3)  
**Flow:**

1. System checks again that the Invitation is valid, unused and not replaced by a newer Invitation (UC-010 BR-001); only then does it link the identity to the User Account (BR-001, BR-002). System then sets the User Account to active, sets the moment its Invitation was completed (completed_at, as the state table of the entity model names it) and marks the Invitation as used.
2. System activates the Pending Assignments and grants and records the roles as UC-010 step 6 does, and for the Invitation of a Platform Bootstrap as UC-000 A7 does, treats the completion as a successful sign-in as UC-010 step 7 does, and signs the Staff User in as UC-010 step 8 does.
3. Use case ends.

### A2: Identity Not Confirmed

**Trigger:** Identity Provider does not confirm the identity or the Staff User stops (step 2)  
**Flow:**

1. System shows the message "Aanmelden is niet voltooid. Kies een manier om aan te melden." of UC-011 A8 and records nothing; the attempt does not count toward the block (BR-003). For an Invitation, System also stores nothing, keeps the Invitation unused and activates no role, as UC-010 A4 does.
2. Use case ends; the Staff User is back at the choice of a sign-in method of UC-011 step 2, or of UC-010 step 2 for an Invitation.

### A3: User Account Not Active

**Trigger:** On the sign-in screen, the User Account linked to the identity is not active, or no User Account is linked to the identity (step 3)  
**Flow:**

1. System refuses the sign-in with the message "Aanmelden mislukt. Controleer je gegevens en probeer opnieuw." (BR-003) and records the Failed Sign-in in the Security Audit Log.
2. Use case ends.

### A4: Invitation No Longer Valid

**Trigger:** The Invitation is no longer valid when System checks it again in A1 step 1 (step 3)  
**Flow:**

1. System stores nothing (BR-001): it links no identity, records nothing in the Security Audit Log, keeps the Invitation unused and the User Account in status invited, and activates no role.
2. System shows the message of UC-010 A3, or for an expired Invitation of a Platform Bootstrap the message of UC-000 A8.
3. Use case ends.

### A5: Identity Already Linked

**Trigger:** The identity that the Identity Provider confirmed is already linked to another User Account, when completing an Invitation in A1 step 1 (step 3)  
**Flow:**

1. System links nothing, keeps the Invitation unused and the User Account in status invited, activates no role, and shows "Deze identiteit is al gekoppeld aan een ander account. Kies een andere manier om aan te melden." (BR-002)
2. Use case ends; the Staff User is back at the choice of a sign-in method of UC-010 step 2 and can complete the Invitation with a Passkey or a password.

### A6: Identity Provider Linked

**Trigger:** Staff User chooses to link an Identity Provider in "Mijn account" (UC-048 step 3), instead of signing in (step 1)  
**Flow:**

1. System asks for the recent confirmation of UC-048 BR-002 and sends the Staff User to the Identity Provider; without the confirmation, nothing changes, as in UC-048 A11.
2. The Identity Provider confirms the identity of the Staff User.
3. System links the identity to the User Account, records the event Sign-in Method Added, sends the change notification (UC-048 BR-003), and shows the account again.
4. Use case ends.

### A7: Identity Not Linkable

**Trigger:** When linking in A6, the Identity Provider does not confirm the identity, or the identity is already linked to another User Account (step 2)  
**Flow:**

1. System links nothing (BR-002) and shows why.
2. Use case ends; the Staff User is back at the account of UC-048 step 2.

### A8: Identity Provider Unlinked

**Trigger:** Staff User chooses to unlink an Identity Provider in "Mijn account" (UC-048 step 3), instead of signing in (step 1)  
**Flow:**

1. System refuses to remove the last sign-in method of the User Account (BR-004); the use case then ends with the account of UC-048 step 2.
2. System asks for the recent confirmation of UC-048 BR-002, removes the sign-in method, records the event Sign-in Method Removed, sends the change notification (UC-048 BR-003), and shows the account again; without the confirmation, nothing changes, as in UC-048 A11.
3. Use case ends.

## Postconditions

### Success Postconditions

- The Staff User is signed in with the permissions of their role in the Selected Activity, or as after UC-011 A6 or A9.
- The sign-in is recorded in the Security Audit Log.
- After A1, the identity is linked to the User Account, the User Account is active, the Invitation is used, and every Pending Assignment of the User Account is an active role.
- After A6 the identity is linked to the User Account, after A8 it is no longer linked; the change is recorded in the Security Audit Log and its change notification was handed to the Email Service.

### Failure Postconditions

- No access is granted without a confirmed identity and an active User Account.
- No identity of an Identity Provider is linked to more than one User Account.
- An unused Invitation stays unused.
- No identity is linked, and nothing is recorded in the Security Audit Log, for an Invitation that is no longer valid at A1 step 1.
- A sign-in that the Identity Provider did not confirm never counts toward a block and never changes the status of the User Account.
- No Identity Provider is linked or unlinked without the recent confirmation of UC-048 BR-002, and unlinking never removes the last sign-in method of a User Account.

## Business Rules

### BR-001: Identity Linked Only When The Invitation Is Valid

The identity of an Identity Provider is linked to the User Account only in A1 step 1, after the check again of UC-010 BR-001 passes, as UC-010 BR-004 does for a Passkey or password. When that check fails (A4), nothing is linked and nothing is recorded in the Security Audit Log.

### BR-002: One User Account Per Identity

An identity of an Identity Provider is linked to at most one User Account.

### BR-003: Identity Provider Sign-in And The Sign-in Rules

A sign-in that the Identity Provider did not confirm does not count toward the block of UC-011 BR-002. An identity without a linked User Account, or linked to a User Account that is not active, is refused with the same message as a wrong password (UC-011 BR-005), so the screen never reveals whether a User Account exists for an identity. A sign-in through an Identity Provider shows no reminder of UC-011 BR-009.

### BR-004: Identity Provider As A Sign-in Method

A linked Identity Provider is a sign-in method of the User Account. UC-048 step 2 shows every linked Identity Provider among the sign-in methods, each with the changes UC-048 BR-001 allows; it counts for UC-048 BR-001 (never locked out), so the last sign-in method of a User Account cannot be removed by unlinking it, and it confirms a change as a current sign-in method of UC-048 BR-002.
