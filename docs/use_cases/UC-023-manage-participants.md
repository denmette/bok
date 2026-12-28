# Use Case: Manage Participants

## Overview

**Use Case ID:** UC-023  
**Use Case Name:** Manage Participants  
**Primary Actor:** Supervisor  
**Goal:** Keep the Participants of the Selected Activity complete and correct by adding, changing, linking as Family and removing them by hand.  
**Trigger:** Supervisor needs to add, correct, complete, link or remove a Participant.  
**Status:** Draft  

**Requirements:** [FR-046, FR-050, FR-051, FR-052, FR-053, FR-108, FR-109, NFR-017, C-016, C-019](../requirements.md)

## Preconditions

- Supervisor is signed in and the Selected Activity is in status Preparation or Active.

## Main Success Scenario

1. Supervisor opens the Participants of the Selected Activity.
2. System lists the Participants and marks those without a date of birth as incomplete.
3. Supervisor adds a Participant with first name, surname and date of birth.
4. System checks the entry window, the details and whether the Participant is an exact or possible duplicate of an existing Participant.
5. System creates the Participant with an Individual Wallet.

## Alternative Flows

### A1: Change Or Complete A Participant

**Trigger:** Supervisor selects an existing Participant (step 3)  
**Flow:**

1. Supervisor changes the first name, surname or date of birth, or enters a missing date of birth.
2. System checks the details and the duplicates as in step 4.
3. System stores the change; a Participant with a date of birth is no longer incomplete.
4. Use case ends.

### A2: Link Participants As Family

**Trigger:** Supervisor chooses to link Participants as members of one Family (step 3)  
**Flow:**

1. Supervisor selects the Participants that belong to one Family, or unlinks a Participant from its Family.
2. System checks that a Participant to link is not a member of another Family, and that a Participant to unlink is not linked to a Family Wallet.
3. System stores the Family relationship; no Wallet changes.
4. Use case ends.

### A3: Remove A Participant

**Trigger:** Supervisor chooses to remove a Participant (step 3)  
**Flow:**

1. System checks that the Individual Wallet has balance 0.00 and no open Reservation or waiting Approval Request, and that the Participant is not the last Participant linked to a Family Wallet that has a balance, an open Reservation or financial entries.
2. System asks for confirmation, states that the personal and financial references of the Participant are anonymised first, and lists as possible matches the notes of Top-ups and Refunds and the explanations of Corrections on a Family Wallet the Participant is linked to that contain the first name or surname of the Participant (BR-008).
3. Supervisor marks which possible matches refer to the Participant, if any, and confirms.
4. System removes or anonymises the link to the Participant in Sales, Top-ups, Refunds, Corrections, Approval Requests and Exceptions, and replaces the free text linked to the Participant by a neutral text: the notes of Top-ups and Refunds on the Individual Wallet, the Family Wallet notes and explanations the Supervisor marked in step 3, the explanations of Corrections of the Participant's entries, and the explanations and reasons of the Participant's Approval Requests; unmarked possible matches, notes of other Participants and other Family Wallet notes stay unchanged, the Family Wallet balance does not change, and their amounts, dates and Products stay unchanged and count in the totals and audit as before (NFR-017).
5. System removes the Participant, the Individual Wallet, the Family relationship and the link to a Family Wallet; a Family Wallet and its balance stay with the remaining linked Participants under a neutral name that does not identify the removed Participant, and an unused Family Wallet left without a linked Participant is removed (UC-024 A5).
6. Use case ends.

### A4: Participant Still In A Family Wallet

**Trigger:** The Participant to unlink from its Family is linked to a Family Wallet (step 3)  
**Flow:**

1. System refuses to unlink the Family relationship and states that the Participant is removed from the Family Wallet first (UC-024).
2. Use case ends.

### A5: Last Participant Of A Used Family Wallet

**Trigger:** The Participant to remove is the last Participant linked to a Family Wallet that has a balance, an open Reservation or financial entries (step 3)  
**Flow:**

1. System refuses the removal and names the Family Wallet.
2. Use case ends.

### A6: Individual Wallet Not Resolved

**Trigger:** The Individual Wallet of the Participant to remove has a balance other than 0.00, an open Reservation or a waiting Approval Request (step 3)  
**Flow:**

1. System refuses the removal and shows what must be resolved first: a positive balance refunded (UC-034) or otherwise resolved, a negative balance corrected (UC-026) or otherwise resolved, and every waiting Approval Request decided or cancelled.
2. Use case ends.

### A7: Exact Duplicate

**Trigger:** First name, surname and date of birth match an existing Participant (step 4)  
**Flow:**

