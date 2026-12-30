# Use Case: Correct Financial Entry

## Overview

**Use Case ID:** UC-026  
**Use Case Name:** Correct Financial Entry  
**Primary Actor:** Supervisor  
**Goal:** Fix a wrong Top-up, Sale or Refund with an explanation, while the original entry stays visible.  
**Trigger:** Supervisor finds a mistake in a Top-up, Sale or Refund.  
**Status:** Draft  

**Requirements:** [FR-057, FR-070, FR-086, NFR-008, NFR-017, NFR-022](../requirements.md)

## Preconditions

- Supervisor (Primary Supervisor or Assistant Supervisor, UC-019 BR-001) is signed in and the Selected Activity is in status Active, Completed, Cancelled or Interrupted.

## Main Success Scenario

1. Supervisor selects a Top-up, Sale or Refund in the history of a Wallet (UC-027).
2. System shows the entry with its earlier Corrections and the correction choices for its kind.
3. Supervisor chooses the correction allowed for the kind of entry (BR-002), enters the corrected amount or quantities where that correction needs them, and enters an explanation.
4. System checks the explanation and the corrected amount or quantities (BR-006), and shows the balance of the Wallet after the Correction.
5. Supervisor confirms the Correction.
6. System records the Correction linked to the original entry with the Supervisor, the date and time and the explanation, keeps the original unchanged and updates the balance of every Wallet the original entry used.

## Alternative Flows

### A1: Explanation Missing

**Trigger:** No explanation is entered (step 4)  
**Flow:**

1. System refuses the Correction and asks for the explanation.
2. Use case continues at step 3.

### A2: Balance Becomes Negative

**Trigger:** The Correction makes the balance or the Available Balance of the Wallet less than 0.00 (step 4)  
**Flow:**

1. System states that the Wallet will have a negative balance and that new Sales and Approval Requests stay blocked until the balance is high enough again.
2. Use case continues at step 5.

### A3: Entry Already Fully Reversed

**Trigger:** Earlier Corrections already reversed the whole entry (step 2)  
**Flow:**

1. System states that the entry has no amount left to correct.
2. Use case ends.

### A4: Sale Quantity Increased

**Trigger:** A corrected quantity of a Sale line is higher than its current quantity, or is not a whole number of 0 or more (step 4)  
**Flow:**

1. System refuses the Correction, marks the line and states that a Correction never increases a Sale.
2. Use case continues at step 3.

### A5: Invalid Amount

**Trigger:** The corrected Top-up amount is not greater than 0.00, has more than 2 decimals, is greater than 99,999,999.99, or would make the Wallet balance greater than 99,999,999.99 (step 4)  
**Flow:**

1. System refuses the amount and marks it (BR-006); a Top-up recorded in error is reversed instead.
2. Use case continues at step 3.

## Postconditions

### Success Postconditions

- A Correction with explanation is linked to the original entry, and the original entry is unchanged and visible.
- The balance of every Wallet the original entry used reflects the Correction, also when it becomes negative.

### Failure Postconditions

- No Correction is recorded without an explanation.
- No Correction increases a Sale or records a Top-up amount that breaks BR-006.
- The original entry is never changed or deleted.

## Business Rules

### BR-001: Mandatory Explanation

Every Correction carries an explanation.

### BR-002: Correction Choices

A Top-up is corrected by reversing it or by stating the lower or higher corrected amount. A Refund is never edited: it can only be reversed in full by a separate reversing entry. A Sale is corrected by cancelling it as a whole or by reducing the quantity of one or more of its lines; a Correction never increases a Sale.

### BR-003: Negative Balance After Correction

A Correction may make the balance of a Wallet negative when it reverses or reduces an earlier Top-up; no approval of the Platform Host is needed. UC-028 BR-005 then applies to the Participant.

### BR-004: Until Anonymisation

Corrections are possible in status Active, Completed, Cancelled and Interrupted, until the Activity is Anonymised.

### BR-005: Split Sales

A Correction of a Sale paid from an Individual Wallet and a Family Wallet (UC-028 BR-006) reverses the original wallet allocations exactly: cancelling the Sale returns to each Wallet exactly the amount taken from it, and no Wallet gets back more than it paid for the Sale. A reduction of part of a split Sale returns the reduced amount to the Family Wallet first, up to the amount it paid for the Sale, and only the rest to the Individual Wallet, because the Sale took the Individual Wallet first and the Family Wallet second.

### BR-006: Valid Corrected Values

A corrected Top-up amount meets UC-025 BR-003 in full: in euro, greater than 0.00 and at most 99,999,999.99, with at most 2 decimals, and the Wallet balance after the Correction is at most 99,999,999.99 (NFR-022). A corrected Sale quantity is a whole number from 0 up to the current quantity of the line.
