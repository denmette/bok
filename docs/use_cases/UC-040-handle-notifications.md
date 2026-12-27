# Use Case: Handle Notifications

## Overview

**Use Case ID:** UC-040  
**Use Case Name:** Handle Notifications  
**Primary Actor:** Staff User  
**Goal:** See what happened and act on every notification that needs action, so that no decision depends on email alone.  
**Trigger:** Staff User sees that new notifications are waiting.  
**Status:** Draft  

**Requirements:** [FR-098, NFR-009](../requirements.md)

## Preconditions

- Staff User is signed in.

## Main Success Scenario

1. Staff User opens the Notification Centre.
2. System lists the open notifications of the Selected Activity and of the platform, actionable ones first, each stating what happened, the Activity, whether action is required and the deadline when there is one.
3. Staff User opens an actionable notification.
4. System marks it read and opens the task it concerns.
5. Staff User completes the task.
6. System marks the notification handled and removes it from the open notifications.

## Alternative Flows

### A1: Informational Notification

**Trigger:** The opened notification requires no action (step 3)  
**Flow:**

1. System marks it read and handled.
2. Use case ends.

### A2: Action No Longer Possible

**Trigger:** The task of the notification was completed elsewhere or its deadline has passed (step 4)  
**Flow:**

1. System shows the outcome and marks the notification handled.
2. Use case ends.

## Postconditions

### Success Postconditions

- The notification is read and handled and no longer listed as open.

### Failure Postconditions

- An actionable notification stays open until it is read and handled.

## Business Rules

### BR-001: Actionable Notifications Stay

An actionable notification stays in the open list until it is read and its task is handled.

### BR-002: Content

Every notification states what happened, the Activity concerned and whether action is required, with the deadline when there is one.
