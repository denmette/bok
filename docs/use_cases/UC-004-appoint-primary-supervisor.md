# Use Case: Appoint Primary Supervisor

## Overview

**Use Case ID:** UC-004  
**Use Case Name:** Appoint Primary Supervisor  
**Primary Actor:** Platform Host  
**Secondary Actors:** Email Service  
**Goal:** Give an Activity its one named final responsible person, so that the Activity becomes available to operate.  
**Trigger:** Platform Host chooses to appoint or replace the Primary Supervisor of an Activity.  
**Status:** Approved  

**Requirements:** [FR-009, FR-010, FR-105, FR-113, FR-115, NFR-021](../requirements.md)

## Preconditions

- Platform Host is signed in.
- The Activity exists and is in status Preparation, Active, Completed or Interrupted.

## Main Success Scenario

1. Platform Host selects the Activity and chooses to appoint its Primary Supervisor.
2. System offers to search all User Accounts of the platform (BR-007) or to enter the name and email address of the person.
3. Platform Host selects a User Account from the search results, or enters the name and email address, and confirms.
4. System looks for the selected User Account, or a User Account with the entered email address, and finds an active one.
5. System assigns the User Account as Primary Supervisor of the Activity, in the same operation gives a replaced Primary Supervisor the remaining access chosen in A4 (BR-003), makes the Activity available to that person, closes the open notification group that the Activity has no Primary Supervisor (UC-006 A1) as Completed Elsewhere (UC-040 BR-008), and records the role change in the Security Audit Log.
6. System adds a notification to the Notification Centre of the Primary Supervisor, and Email Service delivers an email that names the Activity.

## Alternative Flows

### A1: No User Account

**Trigger:** No User Account has the entered email address (step 4)  
**Flow:**

1. System creates a User Account in status invited for the person, records a Pending Assignment as Primary Supervisor, and records the creation and the Pending Assignment in the Security Audit Log.
2. Email Service delivers an Invitation that names the Activity.
3. Use case ends.

### A2: Invited User Account

**Trigger:** The User Account is in status invited and no Pending Assignment for it exists in the Activity (step 4)  
**Flow:**

1. System records a Pending Assignment as Primary Supervisor for that User Account and records it in the Security Audit Log.
2. Email Service delivers a new single-use Invitation that names the Activity and is valid for 14 days, and System makes every earlier Invitation link of that User Account invalid at once (UC-043 BR-002).
3. Use case ends.

### A3: Disabled User Account

**Trigger:** The User Account is disabled and no Pending Assignment for it exists in the Activity (step 4)  
**Flow:**

1. System records a Pending Assignment as Primary Supervisor for that User Account and in the Security Audit Log, sends no email, adds a notification to the Notification Centre of every Platform Host as a Platform-Level Notification (FR-113), and states that the User Account is disabled and that restoring it (UC-014) sends the notification.
2. Use case ends.

### A4: Replace The Current Primary Supervisor

**Trigger:** The Activity already has a Primary Supervisor (step 1)  
**Flow:**

1. System shows the current Primary Supervisor and asks the Platform Host to choose the remaining access of that person: Member of the Activity, or no access to the Activity.
2. Platform Host chooses the remaining access and confirms the replacement.
3. Use case continues at step 2.

### A5: Invalid Email Address

**Trigger:** The entered email address is not a valid email address (step 3)  
**Flow:**

1. System refuses the entry and marks the email address.
2. Use case continues at step 3.
### A6: Existing Role In The Activity

**Trigger:** The active User Account already has a Member or Assistant Supervisor role in the Activity (step 4)  
**Flow:**

1. System replaces that role with the Primary Supervisor role in one operation, so that the User Account keeps one role in the Activity, gives a replaced Primary Supervisor the remaining access chosen in A4 (BR-003), makes the Activity available to that person, closes the open notification group that the Activity has no Primary Supervisor as Completed Elsewhere (UC-040 BR-008), and records the role change in the Security Audit Log.
2. Use case continues at step 6.
### A7: Existing Pending Assignment

**Trigger:** An unclaimed Pending Assignment for the email address of the User Account already exists in the Activity, and the User Account is invited or disabled (step 4)  
**Flow:**

