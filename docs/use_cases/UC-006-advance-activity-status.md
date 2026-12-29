# Use Case: Advance Activity Status

## Overview

**Use Case ID:** UC-006  
**Use Case Name:** Advance Activity Status  
**Primary Actor:** Scheduler  
**Secondary Actors:** Platform Host, Email Service  
**Goal:** Keep the status of every Activity in line with its planned dates, without a manual step.  
**Trigger:** A new calendar day starts in the time zone of an Activity.  
**Status:** Reviewed  

**Requirements:** [FR-015, FR-083, FR-084, FR-100, FR-115, FR-117, NFR-009, NFR-015, C-012, C-017, C-022](../requirements.md)  
**Layers:** Service

## Preconditions

- Every Activity has a planned start date, a planned end date and a time zone.

## Main Success Scenario

1. Scheduler starts the daily status run for every Activity whose calendar day has just started in its own time zone (C-022); System handles each of these Activities in a transaction of its own (BR-006).
2. System sets every Activity in status Preparation whose planned start date is today or earlier, whose planned end date is today or later and for which the Primary Supervisor role exists to status Active, and sets its Anonymisation date to 14 days after its planned end date (UC-037 BR-001).
3. System sets every Activity in status Active whose planned end date lies before today to status Completed.
4. System rejects every Approval Request still waiting for decision in an Activity that became Completed, with the decision reason "Activiteit afgelopen", shown in Dutch from the translation files (C-012), the decision time and no decision-maker, and releases its Reservations.
5. System adds an acknowledgement-only notification to the Notification Centre of the Staff User who created each rejected Approval Request, naming the Activity, the Participant, the Product and the reason "Activiteit afgelopen", in Dutch from the translation files (C-012), and marks the related Supervisor notifications as handled.
6. System records the run with its start and end time, the number of Activities it changed and the number it could not change.

## Alternative Flows

### A1: No Primary Supervisor At The Start Date

**Trigger:** An Activity reaches its planned start date without a Primary Supervisor (step 2)  
**Flow:**

1. System keeps the Activity in status Preparation; when a Primary Supervisor is appointed later, the next daily run that falls on or before the planned end date sets it to status Active (step 2), and otherwise A2 cancels it after the planned end date (BR-005). On the first run that finds the Activity without a Primary Supervisor, System adds an action-required notification to the Notification Centre of every Platform Host as a Platform-Level Notification; later runs add no new notification while the condition lasts; the notification group is closed only when the Primary Supervisor role is actually assigned (UC-040 BR-008).
2. Use case continues at step 3.

### A2: Planned End Date Passed Without Becoming Active

**Trigger:** An Activity still in status Preparation has a planned end date that lies before today (step 2)  
**Flow:**

1. System sets the Activity to status Cancelled, records that it was cancelled automatically because it never became Active and the time of the cancellation, and sets its Anonymisation date to 14 days after the planned end date.
2. System closes the open notification group that the Activity has no Primary Supervisor as Not Applicable (UC-040 BR-008), and adds an acknowledgement-only notification, naming the Activity, stating that it was cancelled automatically because it did not become Active before its planned end date, and giving its Anonymisation date, to the Notification Centre of every Platform Host, as a Platform-Level Notification, and of the Primary Supervisor, when there is one.
3. Use case continues at step 3.

### A3: Changing One Activity Fails

**Trigger:** A change of steps 2 to 5, A1 or A2 for one Activity cannot be completed (step 2)  
**Flow:**

1. System undoes every change of this run for that Activity (BR-006): it keeps its status and Anonymisation date, its Approval Requests stay waiting for decision with their Reservations open, and none of its notifications is added; an Active Activity whose planned end date has passed still counts as Completed (BR-002).
2. System adds an acknowledgement-only technical notification to the Notification Centre of every Platform Host as a Platform-Level Notification, naming the Activity and stating that it is handled again at the next daily run (UC-040 BR-006), and Email Service delivers an email about the problem (FR-100).
3. System keeps the Activity due; the next daily run selects it again by its status and dates, as steps 2 to 5, A1 and A2 describe.
4. Use case continues at step 2 with the Activities not handled yet.

## Postconditions

### Success Postconditions

- Every Activity in Preparation with a Primary Supervisor whose planned start date has come and whose planned end date has not passed is Active.
- Every Active Activity whose planned end date has passed is Completed and keeps its Primary Supervisor.
- Every Activity in Preparation whose planned end date has passed is Cancelled, also when it has a Primary Supervisor.
- No Approval Request of a Completed Activity is waiting for decision; each was rejected with the reason "Activiteit afgelopen" and its Reservations are released.
- The Staff User who created each rejected Approval Request has a notification, and the run is recorded.

### Failure Postconditions

- No Activity in status Cancelled, Interrupted or Anonymised changes status.
- No Activity moves back to an earlier status.
- The changes of a run for one Activity take effect together or not at all: its status, its Anonymisation date, the rejection of its Approval Requests, the release of their Reservations and its notifications.
- An Activity whose change failed keeps its status, waiting Approval Requests and open Reservations, and the next daily run handles it again.
- A failure for one Activity never stops the run for the other Activities, and every Platform Host is told of it.

## Business Rules

### BR-001: Day Boundary

Dates are compared in the time zone of the Activity, which is Europe/Brussels unless another time zone is configured for the Activity; a day starts at 00:00.

### BR-002: End Of The Activity

An Activity in status Active is set to status Completed by the first daily run after its planned end date (step 3). From the first day after its planned end date the Activity counts as Completed for UC-007, UC-025, UC-028, UC-030 and UC-031, whether or not the run has set its status yet (as UC-029 BR-001 does for a Bar Session).

### BR-003: Activity End Rejects Open Requests

When an Activity becomes Completed, every Approval Request still waiting for decision is rejected with the reason "Activiteit afgelopen", shown in Dutch from the translation files (C-012), and its Reservations released.

### BR-004: Primary Supervisor Required

An Activity becomes Active only with a Primary Supervisor, and keeps one while Active, Completed or Interrupted until Anonymisation (UC-004 BR-001).

### BR-005: Never Started

An Activity whose Primary Supervisor is appointed after its planned start date becomes Active at the next daily run that falls on or before its planned end date (step 2). A Primary Supervisor appointed on the planned end date comes too late: the run of that day has already started, and the next run cancels the Activity (A2). Only an Activity that is still in status Preparation when its planned end date has passed is set to Cancelled automatically, by the first daily run after that date (A2), also when it has a Primary Supervisor by then; it never becomes Active once its planned end date has passed. Its Retention Period starts at the planned end date (UC-037 BR-001). No separate status exists for it.

### BR-006: One Activity At A Time

The run changes each Activity in a transaction of its own: all changes of steps 2 to 5, A1 or A2 for that Activity take effect, or none. A failure for one Activity does not stop the run for the others; that Activity stays due for the next daily run, and every Platform Host is told (A3).
