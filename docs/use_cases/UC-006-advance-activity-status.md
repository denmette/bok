# Use Case: Advance Activity Status

## Overview

**Use Case ID:** UC-006  
**Use Case Name:** Advance Activity Status  
**Primary Actor:** Scheduler  
**Secondary Actors:** Platform Host  
**Goal:** Keep the status of every Activity in line with its planned dates, without a manual step.  
**Trigger:** A new calendar day starts in the time zone of an Activity.  
**Status:** Draft  

**Requirements:** [FR-015, FR-083, FR-115, FR-117, C-017, C-022](../requirements.md)  
**Layers:** Service

## Preconditions

- Every Activity has a planned start date, a planned end date and a time zone.

## Main Success Scenario

1. Scheduler starts the daily status run for every Activity whose calendar day has just started in its own time zone (C-022).
2. System sets every Activity in status Preparation whose planned start date is today or earlier, whose planned end date is today or later and whose Primary Supervisor assignment is complete to status Active, and sets its Anonymisation date to 14 days after its planned end date (UC-037 BR-001).
3. System sets every Activity in status Active whose planned end date lies before today to status Completed.
4. System rejects every Approval Request still waiting for decision in an Activity that became Completed and releases its Reservation.
5. System adds a notification with the reason "Activity ended" to the Notification Centre of the Member who created each rejected Approval Request, and marks the related Supervisor notifications as handled.

## Alternative Flows

### A1: No Primary Supervisor At The Start Date

**Trigger:** An Activity reaches its planned start date without a complete Primary Supervisor assignment (step 2)  
**Flow:**

1. System keeps the Activity in status Preparation until its planned end date and, on the first run that finds the Activity without a Primary Supervisor, adds an action-required notification to the Notification Centre of every Platform Host as a Platform-Level Notification; later runs add no new notification while the condition lasts; the notification group is closed only when the Primary Supervisor role is actually assigned (UC-040 BR-008).
2. Use case continues at step 3.

### A2: Planned End Date Passed Without Becoming Active

**Trigger:** An Activity still in status Preparation has a planned end date that lies before today (step 2)  
**Flow:**

1. System sets the Activity to status Cancelled, records that it was cancelled automatically because it never became Active, and sets its Anonymisation date to 14 days after the planned end date.
2. System closes the open notification group that the Activity has no Primary Supervisor as Not Applicable (UC-040 BR-008), and adds a notification to the Notification Centre of every Platform Host, as a Platform-Level Notification, and of the Primary Supervisor, when there is one.
3. Use case continues at step 3.

## Postconditions

### Success Postconditions

- Every Activity with a Primary Supervisor whose planned start date has come is Active.
- Every Active Activity whose planned end date has passed is Completed and keeps its Primary Supervisor.
- Every Activity in Preparation whose planned end date has passed is Cancelled, also when it has a Primary Supervisor.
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

### BR-004: Primary Supervisor Required

An Activity becomes Active only with a Primary Supervisor, and keeps one while Active, Completed or Interrupted until Anonymisation (UC-004 BR-001).

### BR-005: Never Started

An Activity that never became Active is set to Cancelled automatically from the first day after its planned end date, also when a Primary Supervisor was appointed after the start date; it never becomes Active once its planned end date has passed (step 2). Its Retention Period starts at the planned end date (UC-037 BR-001). No separate status exists for it.
