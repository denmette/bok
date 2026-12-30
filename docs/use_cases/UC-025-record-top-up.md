# Use Case: Record Top-up

## Overview

**Use Case ID:** UC-025  
**Use Case Name:** Record Top-up  
**Primary Actor:** Supervisor  
**Goal:** Turn cash received for a Participant or Family into balance on their Wallet.  
**Trigger:** Supervisor has received and checked cash for a Participant or Family.  
**Status:** Approved  

**Requirements:** [FR-056, NFR-008, NFR-015, NFR-017, NFR-022, C-010, C-011](../requirements.md)

## Preconditions

- Supervisor (Primary Supervisor or Assistant Supervisor, UC-019 BR-001) is signed in.

## Main Success Scenario

1. Supervisor selects the Individual Wallet of a Participant or a Family Wallet and chooses to record a Top-up.
2. System checks that the Selected Activity is in status Active and does not count as Completed (UC-006 BR-002) and shows the current balance of the Wallet.
3. Supervisor enters the amount received and an optional note, and confirms.
4. System checks that the Selected Activity is still in status Active and does not count as Completed (BR-001), the amount (BR-003) and the length of the note (BR-002).
5. System records the Top-up as a new financial entry (BR-004) with the Wallet, the amount, the date and time, the Supervisor and the note, increases the balance and shows the new balance.

## Alternative Flows

### A1: Activity Not Active

**Trigger:** The Selected Activity is not in status Active or counts as Completed (UC-006 BR-002) (step 2), or no longer meets this when the Top-up is confirmed (step 4)  
**Flow:**

1. System refuses the Top-up and states that Top-ups are recorded only while the Activity is Active (BR-001).
2. Use case ends.

### A2: Invalid Amount

**Trigger:** The amount is not greater than 0.00, has more than 2 decimals, is greater than 99,999,999.99, or would make the Wallet balance greater than 99,999,999.99 (step 4)  
**Flow:**

1. System refuses the amount, marks it and states the rule it breaks (BR-003).
2. Use case continues at step 3.

### A3: Note Too Long

**Trigger:** The note is longer than 500 characters (step 4)  
**Flow:**

1. System refuses the note, marks it and states that a note has at most 500 characters (BR-002).
2. Use case continues at step 3.

## Postconditions

### Success Postconditions

- The Top-up is recorded and the Wallet balance is higher by its amount.

### Failure Postconditions

- No Top-up is recorded and the Wallet balance is unchanged.

## Business Rules

### BR-001: Only While Active

A Top-up can be recorded only while the Activity is in status Active and does not count as Completed (UC-006 BR-002).

### BR-002: Note Length

The note of a Top-up is optional and has at most 500 characters.

### BR-003: Amount

A Top-up amount is in euro, greater than 0.00 and at most 99,999,999.99, with at most 2 decimals, and the Wallet balance after the Top-up is at most 99,999,999.99 (NFR-022).

### BR-004: Never Overwritten

A Top-up is recorded as a new financial entry; its amount, date and time are never changed and the Top-up is never deleted before Anonymisation, and a mistake is offset only with a Correction (UC-026). The only exceptions are those of NFR-017: on removal or erasure of a Participant the link to the Participant's Individual Wallet is emptied, every note of a Top-up on the Individual Wallet is replaced by a neutral text (UC-023 BR-003), and a note of a Top-up on a Family Wallet is replaced by a neutral text only after the actor doing the removal or erasure confirmed it refers to the Participant (UC-023 BR-008), and Anonymisation deletes the Top-up (UC-037).
