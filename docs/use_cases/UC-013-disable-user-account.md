# Use Case: Disable User Account

## Overview

**Use Case ID:** UC-013  
**Use Case Name:** Disable User Account  
**Primary Actor:** Platform Host  
**Secondary Actors:** Email Service  
**Goal:** Remove all access of a person at once when they no longer work with the platform.  
**Trigger:** Platform Host decides that a person no longer needs access.  
**Status:** Draft  

**Requirements:** [FR-025, FR-099, NFR-021](../requirements.md)

## Preconditions

- Platform Host is signed in.

## Main Success Scenario

1. Platform Host selects the User Account and chooses to disable it.
2. System shows every role the User Account has on the platform and in activities.
3. Platform Host confirms.
4. System disables the User Account, signs the person out everywhere and records the change in the Security Audit Log.
5. Email Service delivers an email to the account holder stating that the User Account is disabled.

## Alternative Flows

### A1: Primary Supervisor Of An Activity

**Trigger:** The User Account is Primary Supervisor of an Activity that is not Anonymised (step 2)  
**Flow:**

1. System warns that each of these activities will have no Primary Supervisor until a new one is appointed (UC-004).
2. Use case continues at step 3.

### A2: Last Platform Host

**Trigger:** The User Account is the last active User Account with the Platform Host role (step 2)  
**Flow:**

1. System refuses to disable it.
2. Use case ends.

### A3: Not Confirmed

**Trigger:** Platform Host does not confirm (step 3)  
**Flow:**

1. System keeps the User Account unchanged.
2. Use case ends.

## Postconditions

### Success Postconditions

- The User Account is disabled and grants no access to any Activity or platform function.
- Sales, Top-ups, Refunds and decisions the person recorded remain attributed to them.

### Failure Postconditions

- The User Account keeps its status and its roles.
- The platform always keeps at least one active Platform Host.

## Business Rules

### BR-001: Immediate Effect

Disabling ends every open session of the User Account at once.

### BR-002: Keep One Platform Host

The last active Platform Host cannot be disabled.
