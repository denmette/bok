# Use Case: Manage Own User Account

## Overview

**Use Case ID:** UC-048  
**Use Case Name:** Manage Own User Account  
**Primary Actor:** Staff User  
**Secondary Actors:** Email Service  
**Goal:** Keep one's own name, email address and sign-in methods up to date, without ever locking oneself out.  
**Trigger:** Staff User chooses "Mijn account" in the navigation of the operational application.  
**Status:** Draft  

**Requirements:** [FR-124, FR-125, NFR-009, NFR-012, NFR-013, NFR-021, C-012, C-024](../requirements.md)

## Preconditions

- Staff User is signed in (UC-011).

## Main Success Scenario

1. Staff User chooses "Mijn account" in the navigation.
2. System shows, with the Dutch texts of BR-006, the name and email address of the User Account and its sign-in methods: the password, with or without a Second Factor, and every Passkey with the date it was added, each with the changes BR-001 allows; the linked Identity Providers are shown here when UC-050 is built, which describes them (UC-050 BR-004).
3. Staff User chooses to change the password and enters the current password, the verification code when a Second Factor is set up, and the new password twice.
4. System checks the current password and the code (UC-046 BR-001), and that the two entries of the new password are the same and meet the password rule (BR-004).
5. System stores the new password securely (NFR-012), records the event Password Changed in the Security Audit Log (NFR-021), sends the change notification (BR-003), and shows the account again with a confirmation (C-012).

## Alternative Flows

### A1: Wrong Current Password Or Code

**Trigger:** The current password or the verification code is wrong (step 4)  
**Flow:**

1. System changes nothing and marks the wrong field with its message.
2. Use case continues at step 3.

### A2: New Password Refused

**Trigger:** The two entries of the new password differ, or the new password does not meet the password rule (step 4)  
**Flow:**

1. System changes nothing and marks the new password with the reason.
2. Use case continues at step 3.

### A3: Second Factor Replaced

**Trigger:** Staff User chooses to replace the Second Factor of the password (step 3)  
**Flow:**

1. System asks for the recent confirmation of BR-002.
2. System sets up a new Second Factor as UC-046 steps 1 to 4 and A1; the new secret replaces the old one only when its code is right.
3. System records the event Second Factor Set Up, sends the change notification (BR-003), and shows the account again with a confirmation.
4. Use case ends.

### A4: Second Factor Removed

**Trigger:** Staff User chooses to remove the Second Factor of the password (step 3)  
**Flow:**

1. System refuses the removal for a User Account with the Platform Host role (BR-001); the use case then continues at step 2.
2. System asks for the recent confirmation of BR-002, removes the Second Factor, records the event Second Factor Removed, and sends the change notification (BR-003).
3. System shows the account again; every later password sign-in shows the reminder of UC-011 BR-009.
4. Use case ends.

### A5: Passkey Added

**Trigger:** Staff User chooses to add a Passkey (step 3)  
**Flow:**

1. System asks for the recent confirmation of BR-002 and lets the device of the Staff User create a Passkey.
2. System stores the Passkey with the date it was added, records the event Sign-in Method Added, sends the change notification (BR-003), and shows the account again.
3. Use case ends.

### A6: Identity Provider Linked

**Trigger:** Staff User chooses to link an Identity Provider, offered once UC-050 is built (step 3)  
**Flow:**

1. Moved to UC-050 A6, which describes it; the id A6 is kept and this flow adds nothing.
2. Use case ends.

### A7: Identity Not Linkable

**Trigger:** Linking an Identity Provider fails, offered once UC-050 is built (step 3)  
**Flow:**

1. Moved to UC-050 A7, which describes it; the id A7 is kept and this flow adds nothing.
2. Use case continues at step 2.

### A8: Sign-In Method Removed

**Trigger:** Staff User chooses to remove a Passkey (step 3)  
**Flow:**

