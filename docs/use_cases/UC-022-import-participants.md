# Use Case: Import Participants

## Overview

**Use Case ID:** UC-022  
**Use Case Name:** Import Participants  
**Primary Actor:** Supervisor  
**Goal:** Add the Participants of the Selected Activity from an Excel or CSV file, with only valid rows becoming Participants.  
**Trigger:** Supervisor receives the participant list of the Activity as a file.  
**Status:** Approved  

**Requirements:** [FR-046, FR-047, FR-048, FR-049, FR-053, NFR-008, C-016, C-019, C-022, C-026](../requirements.md)

## Preconditions

- Supervisor is signed in and the Selected Activity is in status Preparation or Active.

## Main Success Scenario

1. Supervisor chooses to import Participants, which System offers only to a Supervisor of the Selected Activity and never to a Member (BR-005), and uploads an Excel or CSV file.
2. System checks that today is no earlier than 14 days before the start date of the Activity.
3. System reads the rows and shows the Import Preview with first name, surname and date of birth per row, marking each invalid or incomplete row with the reason, refusing exact duplicates automatically and marking possible duplicates for the Supervisor's review.
4. Supervisor corrects marked rows in the Import Preview, decides on each possible duplicate, and selects the rows to import; a row that is not selected for import is excluded and never imported (BR-003).
5. System checks every row selected for import again against the valid row and duplicate rules.
6. Supervisor confirms the import.
7. System creates a Participant with an Individual Wallet for each selected row and marks Participants without a date of birth as incomplete.
8. System shows how many Participants were imported and how many of them lack a date of birth.

## Alternative Flows

### A1: Before The Entry Window

**Trigger:** Today is earlier than 14 days before the start date (step 2)  
**Flow:**

1. System refuses the import, shows the first date on which Participants can be added, and keeps no data of the file.
2. Use case ends.

### A2: Unreadable File

**Trigger:** The file is not a readable Excel or CSV file or has no column for first name or surname (step 3)  
**Flow:**

1. System states why the file cannot be read and keeps no data of the file.
2. Use case continues at step 1.

### A3: Refused Row Selected

**Trigger:** A selected row is still marked invalid, is an exact duplicate, is a possible duplicate the Supervisor judged to be the same person, or is a possible duplicate the Supervisor has not confirmed as a different person (step 6)  
**Flow:**

1. System refuses the import, imports no row, and marks each such row with the reason.
2. Use case continues at step 4.

### A4: Import Cancelled

**Trigger:** Supervisor cancels instead of confirming (step 6)  
**Flow:**

1. System discards the Import Preview and keeps no data of the file.
2. Use case ends.

### A5: Row Fails The Check Again

**Trigger:** A corrected row, or a selected row whose duplicate check depends on a corrected row or on a row whose selection changed, is invalid, an exact duplicate, or a possible duplicate not confirmed as a different person in step 4 (step 5)  
**Flow:**

1. System marks the row with the reason in the Import Preview.
2. Use case continues at step 4.

## Postconditions

### Success Postconditions

- Each selected row is a Participant of the Activity with an Individual Wallet.
- Participants without a date of birth are marked incomplete.
- The uploaded file, the refused rows and the rows not selected are not kept; the Import Preview is discarded.

### Failure Postconditions

- No row becomes a Participant without the Supervisor's confirmation.
- No invalid row becomes a Participant.
- No exact duplicate, and no possible duplicate that the Supervisor has not confirmed as a different person, becomes a Participant.
- No Participant is merged with another.
- No data of the file is kept outside the confirmed Participants.

## Business Rules

### BR-001: Entry Window

Participants can be added from 14 days before the start date of the Activity, and not earlier.

### BR-002: Valid Row

A row is valid when it has a first name and a surname of at most 100 characters each, and either no date of birth or a date of birth that is a real date not after today. A row without a date of birth is incomplete but may be imported.

### BR-003: Duplicates

A row is an exact duplicate when its first name, surname and date of birth are present and identical, ignoring upper and lower case, to those of an existing Participant of the Activity or of an earlier valid row of the file; an exact duplicate is refused and never imported. An exact duplicate refused in step 3 stays refused: selecting it unchanged makes System refuse the import (A3); it can be imported only after the Supervisor corrects it in step 4 so that it is no longer an exact duplicate, which System checks again in step 5. A row is a possible duplicate when its first name and surname match, ignoring upper and lower case as for an exact duplicate, an existing Participant of the Activity or another valid row of the file, but the date of birth differs or is missing; it is marked for the Supervisor's review and imported only after the Supervisor confirmed it is a different person. A possible duplicate the Supervisor judges to be the same person is treated as an exact duplicate and not imported; the Supervisor corrects the existing Participant through Manage Participants (UC-023) when needed. Rows of the file are compared in step 3 with every other valid row, and in step 5 only with rows selected for import; a row not selected for import is excluded, counts for no duplicate check and is never imported. Only Participants of the same Activity are compared. Participants are never merged.

### BR-004: Individual Wallet

Every Participant gets an Individual Wallet with balance 0.00 when created.

### BR-005: Only Supervisors Import Participants

Only a Supervisor of the Selected Activity imports Participants; System never offers the import to a Member, as for managing Participants (UC-023 BR-009) (C-026).
