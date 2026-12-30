# Use Case: Review Closing Overview

## Overview

**Use Case ID:** UC-035  
**Use Case Name:** Review Closing Overview  
**Primary Actor:** Supervisor  
**Goal:** Know which Wallets still have a positive Available Balance to refund, and which have a negative balance, so that the closing tasks can be finished before Anonymisation.  
**Trigger:** Supervisor prepares the closing of the Activity.  
**Status:** Draft  

**Requirements:** [FR-087, FR-110, NFR-008](../requirements.md)

## Preconditions

- Supervisor is signed in and the Selected Activity is in status Active, Completed, Cancelled or Interrupted.

## Main Success Scenario

1. Supervisor opens the closing overview of the Selected Activity.
2. System shows the End-of-Activity Policy, the Anonymisation date, the total remaining balance, and the refund tasks: every Wallet whose Available Balance is greater than 0.00.
3. System shows, in a separate list, every Wallet with a negative balance and its negative amount.
4. Supervisor selects a Wallet of the refund tasks.
5. System opens the Refund of that Wallet (UC-034).

## Alternative Flows

### A1: Review A Negative Balance

**Trigger:** Supervisor selects a Wallet with a negative balance (step 4)  
**Flow:**

1. System opens the history of the Wallet (UC-027) with the Correction that made the balance negative.
2. Use case ends.

### A2: Nothing Left To Close

**Trigger:** No Wallet has an Available Balance greater than 0.00 and no Wallet has a negative balance (step 2)  
**Flow:**

1. System states that no closing task remains.
2. Use case ends.

## Postconditions

### Success Postconditions

- The Supervisor sees every refund task and, separately, every Wallet with a negative balance and its amount.

### Failure Postconditions

_None — the use case changes no data._

## Business Rules

### BR-001: Refund Task

A Wallet is a refund task while its Available Balance is greater than 0.00, whatever Refunds were recorded on it before; it leaves the list only once its positive Available Balance has been fully refunded. A reversed Refund (UC-026 BR-002) counts as not recorded.

### BR-002: Negative Balances Apart

A Wallet with a negative balance is never a refund task; it is listed separately with its negative amount for the Supervisor's review.
