# Use Case: Close Bar Session

## Overview

**Use Case ID:** UC-029  
**Use Case Name:** Close Bar Session  
**Primary Actor:** Scheduler  
**Goal:** End a Bar Session after its duration, so that open Approval Requests do not linger and Purchase Limits start anew with the next Bar Session.  
**Trigger:** The duration of an open Bar Session has passed since it started.  
**Status:** Draft  

**Requirements:** [FR-068, FR-082](../requirements.md)  
**Layers:** Service

## Preconditions

- A Bar Session of an Activity is open (UC-028 or UC-030).

## Main Success Scenario

1. Scheduler signals that the duration of the open Bar Session has passed.
2. System closes the Bar Session and records the closing time.
3. System rejects every Approval Request of the Bar Session that is still waiting for decision and releases its Reservation.
4. System adds a notification with the reason "Bar Session closed" to the Notification Centre of the Member who created each rejected Approval Request, and marks the related Supervisor notifications as handled.

## Alternative Flows

_None — closing depends only on the elapsed duration; no step can fail or branch._

## Postconditions

### Success Postconditions

- The Bar Session is closed; the next Sale or Approval Request starts a new Bar Session with a new Purchase Limit period.
- No Approval Request of the closed Bar Session is waiting for decision, and none of its Reservations remain.

### Failure Postconditions

- No Approval Request is decided after its Bar Session closed.

## Business Rules

### BR-001: Duration

A Bar Session closes when the duration it started with (UC-005 BR-002) has passed since it started, with its first Sale or its first Approval Request, whichever came first.

### BR-002: Close Rejects Open Requests

Closing a Bar Session rejects every Approval Request of that Bar Session still waiting for decision and releases its Reservation.
