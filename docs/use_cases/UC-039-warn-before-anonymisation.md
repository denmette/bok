# Use Case: Warn Before Anonymisation

## Overview

**Use Case ID:** UC-039  
**Use Case Name:** Warn Before Anonymisation  
**Primary Actor:** Scheduler  
**Secondary Actors:** Email Service  
**Goal:** Warn the Primary Supervisor in time before Anonymisation, so that an Extension can still be used.  
**Trigger:** A new calendar day starts in the time zone of the Activity.  
**Status:** Draft  

**Requirements:** [FR-092, FR-101](../requirements.md)  
**Layers:** Service

## Preconditions

- Activities in status Active, Completed, Cancelled or Interrupted have an Anonymisation date.

## Main Success Scenario

1. Scheduler starts the daily warning run.
2. System selects every Activity without Extension whose Anonymisation date is 7 days or 2 days away, and every Activity with an Extension whose Anonymisation date is 2 days away.
3. System adds a warning with the Anonymisation date and the number of Extensions left to the Notification Centre of the Primary Supervisor of each selected Activity, and Email Service delivers it by email.

## Alternative Flows

_None — the warnings depend on dates only; no step can fail or branch._

## Postconditions

### Success Postconditions

- The Primary Supervisor of every selected Activity has a warning in the Notification Centre and by email.

### Failure Postconditions

- No Assistant Supervisor or Member receives a retention warning.
- No 7-day warning is sent for an extended Anonymisation date.

## Business Rules

### BR-001: Recipients

Retention warnings go to the Primary Supervisor only.

### BR-002: Moments

Before any Extension, warnings are sent 7 days and 2 days before the Anonymisation date. After an Extension, only the warning 2 days before the new Anonymisation date is sent.
