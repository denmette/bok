# Use Case: Appoint Assistant Supervisor

## Overview

**Use Case ID:** UC-019  
**Use Case Name:** Appoint Assistant Supervisor  
**Primary Actor:** Primary Supervisor  
**Goal:** Give a Member of the team the rights of a Supervisor, so that the Activity can be run when the Primary Supervisor is away.  
**Trigger:** Primary Supervisor decides that a Member will help run the Activity.  
**Status:** Draft  

**Requirements:** [FR-033, NFR-021](../requirements.md)

## Preconditions

- Primary Supervisor is signed in and the Selected Activity is in status Preparation or Active.

## Main Success Scenario

1. Primary Supervisor chooses to appoint an Assistant Supervisor.
2. System lists the Members of the Activity.
3. Primary Supervisor selects a Member and confirms.
4. System gives the Member the Assistant Supervisor role, records who appointed them and when, records the role change in the Security Audit Log, and adds a notification to their Notification Centre.

## Alternative Flows

### A1: Person Not Yet In The Team

**Trigger:** The person to appoint is not a Member of the Activity (step 2)  
**Flow:**

1. Primary Supervisor adds the person as Member first (UC-008), which records a Pending Assignment.
2. Use case ends; the Primary Supervisor appoints the person once they have claimed the Member role (UC-010 or UC-011).

## Postconditions

### Success Postconditions

- The Staff User is Assistant Supervisor of the Activity, with the same operational and financial rights as the Primary Supervisor.
- The Primary Supervisor remains the named final responsible person.
- The role change is recorded in the Security Audit Log.

### Failure Postconditions

- The roles of the team remain unchanged.

## Business Rules

### BR-001: Same Rights

An Assistant Supervisor may record and correct Top-ups and Refunds, correct Sales, decide Approval Requests and perform every other operational action of a Supervisor. Only appointing an Assistant Supervisor, cancelling or interrupting the Activity (UC-007 BR-001) and receiving the retention warnings stay with the Primary Supervisor.

### BR-002: Several Assistants

An Activity may have more than one Assistant Supervisor.