1. System refuses the Participant and shows the existing one.
2. Use case ends.

### A8: Possible Duplicate

**Trigger:** First name and surname match an existing Participant whose date of birth differs or is missing (step 4)  
**Flow:**

1. System marks the entry as a possible duplicate, shows the existing Participant and asks the Supervisor to review it.
2. Supervisor confirms that it is a different person.
3. Use case continues at step 5.

### A9: Possible Duplicate Cancelled

**Trigger:** Supervisor decides, after the possible duplicate is shown, that the entry is the existing Participant (step 4)  
**Flow:**

1. System discards the entry and stores no Participant.
2. Use case ends.

### A10: Before The Entry Window

**Trigger:** Today is earlier than 14 days before the start date (step 4)  
**Flow:**

1. System refuses the Participant and shows the first date on which Participants can be added.
2. Use case ends.

### A11: Invalid Details

**Trigger:** First name, surname or date of birth is missing, or the date of birth is after today (step 4)  
**Flow:**

1. System marks each invalid detail with the reason.
2. Use case continues at step 3.
### A12: Member Of Another Family

**Trigger:** A Participant to link is already a member of another Family (step 3)  
**Flow:**

1. System refuses the link, names the other Family, and states that the Participant is unlinked from it first.
2. Use case ends.

## Postconditions

### Success Postconditions

- The Participant exists in the Activity with an Individual Wallet, or the stored change or Family relationship applies, or the removed Participant has no identifiable trace left.

### Failure Postconditions

- No Participant is stored before the entry window opens.
- Participants are never merged, and no exact duplicate is stored.
- No identifiable financial history stays linked to a removed Participant, and no amount, date or Product of a financial entry changes.
- No Family Wallet is left without a linked Participant.
- No Participant is removed while the Individual Wallet has a balance other than 0.00 or a pending financial operation.
- No money is moved into the totals of the Activity by a removal.

## Business Rules

### BR-001: Entry Window And Validity

The entry window of UC-022 BR-001 applies. A Participant added by hand always has a first name, a surname and a date of birth; only an import (UC-022 BR-002) can create a Participant without a date of birth.

### BR-002: Date Of Birth Before Sales

A Participant without a date of birth cannot buy anything until a Supervisor completes it.

### BR-003: Removal Anonymises First

A Participant can be removed only while the Individual Wallet has balance 0.00 and no open Reservation or waiting Approval Request; a positive balance is refunded or otherwise resolved and a negative balance corrected or otherwise resolved first. After confirmation, the link to the Participant is removed or anonymised in every financial entry, the notes, explanations and reasons linked to the Participant, and the Family Wallet notes confirmed as referring to the Participant (BR-008), are replaced by a neutral text, and the name of a Family Wallet the Participant was linked to is replaced by a neutral name, so that no identifiable financial history stays linked to the person; amounts, dates and Products stay unchanged (NFR-017). No money is moved into the totals of the Activity.

### BR-004: Duplicates

The duplicate definitions of UC-022 BR-003 apply to manual entry too. An exact duplicate is refused; a possible duplicate is stored only after the Supervisor reviewed it and confirmed it is a different person. Participants are never merged.

### BR-005: Family Relationship

Participants can be linked as Family members without sharing a Family Wallet; a Family relationship moves no money. A Participant is a member of at most one Family; a member of another Family is unlinked from it first. The Family relationship of a Participant cannot be removed while the Participant is linked to a Family Wallet (UC-024 BR-003).

### BR-006: Last Participant Of A Family Wallet

UC-024 BR-002 applies: a Participant cannot be removed while they are the last Participant linked to a Family Wallet that has a balance, an open Reservation or financial entries.

### BR-007: One Activity

A Participant belongs to one Activity and is never linked to Participants of other activities.

### BR-008: Possible Family Wallet Note Matches

When a Participant is removed or erased, System suggests as possible matches the notes of Top-ups and Refunds and the explanations of Corrections on a Family Wallet the Participant is linked to that contain the first name or surname of the Participant as a whole word, ignoring upper and lower case and accents, never as part of a longer word: "Jan" matches "Jan is mentioned" but not "January". Letters and digits form words; spaces, hyphens, apostrophes and punctuation separate them, so "Jan" also matches "Jan-Pieter" and "Jan's". A first name or surname of several words, such as "Van den Berg", matches only as that whole sequence of words. A match is only a suggestion, never proof that a note refers to the Participant: System replaces a Family Wallet note by a neutral text only after the actor doing the removal confirmed it refers to the Participant (the Supervisor in A3, the Platform Host in an erasure, UC-041), and never changes an unconfirmed note, an amount, a date or a Product.
