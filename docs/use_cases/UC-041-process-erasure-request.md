# Use Case: Process Erasure Request

## Overview

**Use Case ID:** UC-041  
**Use Case Name:** Process Erasure Request  
**Primary Actor:** Platform Host  
**Goal:** Erase a person's personal data on a valid Erasure Request wherever it can be removed.  
**Trigger:** Platform Host receives an Erasure Request and has found it valid.  
**Status:** Draft  

**Requirements:** [FR-103, FR-108, FR-111, FR-115, NFR-017, NFR-020, NFR-021, NFR-024](../requirements.md)

## Preconditions

- Platform Host is signed in.

## Main Success Scenario

1. Platform Host chooses to process an Erasure Request and enters the identifying details: the email address of a User Account, or the name and Activity of a Participant.
2. System shows the matching User Account or Participants with the activities they belong to and, for each Participant, the possible Family Wallet note matches (UC-023 BR-008).
3. Platform Host selects the records to erase, enters a reference of the request, marks which possible Family Wallet note matches of each selected Participant refer to that Participant (UC-023 BR-008), and confirms.
4. System checks that each selected Participant can be removed (UC-023 BR-003, UC-023 BR-006) and that each selected User Account can be deleted (UC-042 BR-002).
5. System erases the personal data of the selected records from the live data, the generated exports and the archives: a Participant is removed with the Individual Wallet, the Family relationship, the Family Wallet link, and the free text linked to the Participant, including the Family Wallet notes marked in step 3, as in UC-023 A3, UC-023 BR-003 and UC-023 BR-008, and a User Account is deleted with its roles and access as in UC-042; the link to the person in financial entries is removed or anonymised, and their amounts, dates and Products stay unchanged (NFR-017).
6. System marks the erased records for exclusion when a backup is restored and records the erasure with the reference, the Platform Host and the time in the Security Audit Log, without the erased data.
7. System shows a summary of what was erased and how the backups are handled.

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

### A3: Participant Financially Not Resolved

**Trigger:** A selected Participant has an Individual Wallet with a balance other than 0.00, an open Reservation or an open Approval Request, or is the last Participant linked to a Family Wallet that has a balance, an open Reservation or financial entries (step 4)  
**Flow:**

1. System erases nothing and shows what is resolved first, by the removal rules of UC-023 BR-003 and UC-024 BR-002.
2. Use case ends.

### A4: Protected User Account

**Trigger:** A selected User Account is Primary Supervisor of an Activity in status Active, Completed or Interrupted, or is the last active Platform Host (step 4)  
**Flow:**

1. System erases nothing and names the activities or the Platform Host role; a replacement is appointed first (UC-004, UC-013 BR-002).
2. Use case ends.

## Postconditions

### Success Postconditions

- The selected personal data no longer exists in the live data, the generated exports or the archives.
- A restore of a backup cannot bring the erased personal data back.
- The erasure is recorded with reference, Platform Host and time.

### Failure Postconditions

- No personal data is erased without the Platform Host's confirmation.
- No Participant is erased while money or an open financial operation of the Participant is unresolved, and no money is moved into the totals.
- No Activity in status Active, Completed or Interrupted loses its Primary Supervisor, and the platform keeps an active Platform Host.
- Totals and audit of the Activity stay consistent: no amount, date or Product of a financial entry changes.

## Business Rules

### BR-001: Validity Checked Outside

The Platform Host checks the validity of the Erasure Request before starting the use case; the product does not judge it.

### BR-002: Backups

Backups that cannot be changed at once are handled by the documented erasure procedure (NFR-024): they are isolated, expire, and are never restored in a way that brings erased personal data back.

### BR-003: Same Rules As Removal And Deletion

Erasing a Participant follows the removal rules of UC-023 BR-003 and UC-023 BR-006; erasing a User Account follows the deletion rules of UC-042 BR-001 and UC-042 BR-002.
