# Use Case: Manage Own User Account

## Overview

**Use Case ID:** UC-048  
**Use Case Name:** Manage Own User Account  
**Primary Actor:** Staff User  
**Secondary Actors:** Email Service, Leaked Password Service  
**Goal:** Keep one's own name, email address and sign-in methods up to date, without ever locking oneself out.  
**Trigger:** Staff User chooses "Mijn account" in the navigation of the operational application.  
**Status:** Implemented  

**Requirements:** [FR-124, FR-125, FR-127, NFR-008, NFR-009, NFR-012, NFR-013, NFR-021, NFR-026, C-012, C-024](../requirements.md)

## Preconditions

- Staff User is signed in (UC-011).

## Main Success Scenario

1. Staff User chooses their name in the navigation, the link "Mijn account".
2. System shows, with the Dutch texts of BR-006, the name and email address of the User Account and its sign-in methods, each with the changes BR-001 allows: the password, with or without a Second Factor, and every Passkey with its name (BR-007), the date it was added and the date it was last used, or "Nog niet gebruikt" before its first sign-in, with the choice "Naam wijzigen" (A18); the linked Identity Providers are shown here when UC-050 is built, which describes them (UC-050 BR-004). For a User Account without a password, System shows "Je account heeft nog geen wachtwoord." with the choice "Wachtwoord instellen" (A14); for a password without a Second Factor, it shows "Je hebt tweestapsverificatie nog niet ingeschakeld." of UC-011 BR-009 with the choice "Nu instellen" (A15); for a password with a Second Factor, it shows "Nog <aantal> ongebruikte herstelcodes." with the choice "Nieuwe herstelcodes maken" (A17). Steps 3 to 5 apply to a User Account with a password. For a Platform Host who is the only active Platform Host and has no Passkey, System also shows "Je bent de enige Platform Host en hebt geen passkey. Voeg een passkey toe of vraag een tweede Platform Host aan, zodat je altijd terug binnen kunt." (OQ-233).
3. Staff User chooses to change the password and enters the current password, the verification code when a Second Factor is set up, and the new password twice.
4. System checks the current password and the code (UC-046 BR-001), and that the two entries of the new password are the same and meet the password rule (BR-004).
5. System stores the new password securely (NFR-012), records the event Password Changed in the Security Audit Log (NFR-021), sends the change notification (BR-003), and shows the account again with a confirmation (C-012).

## Alternative Flows

### A1: Wrong Current Password Or Code

**Trigger:** The current password or the verification code is wrong (step 4)  
**Flow:**

1. System changes nothing and marks the wrong field with its message. A wrong password or code counts as a failed password sign-in of the email address of the User Account toward the block of UC-011 BR-002 and is recorded as a Failed Sign-in in the Security Audit Log (NFR-021); during a block, System checks nothing and shows the message of UC-011 A7.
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
2. System sets up a new Second Factor as UC-046 steps 1 to 4 and A1, without the choice "Later" but with the choice "Annuleren"; the new secret replaces the old one only when its code is right. When the Staff User chooses "Annuleren", System keeps the old Second Factor, records no event and sends no change notification; the use case then continues at step 2 of the main success scenario.
3. System makes a new set of Recovery Codes, which voids the old set, and shows it as UC-046 BR-004 describes, records the event Second Factor Set Up, sends the change notification (BR-003), and shows the account again with a confirmation.
4. Use case ends.

### A4: Second Factor Removed

**Trigger:** Staff User chooses to remove the Second Factor of the password (step 3)  
**Flow:**

1. System refuses the removal for a User Account with the Platform Host role (BR-001); the use case then continues at step 2 of the main success scenario.
2. System always asks for the confirmation of BR-002, removes the Second Factor and voids its Recovery Codes (UC-046 BR-004), records the event Second Factor Removed, and sends the change notification (BR-003).
3. System shows the account again; every later password sign-in shows the reminder of UC-011 BR-009.
4. Use case ends.

### A5: Passkey Added

**Trigger:** Staff User chooses to add a Passkey (step 3)  
**Flow:**

1. System asks for the recent confirmation of BR-002 and lets the device of the Staff User create a Passkey, and shows the suggested name of BR-007, which the Staff User can change.
2. System checks the name as BR-007 says; an invalid name is marked with its message and the Staff User corrects it, while System keeps the new Passkey aside and stores nothing, records no event and sends no change notification. With a valid name, System stores the Passkey with its name and the date it was added, records the event Sign-in Method Added, sends the change notification (BR-003), and shows the account again.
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

