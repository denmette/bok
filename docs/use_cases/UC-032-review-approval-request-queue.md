# Use Case: Review Approval Request Queue

## Overview

**Use Case ID:** UC-032  
**Use Case Name:** Review Approval Request Queue  
**Primary Actor:** Member  
**Goal:** See which Participants are waiting for a decision and which requests were decided, so that waiting Participants can be helped.  
**Trigger:** Member wants to know the state of the Approval Requests at the bar.  
**Status:** Draft  

**Requirements:** [FR-079, NFR-008](../requirements.md)

## Preconditions

- Member is signed in and has a role in the Selected Activity.

## Main Success Scenario

1. Member opens the Approval Request queue.
2. System lists the Approval Requests of the current Bar Session of the Selected Activity: the waiting ones first with Participant, Product, amount and waiting time, then the decided and cancelled ones with outcome and reason.
3. Member selects an Approval Request.
4. System shows its details and, when decided, the decision and the reason.

## Alternative Flows

### A1: No Open Bar Session

**Trigger:** No Bar Session of the Selected Activity is open (step 2)  
**Flow:**

1. System states that no Bar Session is open and the queue is empty.
2. Use case ends.

## Postconditions

### Success Postconditions

- The Member sees every Approval Request of the current Bar Session with its state.

### Failure Postconditions

_None — the use case changes no data._

## Business Rules

### BR-001: Queue Scope

The queue shows Approval Requests of the current Bar Session of the Selected Activity only.
