# Use Case: Manage Activity Termination

## Overview

**Use Case ID:** UC-007  
**Use Case Name:** Manage Activity Termination  
**Primary Actor:** Platform Host, Primary Supervisor  
**Goal:** End an Activity that will not take place, by cancelling it before it is Active, or that will not continue, by interrupting it after it started, so that no further operations happen and its data follows the privacy cleanup rules.  
**Trigger:** Platform Host or Primary Supervisor learns that the Activity will not take place or will not continue.  
**Status:** Draft  

**Requirements:** [FR-016, FR-102, FR-106, FR-107, C-017](../requirements.md)

## Preconditions

- The Activity is in status Preparation or Active.

## Main Success Scenario

1. Platform Host selects the Activity and chooses to stop it.
2. System checks that the Activity is in status Preparation, asks for confirmation and shows the Anonymisation date that will follow from today's cancellation.
3. Platform Host confirms the cancellation.
4. System sets the Activity to status Cancelled and records who cancelled it and when.
5. System sets the Anonymisation date to 14 days after the cancellation date and adds a notification to the Notification Centre of the Primary Supervisor and of every Platform Host.

## Alternative Flows

### A1: Activity Already Active

**Trigger:** The Activity is in status Active (step 2)  
**Flow:**

1. System states that a running Activity is interrupted rather than cancelled, asks for confirmation and shows the Anonymisation date that will follow from today's interruption.
2. Platform Host confirms the interruption.
3. System sets the Activity to status Interrupted, records who interrupted it and when, rejects every Approval Request waiting for decision and releases its Reservation.
4. System sets the Anonymisation date to 14 days after the interruption date and adds a notification to the Notification Centre of the Primary Supervisor and of every Platform Host.
5. Use case ends.

### A2: Not Confirmed

**Trigger:** Platform Host does not confirm (step 3)  
**Flow:**

1. System keeps the Activity unchanged.
2. Use case ends.

## Postconditions

### Success Postconditions

- The Activity is Cancelled, or Interrupted when it was Active, with the Staff User who stopped it and the date recorded.
- The Anonymisation date is 14 days after the cancellation or interruption date.
- No Approval Request of the Activity is waiting for decision.

### Failure Postconditions

- The Activity keeps its status and its Anonymisation date.
- An Activity that was Active never becomes Cancelled.

## Business Rules

### BR-001: Who May Stop An Activity

Only the Platform Host and the Primary Supervisor of the Activity may cancel or interrupt it; an Assistant Supervisor may not.

### BR-002: Cancel Only Before Active

An Activity can be Cancelled only while it is in status Preparation. An Activity that is Active and stops receives the status Interrupted.

### BR-003: Retention From The Stop Date

For a Cancelled or Interrupted Activity, the Retention Period starts at the cancellation or interruption date; UC-037 BR-001 applies.

### BR-004: No Operations After Interruption

An Interrupted Activity accepts no Sales, Top-ups or Approval Requests; Refunds and Corrections remain possible until Anonymisation.
