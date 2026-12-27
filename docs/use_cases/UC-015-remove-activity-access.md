# Use Case: Remove Activity Access

## Overview

**Use Case ID:** UC-015  
**Use Case Name:** Remove Activity Access  
**Primary Actor:** Platform Host  
**Goal:** Take away one role of a Staff User on the platform or in an Activity, so that access matches responsibility.  
**Trigger:** Platform Host decides that a Staff User no longer needs a role.  
**Status:** Draft  

**Requirements:** [FR-027, NFR-021](../requirements.md)

## Preconditions

- Platform Host is signed in.

## Main Success Scenario

1. Platform Host selects a User Account.
2. System lists the platform role and every activity role of the User Account.
3. Platform Host selects the role to remove and confirms.
4. System removes the role at once and records the change in the Security Audit Log.
5. System adds a notification to the Notification Centre of the Staff User that names the role and the Activity.

## Alternative Flows

### A1: Primary Supervisor Role

**Trigger:** The selected role is the Primary Supervisor of an Activity (step 3)  
**Flow:**

1. System warns that the Activity will have no Primary Supervisor until a new one is appointed (UC-004).
2. Use case continues at step 4.

### A2: Last Platform Host

**Trigger:** The selected role is the Platform Host role of the last active Platform Host (step 3)  
**Flow:**

1. System refuses the removal (UC-013 BR-002).
2. Use case ends.

## Postconditions

### Success Postconditions

- The Staff User no longer has the removed role.
- Records the Staff User made in that role remain attributed to them.

### Failure Postconditions

- The roles of the User Account remain unchanged.

## Business Rules

### BR-001: Immediate Effect

A removed role grants no access from the moment of removal.
