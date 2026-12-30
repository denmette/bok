# Use Case: Cancel Approval Request

## Overview

**Use Case ID:** UC-033  
**Use Case Name:** Cancel Approval Request  
**Primary Actor:** Member, Supervisor  
**Goal:** Withdraw a waiting Approval Request when the Participant no longer waits, so that the reserved money is free again.  
**Trigger:** The Participant of a waiting Approval Request leaves the bar or gives up the Product.  
**Status:** Draft  

**Requirements:** [FR-080, NFR-008](../requirements.md)

## Preconditions

- The Staff User is signed in and is the Staff User who created the Approval Request or a Supervisor of its Activity.

## Main Success Scenario

1. Member selects the waiting Approval Request in the queue (UC-032) and chooses to cancel it.
2. System asks for confirmation.
3. Member confirms.
4. System checks that the Approval Request is still waiting for decision.
5. System marks the Approval Request cancelled, releases the Reservation and marks the related Supervisor notifications as handled.

## Alternative Flows

### A1: No Longer Waiting

**Trigger:** The Approval Request was decided or rejected in the meantime (step 4)  
**Flow:**

1. System shows the outcome and cancels nothing.
2. Use case ends.

### A2: Not Confirmed

**Trigger:** The Staff User who cancels does not confirm (step 3)  
**Flow:**

1. System keeps the Approval Request waiting.
2. Use case ends.

### A3: Cancelled By A Supervisor

**Trigger:** A Supervisor, not the Member, chooses to cancel the waiting Approval Request from its notification (step 1)  
**Flow:**

1. Supervisor opens the notification of the Approval Request (UC-040) and chooses to cancel it.
2. Use case continues at step 2, where the Supervisor confirms instead of the Member.

## Postconditions

### Success Postconditions

- The Approval Request is cancelled and its Reservation released.

### Failure Postconditions

- A decided Approval Request is never cancelled.

## Business Rules

### BR-001: Who May Cancel

The Staff User who created the Approval Request and every Supervisor of the Activity may cancel it while it is waiting for decision; other Members may not.