1. System refuses to remove the Passkey when it is the last sign-in method of the User Account (BR-001); the use case then continues at step 2.
2. System asks for the recent confirmation of BR-002, removes the Passkey, records the event Sign-in Method Removed, sends the change notification (BR-003), and shows the account again; unlinking an Identity Provider moved to UC-050 A8.
3. Use case ends.

### A9: Name Changed

**Trigger:** Staff User changes the name (step 3)  
**Flow:**

1. System checks the name as UC-009 A4 does, stores it and shows the account again; an invalid name is marked with the reason and nothing changes.
2. Use case ends.

### A10: Email Address Changed

**Trigger:** Staff User enters a new email address (step 3)  
**Flow:**

1. System asks for the recent confirmation of BR-002 and checks the address as UC-009 A2 does.
2. System refuses an address another User Account uses (UC-009 BR-001), without changing anything; the use case then continues at step 2.
3. System sends a confirmation link to the new address (BR-005) and shows that the address changes once the link is opened.
4. The Staff User opens the link; System checks it (BR-005), changes the email address, records the event Email Changed, and sends the change notification to the previous address (BR-003).
5. Use case ends.

### A11: Recent Confirmation Not Given

**Trigger:** Staff User does not confirm with a current sign-in method when BR-002 asks for it (step 3)  
**Flow:**

1. System changes nothing.
2. Use case continues at step 2.

### A12: Confirmation Link Not Valid

**Trigger:** The confirmation link of a new email address is opened after 24 hours or a second time, or another User Account took the address in the meantime (step 3)  
**Flow:**

1. System keeps the email address, records no event, sends no change notification, and shows why (BR-005).
2. Use case ends.

### A13: Passkey Not Created

**Trigger:** The device of the Staff User does not create the Passkey in A5 (step 3)  
**Flow:**

1. System stores no Passkey, records no event and sends no change notification.
2. Use case continues at step 2.

## Postconditions

### Success Postconditions

- The User Account has the changed name, email address or sign-in method, and still has at least one sign-in method.
- Every change of a sign-in method or of the email address is recorded in the Security Audit Log, and its change notification was handed to the Email Service.

### Failure Postconditions

- No sign-in method or email address changes without the current password and code, or the recent confirmation of BR-002.
- A User Account never loses its password or its last sign-in method, and a User Account with the Platform Host role never loses the Second Factor of its password.
- The email address never changes without a valid confirmation link opened from the new address (BR-005).

## Business Rules

### BR-001: Never Locked Out

The password of a User Account cannot be removed, only changed. A Passkey can be removed while the User Account keeps another sign-in method: its password or another Passkey; UC-050 adds a linked Identity Provider as a sign-in method that counts here (UC-050 BR-004). The Second Factor of the password of a User Account with the Platform Host role can be replaced but not removed (NFR-013).

### BR-002: Recent Confirmation

Every change of a sign-in method or of the email address requires that the Staff User signed in less than 10 minutes ago, or first confirms with a current sign-in method: the password with its code, or a Passkey; UC-050 BR-004 adds a linked Identity Provider. A password change asks for the current password itself (step 3).

### BR-003: Change Notification

Every change of a sign-in method or of the email address sends an email to the address of the User Account, for an email change to the previous address. It names what changed, when, and from which device, described as in UC-011 BR-007, and what to do when it was not the Staff User (NFR-009). When the Email Service does not accept it, the change stays, as for the sign-in notification of UC-011 A10.

### BR-004: Password Rule

A new password has at least 12 characters and differs from the current password of the User Account, when it has one. The same rule applies to the password chosen when completing a User Account (UC-010) and when resetting a password (UC-012).

### BR-005: Email Confirmation Link

The confirmation link of a new email address is single-use and valid for 24 hours after it is sent. Only once it is opened does the change notification go to the previous address (BR-003). When it is opened, System checks UC-009 BR-001 again: an address another User Account took in the meantime is refused and nothing changes.

### BR-006: Dutch Texts

The labels, messages and the change notification email of this use case are in Dutch (C-012) and follow the texts of UC-046 and of the notification of UC-011 BR-007.
