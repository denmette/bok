# Use Case: Handle Notifications

## Overview

**Use Case ID:** UC-040  
**Use Case Name:** Handle Notifications  
**Primary Actor:** Staff User  
**Goal:** See what happened and act on every notification that needs action, so that no decision depends on email alone.  
**Trigger:** Staff User sees that new notifications are waiting.  
**Status:** Draft  

**Requirements:** [FR-007, FR-030, FR-098, FR-100, NFR-008, NFR-009, NFR-015](../requirements.md)

## Preconditions

- Staff User is signed in.

## Main Success Scenario

1. Staff User opens the Notification Centre.
2. System lists every open notification of the Staff User's account that is not hidden (BR-007), as actionable only while the Staff User's current role allows its task, whatever the Selected Activity and also without one (BR-003), actionable ones first, each stating what happened, the Activity when relevant, whether action is required and the deadline when there is one.
3. Staff User opens a notification that step 2 listed as actionable and that is not a Platform-Level Notification, which A3 handles.
4. System marks it read and, when the notification concerns an Activity other than the Selected Activity, makes that Activity the Selected Activity and the Activity selected last, with the permissions of the Staff User's role in it as in UC-016 step 4, before showing any of its data (BR-005), and opens the task it concerns directly.
5. Staff User completes the task.
6. System marks the notification handled and removes it from the open notifications.

## Alternative Flows

### A1: Informational Notification

**Trigger:** Staff User opens a notification that step 2 listed as acknowledgement-only and that is not a Platform-Level Notification, which A3 handles (step 3)  
**Flow:**

1. System marks it read and shows its content without opening operational data of the Activity (BR-003).
2. Staff User acknowledges it, and System marks it handled.
3. Use case ends.

### A2: Action No Longer Possible

**Trigger:** The task of the notification was completed elsewhere or its deadline has passed (step 4)  
**Flow:**

1. System shows the outcome stated in the notification without switching the Selected Activity and without operational data of the Activity, and marks the notification handled.
2. Use case ends.
### A3: Platform-Level Notification

**Trigger:** Platform Host opens a Platform-Level Notification, actionable or acknowledgement-only (step 3)  
**Flow:**

1. System marks it read, shows the platform metadata of BR-004 without switching the Selected Activity, and offers the platform-level action when it is actionable, or states that it is acknowledgement-only.
2. Platform Host completes the platform-level action, declines it as in A5, or acknowledges an acknowledgement-only notification.
3. System marks the notification handled and removes it from the open notifications; when the Platform Host completed the platform-level action, System also closes every other open copy of the same notification group as Completed Elsewhere in the same operation, so that no copy still offers the action (BR-008).
4. Use case ends.
### A6: Closed After Listing

**Trigger:** Platform Host opens a Platform-Level Notification that step 2 listed, but that BR-008 closed in the meantime as Completed Elsewhere or Not Applicable (step 3)  
**Flow:**

1. System shows the recorded outcome without switching the Selected Activity and without operational data, and offers no action; the notification is already handled.
2. Use case ends.

### A4: No Role For The Task

**Trigger:** When the notification is opened, the Staff User's current role in its Activity no longer allows its task, for example because the role was changed after step 2 listed it, and it is not a Platform-Level Notification (step 4)  
**Flow:**

1. System keeps the Selected Activity unchanged and shows the notification as acknowledgement-only, without operational data of that Activity (BR-003).
2. Staff User acknowledges it, and System marks it handled.
3. Use case ends.
### A5: Declined Or Acknowledged Without Acting

**Trigger:** Staff User decides not to perform the task of an actionable notification, also from A3 step 2, for example a Platform Host who decides not to restore a disabled User Account (step 5)  
**Flow:**

1. Staff User declines the task or acknowledges the notification.
2. System marks the notification handled, records that it was declined or acknowledged without action, and removes it from the open notifications; the task itself stays undone.
3. Use case ends.

