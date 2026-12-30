# Use Case: Record Refund

## Overview

**Use Case ID:** UC-034  
**Use Case Name:** Record Refund  
**Primary Actor:** Supervisor  
**Goal:** Document that money from a Wallet was returned to a Participant or Family.  
**Trigger:** Supervisor returns remaining money to a Participant or Family.  
**Status:** Draft  

**Requirements:** [FR-085, NFR-008, NFR-017, NFR-022, C-011](../requirements.md)

## Preconditions

- Supervisor (Primary Supervisor or Assistant Supervisor, UC-019 BR-001) is signed in.

## Main Success Scenario

1. Supervisor selects a Participant or a Family Wallet and chooses to record a Refund.
2. System shows the balance and the Available Balance of the Wallet.
3. Supervisor enters the amount returned and an optional note, and confirms.
4. System checks that the Activity is in status Active, Completed, Cancelled or Interrupted and that the amount is greater than 0.00, has at most 2 decimals and does not exceed the Available Balance.
5. System records the Refund with the Wallet, the amount, the date and time, the Supervisor and the note, reduces the balance and shows the new balance.

## Alternative Flows

### A1: Invalid Amount

**Trigger:** The amount is not greater than 0.00, has more than 2 decimals or exceeds the Available Balance (step 4)  
**Flow:**

1. System refuses the amount and shows the Available Balance.
2. Use case continues at step 3.

### A2: Activity Status Does Not Allow Refunds

**Trigger:** The Activity is in status Preparation (step 4)  
**Flow:**

1. System refuses the Refund and states that Refunds are possible in status Active, Completed, Cancelled and Interrupted until Anonymisation.
2. Use case ends.

## Postconditions

### Success Postconditions

- The Refund is recorded and the Wallet balance is lower by its amount.

### Failure Postconditions

- No Refund is recorded and the Wallet balance is unchanged.
- No Refund exceeds the Available Balance.

## Business Rules

### BR-001: Amount

A Refund amount is in euro, greater than 0.00, with at most 2 decimals, and not more than the Available Balance of the Wallet.

### BR-002: When

Refunds can be recorded in status Active, Completed, Cancelled and Interrupted.

### BR-003: Administrative Record

A Refund records that money was returned; the product pays out nothing itself.

### BR-004: Never Edited

A recorded Refund is never changed; a mistake is fixed only by reversing it in full through a separate reversing entry (UC-026 BR-002).
