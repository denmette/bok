# Use Case: Complete User Account

## Overview

**Use Case ID:** UC-010  
**Use Case Name:** Complete User Account  
**Primary Actor:** Staff User  
**Secondary Actors:** Leaked Password Service  
**Goal:** Turn an Invitation into an active User Account with a sign-in method, and get the access the Invitation grants.  
**Trigger:** Staff User receives an Invitation and decides to accept it.  
**Status:** Implemented  

**Requirements:** [FR-019, FR-021, FR-022, FR-035, FR-119, FR-120, FR-126, FR-127, NFR-008, NFR-012, NFR-013, NFR-021, NFR-026, C-012, C-024](../requirements.md)

## Preconditions

- An Invitation was sent to the Staff User (UC-000, UC-004, UC-008, UC-009, UC-014 or UC-043).

## Main Success Scenario

1. Staff User opens the link of the Invitation.
2. System checks that the Invitation is valid, unused and not replaced by a newer Invitation, and that the User Account is not disabled, shows the name and email address of the User Account, and offers the sign-in methods Passkey and password; the choice of an Identity Provider is offered here when UC-050 is built, which describes it.
3. Staff User chooses a Passkey.
4. Staff User registers a Passkey on the device and keeps or changes its suggested name, which System checks as UC-048 BR-007 says: an invalid name is marked with its message and the Staff User corrects it, with the Passkey still kept aside; System keeps the Passkey with its name aside and stores nothing yet (BR-004).
5. System checks again that the Invitation is valid, unused and not replaced by a newer Invitation (BR-001); only then does it store the chosen sign-in method (BR-004): it stores the Passkey registered in step 4, or stores the password chosen in A2 securely (NFR-012) together with the secret of the Second Factor when one was set up and its Recovery Codes (UC-046 BR-004), and for that secret records the event Second Factor Set Up in the Security Audit Log, as UC-046 step 5 does (NFR-021). System then sets the User Account to active, sets the moment its Invitation was completed (completed_at, as the state table of the entity model names it) and marks the Invitation as used.
6. System activates every Pending Assignment of the email address of the User Account (BR-003), where a Pending Assignment as Primary Supervisor replaces the current Primary Supervisor of that Activity with the remaining access chosen at the appointment (UC-004 BR-003) and closes the open notification group that the Activity has no Primary Supervisor as Completed Elsewhere (UC-040 BR-008), lets the Platform Host role granted to the User Account while it was invited take effect (UC-049 BR-001) and adds to its Notification Centre a copy of every open Platform-Level Notification (UC-049 BR-004, UC-040 BR-007), and grants no other role, and records in the Security Audit Log the sign-in, every activated role, for a replaced Primary Supervisor the role change to Member or the removal of their access (Access Removed), as UC-011 step 6 does (NFR-021). For the Invitation of a Platform Bootstrap, UC-000 A7 and A8 describe what completing it adds and what A3 shows instead when it expired.
7. System treats the completion as a successful sign-in, as UC-011 step 6 does: it sets the moment of the last sign-in of the User Account, sets the count of failed password sign-ins for the email address of the User Account back to zero (UC-011 BR-002), records the device or browser as known (UC-011 BR-006), and, after a completion with a Passkey, sets the moment that Passkey was last used (UC-011 step 6).
8. When a Second Factor was set up in A2, System first shows the Recovery Codes stored in step 5 as UC-046 BR-004 describes, until the Staff User chooses "Ik heb mijn herstelcodes bewaard". System signs the Staff User in and shows the dashboard of the Selected Activity (UC-011 BR-004); with no Activity, System shows what UC-011 A6 shows, and with several Activities to choose from, System asks for the choice as in UC-011 A9. After "Later" in A2, System does not show the reminder of UC-011 A12 here; it comes at the next password sign-in (UC-011 BR-009), and until a Second Factor is set up the dashboard and the screen of UC-011 A6 show the message "Je hebt tweestapsverificatie nog niet ingeschakeld." of UC-011 BR-009.

## Alternative Flows

### A1: Passkey

**Trigger:** Staff User chooses a Passkey (step 3)  
**Flow:**

1. The Passkey is the main success scenario (steps 3 and 4) since the Identity Provider moved to UC-050; the id A1 is kept and this flow adds nothing.
2. Use case continues at step 4.

### A2: Password

**Trigger:** Staff User chooses a password (step 3)  
**Flow:**

