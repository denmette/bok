# Use Case: Anonymise Activity

## Overview

**Use Case ID:** UC-037  
**Use Case Name:** Anonymise Activity  
**Primary Actor:** Scheduler  
**Secondary Actors:** Email Service, Platform Host  
**Goal:** Remove all personal data of an Activity automatically and irreversibly, keeping only results that cannot be linked to a person.  
**Trigger:** The Anonymisation date of an Activity is reached in the time zone of the Activity.  
**Status:** Draft  

**Requirements:** [FR-089, FR-090, FR-117, FR-095, FR-096, FR-097, FR-100, NFR-019, C-017, C-019](../requirements.md)  
**Layers:** Service

## Preconditions

- The Activity is in status Completed, Cancelled or Interrupted and has an Anonymisation date.

## Main Success Scenario

1. Scheduler starts the Anonymisation of the Activity.
2. System calculates and stores the aggregated results: totals of Top-ups, Sales, Refunds and remaining balance, units and revenue per Product, and Product trends per Age Band for every Age Band with Sales to at least 10 distinct Participants, each Sale counted in the Age Band of the Participant's age on the date of the Sale and the Sales of a removed Participant counted without counting that Participant toward the 10, unless a previous attempt already stored them.
3. System removes every Participant and all Participant-level financial history of the Activity: Families, Individual Wallets and Family Wallets with their Participant links, Bar Sessions, the notifications about Approval Requests, Top-ups, Sales and their lines, Refunds, Reservations, Approval Requests, Exceptions and Corrections, with their notes and explanations, and every Pending Assignment of the Activity that was never claimed; Categories, Products and Activity roles are kept.
4. System sets the Activity to status Anonymised, records the date, and keeps only the aggregated results.

## Alternative Flows

### A1: Anonymisation Fails Or Is Delayed

**Trigger:** The removal cannot be completed, or is delayed: it has not completed when the next daily run of the Scheduler starts (step 3)  
**Flow:**

1. System keeps the Activity in its status and the stored aggregated results, so that the next attempt resumes the removal without calculating the results again.
2. System adds an acknowledgement-only notification to the Notification Centre of every Platform Host as a Platform-Level Notification, stating that the Anonymisation failed or is delayed and that the Scheduler retries it at the next daily run (UC-040 BR-006), and Email Service delivers an email about the problem to each Platform Host.
3. Scheduler retries the Anonymisation safely at the next eligible daily run (BR-006): a daily run that finds the previous attempt still running starts no second attempt and only adds the delay notification and email of step 2, once for that run; the first daily run after the attempt has stopped resumes the removal.
4. Use case ends.

## Postconditions

### Success Postconditions

- The Activity is Anonymised and contains no Participant data and no Participant-level financial history.
- The aggregated results remain and cannot be linked to a person.

### Failure Postconditions

- An Activity whose personal data is not completely removed is never shown as Anonymised.
- Every failed or delayed Anonymisation is reported to the Platform Host.
- The aggregated results are stored before any personal data is removed, and a repeated attempt never changes them.
- A failed attempt leaves either the data as it was or a state from which the next attempt completes the removal.

## Business Rules

### BR-001: Anonymisation Date

The Anonymisation date is 14 days after the planned end date, or after the cancellation date of a Cancelled Activity (the planned end date for an Activity cancelled automatically because it never started, UC-006 BR-005), or after the interruption date of an Interrupted Activity, plus 7 days for each Extension (UC-038).

### BR-002: Irreversible

Anonymised data cannot be restored.

### BR-003: Age Bands

The Age Bands are 0 to under 3, 3 to under 6, 6 to under 9, 9 to under 12, 12 to under 16 (ages 12 through 15), and 16 and older, by the Participant's age on the date of each Sale. A trend is kept only for an Age Band with Sales to at least 10 distinct Participants.

### BR-004: No Link To A Person

Nothing kept after Anonymisation shows that a specific person took part in the Activity; no group statistics are kept.

### BR-005: Completion

Anonymisation starts automatically on the Anonymisation date. Completion within 24 hours under normal circumstances is an expectation, not a pass/fail limit (NFR-019, OQ-020); what is tested is that the run starts on the date and that a failed or delayed run is reported. Delayed is an operational retry condition, a run not completed when the next daily run starts (A1), not a business deadline.

### BR-006: Safe Retry

An Anonymisation is atomic or safely resumable and idempotent: aggregated results are stored before personal data is removed, and running it again after a failure gives the same result as one successful run (NFR-019).

### BR-007: No Extension After The Date

Once the Anonymisation date is reached, also when the Anonymisation failed, the Retention Period can no longer be extended (UC-038 BR-002).
