# Use Case: Warn Before Anonymisation

## Overview

**Use Case ID:** UC-039  
**Use Case Name:** Warn Before Anonymisation  
**Primary Actor:** Scheduler  
**Secondary Actors:** Email Service, Platform Host  
**Goal:** Warn the Primary Supervisor in time before Anonymisation, so that an Extension can still be used.  
**Trigger:** A new calendar day starts in the time zone of the Activity.  
**Status:** Draft  

**Requirements:** [FR-092, FR-101, FR-115, FR-100, C-022](../requirements.md)  
**Layers:** Service

## Preconditions

- Activities in status Active, Completed, Cancelled or Interrupted have an Anonymisation date.

## Main Success Scenario

1. Scheduler starts the daily warning run for every Activity whose calendar day has just started in its own time zone (C-022).
2. System selects every Activity whose Anonymisation date has not been reached and for which a warning moment of BR-002 has been reached, counted in the time zone of the Activity, while the warning for that moment and that Anonymisation date has not been sent yet.
3. For each selected Activity in turn, System adds a warning with the Anonymisation date and the number of Extensions left to the Notification Centre of the Primary Supervisor of each selected Activity, actionable while an Extension is left and acknowledgement-only otherwise (UC-040 BR-006), and Email Service delivers it by email.

## Alternative Flows

### A1: No Primary Supervisor

**Trigger:** A selected Activity was Cancelled from Preparation, by a person or automatically (UC-006 A2), and has no Primary Supervisor (step 3)  
**Flow:**

1. System adds the warning as an acknowledgement-only Platform-Level Notification to the Notification Centre of every Platform Host, because only a Supervisor can use an Extension (UC-040 BR-004), and Email Service delivers it by email.
2. Use case continues at step 3 with the next selected Activity.

### A2: Warning Cannot Be Sent

**Trigger:** The warning for one selected Activity cannot be added or delivered (step 3)  
**Flow:**

1. System adds an acknowledgement-only technical notification to the Notification Centre of every Platform Host as a Platform-Level Notification, stating that the warning is sent again at the next daily run (UC-040 BR-006), and Email Service delivers an email about the problem (FR-100).
2. System keeps the warning of that Activity due; the next daily run adds the in-app warning only when it was not added, and sends the email again only when it was not delivered, so that no duplicate warning is added.
3. Use case continues at step 3 with the next selected Activity.

## Postconditions

### Success Postconditions

- The Primary Supervisor of every selected Activity, or every Platform Host for a Cancelled Activity without one (A1), has a warning in the Notification Centre and by email.

### Failure Postconditions

- No Assistant Supervisor or Member receives a retention warning.
- Every selected Activity has a recipient for its warning.
- A failure for one Activity never stops the warnings of the other selected Activities, and a warning not sent is sent again at the next daily run.
- No 7-day warning is sent for an extended Anonymisation date.

## Business Rules

### BR-001: Recipients

Retention warnings go to the Primary Supervisor only, never to an Assistant Supervisor (UC-019 BR-001). Only a Cancelled Activity can be without a Primary Supervisor (UC-004 BR-001); its warnings go to every Platform Host instead, before automatic Anonymisation.

### BR-002: Moments

Before any Extension, warnings are sent 7 days and 2 days before the Anonymisation date. After an Extension, only the warning 2 days before the new Anonymisation date is sent.

### BR-003: Time Zone

The days before the Anonymisation date are counted in the time zone of the Activity (UC-006 BR-001; C-022).
