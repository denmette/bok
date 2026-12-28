# Use Case: Disable User Account

## Overview

**Use Case ID:** UC-013  
**Use Case Name:** Disable User Account  
**Primary Actor:** Platform Host  
**Secondary Actors:** Email Service  
**Goal:** Remove all access of a person at once when they no longer work with the platform.  
**Trigger:** Platform Host decides that a person no longer needs access.  
**Status:** Draft  

**Requirements:** [FR-025, FR-027, FR-099, FR-115, NFR-021](../requirements.md)

## Preconditions

- Platform Host is signed in.

## Main Success Scenario

1. Platform Host selects the User Account and chooses to disable it.
2. System shows every role and Pending Assignment the User Account has on the platform and in activities, and asks for the reason.
3. Platform Host enters the reason and confirms.
4. System removes the Platform Host role, every Activity role and all Activity access of the User Account, withdraws every Pending Assignment of its email address, disables the User Account and its stored sign-in methods, signs the person out everywhere, closes its access to the Notification Centre, hides its Platform-Level Notifications and stops new ones to it after handing every open one that no other active Platform Host has to the remaining active Platform Hosts, hides the notifications of every removed Activity role and adds an acknowledgement-only notice of each removed role, the Platform Host role included, none of them a Platform-Level Notification, readable once the User Account is restored and without operational data (UC-040 BR-007), and records the disabling with its reason, every removed role and every withdrawn Pending Assignment as Assignment Withdrawn in the Security Audit Log.
5. Email Service delivers an email to the account holder stating that the User Account is disabled, with the reason.

## Alternative Flows

### A1: Primary Supervisor Of An Active, Completed Or Interrupted Activity

**Trigger:** The User Account is Primary Supervisor of an Activity in status Active, Completed or Interrupted (step 2)  
**Flow:**

1. System refuses to disable it and names the activities; the Platform Host appoints a replacement first (UC-004).
2. Use case ends.

### A2: Primary Supervisor Of A Preparation Or Cancelled Activity

**Trigger:** The User Account is Primary Supervisor of an Activity in status Preparation or Cancelled (step 2)  
**Flow:**

1. System warns that each of these activities will have no Primary Supervisor: one in Preparation until a new one is appointed (UC-004), and a Cancelled one stays without one.
2. Use case continues at step 3.

### A3: Last Platform Host

**Trigger:** The User Account is the last active User Account with the Platform Host role (step 2)  
**Flow:**

1. System refuses to disable it and states that another active Platform Host must exist first (BR-002).
2. Use case ends.

### A4: Not Confirmed

**Trigger:** Platform Host does not confirm (step 3)  
**Flow:**

1. System keeps the User Account unchanged.
2. Use case ends.

### A5: Reason Missing

**Trigger:** Platform Host confirms without entering a reason (step 3)  
**Flow:**

1. System refuses the disabling and asks for the reason.
2. Use case continues at step 3.

## Postconditions

### Success Postconditions

- The User Account is disabled, has no Platform Host role, no Activity role and no Pending Assignment recorded before the disabling, and grants no access to any Activity or platform function.
- The reason and every removed role are recorded in the Security Audit Log, which keeps only what NFR-021 requires.
- Its sign-in methods remain stored but cannot be used until the User Account is restored (UC-014).
- Sales, Top-ups, Refunds and decisions the person recorded remain attributed to them.

### Failure Postconditions

- The User Account keeps its status and its roles.
- No Activity in status Active, Completed or Interrupted is left without a Primary Supervisor.
- The platform always keeps at least one active Platform Host.

## Business Rules

### BR-001: Immediate Effect

Disabling ends every open session of the User Account at once; the stored sign-in methods stay but are disabled.

### BR-002: Keep One Platform Host

The last active Platform Host cannot be disabled or lose the Platform Host role; another active Platform Host must exist first. How a User Account is given the Platform Host role is not specified yet (OQ-090).

### BR-003: Primary Supervisor Kept Until Anonymisation

The Primary Supervisor of an Activity in status Active, Completed or Interrupted cannot be disabled, lose the role or lose access until the Platform Host has appointed a replacement (UC-004 BR-001).

### BR-004: Reason For Disabling

A Platform Host always enters a reason when disabling a User Account; only a Platform Host disables a User Account, and the platform never disables one automatically, also not after repeated failed or suspicious sign-ins (UC-011 BR-002). The reason is shown to the account holder in the disabling email and to the Platform Host when restoring (UC-014), and stays in the Security Audit Log under its retention rules (NFR-021).

### BR-005: Roles Removed

Disabling removes the Platform Host role, every Activity role and all Activity access of the User Account, withdraws every Pending Assignment that existed before the disabling, and hides its Platform-Level Notifications (UC-040 BR-007); restoring it enables the sign-in methods only and brings none of the roles or withdrawn Pending Assignments back (UC-014 BR-001). Pending Assignments recorded after the disabling stay pending (UC-008 BR-004) and can be claimed after the restore.
