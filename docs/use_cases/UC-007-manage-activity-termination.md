# Use Case: Manage Activity Termination

## Overview

**Use Case ID:** UC-007  
**Use Case Name:** Manage Activity Termination  
**Primary Actor:** Platform Host, Primary Supervisor  
**Goal:** End an Activity that will not take place, by cancelling it before it is Active, or that will not continue, by interrupting it after it started, so that no further operations happen and its data follows the privacy cleanup rules.  
**Trigger:** Platform Host or Primary Supervisor learns that the Activity will not take place or will not continue.  
**Status:** Draft  

**Requirements:** [FR-016, FR-102, FR-106, FR-107, FR-115, NFR-008, C-012, C-017](../requirements.md)

## Preconditions

- The Activity is in status Preparation, or in status Active and does not count as Completed (UC-006 BR-002).

## Main Success Scenario

1. Platform Host selects the Activity and chooses to stop it.
2. System checks that the Activity is in status Preparation, asks for confirmation and shows the Anonymisation date that will follow from today's cancellation.
3. Platform Host confirms the cancellation, or the Primary Supervisor does in A3.
4. System sets the Activity to status Cancelled, records who cancelled it and when, and closes an open notification group that the Activity has no Primary Supervisor as Not Applicable (UC-040 BR-008).
5. System sets the Anonymisation date to 14 days after the cancellation date and adds a notification to the Notification Centre of the Primary Supervisor, when the Activity has one, and, as a Platform-Level Notification, of every Platform Host.

## Alternative Flows

### A1: Activity Already Active

**Trigger:** The Activity is in status Active and does not count as Completed (UC-006 BR-002) (step 2)  
**Flow:**

1. System states that a running Activity is interrupted rather than cancelled, asks for confirmation and shows the Anonymisation date that will follow from today's interruption.
2. The Staff User who stops the Activity confirms the interruption.
3. System checks again that the Activity does not count as Completed (UC-006 BR-002), then sets the Activity to status Interrupted, records who interrupted it and when, rejects every Approval Request waiting for decision and releases its Reservation, adds a notification with the reason "Activiteit onderbroken", in Dutch from the translation files (C-012), to the Notification Centre of the Staff User who created each rejected request, and marks the related Supervisor notifications as handled.
4. System sets the Anonymisation date to 14 days after the interruption date, plus 7 days for each Extension already used (UC-037 BR-001), and adds a notification to the Notification Centre of the Primary Supervisor and, as a Platform-Level Notification, of every Platform Host.
5. Use case ends.

### A2: Not Confirmed

**Trigger:** The Staff User who stops the Activity does not confirm (step 3)  
**Flow:**

1. System keeps the Activity unchanged.
2. Use case ends.

### A3: Stopped By The Primary Supervisor

**Trigger:** The Primary Supervisor, not the Platform Host, chooses to stop the Selected Activity (step 1)  
**Flow:**

1. Primary Supervisor opens the Selected Activity and chooses to stop it.
2. Use case continues at step 2, where the Primary Supervisor confirms instead of the Platform Host.

### A4: Activity Already Ended

**Trigger:** The Activity is in status Active but counts as Completed (UC-006 BR-002) (step 2, A1 step 3)  
**Flow:**

1. System states that the Activity has passed its planned end date and is completed by the daily run, not interrupted, shows "Deze activiteit is voorbij de geplande einddatum en wordt automatisch afgesloten." and keeps the Activity unchanged.
2. Use case ends.

## Postconditions

### Success Postconditions

- The Activity is Cancelled, or Interrupted when it was Active, with the Staff User who stopped it and the date recorded.
- The Anonymisation date is 14 days after the cancellation or interruption date, plus 7 days for each Extension already used (UC-037 BR-001).
- No Approval Request of the Activity is waiting for decision.
- An Interrupted Activity keeps its Primary Supervisor.

### Failure Postconditions

- The Activity keeps its status and its Anonymisation date.
- An Activity that was Active never becomes Cancelled.

## Business Rules

### BR-001: Who May Stop An Activity

Only the Platform Host and the Primary Supervisor of the Activity may cancel or interrupt it; an Assistant Supervisor may not (UC-019 BR-001).

### BR-002: Cancel Only Before Active

An Activity can be Cancelled only while it is in status Preparation. An Activity that is Active and stops receives the status Interrupted. An Active Activity whose planned end date has passed counts as Completed (UC-006 BR-002) and can no longer be interrupted.

### BR-003: Retention From The Stop Date

For a Cancelled or Interrupted Activity, the Retention Period starts at the cancellation or interruption date; UC-037 BR-001 applies. An Activity that never became Active is cancelled automatically by UC-006 A2, with its Retention Period starting at the planned end date.

### BR-004: No Operations After Interruption

An Interrupted Activity accepts no Sales, Top-ups or Approval Requests; Refunds and Corrections remain possible until Anonymisation.

### BR-005: Primary Supervisor After Stopping

An Interrupted Activity keeps its Primary Supervisor until Anonymisation (UC-004 BR-001). An Activity Cancelled from Preparation may remain without one; its retention warnings then go to every Platform Host (UC-039 BR-001).
