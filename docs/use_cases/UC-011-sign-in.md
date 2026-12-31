# Use Case: Sign In

## Overview

**Use Case ID:** UC-011  
**Use Case Name:** Sign In  
**Primary Actor:** Staff User  
**Secondary Actors:** Email Service, Platform Host  
**Goal:** Get access to the operational application with one's own User Account.  
**Trigger:** Staff User asks to sign in to the operational application.  
**Status:** Implemented  

**Requirements:** [FR-021, FR-022, FR-024, FR-030, FR-035, FR-100, FR-120, FR-126, FR-127, NFR-008, NFR-009, NFR-013, NFR-014, NFR-015, NFR-021, C-012](../requirements.md)

## Preconditions

- The platform offers sign-in through Passkeys and passwords, with a Second Factor when the User Account has set one up.

## Main Success Scenario

1. Staff User opens the operational application.
2. System asks for the email address first, with Passkey autofill on that field, so that the device can offer a Passkey of the platform right away (step 3). Once the email address is entered, System shows the same screen for every address: the choice to sign in with a Passkey and the password field (BR-010); the choice of an Identity Provider is offered here when UC-050 is built, which describes it.
3. Staff User chooses to sign in with a Passkey.
4. Staff User confirms the Passkey on the device.
5. System checks that a User Account is linked to the Passkey or the verified password and that it is active.
6. System activates every Pending Assignment (BR-003) linked to the email address of the User Account, where a Pending Assignment as Primary Supervisor replaces the current Primary Supervisor of that Activity with the remaining access chosen at the appointment (UC-004 BR-003) and closes the open notification group that the Activity has no Primary Supervisor as Completed Elsewhere (UC-040 BR-008). System then records in the Security Audit Log the sign-in, every activated role, and for a replaced Primary Supervisor the role change to Member or the removal of their access (NFR-021), sets the moment of the last sign-in of the User Account and, after a Passkey sign-in, the moment the Passkey was last used (UC-048 step 2), and sets the count of failed password sign-ins for the email address of the User Account back to zero (BR-002), and, when the device or browser is known, keeps it known for another year (BR-006).
7. System signs the Staff User in and shows the dashboard of the Selected Activity (BR-004), with the message of BR-009 while a password sign-in method of the User Account has no Second Factor.

## Alternative Flows

### A1: Passkey

**Trigger:** Staff User chooses a Passkey (step 3)  
**Flow:**

1. The Passkey is the main success scenario (steps 3 and 4) since the Identity Provider moved to UC-050; the id A1 is kept and this flow adds nothing.
2. Use case continues at step 4.

### A2: Password

**Trigger:** Staff User chooses password sign-in (step 3)  
**Flow:**

1. Staff User enters the password for the email address entered in step 2.
2. System checks that password sign-in for the email address is not blocked (A7); only then does it verify the password against the enabled password sign-in method of the User Account with that email address; for an address without a User Account, of a User Account that is not active, or of a User Account without a password sign-in method, the check fails (BR-002). During a block, System checks no password.
3. When the password sign-in method has a Second Factor, System asks for its code with the label "Verificatiecode" and the choice "Herstelcode gebruiken" (A14), Staff User enters it, and System checks that password sign-in for the email address is still not blocked (A7) and verifies the code (BR-001).
4. Use case continues at step 5; after a password sign-in without a Second Factor, A12 follows once step 6 has run, or A13 for a User Account with the Platform Host role.

### A3: Wrong Password Or Second Factor

**Trigger:** The check of A2 step 2 fails, because the password is wrong or the email address has no active User Account with a password sign-in method, or the check of the code in A2 step 3 or of the Recovery Code in A14 step 2 fails, and the attempt is neither the fifth failed one while four earlier ones are less than 15 minutes old nor made during a block (A7) (step 3)  
**Flow:**

