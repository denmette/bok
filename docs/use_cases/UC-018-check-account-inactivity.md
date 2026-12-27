# Use Case: Check Account Inactivity

## Overview

**Use Case ID:** UC-018  
**Use Case Name:** Check Account Inactivity  
**Primary Actor:** Scheduler  
**Secondary Actors:** Email Service  
**Goal:** Ask inactive Staff Users whether to keep their User Account and disable it when they do not answer, so that staff personal data is not kept indefinitely.  
**Trigger:** A new calendar day starts in Europe/Brussels.  
**Status:** Obsolete  

**Requirements:** [FR-031, FR-032, C-018, NFR-021](../requirements.md)  
**Layers:** Service

## Preconditions

- Every active User Account has a date of last sign-in or confirmation.

## Main Success Scenario

1. Scheduler starts the daily inactivity check.
2. System selects every active User Account without sign-in or confirmation for one year and without a pending inactivity email.
3. Email Service delivers an inactivity email to each of them, with a link to keep the User Account (UC-017) and the date of disabling.
4. System selects every User Account whose inactivity email was sent 30 days ago or earlier without sign-in or confirmation since.
5. System disables each of them, removes their profile data except the email address and the name, and records the disabling in the Security Audit Log.

## Alternative Flows

_None — the check runs on dates only; a Staff User's answer is UC-017 or UC-011._

## Postconditions

### Success Postconditions

- Every User Account inactive for one year has received an inactivity email.
- Every User Account that did not answer within 30 days is disabled and keeps only its email address, its name and the Security Audit Log references it needs.

### Failure Postconditions

- No User Account is disabled earlier than 30 days after its inactivity email.
- No User Account with a sign-in or confirmation after its inactivity email is disabled.

## Business Rules

### BR-001: Inactivity Period

A User Account is inactive after one year without sign-in and without confirmation through UC-017.

### BR-002: Answer Period

The Staff User has 30 days after the inactivity email to sign in or confirm.

### BR-003: Data Kept After Disabling

After disabling for inactivity, the User Account keeps only the email address, the name and the necessary Security Audit Log references; all other profile data is removed.
