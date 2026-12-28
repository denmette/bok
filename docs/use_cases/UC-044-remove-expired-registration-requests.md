# Use Case: Remove Expired Registration Requests

## Overview

**Use Case ID:** UC-044  
**Use Case Name:** Remove Expired Registration Requests  
**Primary Actor:** Scheduler  
**Goal:** Remove every Activity Registration Request whose confirmation link expired unconfirmed, so that no unconfirmed contact data is kept.  
**Trigger:** A new calendar day starts in the Europe/Brussels time zone, the platform default (C-022).  
**Status:** Draft  

**Requirements:** [FR-104, FR-116, C-022](../requirements.md)  
**Layers:** Service

## Preconditions

- Public Activity Registration Requests are stored with their status and the time their confirmation link was sent (UC-001).

## Main Success Scenario

1. Scheduler starts the daily cleanup run.
2. System selects every Activity Registration Request that is still unconfirmed and whose confirmation link was sent more than 7 days ago.
3. System removes each selected request with its contact details and makes its confirmation link invalid.
4. System records the number of removed requests and the time of the run, without any content of the removed requests.

## Alternative Flows

### A1: Nothing To Remove

**Trigger:** No unconfirmed request has an expired confirmation link (step 2)  
**Flow:**

1. System records the run with zero removed requests.
2. Use case ends.

## Postconditions

### Success Postconditions

- No unconfirmed Activity Registration Request with an expired confirmation link exists.
- The run is recorded with its time and the number of removed requests.

### Failure Postconditions

- No pending, approved or rejected Activity Registration Request is removed.
- No Participant data is stored or recorded.

## Business Rules

### BR-001: Only Expired Unconfirmed Requests

Only a request whose confirmation link expired before it was confirmed is removed (UC-001 BR-003), public or submitted from the operational application with another contact email address (UC-001 BR-006); a request confirmed or reviewed, or submitted from the operational application without a confirmation link, is never removed by this run.

### BR-002: No Participant Data

The run handles contact details of requests only and records no Participant data (UC-001 BR-001).