1. System changes the role of that Pending Assignment to Primary Supervisor instead of recording a second one, and records the change in the Security Audit Log.
2. When the User Account is invited, Email Service delivers a new single-use Invitation for the Primary Supervisor role that names the Activity and is valid for 14 days, and System makes every earlier Invitation link of that User Account invalid at once (UC-043 BR-002); for a disabled User Account no email is sent, System adds a notification to the Notification Centre of every Platform Host as a Platform-Level Notification (FR-113) and states that the User Account is disabled and that restoring it (UC-014) sends the notification, as in A3 (BR-004).
3. Use case ends.
### A8: Active User Account With A Pending Assignment

**Trigger:** The active User Account found has an unclaimed Pending Assignment in the Activity (step 4)  
**Flow:**

1. System replaces that Pending Assignment with the Primary Supervisor role in one operation, instead of recording a second one, gives a replaced Primary Supervisor the remaining access chosen in A4 (BR-003), makes the Activity available to that person, closes the open notification group that the Activity has no Primary Supervisor as Completed Elsewhere (UC-040 BR-008), sends no Invitation, and records the role change in the Security Audit Log.
2. Use case continues at step 6.

## Postconditions

### Success Postconditions

- The Activity has exactly one Primary Supervisor and is available to that person.
- A replaced Primary Supervisor no longer has that role and has exactly the remaining access the Platform Host chose.
- The role change is recorded in the Security Audit Log.
- A User Account that had a Member or Assistant Supervisor role in the Activity has only the Primary Supervisor role there (A6).
- After A8 the User Account has the Primary Supervisor role at once, as in step 5.
- After A1, A2, A3 or A7, one Pending Assignment as Primary Supervisor exists instead; it becomes the role when the person completes the Invitation (UC-010), signs in (UC-011) or, for a disabled User Account, is restored (UC-014) and then signs in or, when never completed, completes the Invitation.

### Failure Postconditions

- An Activity never has more than one Primary Supervisor.
- The current Primary Supervisor stays in place until the replacement assignment is complete.
- No second User Account is created for an email address, and no second Pending Assignment for the same email address and Activity.
- No expired or used Invitation link becomes valid again.

## Business Rules

### BR-001: One Primary Supervisor

Every Activity has at most one Primary Supervisor at any time. An Activity in status Active, Completed or Interrupted always has one until Anonymisation; only an Activity in status Preparation, or Cancelled from Preparation, may have none.

### BR-002: Availability After Assignment

An Activity is available to Supervisors only once its Primary Supervisor assignment is complete. UC-002 and UC-003 cite this rule.

### BR-003: Replacement

The former Primary Supervisor loses that role when the replacement assignment is complete; until then the former Primary Supervisor stays in place. Whether they remain a Member or lose all access to the Activity is chosen explicitly during the replacement, never by default. A former Primary Supervisor who loses all access receives the acknowledgement-only notification "Je bent niet langer hoofdleiding van <activiteit> en hebt geen toegang meer. Is dit een vergissing? Neem contact op met de Platform Host.", without operational data, and their other notifications of the Activity are hidden (UC-040 BR-007).

### BR-004: Pending Assignment

An appointment of a User Account in status invited or disabled is a Pending Assignment. It becomes the active role when the person completes the Invitation (UC-010) or signs in (UC-011); for a disabled User Account no email is sent until it is restored (UC-014).

### BR-005: Existing Role Replaced

A User Account has one role per Activity. When the appointed User Account already is a Member or Assistant Supervisor of the Activity, that role is replaced by the Primary Supervisor role and the old role is removed; BR-001 still applies.

### BR-006: Existing Pending Assignment Promoted

An email address has at most one Pending Assignment per Activity. When the appointed email address already has an unclaimed Pending Assignment in the Activity, that Pending Assignment becomes the Pending Assignment as Primary Supervisor; no second one is recorded, and an invited User Account receives a new Invitation for the Primary Supervisor role that makes every earlier Invitation link invalid; a disabled User Account receives nothing until it is restored (BR-004). BR-001 and BR-003 still apply when it is claimed. For an active User Account the Pending Assignment is not promoted but replaced at once by the Primary Supervisor role, without an Invitation, with the notification and email of step 6 (A8). Every unclaimed Pending Assignment as Primary Supervisor of the Activity for another email address is withdrawn: the latest appointment counts.

### BR-007: Search All User Accounts

The Platform Host can search all User Accounts of the platform by name or email address, whatever their status and their roles in any Activity. A deleted User Account has no name or email address and is not found.
