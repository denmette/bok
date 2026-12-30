# Use Case: Manage Participants

## Overview

**Use Case ID:** UC-023  
**Use Case Name:** Manage Participants  
**Primary Actor:** Supervisor  
**Goal:** Keep the Participants of the Selected Activity complete and correct by adding, changing, linking as Family and removing them by hand.  
**Trigger:** Supervisor learns of a late registration, a wrong or missing detail of a Participant, a Family relationship between Participants, or a Participant who must be removed.  
**Status:** Approved  

**Requirements:** [FR-046, FR-050, FR-051, FR-052, FR-053, FR-108, FR-109, NFR-008, NFR-017, C-012, C-016, C-019, C-026](../requirements.md)

## Preconditions

- Supervisor is signed in and the Selected Activity is in status Preparation or Active.

## Main Success Scenario

1. Supervisor opens the Participants of the Selected Activity, which System offers only to a Supervisor of the Selected Activity and never to a Member (BR-009).
2. System lists the Participants and marks those without a date of birth as incomplete.
3. Supervisor adds a Participant with first name, surname and date of birth.
4. System checks the entry window, the details and whether the Participant is an exact or possible duplicate of an existing Participant.
5. System creates the Participant with an Individual Wallet.

## Alternative Flows

### A1: Change Or Complete A Participant

**Trigger:** Supervisor selects an existing Participant (step 3)  
**Flow:**

1. Supervisor changes the first name, surname or date of birth, or enters a missing date of birth.
2. System checks the changed details (A11) and whether the changed Participant is an exact duplicate (A7) or a possible duplicate (A8) of another Participant; the entry window is not checked again.
3. System stores the change; a Participant with a date of birth is no longer incomplete.
4. Use case ends.

### A2: Link Participants As Family

**Trigger:** Supervisor chooses to link Participants as members of one Family (step 3)  
**Flow:**

1. Supervisor selects the Participants that belong to one Family, adds a Participant to an existing Family, such as a sibling registered later, or unlinks a Participant from its Family.
2. System checks that a Participant to link is not already a member of a Family other than the one it joins, that a new Family gets at least two Participants, that a Participant to unlink is not linked to a Family Wallet, and that an unlink that leaves the Family with a single Participant does not end a Family Wallet with an open Reservation (UC-024 BR-006).
3. System stores the Family relationship; no Wallet changes, except that a Family left with a single Participant dissolves and its Family Wallet is removed or ends with a Family Wallet Transfer to the Individual Wallet of that Participant (UC-024 BR-006).
4. Use case ends.

### A3: Remove A Participant

**Trigger:** Supervisor chooses to remove a Participant (step 3)  
**Flow:**

1. System checks that the Individual Wallet has balance 0.00, that no Approval Request of the Participant is Waiting and no open Reservation for the Participant exists on any of their wallets, that the Participant is not the last Participant linked to a Family Wallet that has a balance, an open Reservation or financial entries while at least two other Participants stay in its Family, and that a removal that leaves the Family with a single Participant does not end a Family Wallet with an open Reservation (UC-024 BR-006).
2. System asks for confirmation, states that the personal and financial references of the Participant are anonymised first, and lists as possible matches the notes of Top-ups and Refunds and the explanations of Corrections on a Family Wallet of the Participant that contain the first name or surname of the Participant (BR-008).
3. Supervisor marks which possible matches refer to the Participant, if any, and confirms.
4. System removes or anonymises the link to the Participant in Sales, Top-ups, Refunds, Corrections, Approval Requests, Reservations and Exceptions, and replaces the free text linked to the Participant by a neutral text: the notes of Top-ups and Refunds on the Individual Wallet, the Family Wallet notes and explanations the Supervisor marked in step 3, the explanations of Corrections of the Participant's entries, and the explanations and reasons of the Participant's Approval Requests; unmarked possible matches, notes of other Participants and other Family Wallet notes stay unchanged, the Family Wallet balance does not change, and their amounts, dates and Products stay unchanged and count in the totals and audit as before (NFR-017); a released Reservation on the Individual Wallet keeps its amount and loses its link to the Individual Wallet, as in UC-024 A5.
5. System removes the Participant, the Individual Wallet, the Family relationship and the link to a Family Wallet; when the Family is left with a single Participant, it dissolves and its Family Wallet is removed or ends with a Family Wallet Transfer to the Individual Wallet of that Participant (UC-024 BR-006); otherwise a Family Wallet and its balance stay with the remaining linked Participants and System renames it "Gezinsportemonnee <n>", with n a number that makes the name unique among the Family Wallets of the Activity, which the Supervisor may rename afterwards (UC-024 A10); an unused Family Wallet left without a linked Participant is removed (UC-024 A5).
6. Use case ends.

### A4: Participant Still In A Family Wallet

**Trigger:** The check of A2 step 2 finds that the Participant to unlink from its Family is linked to a Family Wallet (step 3)  
**Flow:**

