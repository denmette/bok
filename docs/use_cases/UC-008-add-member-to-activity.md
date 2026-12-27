# Use Case: Add Member To Activity

## Overview

**Use Case ID:** UC-008  
**Use Case Name:** Add Member To Activity  
**Primary Actor:** Supervisor  
**Secondary Actors:** Email Service, Platform Host  
**Goal:** Give a person Member access to the Selected Activity without revealing anything about other User Accounts.  
**Trigger:** Supervisor chooses to add a Member to the Selected Activity.  
**Status:** Draft  

**Requirements:** [FR-017, FR-034, FR-035, FR-036, NFR-016](../requirements.md)

## Preconditions

- Supervisor is signed in and the Selected Activity is in status Preparation or Active.

## Main Success Scenario

1. Supervisor chooses to add a Member.
2. System asks for the name and email address of the person.
3. Supervisor enters the name and email address and confirms.
4. System records a Pending Assignment with the Member role in the Activity for the entered email address.
5. Email Service delivers a message to the email address that names the Activity: a request to sign in when a User Account uses the address, or an Invitation when none does.
6. System confirms to the Supervisor that the person was invited to the Activity.

## Alternative Flows

### A1: Overlapping Activities

**Trigger:** A User Account uses the email address and its other activities share more than one calendar day with this Activity (step 4)  
**Flow:**

1. System adds an informational, non-blocking warning to the Notification Centre of every Platform Host, naming the person and the overlapping activities.
2. Use case continues at step 5.

### A2: Already Part Of The Team

**Trigger:** A Pending Assignment or a role in this Activity already exists for the email address (step 4)  
**Flow:**

1. System states that the email address was already added to the team of the Activity.
2. Use case ends.

### A3: Invalid Email Address

**Trigger:** The entered email address is not a valid email address (step 3)  
**Flow:**

1. System refuses the entry and marks the email address.
2. Use case continues at step 3.

## Postconditions

### Success Postconditions

- A Pending Assignment with the Member role in the Activity exists for the email address; it becomes an active role when the person signs in (UC-011) or completes the Invitation (UC-010) with that email address.
- The Supervisor received the same confirmation whether or not a User Account uses the address.

### Failure Postconditions

- No role is granted.
- The Supervisor learns nothing about whether a User Account exists.

## Business Rules

### BR-001: No Directory

A Supervisor cannot search or browse User Accounts; a person is identified only by the details the Supervisor enters.

### BR-002: Same Response

The confirmation of step 6 is identical in content and timing, within 100 ms, whether or not a User Account uses the email address. The system never reveals or confirms whether a User Account exists.

### BR-003: Pending Assignment By Email Address

A Pending Assignment is linked to the entered email address, ignoring upper and lower case, and is claimed only by a User Account with that email address when it signs in or completes its Invitation.

### BR-004: Overlap Warning

An overlap of exactly one calendar day raises no warning. An overlap of more than one calendar day raises a warning for the Platform Host only; Supervisors never see it, and it never blocks the assignment.
