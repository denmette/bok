# Use Case: Resend Invitation

## Overview

**Use Case ID:** UC-043  
**Use Case Name:** Resend Invitation  
**Primary Actor:** Supervisor, Platform Host  
**Secondary Actors:** Email Service  
**Goal:** Send a new Invitation or access message when the earlier one expired or got lost, so that the person can still claim their access.  
**Trigger:** A person reports that their Invitation expired or never arrived, or the Invitation email of a new User Account could not be sent (UC-009 A3).  
**Status:** Approved  

**Requirements:** [FR-018, FR-112, NFR-008, NFR-009, NFR-016, C-012](../requirements.md)

## Preconditions

- The Staff User is signed in.

## Main Success Scenario

1. Supervisor opens the team of the Selected Activity, selects a Pending Assignment and chooses to resend the message.
2. System checks the state of the User Account for the email address of the Pending Assignment.
3. Email Service delivers a new Invitation naming the Activity when the User Account is invited, or a message asking to sign in when it is active: the Invitation and the sign-in message of the use case that created the Pending Assignment, UC-008 BR-007 for a Member and UC-004 BR-008 for a Primary Supervisor.
4. System records the new Invitation when one was sent (BR-003), makes any earlier Invitation link of that User Account invalid and confirms to the Supervisor that the message was sent.

## Alternative Flows

### A1: Resent By The Platform Host

**Trigger:** Platform Host selects a User Account in status invited instead of a Pending Assignment, for example after UC-009 A3 (step 1)  
**Flow:**

1. Email Service delivers a new Invitation without an Activity: the Invitation of UC-009 BR-002.
2. Use case continues at step 4.

### A2: Disabled User Account

**Trigger:** The User Account for the email address is disabled (step 2)  
**Flow:**

1. System sends no email; it confirms to the Supervisor as in step 4 and adds a notification to the Notification Centre of every Platform Host as a Platform-Level Notification (UC-008 BR-004).
2. Use case ends.

### A3: Email Not Sent

**Trigger:** Email Service does not accept the new Invitation or message when System hands it over (step 3)  
**Flow:**

1. System records no new Invitation and keeps any earlier Invitation link as it was (BR-003).
2. For the Platform Host, System shows the message "De uitnodigingsmail aan <e-mailadres> kon niet verstuurd worden. Verstuur ze later opnieuw."; for a Supervisor, System confirms as in step 4 (BR-001). When the refused message was an Invitation, System also adds the Platform-Level Notification of UC-008 A8 as an action-required notification (NFR-009) to the Notification Centre of every Platform Host, so that a Platform Host can resend it later (A1); a refused sign-in message to an active User Account adds no Platform-Level Notification, because the person reaches the Activity at their next sign-in anyway (UC-008 BR-003).
3. Use case ends.

## Postconditions

### Success Postconditions

- The person received a new message; only the newest Invitation link is valid.

### Failure Postconditions

- No email is sent to a disabled User Account.
- The Supervisor learns nothing about the state of a User Account.

## Business Rules

### BR-001: Same Response

The confirmation to a Supervisor is identical in content and timing, within 100 ms, whatever the state of the User Account, as in UC-008 BR-002: a disabled User Account (A2) and a refused email (A3) get the same confirmation as step 4, and the system never reveals or confirms to the Supervisor whether a User Account exists or in which state it is.

### BR-002: Newest Link Only

A resent Invitation makes every earlier Invitation link of the User Account invalid; the new one is valid for 14 days (UC-010 BR-001).

### BR-003: Invitation Rules Of UC-009

The expiry of a resent Invitation and its recording after the hand-over follow UC-009 BR-003 and UC-009 BR-004: only an Invitation the Email Service accepted is recorded and makes earlier links invalid.