1. System refuses the sign-in with the message "Aanmelden mislukt. Controleer je gegevens en probeer opnieuw." (BR-005), records the Failed Sign-in in the Security Audit Log, and counts the failure for the email address (BR-002).
2. After a wrong code or Recovery Code, the use case continues at A2 step 3, where System asks for the code again; otherwise it continues at step 2.

### A4: User Account Not Active

**Trigger:** The User Account linked to the Passkey is not active, or no User Account is linked to the Passkey (step 5)  
**Flow:**

1. System refuses the sign-in with the message "Aanmelden mislukt. Controleer je gegevens en probeer opnieuw." (BR-005) and records the Failed Sign-in in the Security Audit Log.
2. Use case ends.

### A5: New Device

**Trigger:** The device or browser is not known for this User Account (BR-006), once step 6 has run (step 6)  
**Flow:**

1. System hands the sign-in notification of BR-007 for the email address of the User Account to the Email Service (NFR-009, C-012).
2. When the Email Service accepts it, System records the device or browser as known (BR-006).
3. Use case continues at step 7.

### A6: No Activity Assigned

**Trigger:** The User Account has no role in any Activity that is not Anonymised (step 7)  
**Flow:**

1. System signs the Staff User in and shows the message "Er is je nog geen activiteit toegewezen.", with the message of BR-009 while a password sign-in method of the User Account has no Second Factor; a Platform Host also sees the Platform Host use cases of NFR-015.
2. Use case ends.

### A7: Password Sign-in Blocked

**Trigger:** The check of A2 step 2, of the code in A2 step 3 or of the Recovery Code in A14 step 2 fails for the fifth time for the email address while four earlier failures are less than 15 minutes old, or password sign-in for the email address is blocked (step 3)  
**Flow:**

1. System refuses the sign-in with the message "Te veel mislukte pogingen. Probeer opnieuw over 15 minuten." and records the Failed Sign-in in the Security Audit Log.
2. When this attempt starts the block, System blocks password sign-in for the email address for 15 minutes (BR-002); when the address belongs to a User Account, System reports the block, after answering the attempt (BR-005), to every Platform Host with the acknowledgement-only Platform-Level Notification and the email of BR-008 (FR-100, C-012), and the notification stands also when the Email Service does not accept the email.
3. Use case continues at step 2.

### A9: Activity To Choose

**Trigger:** The Staff User has a role in several Activities that are not Anonymised, and none of them is the Activity the Staff User selected last (step 7)  
**Flow:**

1. System signs the Staff User in and asks the Staff User to choose one of these Activities; until the choice, a Platform Host also sees the platform functions, as in A6.
2. Staff User chooses an Activity; the Notification Centre shown after A6 and until this choice, and choosing the Activity by opening a notification, UC-040 A7 describes.
3. System makes it the Selected Activity and remembers it as the Activity selected last (BR-004).
4. Use case continues at step 7.

### A10: Sign-in Notification Not Sent

**Trigger:** Email Service does not accept the sign-in notification of A5 step 1, once step 6 has run (step 6)  
**Flow:**

1. System keeps the device or browser unknown, so that the next sign-in from it sends the sign-in notification again (BR-006).
2. Use case continues at step 7.

### A11: Invalid Email Address For Password Sign-in

**Trigger:** The email address entered in step 2 is missing, not a valid email address as UC-009 A2 checks it, or longer than 254 characters (step 2)  
**Flow:**

1. System marks the email address with the message "Geef een geldig e-mailadres in", checks no password, records nothing, and does not count the attempt toward a block (BR-002).
2. Use case continues at step 2.

### A12: Reminder To Set Up A Second Factor

**Trigger:** The Staff User signed in with a password whose password sign-in method has no Second Factor, and the User Account does not have the Platform Host role (A13); System has signed the Staff User in at step 7, A6 or A9, before it shows the dashboard, the message of A6 or the choice of A9 (step 7)  
**Flow:**

