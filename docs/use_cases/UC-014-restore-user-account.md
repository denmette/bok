# Use Case: Restore User Account

## Overview

**Use Case ID:** UC-014  
**Use Case Name:** Restore User Account  
**Primary Actor:** Platform Host  
**Goal:** Let a former Staff User return with their disabled User Account.  
**Trigger:** A former Staff User needs access again.  
**Status:** Draft  

**Requirements:** [FR-026, NFR-021](../requirements.md)

## Preconditions

- Platform Host is signed in.

## Main Success Scenario

1. Platform Host searches for the disabled User Account by email address.
2. System shows the disabled User Account and why it was disabled.
3. Platform Host chooses to restore it.
4. System sets the User Account to active, restarts its one-year inactivity period and records the change in the Security Audit Log.
5. System states that the User Account has no activity roles and that roles are granted again through UC-004 or UC-008.

## Alternative Flows

### A1: No Disabled User Account Found

**Trigger:** No disabled User Account uses the email address (step 2)  
**Flow:**

1. System states that no disabled User Account was found and offers to create a new one (UC-009).
2. Use case ends.

## Postconditions

### Success Postconditions

- The User Account is active and has no activity roles.

### Failure Postconditions

- The User Account stays disabled.

## Business Rules

### BR-001: Roles Are Not Restored

Restoring a User Account restores sign-in only; roles and access in activities must be granted again explicitly by the Platform Host (UC-004) or a Supervisor (UC-008).
