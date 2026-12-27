# Use Case: Appoint Primary Supervisor

## Overview

**Use Case ID:** UC-004  
**Use Case Name:** Appoint Primary Supervisor  
**Primary Actor:** Platform Host  
**Secondary Actors:** Email Service  
**Goal:** Give an Activity its one named final responsible person, so that the Activity becomes available to operate.  
**Trigger:** Platform Host chooses to appoint or replace the Primary Supervisor of an Activity.  
**Status:** Draft  

**Requirements:** [FR-009, FR-010, FR-105](../requirements.md)

## Preconditions

- Platform Host is signed in.
- The Activity exists and is in status Preparation or Active.

## Main Success Scenario

1. Platform Host selects the Activity and chooses to appoint its Primary Supervisor.
2. System asks for the name and email address of the person.
3. Platform Host enters the name and email address and confirms.
4. System looks for an active User Account with that email address.
5. System assigns the User Account as Primary Supervisor of the Activity and makes the Activity available to that person.
6. System adds a notification to the Notification Centre of the Primary Supervisor, and Email Service delivers an email that names the Activity.

## Alternative Flows

### A1: No Matching User Account

**Trigger:** No active User Account has the entered email address (step 4)  
**Flow:**

1. System creates a User Account in status invited for the person and records the pending Primary Supervisor assignment.
2. Email Service delivers an Invitation that names the Activity.
3. System completes the assignment when the person completes the User Account (UC-010); until then the Activity is not available to anyone as Supervisor.
4. Use case ends.

### A2: Replace The Current Primary Supervisor

**Trigger:** The Activity already has a Primary Supervisor (step 1)  
**Flow:**

1. System shows the current Primary Supervisor and asks the Platform Host to choose the remaining access of that person: Member of the Activity, or no access to the Activity.
2. Platform Host chooses the remaining access and confirms the replacement.
3. Use case continues at step 2.

### A3: Invalid Email Address

**Trigger:** The entered email address is not a valid email address (step 3)  
**Flow:**

1. System refuses the entry and marks the email address.
2. Use case continues at step 3.

## Postconditions

### Success Postconditions

- The Activity has exactly one Primary Supervisor and is available to that person.
- A replaced Primary Supervisor no longer has that role and has exactly the remaining access the Platform Host chose.

### Failure Postconditions

- An Activity never has more than one Primary Supervisor.
- The current Primary Supervisor stays in place until a replacement assignment is complete.

## Business Rules

### BR-001: One Primary Supervisor

Every Activity has at most one Primary Supervisor at any time.

### BR-002: Availability After Assignment

An Activity is available to Supervisors only while its Primary Supervisor assignment is complete.

### BR-003: Replacement

The Platform Host may replace the Primary Supervisor. The former Primary Supervisor loses that role when the replacement assignment is complete; whether they remain a Member or lose all access to the Activity is chosen explicitly during the replacement, never by default.
