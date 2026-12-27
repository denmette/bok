# Use Case: Keep User Account

## Overview

**Use Case ID:** UC-017  
**Use Case Name:** Keep User Account  
**Primary Actor:** Staff User  
**Goal:** Keep one's User Account after a year without sign-in, so that it is not disabled.  
**Trigger:** Staff User opens the confirmation link of an inactivity email.  
**Status:** Obsolete  

**Requirements:** [FR-031, C-018](../requirements.md)

## Preconditions

- System sent an inactivity email to the Staff User (UC-018).

## Main Success Scenario

1. Staff User opens the confirmation link of the inactivity email.
2. System shows the User Account and asks whether to keep it.
3. Staff User confirms to keep the User Account.
4. System records the confirmation, restarts the one-year inactivity period and cancels the pending disabling.

## Alternative Flows

### A1: User Account Already Disabled

**Trigger:** The 30 days after the inactivity email have passed and the User Account is disabled (step 2)  
**Flow:**

1. System states that the User Account is disabled and that a Platform Host can restore it (UC-014).
2. Use case ends.

## Postconditions

### Success Postconditions

- The User Account stays active and its one-year inactivity period starts again.

### Failure Postconditions

- The User Account keeps its status.

## Business Rules

### BR-001: What Restarts The Period

Both a confirmation through the link and a successful sign-in (UC-011) restart the one-year inactivity period.