1. System refuses the whole unlink: no selected Participant is unlinked, each refused Participant is marked, and System states that the Participant is removed from the Family Wallet first (UC-024).
2. Use case ends.

### A5: Last Participant Of A Used Family Wallet

**Trigger:** The check of A3 step 1 finds that the Participant to remove is the last Participant linked to a Family Wallet that has a balance, an open Reservation or financial entries, while at least two other Participants stay in its Family (step 3)  
**Flow:**

1. System refuses the removal and names the Family Wallet.
2. Use case ends.

### A6: Participant Not Financially Resolved

**Trigger:** The check of A3 step 1 finds that the Individual Wallet of the Participant to remove has a balance other than 0.00, that an Approval Request of the Participant is Waiting, or that an open Reservation for the Participant exists on any of their wallets (step 3)  
**Flow:**

1. System refuses the removal and shows what must be resolved first: a positive balance refunded (UC-034) or spent in Sales (UC-028), a negative balance corrected (UC-026) or covered by a Top-up (UC-025), and every Waiting Approval Request of the Participant decided (UC-031) or cancelled (UC-033), which releases its Reservations.
2. Use case ends.

### A7: Exact Duplicate

**Trigger:** First name, surname and date of birth of the entry, or of the Participant changed in A1 step 2, match another existing Participant (step 4)  
**Flow:**

1. System refuses the Participant or the change and shows the existing one; a changed Participant stays as stored.
2. Use case ends.

### A8: Possible Duplicate

**Trigger:** First name and surname of the entry, or of the Participant changed in A1 step 2, match another existing Participant, but the date of birth differs or is missing (step 4)  
**Flow:**

1. System marks the entry or the change as a possible duplicate, shows the existing Participant and asks the Supervisor to review it.
2. Supervisor confirms that it is a different person.
3. For a change, System continues at A1 step 3 and stores it; otherwise the use case continues at step 5.

### A9: Possible Duplicate Cancelled

**Trigger:** Supervisor decides, after the possible duplicate is shown in A8 step 1, that the entry or the changed Participant is the existing Participant (step 4)  
**Flow:**

1. System discards the entry and stores no Participant; for a change, System discards the change and the changed Participant stays as stored.
2. Use case ends.

### A10: Before The Entry Window

**Trigger:** Today is earlier than 14 days before the start date when a Participant is added (step 4)  
**Flow:**

1. System refuses the Participant and shows the first date on which Participants can be added.
2. Use case ends.

### A11: Invalid Details

**Trigger:** A detail of the entry, or of the change in A1 step 2, is invalid: the first name or surname is missing or longer than 100 characters, the date of birth is missing for a Participant added by hand, a change empties a stored date of birth, or the date of birth is after today (BR-001) (step 4)  
**Flow:**

1. System marks each invalid detail with its reason, for the name with "Geef de voornaam in", "Geef de achternaam in", "De voornaam is maximaal 100 tekens" or "De achternaam is maximaal 100 tekens"; for a change, the stored Participant stays unchanged.
2. For a change, the Supervisor corrects it in A1 step 1; otherwise the use case continues at step 3.

### A12: Member Of Another Family

**Trigger:** The check of A2 step 2 finds that a Participant to link is already a member of a Family other than the one it joins; joining an existing Family is not refused (step 3)  
**Flow:**

1. System refuses the whole link: no selected Participant is linked, each refused Participant is marked with the other Family, and System states that the Participant is unlinked from it first, so that the Supervisor changes the selection.
2. Use case ends.

### A13: Removal Not Confirmed

**Trigger:** Supervisor does not confirm the removal asked for in A3 step 2 (step 3)  
**Flow:**

1. System removes, anonymises and renames nothing, and the Participant stays as stored.
2. Use case ends.

### A14: Family Wallet With An Open Reservation

**Trigger:** The check of A2 step 2 or A3 step 1 finds that the unlink or removal leaves a Family with a single Participant while its Family Wallet has an open Reservation (step 3)  
**Flow:**

1. System refuses the unlink or removal, names the Family Wallet and the Approval Request of the open Reservation, and states that it is decided (UC-031) or cancelled (UC-033) first; no Participant is unlinked or removed.
2. Use case ends.

### A15: Too Few Participants For A Family

**Trigger:** The check of A2 step 2 finds that a new Family would get a single Participant (step 3)  
**Flow:**

1. System links no Participant and states that a Family links at least two Participants.
2. Use case ends.

## Postconditions

### Success Postconditions

- The Participant exists in the Activity with an Individual Wallet, or the stored change or Family relationship applies, or the removed Participant has no identifiable trace left.
- A Family left with a single Participant is dissolved, and the balance of its Family Wallet is on the Individual Wallet of that Participant (UC-024 BR-006).

### Failure Postconditions

