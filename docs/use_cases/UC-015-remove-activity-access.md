# Use Case: Remove Activity Access

## Overview

**Use Case ID:** UC-015  
**Use Case Name:** Remove Activity Access  
**Primary Actor:** Platform Host  
**Goal:** Take away one role of a Staff User on the platform or in an Activity, so that access matches responsibility.  
**Trigger:** Platform Host decides that a Staff User no longer needs a role.  
**Status:** Draft  

**Requirements:** [FR-027, FR-115, NFR-008, NFR-021](../requirements.md)

## Preconditions

- Platform Host is signed in.

## Main Success Scenario

1. Platform Host selects a User Account.
2. System lists the platform role and every activity role of the User Account.
3. Platform Host selects the role to remove and confirms.
4. System removes the role at once and records the change in the Security Audit Log; for the Platform Host role it hides every Platform-Level Notification of the User Account and adds every open one that no remaining active Platform Host has for each of them, and for an Activity role it hides the notifications of that Activity, except Platform-Level Notifications (UC-040 BR-007).
5. System adds an acknowledgement-only notification, which is not a Platform-Level Notification, to the Notification Centre of the Staff User that names the role and, for an Activity role, the Activity, without operational data of the Activity.

## Alternative Flows

### A1: Primary Supervisor Of An Active, Completed Or Interrupted Activity

**Trigger:** The selected role is the Primary Supervisor of an Activity in status Active, Completed or Interrupted (step 3)  
**Flow:**

1. System refuses the removal; the Platform Host replaces the Primary Supervisor instead (UC-004).
2. Use case ends.

### A2: Primary Supervisor Of A Preparation Or Cancelled Activity

**Trigger:** The selected role is the Primary Supervisor of an Activity in status Preparation or Cancelled (step 3)  
**Flow:**

1. System warns that the Activity will have no Primary Supervisor: in Preparation until a new one is appointed (UC-004); a Cancelled Activity stays without one.
2. Use case continues at step 4.

### A3: Last Platform Host

**Trigger:** The selected role is the Platform Host role of the last active Platform Host (step 3)  
**Flow:**

1. System refuses the removal and states that another active Platform Host must exist first (UC-013 BR-002).
2. Use case ends.

## Postconditions

### Success Postconditions

- The Staff User no longer has the removed role.
- Records the Staff User made in that role remain attributed to them.

### Failure Postconditions

- The roles of the User Account remain unchanged.
- No Activity in status Active, Completed or Interrupted is left without a Primary Supervisor.

## Business Rules

### BR-001: Immediate Effect

A removed role grants no access from the moment of removal, also not through notifications (UC-040 BR-007).

### BR-002: Primary Supervisor Kept Until Anonymisation

UC-013 BR-003 applies to removing the Primary Supervisor role.