1. System refuses to remove the Passkey when it is the last sign-in method of the User Account (BR-001); the use case then continues at step 2 of the main success scenario.
2. System always asks for the confirmation of BR-002, removes the Passkey, records the event Sign-in Method Removed, sends the change notification (BR-003), and shows the account again; unlinking an Identity Provider moved to UC-050 A8.
3. Use case ends.

### A9: Name Changed

**Trigger:** Staff User changes the name (step 3)  
**Flow:**

1. System checks the name as UC-009 A4 does, stores it and shows the account again; a missing name is marked with the message "Geef je naam in", a name longer than 100 characters with "De naam is maximaal 100 tekens", and nothing changes.
2. Use case ends.

### A10: Email Address Changed

**Trigger:** Staff User enters a new email address (step 3)  
**Flow:**

1. System asks for the recent confirmation of BR-002 and checks the address as UC-009 A2 does.
2. System refuses an address another User Account uses (UC-009 BR-001), without changing anything; the use case then continues at step 2 of the main success scenario.
3. System sends a confirmation link to the new address (BR-005) and shows that the address changes once the link is opened.
4. The Staff User opens the link while signed in with the same User Account, after signing in first (UC-011) when the link is opened signed out (BR-005); System checks the link (BR-005), changes the email address, records the event Email Changed, and sends the change notification to the previous address (BR-003).
5. Use case ends.

### A11: Recent Confirmation Not Given

**Trigger:** Staff User does not confirm with a current sign-in method when BR-002 asks for it (step 3)  
**Flow:**

1. System changes nothing. A wrong password or code given for the confirmation counts toward the block and is recorded as in A1.
2. Use case continues at step 2.

### A12: Confirmation Link Not Valid

**Trigger:** The confirmation link of a new email address is opened 24 hours or later after it was sent, a second time, after a later email change request replaced it, or while signed in with another User Account, or another User Account took the address in the meantime (step 3, A10 step 4)  
**Flow:**

1. System keeps the email address, records no event, sends no change notification, and shows why (BR-005).
2. Use case ends.

### A13: Passkey Not Created

**Trigger:** The device of the Staff User does not create the Passkey (step 3, A5 step 1)  
**Flow:**

1. System stores no Passkey, records no event and sends no change notification.
2. Use case continues at step 2.

### A14: Password Set

**Trigger:** Staff User of a User Account without a password chooses "Wachtwoord instellen" (step 2)  
**Flow:**

1. System asks for the recent confirmation of BR-002 with a Passkey of the User Account; without it, A11 applies.
2. Staff User enters the new password twice.
3. System checks that the two entries are the same and meet the password rule (BR-004); when they do not, System changes nothing, marks the new password with the reason, "Het wachtwoord is minimaal 12 tekens." for a password that is too short as in UC-010, and the flow continues at step 2 of this flow.
4. System stores the password securely (NFR-012), records the event Sign-in Method Added in the Security Audit Log (NFR-021), sends the change notification (BR-003), and shows the account again with the confirmation "Je wachtwoord is ingesteld." (C-012).
5. Use case ends.

### A15: Second Factor Set Up

**Trigger:** Staff User chooses "Nu instellen" for a password without a Second Factor (step 2)  
**Flow:**

1. System asks for the recent confirmation of BR-002; without it, A11 applies.
2. System sets up the Second Factor as UC-046 steps 1 to 4 and A1; when the Staff User chooses "Later", System stores nothing, records no event and sends no change notification, and the use case continues at step 2 of the main success scenario.
3. System stores the Second Factor and records the event Second Factor Set Up as UC-046 step 5 does, sends the change notification (BR-003), and shows the confirmation of UC-046 step 5 with the Recovery Codes (UC-046 BR-004), then the account again.
4. Use case ends.

### A16: Confirmation Link Email Not Sent

**Trigger:** Email Service does not accept the email with the confirmation link (step 3, A10 step 3)  
**Flow:**

1. System keeps the email address, keeps no confirmation link (BR-005), records no event, and shows the message "De bevestigingsmail kon niet verstuurd worden naar <e-mailadres>. Je e-mailadres is niet gewijzigd. Probeer het later opnieuw." (C-012).
2. Use case continues at step 2.

### A17: New Recovery Codes

**Trigger:** Staff User chooses "Nieuwe herstelcodes maken" for a password with a Second Factor (step 2)  
**Flow:**

1. System asks for the recent confirmation of BR-002; without it, A11 applies.
2. System makes a new set of Recovery Codes, which voids every code of the old set, and shows it as UC-046 BR-004 describes.
3. System records the event Recovery Codes Replaced in the Security Audit Log (NFR-021), sends the change notification (BR-003), and shows the account again with the number of unused Recovery Codes.
4. Use case ends.

### A18: Passkey Renamed

