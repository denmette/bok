# Use Case: Complete User Account

## Overview

**Use Case ID:** UC-010  
**Use Case Name:** Complete User Account  
**Primary Actor:** Staff User  
**Secondary Actors:** Identity Provider  
**Goal:** Turn an Invitation into an active User Account with a sign-in method, and get the access the Invitation grants.  
**Trigger:** Staff User opens the link of an Invitation.  
**Status:** Draft  

**Requirements:** [FR-019, FR-020, FR-021, FR-022, NFR-012, NFR-013](../requirements.md)

## Preconditions

- An Invitation was sent to the Staff User (UC-004, UC-008 or UC-009).

## Main Success Scenario

1. Staff User opens the Invitation link.
2. System checks that the Invitation is valid and unused, shows the name and email address of the User Account, and offers the sign-in methods: Identity Provider, Passkey, or password with a second factor.
3. Staff User chooses to sign in through an Identity Provider.
4. Identity Provider confirms the identity of the Staff User.
5. System links the identity to the User Account, sets the User Account to active and marks the Invitation as used.
6. System activates every pending Primary Supervisor assignment of the User Account and every Pending Assignment linked to its email address, and signs the Staff User in.

## Alternative Flows

### A1: Passkey

**Trigger:** Staff User chooses a Passkey (step 3)  
**Flow:**

1. Staff User registers a Passkey on the device.
2. Use case continues at step 5.

### A2: Password With Second Factor

**Trigger:** Staff User chooses a password (step 3)  
**Flow:**

1. Staff User chooses a password and sets up a second factor.
2. System stores the password securely and confirms the second factor.
3. Use case continues at step 5.

### A3: Invitation Expired Or Used

**Trigger:** The Invitation is older than 14 days or already used (step 2)  
**Flow:**

1. System states that the Invitation is no longer valid and that the person who invited the Staff User can send a new one.
2. Use case ends.

### A4: Identity Not Confirmed

**Trigger:** Identity Provider does not confirm the identity or the Staff User stops (step 4)  
**Flow:**

1. System keeps the Invitation unused.
2. Use case continues at step 3.

## Postconditions

### Success Postconditions

- The User Account is active and has at least one sign-in method.
- Every pending Primary Supervisor assignment and every Pending Assignment for the email address of the User Account is an active role.
- The Invitation is used and cannot be used again.

### Failure Postconditions

- No role is activated without an active User Account.
- An unused Invitation stays unused.

## Business Rules

### BR-001: Invitation Validity

An Invitation can be used once, within 14 days of being sent.

### BR-002: Second Factor For Passwords

A User Account with password sign-in always has a second factor; a password alone never grants access.