### A7: Signed In Without A Selected Activity

**Trigger:** The Staff User is signed in without a Selected Activity, because the User Account has no Activity (UC-011 A6) or the Staff User has not yet chosen one of several Activities (UC-011 A9) (step 1)  
**Flow:**

1. System shows the account-wide Notification Centre (BR-003) together with the message of UC-011 A6 or the choice of UC-011 A9.
2. During the choice of UC-011 A9, Staff User may open in the Notification Centre a notification that sets the Selected Activity by BR-005, which chooses the Activity of that notification; a notification that does not set the Selected Activity, such as a platform-level action, leaves the choice open.
3. For a choice by a notification, System makes its Activity the Selected Activity and remembers it as the Activity selected last (UC-011 BR-004), and opens the task of that notification instead of the dashboard (step 4).
4. Use case continues at step 5.

## Postconditions

### Success Postconditions

- The notification is read and handled and no longer listed as open.
- A Staff User signed in without a Selected Activity, after UC-011 A6 and until the choice of UC-011 A9, has the account-wide Notification Centre (A7).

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

An actionable notification whose task is an operation in another Activity switches the Selected Activity to that Activity, as UC-016 step 4 does, before any of its operational data is shown or its task can be performed, and only when the Staff User has the Activity role the task needs there. A platform-level action of a Platform-Level Notification never switches the Selected Activity (A3). Without that role the notification is acknowledgement-only and the Selected Activity does not change. The notification is marked handled by BR-001.

### BR-006: Actionable Or Acknowledgement-Only

A notification is actionable when its recipient, with the current role, can perform a permitted action for it, and acknowledgement-only otherwise; the same notification can become acknowledgement-only when the recipient's role changes. A technical notification is actionable only when the recipient can perform a meaningful action; a failed or delayed Anonymisation and an undeliverable retention warning, which the Scheduler retries by itself, are acknowledgement-only and say so (UC-037 A1, UC-039 A2).

### BR-007: Notifications When Roles Or Accounts Change

When a User Account loses the Platform Host role, its Platform-Level Notifications are hidden at once and can no longer be opened or acted on, and no platform metadata is shown to it; the notifications are not deleted. Every Platform-Level Notification goes to every active Platform Host, so the remaining active Platform Hosts keep theirs; an open one that only the former Platform Host received is added for every remaining active Platform Host; handled ones are not copied. A disabled User Account cannot reach the Notification Centre and receives no new Platform-Level Notifications, while its pending ones stay available to the active Platform Hosts. When a User Account is disabled or deleted (UC-013, UC-042, UC-041), every open Platform-Level Notification it has that no other active Platform Host has is first added for every remaining active Platform Host. A deleted User Account's notifications are then removed with its recipient link; the Security Audit Log keeps only the entries needed for security and legal obligations (NFR-021), without the content of Platform-Level Notifications.

### BR-008: Closing Platform-Level Notifications

The copies of one Platform-Level Notification sent to several Platform Hosts form one notification group. The moment its platform-level action is completed, through the notification (A3) or outside it, or becomes impossible or no longer needed, System closes every open copy of the group in that same operation: each becomes non-actionable and handled with the outcome Completed Elsewhere or Not Applicable, and stays in the notification history but never remains an open task. The use case that completes the action or makes it impossible closes the group:

- restoring the User Account (UC-014) closes the notifications about the disabled User Account and its Pending Assignments as Completed Elsewhere; deleting or erasing it (UC-042, UC-041) closes them as Not Applicable;
- the notification that an Activity has no Primary Supervisor (UC-006 A1) is closed as Completed Elsewhere only when the Primary Supervisor role is actually assigned: by UC-004 step 5, A6 or A8, or when a Pending Assignment as Primary Supervisor is claimed (UC-010, UC-011); recording a Pending Assignment or sending an Invitation does not close it, and cancelling the Activity (UC-006 A2, UC-007) closes it as Not Applicable.

