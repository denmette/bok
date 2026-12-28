# Use Case: Add Member To Activity

## Overview

**Use Case ID:** UC-008  
**Use Case Name:** Add Member To Activity  
**Primary Actor:** Supervisor  
**Secondary Actors:** Email Service, Platform Host  
**Goal:** Give a person Member access to the Selected Activity without revealing anything about other User Accounts.  
**Trigger:** Supervisor chooses to add a Member to the Selected Activity.  
**Status:** Draft  

**Requirements:** [FR-017, FR-034, FR-035, FR-036, FR-113, NFR-016, NFR-021](../requirements.md)

## Preconditions

- Supervisor is signed in and the Selected Activity is in status Preparation or Active.

## Main Success Scenario

1. Supervisor chooses to add a Member.
2. System asks for the name and email address of the person.
3. Supervisor enters the name and email address and confirms.
4. System records a Pending Assignment with the Member role in the Activity for the entered email address and records it in the Security Audit Log.
5. System finds an active User Account with that email address, and Email Service delivers a message naming the Activity that asks the person to sign in.
6. System confirms to the Supervisor that the person was invited to the Activity.

## Alternative Flows

### A1: No User Account

**Trigger:** No User Account has the entered email address (step 5)  
**Flow:**

1. System creates a User Account in status invited for the email address and records the creation in the Security Audit Log.
2. Email Service delivers an Invitation that names the Activity.
3. Use case continues at step 6.

### A2: Invited User Account

**Trigger:** A User Account in status invited has the entered email address (step 5)  
**Flow:**

1. Email Service delivers a new single-use Invitation that names the Activity and is valid for 14 days, and System makes every earlier Invitation link of that User Account invalid at once (UC-043 BR-002).
2. Use case continues at step 6.

### A3: Disabled User Account

**Trigger:** A disabled User Account has the entered email address (step 5)  
**Flow:**

1. System sends no email and adds a notification to the Notification Centre of every Platform Host as a Platform-Level Notification that names the Activity, the email address and the Pending Assignment (UC-040 BR-004).
2. Use case continues at step 6.

### A4: Overlapping Activities

**Trigger:** An active User Account uses the email address and its other activities share more than one calendar day with this Activity (step 5)  
**Flow:**

1. System adds an informational, non-blocking warning to the Notification Centre of every Platform Host as a Platform-Level Notification, naming the person and the overlapping activities (UC-040 BR-004).
2. Use case continues at step 6.

### A5: Already Part Of The Team

**Trigger:** A Pending Assignment or a role in this Activity already exists for the email address (step 4)  
**Flow:**

1. System states that the email address was already added to the team of the Activity and offers to resend the message (UC-043).
2. Use case ends.

### A6: Invalid Email Address

**Trigger:** The entered email address is not a valid email address (step 3)  
**Flow:**

1. System refuses the entry and marks the email address.
2. Use case continues at step 3.

## Postconditions

### Success Postconditions

- A Pending Assignment with the Member role in the Activity exists for the email address, unless the Platform Host promotes it or, for an active User Account, replaces it by the Primary Supervisor role (UC-004 A7, A8); it becomes an active role when the person signs in (UC-011) or completes the Invitation (UC-010) with that email address.
- The Supervisor received the same confirmation whatever the state of a User Account with that address.
- The Pending Assignment is recorded in the Security Audit Log.

### Failure Postconditions

- No role is granted.
- No second User Account is created for an email address.
- No expired or used Invitation link becomes valid again.
- The Supervisor learns nothing about whether a User Account exists or in which state it is.

## Business Rules

### BR-001: No Directory

A Supervisor cannot search or browse User Accounts; a person is identified only by the details the Supervisor enters.

### BR-002: Same Response

The confirmation of step 6 is identical in content and timing, within 100 ms, whatever the state of a User Account with the email address. The system never reveals or confirms to the Supervisor whether a User Account exists.

### BR-003: Pending Assignment By Email Address

A Pending Assignment is linked to the entered email address, ignoring upper and lower case, and is claimed by the User Account with that email address at its next sign-in or when it completes its Invitation. While unclaimed, the Platform Host can promote it to Primary Supervisor (UC-004 A7); it then stays the one Pending Assignment of that email address in the Activity. When the User Account is active, that appointment replaces it at once by the Primary Supervisor role (UC-004 A8).

### BR-004: Disabled User Account

For a disabled User Account the Pending Assignment is kept and every Platform Host is notified; no email is sent while the User Account is disabled. Restoring it (UC-014) sends the message.

### BR-005: Overlap Warning

An overlap of exactly one calendar day raises no warning. An overlap of more than one calendar day raises a warning for the Platform Host only; Supervisors never see it, and it never blocks the assignment.
