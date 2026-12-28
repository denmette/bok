# Use Case: Create User Account

## Overview

**Use Case ID:** UC-009  
**Use Case Name:** Create User Account  
**Primary Actor:** Platform Host  
**Secondary Actors:** Email Service  
**Goal:** Create a User Account for a new Staff User and invite them to complete it.  
**Trigger:** Platform Host decides that a new person needs access to the platform.  
**Status:** Approved  

**Requirements:** [FR-018, FR-099, NFR-021](../requirements.md)

## Preconditions

- Platform Host is signed in.

## Main Success Scenario

1. Platform Host chooses to create a User Account.
2. System asks for the name and email address of the person.
3. Platform Host enters the name and email address and confirms.
4. System checks that no User Account has that email address.
5. System creates the User Account in status invited and records the creation in the Security Audit Log.
6. Email Service delivers an Invitation to the email address.

## Alternative Flows

### A1: Email Address Already Used

**Trigger:** A User Account with that email address exists (step 4)  
**Flow:**

1. System shows the existing User Account and its status, and offers to resend the Invitation of an invited User Account (UC-043) or to restore a disabled one (UC-014).
2. Use case ends.

### A2: Invalid Email Address

**Trigger:** The entered email address is not a valid email address (step 3)  
**Flow:**

1. System refuses the entry and marks the email address.
2. Use case continues at step 3.

## Postconditions

### Success Postconditions

- A User Account in status invited exists for the email address.
- An Invitation was sent to the email address.

### Failure Postconditions

- No second User Account exists for the same email address.

## Business Rules

### BR-001: Unique Email Address

Each email address belongs to at most one User Account, ignoring upper and lower case. No use case creates a second User Account for an address in use.