1. System shows the reminder of BR-009 with the choices "Nu instellen" and "Later".
2. Staff User chooses "Nu instellen" and sets up a Second Factor (UC-046), or chooses "Later".
3. After "Later" or a completed setup, System shows the message of A6 or the choice of A9 when the sign-in reached one of them, and the use case continues there; otherwise:
4. Use case continues at step 7.

### A13: Platform Host Without A Second Factor

**Trigger:** The Staff User signed in with a password whose password sign-in method has no Second Factor, and the User Account has the Platform Host role (UC-049 BR-002); System has signed the Staff User in at step 7, A6 or A9, before it shows the dashboard, the message of A6 or the choice of A9 (step 7)  
**Flow:**

1. System shows the message "Als Platform Host moet je tweestapsverificatie instellen voordat je verdergaat." and offers the setup of a Second Factor as in UC-046 steps 1 to 5 and A1, without the choice "Later" (BR-001); its confirmation message and the Recovery Codes are shown (UC-046 BR-004), and its return is the next step here.
2. Staff User sets up the Second Factor; until it is set up, System shows nothing of the operational application and the platform functions.
3. After the completed setup, System shows the message of A6 or the choice of A9 when the sign-in reached one of them, and the use case continues there; otherwise:
4. Use case continues at step 7.

### A8: Identity Not Confirmed

**Trigger:** The Staff User does not confirm the Passkey (step 4)  
**Flow:**

1. System shows the message "Aanmelden is niet voltooid. Kies een manier om aan te melden." and records nothing; the attempt does not count toward the block (BR-002).
2. Use case continues at step 2.

### A14: Recovery Code

**Trigger:** Staff User chooses "Herstelcode gebruiken" instead of entering the verification code (step 3, A2 step 3)  
**Flow:**

1. System asks for a Recovery Code with the label "Herstelcode", and Staff User enters one.
2. System checks that password sign-in for the email address is still not blocked (A7) and that the code is an unused Recovery Code of the password sign-in method (BR-011); a used or unknown code is a wrong code (A3, A7).
3. System marks the Recovery Code as used, records the event Recovery Code Used in the Security Audit Log (NFR-021), and hands the Recovery Code notification of BR-011 to the Email Service; the sign-in goes on also when the Email Service does not accept it.
4. Use case continues at step 5.

## Postconditions

### Success Postconditions

- The Staff User is signed in with the permissions of their role in the Selected Activity, or, after A6 and until the choice of A9, without a Selected Activity; a Platform Host reaches the Platform Host use cases of NFR-015 in either case.
- Every Pending Assignment for the email address of the User Account is an active role.
- The sign-in is recorded in the Security Audit Log.

### Failure Postconditions

- No access is granted without a confirmed identity and an active User Account.
- Every failed password check (A3, A7), and every refused sign-in of a User Account that is not active or not linked, is recorded in the Security Audit Log.
- No password sign-in succeeds while password sign-in for the email address is blocked, also with the right password and code.
- No password sign-in of a User Account with a Second Factor succeeds without the right code or an unused Recovery Code (A14), and no Recovery Code signs in twice.
- No password sign-in of a User Account with the Platform Host role reaches the operational application or the platform functions without a Second Factor (A13).
- A failed or blocked sign-in never changes the status of the User Account.

## Business Rules

### BR-001: Second Factor For Passwords

A password sign-in asks for the code of the Second Factor after the right password whenever the password sign-in method has a Second Factor, and succeeds only with the right code, a code that belongs to its secret as UC-046 BR-001 defines, or with an unused Recovery Code in its place (A14, BR-011). A password sign-in method without a Second Factor signs in with the password alone; a User Account with the Platform Host role that has none must set one up before continuing (A13), so that the password sign-in of a Platform Host always has a Second Factor (UC-010 BR-002, UC-049 BR-002, NFR-013). The Platform Host role gives access from the next sign-in after it was granted, never in a session that started before (UC-049 BR-002).

### BR-002: Brute-Force Protection

