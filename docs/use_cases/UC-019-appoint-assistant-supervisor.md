# Use Case: Appoint Assistant Supervisor

## Overview

**Use Case ID:** UC-019  
**Use Case Name:** Appoint Assistant Supervisor  
**Primary Actor:** Primary Supervisor  
**Goal:** Give a Member of the team the rights of a Supervisor, so that the Activity can be run when the Primary Supervisor is away.  
**Trigger:** Primary Supervisor chooses to appoint an Assistant Supervisor.  
**Status:** Approved  

**Requirements:** [FR-033, FR-101, NFR-008, NFR-009, NFR-021, C-012](../requirements.md)

## Preconditions

- Primary Supervisor is signed in and the Selected Activity is in status Preparation or Active.

## Main Success Scenario

1. System lists the Members of the Activity.
2. Primary Supervisor selects a Member and confirms.
3. System gives the Member the Assistant Supervisor role with the rights of BR-001, records who appointed them and when, records the role change in the Security Audit Log, and adds an acknowledgement-only notification that names the Activity and the new role to their Notification Centre (BR-003).

## Alternative Flows

### A1: Person Not Yet In The Team

**Trigger:** The person to appoint is not a Member of the Activity (step 1)  
**Flow:**

1. Primary Supervisor adds the person as Member first (UC-008), which records a Pending Assignment.
2. Use case ends; the Primary Supervisor appoints the person once they have claimed the Member role (UC-010 or UC-011).

## Postconditions

### Success Postconditions

- The Member is Assistant Supervisor of the Activity, with the rights of BR-001.
- The Primary Supervisor remains the named final responsible person.
- The role change is recorded in the Security Audit Log.

### Failure Postconditions

- No Assistant Supervisor role is granted; after A1 the only change is the Pending Assignment that UC-008 records.

## Business Rules

### BR-001: Same Rights

An Assistant Supervisor may record and correct Top-ups and Refunds, correct Sales, decide Approval Requests and perform every other operational action of a Supervisor. Only appointing an Assistant Supervisor, cancelling or interrupting the Activity (UC-007 BR-001), receiving the retention warnings and receiving the general Activity emails (FR-101) stay with the Primary Supervisor.

### BR-002: Several Assistants

An Activity may have more than one Assistant Supervisor.

### BR-003: Appointment Notification

The new Assistant Supervisor receives the acknowledgement-only notification of step 3. This is an explicit exception to FR-101, under which an Assistant Supervisor receives only action-required notifications.
