# Use Case: Anonymise Activity

## Overview

**Use Case ID:** UC-037  
**Use Case Name:** Anonymise Activity  
**Primary Actor:** Scheduler  
**Secondary Actors:** Email Service  
**Goal:** Remove all personal data of an Activity automatically and irreversibly, keeping only results that cannot be linked to a person.  
**Trigger:** The Anonymisation date of an Activity is reached.  
**Status:** Draft  

**Requirements:** [FR-089, FR-090, FR-095, FR-096, FR-097, FR-100, NFR-019, C-017, C-019](../requirements.md)  
**Layers:** Service

## Preconditions

- The Activity is in status Completed, Cancelled or Interrupted and has an Anonymisation date.

## Main Success Scenario

1. Scheduler starts the Anonymisation of the Activity.
2. System calculates the aggregated results: totals of Top-ups, Sales, Refunds and remaining balance, units and revenue per Product, and Product trends per Age Band for every Age Band with Sales to at least 10 distinct Participants, each Sale counted in the Age Band of the Participant's age on the date of the Sale.
3. System removes every Participant, Wallet, Sale line, Reservation, Approval Request, Exception and Correction of the Activity.
4. System sets the Activity to status Anonymised, records the date, and keeps only the aggregated results.

## Alternative Flows

### A1: Anonymisation Fails Or Is Delayed

**Trigger:** The Anonymisation cannot be completed (step 3)  
**Flow:**

1. System keeps the Activity in its status, adds an action-required notification to the Notification Centre of every Platform Host, and Email Service delivers an email about the problem to each Platform Host.
2. Scheduler starts the Anonymisation again at the next run.
3. Use case ends.

## Postconditions

### Success Postconditions

- The Activity is Anonymised and contains no Participant data, no Sale lines and no Participant-level Wallet history.
- The aggregated results remain and cannot be linked to a person.

### Failure Postconditions

- An Activity whose personal data is not completely removed is never shown as Anonymised.
- Every failed or delayed Anonymisation is reported to the Platform Host.

## Business Rules

### BR-001: Anonymisation Date

The Anonymisation date is 14 days after the planned end date, or after the cancellation date of a Cancelled Activity, or after the interruption date of an Interrupted Activity, plus 7 days for each Extension (UC-038).

### BR-002: Irreversible

Anonymised data cannot be restored.

### BR-003: Age Bands

The Age Bands are 0 to under 3, 3 to under 6, 6 to under 9, 9 to under 12, 12 to under 16 (ages 12 through 15), and 16 and older, by the Participant's age on the date of each Sale. A trend is kept only for an Age Band with Sales to at least 10 distinct Participants.

### BR-004: No Link To A Person

Nothing kept after Anonymisation shows that a specific person took part in the Activity; no group statistics are kept.

### BR-005: Completion

Anonymisation starts automatically on the Anonymisation date and is expected to complete within 24 hours under normal circumstances.
