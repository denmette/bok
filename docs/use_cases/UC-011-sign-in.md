# Use Case: Sign In

## Overview

**Use Case ID:** UC-011  
**Use Case Name:** Sign In  
**Primary Actor:** Staff User  
**Secondary Actors:** Identity Provider, Email Service, Platform Host  
**Goal:** Get access to the operational application with one's own User Account.  
**Trigger:** Staff User asks to sign in to the operational application.  
**Status:** Draft  

**Requirements:** [FR-020, FR-021, FR-022, FR-024, FR-035, NFR-013, NFR-014, NFR-021](../requirements.md)

## Preconditions

- The Staff User has completed a User Account (UC-010).

## Main Success Scenario

1. Staff User opens the operational application.
2. System offers the sign-in methods: Identity Provider, Passkey, or password with a second factor.
3. Staff User chooses to sign in through an Identity Provider.
4. Identity Provider confirms the identity of the Staff User.
5. System checks that the User Account linked to the identity is active.
6. System activates every Pending Assignment linked to the email address of the User Account, where a Pending Assignment as Primary Supervisor replaces the current Primary Supervisor of that Activity with the remaining access chosen at the appointment (UC-004 BR-003) and closes the open notification group that the Activity has no Primary Supervisor as Completed Elsewhere (UC-040 BR-008), and records the sign-in and any activated role in the Security Audit Log.
7. System signs the Staff User in and shows the dashboard of the Selected Activity.

## Alternative Flows

### A1: Passkey

**Trigger:** Staff User chooses a Passkey (step 3)  
**Flow:**

1. Staff User confirms the Passkey on the device.
2. Use case continues at step 5.

### A2: Password With Second Factor

**Trigger:** Staff User chooses password sign-in (step 3)  
**Flow:**

1. Staff User enters email address and password, then the second factor.
2. System verifies the password and the second factor.
3. Use case continues at step 5.

### A3: Wrong Password Or Second Factor

**Trigger:** The password or the second factor entered for password sign-in is wrong (step 3)  
**Flow:**

1. System refuses the sign-in without saying which part was wrong and records the failed attempt in the Security Audit Log.
2. After repeated failed attempts for the User Account, System temporarily blocks further attempts and reports the repeated failures to every Platform Host as an acknowledgement-only Platform-Level Notification and an email (FR-100, NFR-014), because the block ends by itself and disabling stays a separate decision (UC-013).
3. Use case continues at step 2.

### A4: User Account Not Active

**Trigger:** The User Account is disabled or no User Account is linked to the identity (step 5)  
**Flow:**

1. System refuses the sign-in and records the attempt in the Security Audit Log.
2. Use case ends.

### A5: New Device

**Trigger:** The Staff User signs in from a device or browser not used before with this User Account (step 6)  
**Flow:**

1. Email Service delivers a sign-in notification to the email address of the User Account, naming the time and the device.
2. Use case continues at step 7.

### A6: No Activity Assigned

**Trigger:** The User Account has no role in any Activity that is not Anonymised (step 7)  
**Flow:**

1. System signs the Staff User in and states that no Activity is assigned yet; the Staff User sees the account-wide Notification Centre (UC-040 BR-003), and a Platform Host also sees the platform functions.
2. Use case ends.

## Postconditions

### Success Postconditions

- The Staff User is signed in with the permissions of their role in the Selected Activity, or, after A6, without a Selected Activity and with the account-wide Notification Centre.
- Every Pending Assignment for the email address of the User Account is an active role.
- The sign-in is recorded in the Security Audit Log.

### Failure Postconditions

- No access is granted without a confirmed identity and an active User Account.
- Every failed sign-in attempt is recorded in the Security Audit Log.

## Business Rules

### BR-001: Second Factor For Passwords

Password sign-in always requires the second factor (UC-010 BR-002).

### BR-002: Brute-Force Protection

Repeated failed password sign-ins for one User Account lead to rate limiting and a temporary block, and are monitored and reported to the Platform Host. Repeated failed or suspicious sign-ins never disable the User Account; only a Platform Host can disable it, with a reason (UC-013 BR-004).

### BR-003: Claiming Pending Assignments

At every successful sign-in, each Pending Assignment linked to the email address of the User Account (UC-008 BR-003) becomes an active role; a Pending Assignment withdrawn when the User Account was disabled no longer exists and grants nothing (UC-013 BR-005). A Primary Supervisor appointment of an active User Account does not wait for the sign-in: it replaces the Pending Assignment at once (UC-004 A8).

### BR-004: Selected Activity After Sign-in

After sign-in, the Selected Activity is the Activity the Staff User selected last, when the Staff User still has a role in it and it is not Anonymised. Otherwise it is the only such Activity; when there are several, System asks the Staff User to choose one (UC-016).