Failed password sign-ins, with a wrong password, a wrong code of the Second Factor or a used or unknown Recovery Code, count per email address entered, ignoring upper and lower case, also for an address without a User Account or with a User Account that is not active, whose password check fails. The fifth failed password sign-in for an email address while four earlier ones are less than 15 minutes old blocks password sign-in for that address for 15 minutes: an attempt less than 15 minutes after the fifth failure is blocked, one made 15 minutes after it or later is not. A failure 15 minutes old or older no longer counts. An attempt during the block is refused, does not count and does not extend the block. Every successful sign-in of the User Account, by any sign-in method, sets the count of its email address back to zero (step 6). A block is reported to every Platform Host only when the address belongs to a User Account (FR-100). Only failed password sign-ins count; a sign-in that the Passkey did not confirm does not. Repeated failed or suspicious sign-ins never disable the User Account; only a Platform Host can disable it, with a reason (UC-013 BR-004).

### BR-003: Claiming Pending Assignments

At every successful sign-in, each Pending Assignment linked to the email address of the User Account (UC-008 BR-003) becomes an active role; a Pending Assignment withdrawn when the User Account was disabled no longer exists and grants nothing (UC-013 BR-005). A Primary Supervisor appointment of an active User Account does not wait for the sign-in: it replaces the Pending Assignment at once (UC-004 A8).

### BR-004: Selected Activity After Sign-in

After sign-in, the Selected Activity is the Activity the Staff User selected last, when the Staff User still has a role in it and it is not Anonymised. Otherwise it is the only such Activity; when there are several, System asks the Staff User to choose one (A9), and the Staff User can switch later (UC-016). The Activity that sign-in selects, by this rule or by the choice of A9, is remembered as the Activity selected last.

### BR-005: No Hint Whether A User Account Exists

A wrong password, a wrong code of the Second Factor, a used or unknown Recovery Code, a User Account that is not active, and an email address without a User Account are refused with the same message and an email address without a User Account or with one that is not active is blocked in the same way as the address of an active User Account (BR-002), so the screen never reveals whether a User Account exists for an email address. Asking for the code of the Second Factor after the right password does reveal that the password was right; this is accepted, because the code is still needed and every wrong password and wrong code counts toward the block of BR-002. A password sign-in also takes the same time, within 100 ms, whether or not the email address belongs to an active User Account with a password, so the answer time reveals it neither: each of 20 password sign-ins is made for another email address, so that no block arises, and the median answer time of 20 sign-ins for addresses without a User Account, of 20 for User Accounts that are not active or have no password sign-in method, and of 20 with a wrong password for active User Accounts differ from each other by less than 100 ms. The report of a block to the Platform Hosts (A7 step 2) is made after the answer to the attempt that starts the block, so that attempt answers in the same time as well: the median answer time of 20 attempts that start a block for addresses of User Accounts and of 20 for addresses without a User Account differ by less than 100 ms.

### BR-006: Known Device

A device or browser becomes known for a User Account when the User Account is completed on it (UC-010) and at every successful sign-in from it, except when the Email Service did not accept the sign-in notification of a new one (A10). A device or browser is recognised by one identifier per browser, which every User Account that signs in on it shares but knows separately, and which System stores in the browser for one year when it becomes known, and stores for another year at every successful sign-in from it (step 6), so it stays known while it is used at least once a year; a private window, a browser whose stored data was cleared, or another browser has no such identifier and is a new device. A sign-in from a known device sends no sign-in notification.

### BR-007: Sign-in Notification Text

The sign-in notification is written in Dutch (C-012), with the subject "Nieuwe aanmelding bij Bar op Kamp" and the text "Dag <naam>, je account is aangemeld op <moment> vanaf <browser en besturingssysteem>. Was jij dit niet? Neem dan contact op met een Platform Host." The moment is the moment of the sign-in, the last sign-in moment set in step 6 in whole seconds with any fraction dropped, written as in the Invitation (UC-009 BR-003), with its date, its time to the second and the time zone Europe/Brussels, for example "11 januari 2027 om 14:30:12 (Europe/Brussels)". The browser and operating system are written as "<browser> op <besturingssysteem>", for example "Firefox op macOS", with the names this table gives for what the browser reports, checked from top to bottom; the first row that matches gives the name:

