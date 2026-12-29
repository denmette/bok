# Use Case: Close Bar Session

## Overview

**Use Case ID:** UC-029  
**Use Case Name:** Close Bar Session  
**Primary Actor:** Scheduler  
**Secondary Actors:** Platform Host, Email Service  
**Goal:** End a Bar Session after its duration, so that open Approval Requests do not linger and Purchase Limits start anew with the next Bar Session.  
**Trigger:** The duration of an open Bar Session has passed since it started.  
**Status:** Approved  

**Requirements:** [FR-068, FR-082, FR-084, FR-100, NFR-009, NFR-015, C-012](../requirements.md)  
**Layers:** Service

## Preconditions

- A Bar Session of an Activity is open (UC-028 or UC-030).

## Main Success Scenario

1. Scheduler starts the close run, which picks every open Bar Session whose duration has passed since it started (BR-001).
2. System closes each picked Bar Session in a transaction of its own (BR-003) and records the closing time.
3. System rejects every Approval Request of the Bar Session that is still waiting for decision, with the decision reason "Barsessie gesloten", shown in Dutch from the translation files (C-012), the decision time and no decision-maker, and releases its Reservations.
4. System adds an acknowledgement-only notification to the Notification Centre of the Staff User who created each rejected Approval Request, naming the Activity, the Participant, the Product and the reason "Barsessie gesloten", in Dutch from the translation files (C-012), and marks the related Supervisor notifications as handled.
5. System records the run with its start and end time, the number of Bar Sessions it closed and the number it could not close.

## Alternative Flows

### A1: Closing One Bar Session Fails

**Trigger:** Closing one Bar Session, rejecting its Approval Requests, releasing their Reservations or adding its notifications cannot be completed (step 2)  
**Flow:**

1. System undoes every change of this run for that Bar Session (BR-003): it stays open in the records, its Approval Requests stay waiting for decision with their Reservations open, and none of its notifications is added; it still counts as closed (BR-001).
2. System adds an acknowledgement-only technical notification to the Notification Centre of every Platform Host as a Platform-Level Notification, naming the Activity and stating that the Bar Session is closed again at the next run (UC-040 BR-006), and Email Service delivers an email about the problem (FR-100).
3. System keeps the Bar Session due; the next run picks it again in step 1.
4. Use case continues at step 2 with the next picked Bar Session.

## Postconditions

### Success Postconditions

- The Bar Session is closed; the next Sale or Approval Request starts a new Bar Session with a new Purchase Limit period.
- No Approval Request of the closed Bar Session is waiting for decision; each was rejected with the reason "Barsessie gesloten" and its Reservations are released.
- The Staff User who created each rejected Approval Request has a notification, and the run is recorded.

### Failure Postconditions

- No Approval Request is decided after its Bar Session closed.
- A Bar Session whose close failed stays open in the records with its Approval Requests and Reservations unchanged; no part of a failed close takes effect.
- A failure for one Bar Session never stops the close of the other due Bar Sessions; the failed one is closed at the next run, and every Platform Host is told of it.

## Business Rules

### BR-001: Duration

A Bar Session closes when the duration it started with (UC-005 BR-002) has passed since it started, with its first Sale or its first Approval Request, whichever came first. From that moment the Bar Session counts as closed for UC-028, UC-030 and UC-031, whether or not the run has closed it yet.

### BR-002: Close Rejects Open Requests

Closing a Bar Session rejects every Approval Request of that Bar Session still waiting for decision with the reason "Barsessie gesloten", shown in Dutch from the translation files (C-012), and releases its Reservations.

### BR-003: One Bar Session At A Time

The run closes each Bar Session in a transaction of its own: the close, the rejection of its Approval Requests, the release of their Reservations and its notifications take effect together, or none. A failure for one Bar Session does not stop the close of the others; that Bar Session stays due for the next run, and every Platform Host is told (A1).
