# Use Case: Request Purchase Exception

## Overview

**Use Case ID:** UC-030  
**Use Case Name:** Request Purchase Exception  
**Primary Actor:** Member, Supervisor  
**Secondary Actors:** Email Service  
**Goal:** Ask a Supervisor to allow a Product that a Purchase Rule blocks, with the money reserved, while the bar keeps running.  
**Trigger:** A Purchase Rule blocks a Product in a Sale and the Participant asks for an Exception (UC-028 A11).  
**Status:** Draft  

**Requirements:** [FR-072, FR-073, FR-074, FR-075, FR-081, FR-101, NFR-008, NFR-018](../requirements.md)

## Preconditions

- The Staff User is signed in, is a Member or a Supervisor of the Selected Activity, and registers a Sale in which a Purchase Rule blocks a Product (UC-028).

## Main Success Scenario

1. Staff User chooses to request an Exception for the blocked Product.
2. System shows the Participant, the Product, the quantity, the applicable rule and the amount.
3. Staff User enters an optional explanation and submits the Approval Request.
4. System closes an overdue Bar Session of the Activity, one whose duration has passed (UC-029 BR-001), as UC-029 steps 2 to 4 do, in a transaction of its own (BR-007); it then checks that no Approval Request for the same Participant and Product is waiting for decision.
5. System checks that the Activity is in status Active and does not count as Completed (UC-006 BR-002), that the Available Balance of the Individual Wallet is not negative and that it covers the amount, counting every Sale and Reservation recorded on the Wallet up to this moment.
6. System creates the Approval Request with status waiting for decision, reserves the amount on the Individual Wallet unless A2 already reserved it on both Wallets, and starts a new Bar Session when none is open (BR-007).
7. System adds an actionable notification to the Notification Centre of every Supervisor of the Activity, and Email Service delivers an email about the Approval Request to each of them.
8. System shows the Approval Request in the queue (UC-032), and the Staff User continues with the next Participant.

## Alternative Flows

### A1: Duplicate Request

**Trigger:** An Approval Request for the same Participant and Product is waiting for decision (step 4)  
**Flow:**

1. System refuses the new request and shows the waiting one.
2. Use case ends.

### A2: Remainder From The Family Wallet

**Trigger:** The Individual Wallet does not cover the amount and the Participant is linked to a Family Wallet whose Available Balance covers the remainder (step 5)  
**Flow:**

1. System asks for explicit confirmation to reserve the remainder on the Family Wallet.
2. Staff User confirms.
3. System reserves the whole Available Balance of the Individual Wallet and the remainder on the Family Wallet (UC-028 BR-006).
4. Use case continues at step 6, which creates the Approval Request without a second Reservation.

### A3: Available Balance Too Low

**Trigger:** The Available Balance does not cover the amount, also together with a linked Family Wallet, or the Staff User does not confirm the Family Wallet (step 5)  
**Flow:**

1. System refuses the Approval Request and shows the shortfall.
2. Use case ends.

### A4: Individual Wallet Negative

**Trigger:** The Available Balance of the Individual Wallet is less than 0.00 (step 5)  
**Flow:**

1. System refuses the Approval Request, also with a Family Wallet, and states that a Supervisor resolves the negative Available Balance first (UC-028 BR-005).
2. Use case ends.

### A5: Activity Not Active

**Trigger:** The Activity is no longer in status Active, or counts as Completed (UC-006 BR-002) (step 5)  
**Flow:**

1. System refuses the Approval Request and states that Approval Requests are possible only while the Activity is Active (UC-007 BR-004).
2. Use case ends.

### A6: Closing The Overdue Bar Session Fails

**Trigger:** Closing the overdue Bar Session cannot be completed, as in UC-029 A1 (step 4)  
**Flow:**

1. System undoes the close as UC-029 A1 step 1 does, creates no Approval Request, reserves nothing and shows "Er ging iets mis bij het afsluiten van de vorige barsessie. Probeer het opnieuw."
2. System tells every Platform Host as UC-029 A1 step 2 does.
3. Use case continues at step 3.

## Postconditions

### Success Postconditions

- The Approval Request is waiting for decision with its Participant, Product, quantity, applicable rule, amount and explanation.
- The amount is reserved, so the Available Balance of the Wallet or Wallets is lower by it.
- Every Supervisor of the Activity has an actionable notification and an email.

### Failure Postconditions

- No amount is reserved without a waiting Approval Request.
- No two Approval Requests for the same Participant and Product wait for decision at the same time.
- When the close of the overdue Bar Session fails (A6), no Approval Request is created, and that Bar Session stays open in the records with its Approval Requests waiting for decision and their Reservations open, as UC-029 A1 leaves it.

## Business Rules

### BR-001: Content

An Approval Request names the Participant, the Product, the quantity, the applicable rule, the amount and an optional explanation, and the Staff User who created it.

### BR-002: Reservation

The amount is reserved from creation until the Approval Request is approved, rejected or cancelled; a Reservation counts against the Available Balance.

### BR-003: No Duplicates

At most one Approval Request per Participant and Product waits for decision at a time.

### BR-004: Bar Keeps Running

Creating an Approval Request never blocks Sales to other Participants.

### BR-005: Recipients

Every Supervisor of the Activity, the Primary Supervisor and each Assistant Supervisor, receives the actionable notification and the email.

### BR-006: No Double Spending

Concurrent Sales and Approval Requests on the same Wallet never reserve or spend more than its Available Balance (NFR-018); the check of step 5 and the Reservation of step 6 happen as one operation.

### BR-007: Bar Session Start

An overdue Bar Session is closed at the start of step 4, before any balance check, as UC-028 BR-007 says; when that close fails, no Approval Request is created (A6). When no Bar Session of the Activity is open, the Approval Request starts a new one for all Members of the Activity.
