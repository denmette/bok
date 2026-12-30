# Use Case: Decide Approval Request

## Overview

**Use Case ID:** UC-031  
**Use Case Name:** Decide Approval Request  
**Primary Actor:** Supervisor  
**Goal:** Approve or reject an Approval Request remotely with a reason, so that the waiting Participant gets the Product or the Staff User who asked can tell them why not.  
**Trigger:** Supervisor receives the notification of a new Approval Request.  
**Status:** Draft  

**Requirements:** [FR-076, FR-077, FR-078, FR-084, FR-118, NFR-008, NFR-017](../requirements.md)

## Preconditions

- Supervisor (Primary Supervisor or Assistant Supervisor, UC-019 BR-001) is signed in.

## Main Success Scenario

1. Supervisor opens the notification of the Approval Request; when its Activity is not the Selected Activity, System first makes it the Selected Activity (UC-040 BR-005), and a Supervisor without a role in it can only acknowledge the notification (UC-040 A4).
2. System shows the Participant, the Product, the quantity, the applicable rule, the amount, the explanation of the Staff User who created it and the time left in the Bar Session.
3. Supervisor approves the Approval Request and enters a reason.
4. System checks that the Approval Request is still waiting for decision and that its Bar Session is open and its Activity does not count as Completed (BR-002), and for an approval also that the Product is active in an active Category and that the Individual Wallet of the Participant is not negative (UC-028 BR-005).
5. System completes the Sale of the Product from the Reservation, recorded with the Staff User who created the Approval Request as the Staff User who recorded it and the deciding Supervisor as decision-maker, and records the Exception with reason, Participant, Product, applicable rule, deciding Supervisor and time of the decision.
6. System marks the notification as handled for every Supervisor and adds a notification with the decision and the reason to the Notification Centre of the Staff User who created the Approval Request.

## Alternative Flows

### A1: Reject

**Trigger:** Supervisor rejects the Approval Request and enters a reason (step 3)  
**Flow:**

1. System checks the Approval Request as in step 4.
2. System marks it rejected, releases the Reservation and records the decision with reason, deciding Supervisor and time.
3. Use case continues at step 6.

### A2: Reason Missing

**Trigger:** Supervisor approves or rejects without a reason (step 3)  
**Flow:**

1. System refuses the decision and asks for the reason.
2. Use case continues at step 3.

### A3: No Longer Waiting

**Trigger:** The Approval Request was already decided or cancelled, or was rejected because its Bar Session closed or its Activity ended or was interrupted, or its Bar Session's duration has passed (UC-029 BR-001), or its Activity counts as Completed (UC-006 BR-002) (step 4)  
**Flow:**

1. System shows the outcome of the Approval Request, or that its Bar Session is closed when the close run has not rejected it yet, and records no decision.
2. Use case ends.

### A4: Product Taken Off Sale

**Trigger:** Supervisor approves, but the Product or its Category was set inactive after the request was created (step 4)  
**Flow:**

1. System refuses the approval, rejects the Approval Request with the reason that the Product is no longer sold, releases the Reservation and records the rejection with the Supervisor who tried to approve as decision-maker, that reason and the time.
2. Use case continues at step 6.

### A5: Individual Wallet Negative

**Trigger:** Supervisor approves, but the Individual Wallet of the Participant became negative after the request was created (step 4)  
**Flow:**

1. System refuses the approval, rejects the Approval Request with the reason that the Individual Wallet is negative, releases the Reservation and records the rejection with the Supervisor who tried to approve as decision-maker, that reason and the time.
2. Use case continues at step 6.

## Postconditions

### Success Postconditions

- The Approval Request is approved or rejected with reason, deciding Supervisor and time.
- After approval, the Sale is recorded with the Staff User who created the request as recorder and the deciding Supervisor as decision-maker, and the Reservation became the Sale amount; after rejection, the Reservation is released.
- The Staff User who created the request has a notification with the decision and the reason.

### Failure Postconditions

- An Approval Request is decided at most once.
- No Approval Request is decided after its Bar Session closed.

## Business Rules

### BR-001: Reason Mandatory

Every approval and every rejection carries a reason.

### BR-002: Only During The Bar Session

An Approval Request can be decided only while its Bar Session is open (UC-029 BR-002) and while its Activity does not count as Completed (UC-006 BR-002); a Bar Session whose duration has passed counts as closed, whether or not the close run has closed it yet (UC-029 BR-001).

### BR-003: First Decision Counts

When several Supervisors respond, the first successfully stored decision applies; later decisions are rejected as in A3.

### BR-004: Approved Units Do Not Count

The units of an approved Exception do not count toward the normal Purchase Limit of the Bar Session (UC-028 BR-003).

### BR-005: Recorder And Decision-Maker

A Sale completed from an approved Approval Request names the Staff User who created the request as the Staff User who recorded it; the deciding Supervisor is stored separately as decision-maker of the Exception. A Supervisor may decide any Approval Request of their Activity, also one they created themselves (UC-030).
