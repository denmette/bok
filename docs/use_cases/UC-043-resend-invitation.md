# Use Case: Resend Invitation

## Overview

**Use Case ID:** UC-043  
**Use Case Name:** Resend Invitation  
**Primary Actor:** Supervisor, Platform Host  
**Secondary Actors:** Email Service  
**Goal:** Send a new Invitation or access message when the earlier one expired or got lost, so that the person can still claim their access.  
**Trigger:** A person reports that their Invitation expired or never arrived.  
**Status:** Draft  

**Requirements:** [FR-112, NFR-016](../requirements.md)

## Preconditions

- The Staff User is signed in.

## Main Success Scenario

1. Supervisor opens the team of the Selected Activity, selects a Pending Assignment and chooses to resend the message.
2. System checks the state of the User Account for the email address of the Pending Assignment.
3. Email Service delivers a new Invitation naming the Activity when the User Account is invited, or a message asking to sign in when it is active.
4. System makes any earlier Invitation link of that User Account invalid and confirms to the Supervisor that the message was sent.

## Alternative Flows

### A1: Resent By The Platform Host

**Trigger:** Platform Host selects a User Account in status invited instead of a Pending Assignment (step 1)  
**Flow:**

1. System checks the User Account as in step 2.
2. Use case continues at step 3.

### A2: Disabled User Account

**Trigger:** The User Account for the email address is disabled (step 2)  
**Flow:**

1. System sends no email; it confirms to the Supervisor as in step 4 and adds a notification to the Notification Centre of every Platform Host as a Platform-Level Notification (UC-008 BR-004).
2. Use case ends.

## Postconditions

### Success Postconditions

- The person received a new message; only the newest Invitation link is valid.

### Failure Postconditions

- No email is sent to a disabled User Account.
- The Supervisor learns nothing about the state of a User Account.

## Business Rules

### BR-001: Same Response

The confirmation to a Supervisor is identical whatever the state of the User Account (UC-008 BR-002).

### BR-002: Newest Link Only

A resent Invitation makes every earlier Invitation link of the User Account invalid; the new one is valid for 14 days (UC-010 BR-001).
