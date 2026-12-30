# Use Case: Reset Password

## Overview

**Use Case ID:** UC-012  
**Use Case Name:** Reset Password  
**Primary Actor:** Staff User  
**Secondary Actors:** Email Service, Leaked Password Service  
**Goal:** Regain password sign-in after forgetting the password.  
**Trigger:** Staff User reports that they forgot their password.  
**Status:** Draft  

**Requirements:** [FR-023, NFR-008, NFR-012, NFR-021, NFR-026](../requirements.md)

## Preconditions

_None — the function is available before sign-in._

## Main Success Scenario

1. Staff User asks to reset the password while signing in.
2. System asks for the email address of the User Account.
3. Staff User enters the email address.
4. System states that a reset link has been sent if an active User Account with password sign-in uses that address, and Email Service delivers a single-use reset link to it.
5. Staff User opens the reset link.
6. System checks that the link is valid and unused.
7. Staff User enters a new password.
8. System checks that the new password meets the password rule of UC-048 BR-004, stores it securely, marks the link as used, records the change in the Security Audit Log and confirms it.

## Alternative Flows

### A1: No Matching User Account

**Trigger:** No active User Account with password sign-in uses the email address (step 4)  
**Flow:**

1. System shows the same statement as in step 4 and sends no email.
2. Use case ends.

### A2: Link Expired Or Used

**Trigger:** The reset link is older than 60 minutes or already used (step 6)  
**Flow:**

1. System states that the link is no longer valid and offers to request a new one.
2. Use case ends.

### A3: New Password Refused

**Trigger:** The new password does not meet the password rule of UC-048 BR-004 (step 8)  
**Flow:**

1. System changes nothing, keeps the link unused, and marks the new password with the reason.
2. Use case continues at step 7.

## Postconditions

### Success Postconditions

- The User Account has the new password; the old password no longer grants access.
- The Second Factor of the User Account, when it has one, is unchanged and still required.
- The reset link cannot be used again.

### Failure Postconditions

- The old password remains the valid password.
- The Staff User learns nothing about whether a User Account uses the entered email address.

## Business Rules

### BR-001: Reset Link Validity

A reset link can be used once, within 60 minutes of being sent.

### BR-002: Same Statement

The statement of step 4 is identical whether or not a matching User Account exists.
