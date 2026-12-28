# Use Case: Import Participants

## Overview

**Use Case ID:** UC-022  
**Use Case Name:** Import Participants  
**Primary Actor:** Supervisor  
**Goal:** Add the Participants of the Selected Activity from an Excel or CSV file, with only valid rows becoming Participants.  
**Trigger:** Supervisor receives the participant list of the Activity as a file.  
**Status:** Draft  

**Requirements:** [FR-046, FR-047, FR-048, FR-049, FR-053, C-016](../requirements.md)

## Preconditions

- Supervisor is signed in and the Selected Activity is in status Preparation or Active.

## Main Success Scenario

1. Supervisor chooses to import Participants and uploads an Excel or CSV file.
2. System checks that today is no earlier than 14 days before the start date of the Activity.
3. System reads the rows and shows the Import Preview with first name, surname and date of birth per row, marking each invalid or incomplete row with the reason, refusing exact duplicates automatically and marking possible duplicates for the Supervisor's review.
4. Supervisor corrects marked rows in the Import Preview or excludes them, decides on each possible duplicate, and selects the rows to import.
5. Supervisor confirms the import.
6. System creates a Participant with an Individual Wallet for each selected row and marks Participants without a date of birth as incomplete.
7. System shows how many Participants were imported and how many of them lack a date of birth.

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

### A3: Invalid Row Selected

**Trigger:** A selected row is still marked invalid (step 5)  
**Flow:**

1. System refuses the import and marks the row.
2. Use case continues at step 4.

### A4: Import Cancelled

**Trigger:** Supervisor cancels instead of confirming (step 5)  
**Flow:**

1. System discards the Import Preview and keeps no data of the file.
2. Use case ends.

## Postconditions

### Success Postconditions

- Each selected row is a Participant of the Activity with an Individual Wallet.
- Participants without a date of birth are marked incomplete.

### Failure Postconditions

- No row becomes a Participant without the Supervisor's confirmation.
- No invalid row becomes a Participant.
- No Participant is merged with another.
- No data of the file is kept outside the confirmed Participants.

## Business Rules

### BR-001: Entry Window

Participants can be added from 14 days before the start date of the Activity, and not earlier.

### BR-002: Valid Row

A row is valid when it has a first name, a surname, and either no date of birth or a date of birth that is a real date not after today. A row without a date of birth is incomplete but may be imported.

### BR-003: Duplicates

A row is an exact duplicate when its first name, surname and date of birth are present and identical, ignoring upper and lower case, to those of an existing Participant of the Activity or of an earlier row of the file; an exact duplicate is refused and never imported. A row is a possible duplicate when its first name and surname match an existing Participant or another row but the date of birth differs or is missing; it is marked for the Supervisor's review and imported only after the Supervisor confirmed it is a different person. Participants are never merged.

### BR-004: Individual Wallet

Every Participant gets an Individual Wallet with balance 0.00 when created.