**Trigger:** Staff User chooses "Naam wijzigen" for a Passkey (step 2)  
**Flow:**

1. Staff User enters a new name; renaming needs no recent confirmation (BR-002).
2. System checks the name as BR-007 says; an invalid name is marked with its message, nothing changes, and the flow continues at step 1 of this flow.
3. System stores the name and shows the account again; it records no event in the Security Audit Log and sends no change notification (BR-003).
4. Use case ends.

## Postconditions

### Success Postconditions

- The User Account has the changed name, email address or sign-in method, and still has at least one sign-in method.
- Every change of a sign-in method or of the email address is recorded in the Security Audit Log, and its change notification was handed to the Email Service.

### Failure Postconditions

- No sign-in method or email address changes without the current password and code, or the recent confirmation of BR-002.
- A User Account never loses its password or its last sign-in method, and in this use case a User Account with the Platform Host role never loses the Second Factor of its password (only UC-051 resets it).
- The email address never changes without a valid confirmation link from the new address, opened while signed in with the same User Account (BR-005).

## Business Rules

### BR-001: Never Locked Out

The password of a User Account cannot be removed, only changed; a User Account without a password can set one (A14). A Passkey can be removed while the User Account keeps another sign-in method: its password or another Passkey; UC-050 adds a linked Identity Provider as a sign-in method that counts here (UC-050 BR-004). The Second Factor of the password of a User Account with the Platform Host role can be replaced but not removed (NFR-013); only another Platform Host can reset it (UC-051 BR-001).

### BR-002: Recent Confirmation

Every change of a sign-in method or of the email address in this use case, setting a first password (A14), setting up a Second Factor (A15) and making new Recovery Codes (A17) included, requires that the Staff User signed in less than 10 minutes ago, or first confirms with a current sign-in method: the password with its code, or a Passkey; UC-050 BR-004 adds a linked Identity Provider. Removing a sign-in method or the Second Factor (A4, A8) always asks for that confirmation, however recently the Staff User signed in (OQ-236). A password change asks for the current password itself (step 3). Renaming a Passkey (A18) is no change of a sign-in method in this sense: a name changes nothing about signing in.

### BR-003: Change Notification

Every change of a sign-in method or of the email address in this use case sends an email to the address of the User Account, for an email change to the previous address. It names what changed, when, and the device that requested the change, described as in UC-011 BR-007, for an email change the device on which the change was requested in A10, not the one that opened the link, and what to do when it was not the Staff User (NFR-009). When the Email Service does not accept it, the change stays, as for the sign-in notification of UC-011 A10. Renaming a Passkey (A18) is no change of a sign-in method in this sense: a name changes nothing about signing in.

### BR-004: Password Rule

A new password has at least 12 characters, differs from the current password of the User Account, when it has one, and does not appear among the passwords known from data leaks, which System asks the Leaked Password Service (NFR-026). When the Leaked Password Service does not answer within 2 seconds, System accepts the password on the other two conditions. Every field for a new password shows the hint "Minstens 12 tekens.", and a password known from a data leak is marked with "Dit wachtwoord komt voor in een gekend datalek. Kies een ander wachtwoord." The same rule applies to the password chosen when completing a User Account (UC-010) and when resetting a password (UC-012).

### BR-005: Email Confirmation Link

The confirmation link of a new email address is single-use and valid only before the moment exactly 24 hours after its email was handed to the Email Service: at that moment and later it is refused, as UC-010 BR-001 refuses an expired Invitation. It is kept as an EMAIL_CHANGE_REQUEST only once the Email Service accepted its email (A16), and a User Account has at most one open request: a new email change makes the link of the earlier one invalid. Only the same User Account can confirm the change: a link opened signed out asks for a sign-in first (UC-011) and then confirms, and a link opened while signed in with another User Account is refused (A12) and changes nothing. Only once it is opened does the change notification go to the previous address (BR-003). When it is opened, System checks UC-009 BR-001 again: an address another User Account took in the meantime is refused and nothing changes.

### BR-006: Dutch Texts

The labels, messages and the change notification email of this use case are in Dutch (C-012) and follow the texts of UC-046 and of the notification of UC-011 BR-007.

### BR-007: Passkey Name

A new Passkey gets as suggested name the browser and operating system of the device it is added on, written as UC-011 BR-007 names them, for example "Firefox op macOS". The Staff User can change the name when adding the Passkey (A5, UC-010 step 4) and later (A18). The name is trimmed of spaces at the start and end and has 1 to 50 characters: an empty name is marked with "Geef de passkey een naam" and a longer one with "De naam is maximaal 50 tekens", and nothing is stored. A Passkey that has no name, stored before this rule, is shown as "Passkey".
