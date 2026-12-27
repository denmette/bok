# Use Case: Extend Retention Period

## Overview

**Use Case ID:** UC-038  
**Use Case Name:** Extend Retention Period  
**Primary Actor:** Supervisor  
**Secondary Actors:** Email Service, Platform Host  
**Goal:** Postpone the Anonymisation of the Activity by 7 days, so that closing tasks can be finished.  
**Trigger:** Supervisor needs more time to finish the closing tasks of the Activity.  
**Status:** Draft  

**Requirements:** [FR-091, FR-093, FR-094, C-017](../requirements.md)

## Preconditions

- Supervisor is signed in and the Selected Activity is in status Active, Completed, Cancelled or Interrupted.

## Main Success Scenario

1. Supervisor chooses to extend the Retention Period.
2. System shows the current Anonymisation date and the number of Extensions used.
3. Supervisor confirms the Extension.
4. System checks that fewer than 2 Extensions were used and that the Anonymisation date has not passed.
5. System moves the Anonymisation date 7 days later and records the Supervisor and the time.
6. System adds a confirmation with the new Anonymisation date to the Notification Centre of the Supervisor, and Email Service delivers it by email.
7. System adds a notification about the Extension to the Notification Centre of every Platform Host.

## Alternative Flows

### A1: No Extension Left

**Trigger:** 2 Extensions were already used (step 4)  
**Flow:**

1. System refuses the Extension and shows the final Anonymisation date.
2. Use case ends.

### A2: Not Confirmed

**Trigger:** Supervisor does not confirm (step 3)  
**Flow:**

1. System keeps the Anonymisation date.
2. Use case ends.

## Postconditions

### Success Postconditions

- The Anonymisation date is 7 days later and the Extension is recorded with Supervisor and time.
- The Supervisor and every Platform Host are informed.

### Failure Postconditions

- The Anonymisation date never lies more than 28 days after the planned end date, cancellation date or interruption date.

## Business Rules

### BR-001: Two Extensions Of 7 Days

An Activity can be extended at most twice, by 7 days each time, before its Anonymisation date.