| Part                | The browser reports                                         | Name                       |
|---------------------|-------------------------------------------------------------|----------------------------|
| Browser             | Edg, EdgA or EdgiOS                                         | Edge                       |
| Browser             | OPR or SamsungBrowser                                       | onbekende browser          |
| Browser             | Chrome or CriOS                                             | Chrome                     |
| Browser             | Firefox or FxiOS                                            | Firefox                    |
| Browser             | Safari                                                      | Safari                     |
| Browser             | none of these                                               | onbekende browser          |
| Operating system    | iPhone                                                      | iOS                        |
| Operating system    | iPad                                                        | iPadOS                     |
| Operating system    | Android                                                     | Android                    |
| Operating system    | Windows                                                     | Windows                    |
| Operating system    | Macintosh, also for an iPad that reports itself as a Mac    | macOS                      |
| Operating system    | Linux                                                       | Linux                      |
| Operating system    | none of these                                               | onbekend besturingssysteem |

### BR-008: Block Report Text

The block report is written in Dutch (C-012) and names the Staff User by name and never the email address (UC-040 BR-004): "Aanmelden met wachtwoord voor het account van <naam> is geblokkeerd op <moment> na 5 mislukte pogingen. De blokkering duurt 15 minuten en stopt vanzelf; het account uitschakelen is een aparte beslissing.", with the moment written as in BR-007. The Platform-Level Notification shows this text, and the email has the subject "Aanmelden geblokkeerd" and this text.

### BR-009: Reminder To Set Up A Second Factor

After every password sign-in of a User Account whose password sign-in method has no Second Factor, System signs the Staff User in and first shows the reminder "Beveilig je account met tweestapsverificatie. Zo kan niemand zich aanmelden met alleen je wachtwoord." with the choices "Nu instellen" and "Later" (NFR-013). The reminder comes before the dashboard (step 7), the message of A6 and the choice of A9; "Nu instellen" starts UC-046, and "Later" goes on to what the sign-in would show without the reminder. As long as the password sign-in method has no Second Factor, the dashboard (step 7) and the screen of A6 show the message "Je hebt tweestapsverificatie nog niet ingeschakeld." with the choice "Nu instellen". A sign-in with a Passkey shows no reminder. A User Account with the Platform Host role gets no reminder but must set up the Second Factor at once, without "Later" (A13).

### BR-010: Same Screen For Every Email Address

The screen after the email address of step 2 is the same for every address: whether a User Account exists for it, is active, has a password or has a Passkey is never shown, as BR-005 requires. A Passkey that the device offers through the autofill is chosen by the device among its own Passkeys, not from the address entered.

### BR-011: Recovery Code At Sign-in

A Staff User who lost the Second Factor can enter one of its Recovery Codes (UC-046 BR-004) in place of the verification code. A code counts only when it is an unused Recovery Code of the set the password sign-in method has now, entered ignoring upper and lower case, spaces and hyphens; it is used up by that sign-in and never signs in again. A used, voided or unknown code is refused as a wrong code of the Second Factor, with the same message, and counts toward the block of BR-002. After a sign-in with a Recovery Code the Second Factor stays as it is, and System does not require a new one; the Staff User can replace it or make a new set of Recovery Codes in "Mijn account" (UC-048 A3, A17). Every use sends the Recovery Code notification, in Dutch (C-012), to the address of the User Account, with the subject "Herstelcode gebruikt bij Bar op Kamp" and the text "Dag <naam>, je account is aangemeld met een herstelcode op <moment> vanaf <browser en besturingssysteem>. Je hebt nog <aantal> ongebruikte herstelcodes. Was jij dit niet? Neem dan contact op met een Platform Host.", with the moment of the use and the browser and operating system written as in BR-007 (NFR-009).
