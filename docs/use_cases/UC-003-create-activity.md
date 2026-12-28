# Use Case: Create Activity

## Overview

**Use Case ID:** UC-003  
**Use Case Name:** Create Activity  
**Primary Actor:** Platform Host  
**Goal:** Create an Activity directly, without an Activity Registration Request.  
**Trigger:** Platform Host decides to set up an Activity that was agreed outside the platform.  
**Status:** Reviewed  

**Requirements:** [FR-008](../requirements.md)

## Preconditions

- Platform Host is signed in.

## Main Success Scenario

1. Platform Host chooses to create an Activity.
2. System displays the form for activity name, planned start date, planned end date and location.
3. Platform Host enters the details and confirms.
4. System checks that every detail is present and that the dates are valid.
5. System creates the Activity in status Preparation and offers to appoint its Primary Supervisor (UC-004).

## Alternative Flows

### A1: Missing Or Invalid Details

**Trigger:** A detail is missing or a date is invalid (step 4)  
**Flow:**

1. System marks each missing or invalid detail with the reason.
2. Use case continues at step 3.

## Postconditions

### Success Postconditions

- An Activity in status Preparation exists without Participant data and without a Primary Supervisor.

### Failure Postconditions

- No Activity is created.

## Business Rules

### BR-001: Valid Dates

The dates follow UC-001 BR-002.

### BR-002: Available Only After Assignment

The Activity becomes available to a Supervisor as UC-002 BR-002 states.
