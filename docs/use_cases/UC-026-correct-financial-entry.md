# Use Case: Correct Financial Entry

## Overview

**Use Case ID:** UC-026  
**Use Case Name:** Correct Financial Entry  
**Primary Actor:** Supervisor  
**Goal:** Fix a wrong Top-up, Sale or Refund with an explanation, while the original entry stays visible.  
**Trigger:** Supervisor finds a mistake in a Top-up, Sale or Refund.  
**Status:** Draft  

**Requirements:** [FR-057, FR-070, FR-086, NFR-017, NFR-022](../requirements.md)

## Preconditions

- Supervisor is signed in and the Selected Activity is in status Active, Completed, Cancelled or Interrupted.

## Main Success Scenario

1. Supervisor selects a Top-up, Sale or Refund in the history of a Wallet (UC-027).
2. System shows the entry with its earlier Corrections and the correction choices for its kind.
3. Supervisor chooses the correction, enters the corrected amount or quantities, and enters an explanation.
4. System checks the explanation and shows the balance of the Wallet after the Correction.
5. Supervisor confirms the Correction.
6. System records the Correction linked to the original entry with the Supervisor, the date and time and the explanation, keeps the original unchanged and updates the balance.

## Alternative Flows

### A1: Explanation Missing

**Trigger:** No explanation is entered (step 4)  
**Flow:**

1. System refuses the Correction and asks for the explanation.
2. Use case continues at step 3.

### A2: Balance Becomes Negative

**Trigger:** The Correction makes the balance of the Wallet less than 0.00 (step 4)  
**Flow:**

1. System states that the Wallet will have a negative balance and that new Sales and Approval Requests stay blocked until the balance is high enough again.
2. Use case continues at step 5.

### A3: Entry Already Fully Reversed

**Trigger:** Earlier Corrections already reversed the whole entry (step 2)  
**Flow:**

1. System states that the entry has no amount left to correct.
2. Use case ends.

## Postconditions

### Success Postconditions

- A Correction with explanation is linked to the original entry, and the original entry is unchanged and visible.
- The Wallet balance reflects the Correction, also when it becomes negative.

### Failure Postconditions

- No Correction is recorded without an explanation.
- The original entry is never changed or deleted.

## Business Rules

### BR-001: Mandatory Explanation

Every Correction carries an explanation.

### BR-002: Correction Choices

A Top-up or Refund is corrected by reversing it or by stating the corrected amount. A Sale is corrected by cancelling it as a whole or by reducing the quantity of one or more of its lines; a Correction never increases a Sale.

### BR-003: Negative Balance After Correction

A Correction may make the balance of a Wallet negative when it reverses an earlier financial entry; no approval of the Platform Host is needed. While the Available Balance does not cover a Sale, new Sales and Approval Requests on the Wallet are refused (UC-028 BR-005).

### BR-004: Until Anonymisation

Corrections are possible in status Active, Completed, Cancelled and Interrupted, until the Activity is Anonymised.
