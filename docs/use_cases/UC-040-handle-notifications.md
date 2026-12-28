# Use Case: Handle Notifications

## Overview

**Use Case ID:** UC-040  
**Use Case Name:** Handle Notifications  
**Primary Actor:** Staff User  
**Goal:** See what happened and act on every notification that needs action, so that no decision depends on email alone.  
**Trigger:** Staff User sees that new notifications are waiting.  
**Status:** Draft  

**Requirements:** [FR-007, FR-030, FR-098, FR-100, NFR-009, NFR-015](../requirements.md)

## Preconditions

- Staff User is signed in.

## Main Success Scenario

1. Staff User opens the Notification Centre.
2. System lists every open notification of the Staff User's account that is not hidden (BR-007), as actionable only while the Staff User's current role allows its task, whatever the Selected Activity and also without one (BR-003), actionable ones first, each stating what happened, the Activity when relevant, whether action is required and the deadline when there is one.
3. Staff User opens an actionable notification.
4. System marks it read and, when the notification concerns an Activity other than the Selected Activity, makes that Activity the Selected Activity as in UC-016 step 4 before showing any of its data (BR-005), then opens the task it concerns, without showing the Activity dashboard first.
5. Staff User completes the task.
6. System marks the notification handled and removes it from the open notifications.

## Alternative Flows

### A1: Informational Notification

**Trigger:** The opened notification is acknowledgement-only (BR-006) and is not a Platform-Level Notification, which A3 handles (step 3)  
**Flow:**

1. System marks it read and shows its content without opening operational data of the Activity (BR-003).
2. Staff User acknowledges it, and System marks it handled.
3. Use case ends.

### A2: Action No Longer Possible

**Trigger:** The task of the notification was completed elsewhere or its deadline has passed (step 4)  
**Flow:**

1. System shows the outcome stated in the notification without switching the Selected Activity and without operational data of the Activity, and marks the notification handled.
2. Use case ends.
### A3: Platform-Level Notification Without An Activity Role

**Trigger:** Platform Host opens an actionable Platform-Level Notification whose task is a platform-level action, or which concerns an Activity in which the Platform Host lacks the Activity role its task needs (step 3)  
**Flow:**

1. System marks it read, shows the platform metadata of BR-004, and offers the platform-level action, or states that the notification is acknowledgement-only when the Platform Host cannot perform the Activity operation.
2. Platform Host completes the platform-level action, or acknowledges an acknowledgement-only notification.
3. System marks the notification handled and removes it from the open notifications.
4. Use case ends.
### A4: No Role For The Task

**Trigger:** The Staff User lacks the role in the notification's Activity that its task needs, and A3 does not apply (step 4)  
**Flow:**

1. System keeps the Selected Activity unchanged and shows the notification as acknowledgement-only, without operational data of that Activity (BR-003).
2. Staff User acknowledges it, and System marks it handled.
3. Use case ends.
### A5: Declined Or Acknowledged Without Acting

**Trigger:** Staff User decides not to perform the task, for example a Platform Host who decides not to restore a disabled User Account (step 5)  
**Flow:**

1. Staff User declines the task or acknowledges the notification.
2. System marks the notification handled, records that it was declined or acknowledged without action, and removes it from the open notifications; the task itself stays undone.
3. Use case ends.

## Postconditions

### Success Postconditions

- The notification is read and handled and no longer listed as open.

### Failure Postconditions

- An actionable notification stays open until it is read and handled.
- Operational data of an Activity is never shown while another Activity is the Selected Activity, and opening a notification never switches into an Activity in which the Staff User lacks the role its task needs.
- Opening a notification never grants access to operational data of an Activity: a Staff User without a role in it, a Platform Host included, never sees Participant data, Wallets, Sales or any other operational detail of the Activity through a notification.

## Business Rules

### BR-001: Actionable Notifications Stay

An actionable notification stays in the open list until it is read and its task is handled, declined or acknowledged by the recipient (A5).

### BR-002: Content

Every notification states what happened, the Activity concerned when relevant and whether action is required, with the deadline when there is one.

### BR-003: Account-Wide Notification Centre

The Notification Centre is account-wide and not limited to the Selected Activity. A Staff User sees the notifications of their account also without a Selected Activity and for a rejected Activity Registration Request. Activity-level notifications follow the Staff User's Activity roles: after an Activity role is removed, the notifications of that Activity are hidden, except the acknowledgement-only notification that the access was removed, which reveals no operational data (BR-007). A notification may name its Activity, but opening it never grants access to operational data of that Activity; without an Activity role the Staff User can read and acknowledge it only. Platform-Level Notifications are listed for a Platform Host whatever the Selected Activity.

### BR-004: Platform Host Notification Metadata

A Platform-Level Notification may show the staff-account and Activity metadata needed for platform administration: the involved Staff User's name, the email address when it is needed to restore a disabled User Account, the names of the Activities involved, what happened, the deadline, the retention status and Extensions used, and the required platform-level action. Without an Activity role it never shows Participant data, Wallets, Sales or any other operational detail of the Activity. Its action is either a platform-level action the Platform Host can perform, or acknowledgement-only when the Platform Host cannot perform the Activity operation; Supervisor-only operations need the Activity role (NFR-015).

### BR-005: Switch Before Acting

An actionable notification whose task is an operation in another Activity switches the Selected Activity to that Activity (UC-016 BR-003) before any of its operational data is shown or its task can be performed, and only when the Staff User has the Activity role the task needs there. A platform-level action of a Platform-Level Notification never switches the Selected Activity (A3). Without that role the notification is acknowledgement-only and the Selected Activity does not change. The notification is marked handled by BR-001.

### BR-006: Actionable Or Acknowledgement-Only

A notification is actionable when its recipient can perform a permitted action for it, and acknowledgement-only otherwise. A technical notification is actionable only when the recipient can perform a meaningful action; a failed or delayed Anonymisation and an undeliverable retention warning, which the Scheduler retries by itself, are acknowledgement-only and say so (UC-037 A1, UC-039 A2).

### BR-007: Notifications When Roles Or Accounts Change

When a User Account loses the Platform Host role, its Platform-Level Notifications are hidden at once and can no longer be opened or acted on, and no platform metadata is shown to it; the notifications are not deleted. Every Platform-Level Notification goes to every active Platform Host, so the remaining active Platform Hosts keep theirs; one that only the former Platform Host received is added for every remaining active Platform Host. A disabled User Account cannot reach the Notification Centre and receives no new Platform-Level Notifications, while its pending ones stay available to the active Platform Hosts. When a User Account is deleted (UC-042, UC-041), its notifications are removed with its recipient link; the Security Audit Log keeps only the entries needed for security and legal obligations (NFR-021), without the content of Platform-Level Notifications.
