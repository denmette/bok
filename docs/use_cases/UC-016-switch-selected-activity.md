# Use Case: Switch Selected Activity

## Overview

**Use Case ID:** UC-016  
**Use Case Name:** Switch Selected Activity  
**Primary Actor:** Staff User  
**Goal:** Work in another assigned Activity without signing out and without mixing its data with the previous one.  
**Trigger:** Staff User wants to work in another of their activities.  
**Status:** Draft  

**Requirements:** [FR-028, FR-029, FR-030, NFR-015](../requirements.md)

## Preconditions

- Staff User is signed in and has a role in more than one Activity.

## Main Success Scenario

1. Staff User opens the activity selector, which is visible on every screen.
2. System lists every Activity that is not Anonymised in which the Staff User has a role, with that role.
3. Staff User selects an Activity.
4. System makes it the Selected Activity, remembers it as the Activity the Staff User selected last (UC-011 BR-004), applies the permissions of the Staff User's role in it, and shows its dashboard.

## Alternative Flows

_None — the selector lists only activities the Staff User may open, so no step can fail or branch._

## Postconditions

### Success Postconditions

- Every screen shows Participants, Wallets, Sales, Notifications and Approval Requests of the Selected Activity only.
- The permissions in effect are those of the Staff User's role in the Selected Activity.

### Failure Postconditions

- Data of one Activity is never shown or changed while another Activity is the Selected Activity.

## Business Rules

### BR-001: Role Per Activity

The permissions of a Staff User are evaluated for the Selected Activity; the same User Account can be Supervisor in one Activity and Member in another.

### BR-002: Activity Isolation

No screen and no action reaches data of an Activity in which the Staff User has no role.
