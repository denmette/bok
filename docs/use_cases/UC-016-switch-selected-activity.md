# Use Case: Switch Selected Activity

## Overview

**Use Case ID:** UC-016  
**Use Case Name:** Switch Selected Activity  
**Primary Actor:** Staff User  
**Goal:** Work in another assigned Activity without signing out and without mixing its data with the previous one.  
**Trigger:** Staff User wants to work in another of their activities.  
**Status:** Implemented  

**Requirements:** [FR-028, FR-029, FR-030, NFR-008, NFR-015](../requirements.md)

## Preconditions

- Staff User is signed in and has a role in at least one Activity that is not Anonymised, also when it is the first role the Staff User received.

## Main Success Scenario

1. Staff User opens the activity selector, which is visible on every screen; on a narrow screen it sits behind the menu button that the top bar of every screen shows.
2. System lists every Activity that is not Anonymised in which the Staff User has a role, with that role.
3. Staff User selects an Activity.
4. System makes it the Selected Activity, remembers it as the Activity the Staff User selected last (UC-011 BR-004), applies the permissions of the Staff User's role in it, and shows its dashboard.

## Alternative Flows

_None — the selector lists only activities the Staff User may open, so no step can fail or branch._

## Postconditions

### Success Postconditions

- Every screen shows Participants, Wallets, Sales and Approval Requests of the Selected Activity only; the Notification Centre stays account-wide (UC-040 BR-003), and the Platform Host use cases named in NFR-015 stay platform-wide (BR-002).
- The permissions in effect are those of the Staff User's role in the Selected Activity.
- The Selected Activity is remembered as the Activity the Staff User selected last (UC-011 BR-004).

### Failure Postconditions

- Operational data of one Activity is never shown or changed while another Activity is the Selected Activity, except by the Platform Host use cases named in NFR-015 (BR-002); a notification may name it (UC-040 BR-003).

## Business Rules

### BR-001: Role Per Activity

The permissions of a Staff User are evaluated for the Selected Activity; the same User Account can be Supervisor in one Activity and Member in another.

### BR-002: Activity Isolation

No screen and no action reaches data of an Activity in which the Staff User has no role, except the content of a notification of the Staff User's own Notification Centre, which grants no access to the Activity (UC-040 BR-003, BR-004), and the Platform Host use cases named in NFR-015.
