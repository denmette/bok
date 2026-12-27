# Use Case: Decide Activity Registration Request

## Overview

**Use Case ID:** UC-002  
**Use Case Name:** Decide Activity Registration Request  
**Primary Actor:** Platform Host  
**Secondary Actors:** Email Service  
**Goal:** Approve or reject a pending Activity Registration Request with an explanation the Requester receives.  
**Trigger:** Platform Host opens the pending Activity Registration Requests.  
**Status:** Draft  

**Requirements:** [FR-004, FR-005, FR-006, FR-007](../requirements.md)

## Preconditions

- Platform Host is signed in.

## Main Success Scenario

1. Platform Host opens the list of pending Activity Registration Requests.
2. System lists every pending Activity Registration Request, public and in-app alike, with its submission date.
3. Platform Host selects a request.
4. System displays the details of the request.
5. Platform Host approves the request and enters an explanation.
6. System creates the Activity in status Preparation from the request details and marks the request as approved.
7. Email Service delivers the decision and its explanation to the contact email address of the request; when the Requester has a User Account, System also adds the decision to the Requester's Notification Centre.
8. System offers the Platform Host to appoint the Primary Supervisor of the new Activity (UC-004).

## Alternative Flows

### A1: Reject The Request

**Trigger:** Platform Host rejects the request and enters an explanation (step 5)  
**Flow:**

1. System marks the request as rejected and creates no Activity.
2. Email Service delivers the decision and its explanation as in step 7; when the Requester has a User Account, System also adds the decision to the Requester's Notification Centre.
3. Use case ends.

### A2: Explanation Missing

**Trigger:** Platform Host approves or rejects without an explanation (step 5)  
**Flow:**

1. System refuses the decision and asks for the explanation.
2. Use case continues at step 5.

### A3: No Pending Requests

**Trigger:** No Activity Registration Request is pending (step 2)  
**Flow:**

1. System states that no request waits for a decision.
2. Use case ends.

## Postconditions

### Success Postconditions

- The request is approved and carries the explanation and the deciding Platform Host.
- An Activity in status Preparation exists, not yet available to any Supervisor.
- The decision and its explanation were sent to the contact email address of the request.

### Failure Postconditions

- No request is decided without an explanation.
- No Activity exists for a request that is not approved.

## Business Rules

### BR-001: Mandatory Explanation

Every approval and every rejection carries an explanation that the Requester receives.

### BR-002: Available Only After Assignment

An Activity created from an approved request becomes available to a Supervisor only once its Primary Supervisor assignment is complete (UC-004).

### BR-003: One Decision Per Request

A request is decided once; an approved or rejected request cannot be decided again.