1. Staff User chooses a password; System checks it against the password rule of UC-048 BR-004, which for a User Account in status invited, without a current password, means at least 12 characters and not known from a data leak, with the hint "Minstens 12 tekens." under the field. A shorter password is marked with the message "Het wachtwoord is minimaal 12 tekens.", a password known from a data leak with the message of UC-048 BR-004, and the Staff User chooses again.
2. System offers to set up a Second Factor as in UC-046 steps 1 to 4 and A1, recommended for every User Account and required when completing the Invitation of a User Account that was granted the Platform Host role (BR-002), so that "Later" is not offered for it; the Invitation of a Platform Bootstrap requires it too (UC-000 BR-003).
3. Staff User sets up the Second Factor, or, except where a Second Factor is required (step 2), chooses "Later", which forgets the secret as in UC-046 A2.
4. System keeps the password, and the secret of the Second Factor when one was set up, aside and stores nothing yet (BR-004); of UC-046 step 5, storing the secret, making its Recovery Codes and recording Second Factor Set Up happen in step 5, showing the Recovery Codes happens in step 8, and its confirmation message and return are not shown.
5. Use case continues at step 5.

### A3: Invitation No Longer Valid

**Trigger:** The expiry moment of the Invitation has been reached, the Invitation is already used, or replaced by a newer Invitation, and the User Account is not disabled (A5) (step 2), or the Invitation is no longer valid when System checks it again (step 5)  
**Flow:**

1. System stores nothing (BR-004): it discards the Passkey, password and Second Factor kept aside in step 4 or A2, records nothing in the Security Audit Log, leaves the Invitation and the User Account as they were (an unused Invitation stays unused, an invited User Account stays invited), and activates no role.
2. System shows "Deze uitnodiging is niet meer geldig. Vraag wie je uitnodigde om je een nieuwe uitnodiging te sturen.", as the Supervisor or Platform Host who invited the Staff User can resend it (UC-043).
3. Use case ends.

### A4: Identity Not Confirmed

**Trigger:** The Staff User does not complete the registration of the Passkey (step 4)  
**Flow:**

1. System shows the message "Aanmelden is niet voltooid. Kies een manier om aan te melden." of UC-011 A8, stores nothing, keeps the Invitation unused and activates no role.
2. Use case continues at step 3.

### A5: Disabled User Account

**Trigger:** The User Account of the Invitation is disabled (step 2)  
**Flow:**

1. System refuses the Invitation, keeps it unused and the User Account disabled, and shows "Dit account is uitgeschakeld. Een Platform Host beslist of het account hersteld wordt." (UC-014).
2. Use case ends.

### A6: Unknown Invitation Link

**Trigger:** The link matches no Invitation, for example because the invited User Account was erased (UC-041) (step 2)  
**Flow:**

1. System shows no name or email address and shows the message of A3, "Deze uitnodiging is niet meer geldig. Vraag wie je uitnodigde om je een nieuwe uitnodiging te sturen." (UC-043).
2. Use case ends.

## Postconditions

### Success Postconditions

- The User Account is active and has at least one sign-in method.
- Every Pending Assignment of the User Account is an active role.
- The Invitation is used and cannot be used again.
- A Platform Host role granted while the User Account was invited is in effect (UC-049 BR-001), with a copy of every open Platform-Level Notification (UC-049 BR-004).
- The sign-in and the role changes are recorded in the Security Audit Log.
- The Staff User is signed in, the moment of the last sign-in of the User Account is set, the count of failed password sign-ins for its email address is zero, and the device or browser is known (UC-011 BR-006).

### Failure Postconditions

- No role is activated without an active User Account.
- An unused Invitation stays unused.
- No Passkey, password or Second Factor is stored, and nothing is recorded in the Security Audit Log, for an Invitation that is no longer valid at step 5.

## Business Rules

### BR-001: Invitation Validity

An Invitation can be used once, and only before its expiry moment, 14 days after its hand-over moment (UC-009 BR-003, BR-004): at the expiry moment and later it is refused. Every new Invitation for the User Account (UC-000 A3, UC-004, UC-008, UC-014, UC-043) makes the links of the earlier ones invalid.

### BR-002: Second Factor For Passwords

A password sign-in method may be completed without a Second Factor; System recommends one and reminds the Staff User of it at every password sign-in (UC-011 BR-009). Completing with a password the Invitation of a User Account that was granted the Platform Host role while invited (UC-049 BR-002) requires a Second Factor, so that the User Account of a Platform Host always has one (NFR-013).

### BR-003: Pending Assignments Claimed On Completion

Completing the Invitation turns every Pending Assignment of the email address into an active role, also one promoted to Primary Supervisor while the User Account was invited (UC-004 A7). A User Account that is already active claims no Primary Supervisor appointment here: it receives the role at once (UC-004 A8).

### BR-004: Nothing Stored Before The Invitation Is Valid

A Passkey, password or Second Factor chosen in step 4 or A2 is kept aside and stored only in step 5, after the check again of BR-001 passes. When that check fails (A3), nothing is stored and nothing is recorded in the Security Audit Log.
