# Use Case: Remove Member From Activity

## Overview

**Use Case ID:** UC-020  
**Use Case Name:** Remove Member From Activity  
**Primary Actor:** Supervisor  
**Goal:** End a team member's access to the Selected Activity, or withdraw a Pending Assignment, when the person no longer helps, for example after leaving early.  
**Trigger:** Supervisor decides that a team member no longer needs access.  
**Status:** Draft  

**Requirements:** [FR-037, NFR-008, NFR-021](../requirements.md)

## Preconditions

- Supervisor is signed in and the Selected Activity is not Anonymised.

## Main Success Scenario

1. Supervisor opens the team of the Selected Activity.
2. System lists the Members and Assistant Supervisors of the Activity and the Pending Assignments not yet claimed.
3. Supervisor selects a Member or Assistant Supervisor, chooses to remove them and confirms.
4. System removes their role in the Activity at once, records the access removal in the Security Audit Log and adds an acknowledgement-only notification to their Notification Centre that their access was removed, which they can still read without access to the Activity; their other notifications of the Activity are hidden, except Platform-Level Notifications (UC-040 BR-003, BR-007).

## Alternative Flows

### A1: Primary Supervisor Selected

**Trigger:** The selected person is the Primary Supervisor (step 3)  
**Flow:**

1. System refuses the removal and states that only the Platform Host can replace the Primary Supervisor (UC-004).
2. Use case ends.

### A2: Withdraw A Pending Assignment

**Trigger:** Supervisor selects a Pending Assignment as Member and withdraws it (step 3)  
**Flow:**

1. System removes the Pending Assignment and records the withdrawal in the Security Audit Log; a later sign-in or Invitation with that email address grants no role in the Activity.
2. Use case ends.
### A3: Pending Assignment As Primary Supervisor

**Trigger:** Supervisor selects a Pending Assignment as Primary Supervisor to withdraw (step 3)  
**Flow:**

1. System refuses the withdrawal and states that only the Platform Host can change the Primary Supervisor (UC-004).
2. Use case ends.

## Postconditions

### Success Postconditions

- The person has no access to the Activity, or the withdrawn Pending Assignment no longer exists.
- Sales and other records they made remain attributed to them.
- The access removal is recorded in the Security Audit Log.

### Failure Postconditions

- The team of the Activity remains unchanged.

## Business Rules

### BR-001: Access Only

Removing a team member changes access only; it records nothing about attendance or presence.
