# Use Case: Restore User Account

## Overview

**Use Case ID:** UC-014  
**Use Case Name:** Restore User Account  
**Primary Actor:** Platform Host  
**Secondary Actors:** Email Service  
**Goal:** Let a former Staff User return with their disabled User Account.  
**Trigger:** A former Staff User needs access again.  
**Status:** Draft  

**Requirements:** [FR-026, FR-114, NFR-021](../requirements.md)

## Preconditions

- Platform Host is signed in.

## Main Success Scenario

1. Platform Host searches for the disabled User Account by email address.
2. System shows the disabled User Account, the reason recorded when it was disabled (UC-013 BR-004) and its Pending Assignments.
3. Platform Host chooses to restore it.
4. System sets the User Account to active, or to invited when it was never completed, enables its stored sign-in methods and records the change in the Security Audit Log.
5. Email Service delivers an account-restored email: with the access notification that names every Activity with a Pending Assignment when there is one, otherwise only the message “Your account has been restored. Your previous roles and Activity access have not been restored automatically. Contact the Platform Host if you need access again.”; a User Account that was never completed receives its Invitation instead (BR-002).
6. System states that the former Platform Host role and activity roles are not restored, and that activity roles are granted again through UC-004, UC-008 or UC-019.

## Alternative Flows

### A1: No Disabled User Account Found

**Trigger:** No disabled User Account uses the email address (step 2)  
**Flow:**

1. System states that no disabled User Account was found and offers to create a new one (UC-009).
2. Use case ends.

## Postconditions

### Success Postconditions

- The User Account is active with its stored sign-in methods working again, or invited when it was never completed, and neither its former Platform Host role nor its former activity roles are restored.
- The person received the account-restored email, with the access notification for every Pending Assignment or the plain restore message when there is none, or the Invitation when the User Account was never completed.
- No message claims that any Activity or Platform Host access was restored unless a new role was explicitly granted.

### Failure Postconditions

- The User Account stays disabled.

## Business Rules

### BR-001: Roles Are Not Restored

Restoring a User Account restores sign-in only; the Platform Host role is not restored, and roles and access in activities are granted again explicitly by the Platform Host (UC-004), the Primary Supervisor (UC-019) or a Supervisor (UC-008). Pending Assignments recorded while the User Account was disabled are claimed at the next sign-in (UC-011 BR-003), or, for a User Account restored as invited, when it completes the Invitation (UC-010).

### BR-002: Message On Restore

Restoring always sends an account-restored email. It contains the message held back while the User Account was disabled: the access notification for its Pending Assignments, or an Invitation when the User Account was never completed. Without a Pending Assignment it states only “Your account has been restored. Your previous roles and Activity access have not been restored automatically. Contact the Platform Host if you need access again.” No message says that Activity or Platform Host access was restored unless a new role was explicitly granted.
