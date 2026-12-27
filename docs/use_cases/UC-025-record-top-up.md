# Use Case: Record Top-up

## Overview

**Use Case ID:** UC-025  
**Use Case Name:** Record Top-up  
**Primary Actor:** Supervisor  
**Goal:** Turn cash received for a Participant or Family into balance on their Wallet.  
**Trigger:** Supervisor has received and checked cash for a Participant or Family.  
**Status:** Draft  

**Requirements:** [FR-056, NFR-017, NFR-022, C-010, C-011](../requirements.md)

## Preconditions

- Supervisor is signed in.

## Main Success Scenario

1. Supervisor selects a Participant or a Family Wallet and chooses to record a Top-up.
2. System checks that the Selected Activity is in status Active and shows the current balance of the Wallet.
3. Supervisor enters the amount received and an optional note, and confirms.
4. System checks the amount.
5. System records the Top-up with the Wallet, the amount, the date and time, the Supervisor and the note, increases the balance and shows the new balance.

## Alternative Flows

### A1: Activity Not Active

**Trigger:** The Selected Activity is not in status Active (step 2)  
**Flow:**

1. System refuses the Top-up and states that Top-ups are recorded only while the Activity is Active.
2. Use case ends.

### A2: Invalid Amount

**Trigger:** The amount is not greater than 0.00 or has more than 2 decimals (step 4)  
**Flow:**

1. System refuses the amount and marks it.
2. Use case continues at step 3.

## Postconditions

### Success Postconditions

- The Top-up is recorded and the Wallet balance is higher by its amount.

### Failure Postconditions

- No Top-up is recorded and the Wallet balance is unchanged.

## Business Rules

### BR-001: Only While Active

A Top-up can be recorded only while the Activity is in status Active.

### BR-002: Cash First

A Top-up is recorded only after the cash has been received and checked; the product handles no online payment.

### BR-003: Amount

A Top-up amount is in euro, greater than 0.00, with at most 2 decimals.

### BR-004: Never Overwritten

A recorded Top-up is never changed or deleted; a mistake is fixed with a Correction (UC-026).