- No Participant is stored before the entry window opens.
- Participants are never merged, and no exact duplicate is stored.
- No identifiable financial history stays linked to a removed Participant, and no amount, date or Product of a financial entry changes.
- No Family Wallet is left without a linked Participant, unless it ended when its Family dissolved, with its balance on the Individual Wallet of the remaining Participant (UC-024 BR-006).
- No Family Wallet with an open Reservation ends.
- No Participant is removed while the Individual Wallet has a balance other than 0.00, an Approval Request of the Participant is Waiting, or an open Reservation for the Participant exists on any of their wallets.
- No Participant is removed, and nothing is anonymised, without the Supervisor's confirmation.
- A refused or cancelled change leaves the stored Participant unchanged.
- A refused link or unlink leaves every Family relationship unchanged.
- No money is moved into the totals of the Activity by a removal.

## Business Rules

### BR-001: Entry Window And Validity

The entry window of UC-022 BR-001 applies to adding a Participant. A Participant added by hand always has a first name, a surname and a date of birth; only an import (UC-022 BR-002) can create a Participant without a date of birth, and such a Participant can be changed without entering one. A change keeps a first name and a surname and never empties a stored date of birth. A first name and a surname have at most 100 characters each. A date of birth is never after today.

### BR-002: Date Of Birth Before Sales

A Participant without a date of birth cannot buy anything until a Supervisor completes it.

### BR-003: Removal Anonymises First

A Participant can be removed only while the Individual Wallet has balance 0.00, no Approval Request of the Participant is Waiting and no open Reservation for the Participant exists on any of their wallets; a positive balance is first refunded (UC-034) or spent in Sales (UC-028), a negative balance corrected (UC-026) or covered by a Top-up (UC-025), and a Waiting Approval Request decided (UC-031) or cancelled (UC-033). After confirmation, the link to the Participant is removed or anonymised in every financial entry, the notes, explanations and reasons linked to the Participant, and the Family Wallet notes confirmed as referring to the Participant (BR-008), are replaced by a neutral text, and a Family Wallet the Participant was linked to that stays with other Participants is renamed "Gezinsportemonnee <n>", with n a number that makes the name unique among the Family Wallets of the Activity, so that no identifiable financial history stays linked to the person; amounts, dates and Products stay unchanged (NFR-017). No money is moved into the totals of the Activity.

### BR-004: Duplicates

The duplicate definitions of UC-022 BR-003 apply to manual entry too. An exact duplicate is refused; a possible duplicate is stored only after the Supervisor reviewed it and confirmed it is a different person. Participants are never merged.

### BR-005: Family Relationship

Participants can be linked as Family members without sharing a Family Wallet; a Family relationship moves no money, except when its Family dissolves (UC-024 BR-006). A Family has at least two Participants; a Family left with a single Participant dissolves (UC-024 BR-006). A Participant is a member of at most one Family; a member of another Family is unlinked from it first. The Family relationship of a Participant cannot be removed while the Participant is linked to a Family Wallet.

### BR-006: Last Participant Of A Family Wallet

UC-024 BR-002 applies: a Participant cannot be removed while they are the last Participant linked to a Family Wallet that has a balance, an open Reservation or financial entries and at least two other Participants stay in its Family. When the removal leaves the Family with a single Participant, the Family dissolves and the balance of its Family Wallet goes to the Individual Wallet of that Participant (UC-024 BR-006); the removal is then refused only while the Family Wallet has an open Reservation (A14).

### BR-007: One Activity

A Participant belongs to one Activity and is never linked to Participants of other activities.

### BR-008: Possible Family Wallet Note Matches

When a Participant is removed or erased, System suggests as possible matches the notes of Top-ups and Refunds and the explanations of Corrections on a Family Wallet the Participant is linked to, or on a Family Wallet that ended with a Family Wallet Transfer to their Individual Wallet (UC-024 BR-006), that contain the first name or surname of the Participant as a whole word, ignoring upper and lower case and accents, never as part of a longer word: "Jan" matches "Jan is mentioned" but not "January". Letters and digits form words; spaces, hyphens, apostrophes and punctuation separate them, so "Jan" also matches "Jan-Pieter" and "Jan's". A first name or surname of several words, such as "Van den Berg", matches only as that whole sequence of words. A match is only a suggestion, never proof that a note refers to the Participant: System replaces a Family Wallet note by a neutral text only after the actor doing the removal confirmed it refers to the Participant (the Supervisor in A3, the Platform Host in an erasure, UC-041), and never changes an unconfirmed note, an amount, a date or a Product.

### BR-009: Only Supervisors Manage Participants

Only a Supervisor of the Selected Activity opens the Participants screen and adds, changes, links or removes Participants; System never offers it to a Member, as for Family Wallets (UC-024 BR-004). Elsewhere a Member sees a Participant only by first name and the first letter of the surname, never the date of birth or the age (C-026).
