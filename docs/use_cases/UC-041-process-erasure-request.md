# Use Case: Process Erasure Request

## Overview

**Use Case ID:** UC-041  
**Use Case Name:** Process Erasure Request  
**Primary Actor:** Platform Host  
**Goal:** Erase a person's personal data on a valid Erasure Request wherever it can be removed.  
**Trigger:** Platform Host receives an Erasure Request and has found it valid.  
**Status:** Draft  

**Requirements:** [FR-103, NFR-020, NFR-024, NFR-021](../requirements.md)

## Preconditions

- Platform Host is signed in.

## Main Success Scenario

1. Platform Host chooses to process an Erasure Request and enters the identifying details: the email address of a User Account, or the name and Activity of a Participant.
2. System shows the matching User Account or Participants with the activities they belong to.
3. Platform Host selects the records to erase, enters a reference of the request and confirms.
4. System erases the personal data of the selected records from the live data, the generated exports and the archives, keeping amounts of financial entries without a link to the person.
5. System marks the erased records for exclusion when a backup is restored and records the erasure with the reference, the Platform Host and the time in the Security Audit Log, without the erased data.
6. System shows a summary of what was erased and how the backups are handled.

## Alternative Flows

### A1: No Match

**Trigger:** No User Account or Participant matches the identifying details (step 2)  
**Flow:**

1. System states that no matching record exists.
2. Use case continues at step 1.

### A2: Not Confirmed

**Trigger:** Platform Host does not confirm (step 3)  
**Flow:**

1. System erases nothing.
2. Use case ends.

## Postconditions

### Success Postconditions

- The selected personal data no longer exists in the live data, the generated exports or the archives.
- A restore of a backup cannot bring the erased personal data back.
- The erasure is recorded with reference, Platform Host and time.

### Failure Postconditions

- No personal data is erased without the Platform Host's confirmation.
- Totals of the Activity stay consistent: financial amounts are kept without a link to the person.

## Business Rules

### BR-001: Validity Checked Outside

The Platform Host checks the validity of the Erasure Request before starting the use case; the product does not judge it.

### BR-002: Backups

Backups that cannot be changed at once are handled by the documented erasure procedure (NFR-024): they are isolated, expire, and are never restored in a way that brings erased personal data back.
