# Use Case: Advance Activity Status

## Overview

**Use Case ID:** UC-006  
**Use Case Name:** Advance Activity Status  
**Primary Actor:** Scheduler  
**Goal:** Keep the status of every Activity in line with its planned dates, without a manual step.  
**Trigger:** A new calendar day starts in the time zone of an Activity.  
**Status:** Draft  

**Requirements:** [FR-015, FR-083, C-022](../requirements.md)  
**Layers:** Service

## Preconditions

- Every Activity has a planned start date, a planned end date and a time zone.

## Main Success Scenario

1. Scheduler starts the daily status run.
2. System sets every Activity in status Preparation whose planned start date is today or earlier and whose Primary Supervisor assignment is complete to status Active.
3. System sets every Activity in status Active whose planned end date lies before today to status Completed.
4. System rejects every Approval Request still waiting for decision in an Activity that became Completed and releases its Reservation.
5. System adds a notification with the reason "Activity ended" to the Notification Centre of the Member who created each rejected Approval Request.

## Alternative Flows

### A1: No Primary Supervisor At The Start Date

**Trigger:** An Activity reaches its planned start date without a complete Primary Supervisor assignment (step 2)  
**Flow:**

1. System keeps the Activity in status Preparation and adds an action-required notification to the Notification Centre of every Platform Host.
2. Use case continues at step 3.

## Postconditions

### Success Postconditions

- Every Activity with a Primary Supervisor whose planned start date has come is Active.
- Every Activity whose planned end date has passed is Completed.
- No Approval Request of a Completed Activity is waiting for decision, and none of its Reservations remain.

### Failure Postconditions

- No Activity in status Cancelled, Interrupted or Anonymised changes status.
- No Activity moves back to an earlier status.

## Business Rules

### BR-001: Day Boundary

Dates are compared in the time zone of the Activity, which is Europe/Brussels unless another time zone is configured for the Activity; a day starts at 00:00.

### BR-002: End Of The Activity

An Activity is Completed from the first day after its planned end date.

### BR-003: Activity End Rejects Open Requests

When an Activity becomes Completed, every Approval Request still waiting for decision is rejected and its Reservation released.
