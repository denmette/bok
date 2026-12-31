# Use Case: Appoint Primary Supervisor

## Overview

**Use Case ID:** UC-004  
**Use Case Name:** Appoint Primary Supervisor  
**Primary Actor:** Platform Host  
**Secondary Actors:** Email Service  
**Goal:** Give an Activity its one named final responsible person, so that the Activity becomes available to operate.  
**Trigger:** Platform Host chooses to appoint or replace the Primary Supervisor of an Activity.  
**Status:** Implemented  

**Requirements:** [FR-009, FR-010, FR-105, FR-113, FR-115, NFR-008, NFR-009, NFR-021, C-012](../requirements.md)

## Preconditions

- Platform Host is signed in.
- The Activity exists and is in status Preparation, Active, Completed or Interrupted.

## Main Success Scenario

1. Platform Host chooses "Hoofdleiding aanstellen" and selects the Activity under "Activiteit", from the Activities in status Preparation, Active, Completed or Interrupted.
2. System offers to search all User Accounts of the platform with "Zoek een account op naam of e-mailadres", showing for each User Account found its "Naam", "E-mailadres" and "Status" as "Uitgenodigd", "Actief" or "Uitgeschakeld" (BR-007), or to enter the name of the person under "Naam" and the email address under "E-mailadres".
3. Platform Host selects a User Account from the search results, which fills in its "Naam" and "E-mailadres", or enters the name and email address, and confirms with "Aanstellen".
4. System looks for the selected User Account, or a User Account with the entered email address, and finds an active one. A User Account found keeps its own name and the entered name is ignored, so "<naam>" in step 7, A2, A3, A7, A10 and the emails of BR-008 is the name of that User Account; only A1 uses the entered name, for the new User Account (UC-008 BR-006).
5. System assigns the User Account as Primary Supervisor of the Activity, in the same operation withdraws every unclaimed Pending Assignment as Primary Supervisor of the Activity for another email address and records each withdrawal in the Security Audit Log (BR-006), gives a replaced Primary Supervisor the remaining access chosen in A4 (BR-003), makes the Activity available to that person, closes the open notification group that the Activity has no Primary Supervisor (UC-006 A1) as Completed Elsewhere (UC-040 BR-008), and records the role change in the Security Audit Log.
6. System adds the notification "Je bent nu hoofdleiding van <activiteit>." to the Notification Centre of the Primary Supervisor, and Email Service delivers the appointment email of BR-008.
7. System states "<naam> is nu hoofdleiding van <activiteit>.".

## Alternative Flows

### A1: No User Account

**Trigger:** No User Account has the entered email address (step 4)  
**Flow:**

1. System creates a User Account in status invited with the entered name and email address, records a Pending Assignment as Primary Supervisor with the remaining access chosen in A4 for a replaced Primary Supervisor (PENDING_ASSIGNMENT.former_primary_keeps_member), which is applied when the Pending Assignment is claimed (UC-010 step 6, UC-011 step 6), withdraws every unclaimed Pending Assignment as Primary Supervisor of the Activity for another email address (BR-006), and records the creation and the Pending Assignment in the Security Audit Log.
2. Email Service delivers the Invitation of BR-008, which names the Activity.
3. System states "<naam> heeft een uitnodiging gekregen en wordt hoofdleiding van <activiteit> zodra het account klaar is.".
4. Use case ends.

### A2: Invited User Account

**Trigger:** The User Account is in status invited and no Pending Assignment for it exists in the Activity (step 4)  
**Flow:**

1. System records a Pending Assignment as Primary Supervisor for that User Account with the remaining access chosen in A4 for a replaced Primary Supervisor (PENDING_ASSIGNMENT.former_primary_keeps_member), which is applied when the Pending Assignment is claimed (UC-010 step 6, UC-011 step 6), withdraws every unclaimed Pending Assignment as Primary Supervisor of the Activity for another email address and records each withdrawal in the Security Audit Log (BR-006), and records the Pending Assignment in the Security Audit Log.
2. Email Service delivers a new single-use Invitation of BR-008 that names the Activity and is valid for 14 days, and System makes every earlier Invitation link of that User Account invalid at once (UC-043 BR-002).
3. System states "<naam> heeft een uitnodiging gekregen en wordt hoofdleiding van <activiteit> zodra het account klaar is.".
4. Use case ends.

### A3: Disabled User Account

**Trigger:** The User Account is disabled and no Pending Assignment for it exists in the Activity (step 4)  
**Flow:**

1. System records a Pending Assignment as Primary Supervisor for that User Account with the remaining access chosen in A4 for a replaced Primary Supervisor (PENDING_ASSIGNMENT.former_primary_keeps_member), which is applied when the Pending Assignment is claimed (UC-010 step 6, UC-011 step 6), withdraws every unclaimed Pending Assignment as Primary Supervisor of the Activity for another email address and records each withdrawal in the Security Audit Log (BR-006), records the Pending Assignment in the Security Audit Log, sends no email, and adds the Platform-Level Notification "<naam> wordt hoofdleiding van <activiteit> zodra het uitgeschakelde account hersteld is. Herstel het account in Gebruikersbeheer om de aanstelling te voltooien." as an action-required notification (NFR-009) to the Notification Centre of every Platform Host (FR-113).
2. System states "Het account van <naam> is uitgeschakeld. <naam> wordt hoofdleiding van <activiteit> zodra het account hersteld is; dan krijgt <naam> bericht.", so that restoring the User Account (UC-014) sends the notification.
3. Use case ends.

### A4: Replace The Current Primary Supervisor

**Trigger:** The Activity already has a Primary Supervisor (step 1)  
**Flow:**

1. System shows "Huidige hoofdleiding: <naam> (<e-mailadres>)" and asks "Wat blijft <naam>?", to choose the remaining access of that person: "Leiding van de activiteit" (Member of the Activity) or "Geen toegang meer tot de activiteit" (no access to the Activity), with neither chosen in advance (BR-003).
2. Platform Host chooses the remaining access and confirms the replacement with "Volgende".
3. Use case continues at step 2.

### A5: Invalid Email Address

**Trigger:** The entered email address is not a valid email address (step 3)  
**Flow:**

1. System refuses the entry and marks the email address with the message of UC-009 A2, for an email address that is not valid "Geef een geldig e-mailadres in"; a name that is missing or too long is marked with the message of UC-009 A4.
2. Use case continues at step 3.

### A6: Existing Role In The Activity

**Trigger:** The active User Account already has a Member or Assistant Supervisor role in the Activity (step 4)  
**Flow:**

1. System replaces that role with the Primary Supervisor role in one operation, so that the User Account keeps one role in the Activity, withdraws every unclaimed Pending Assignment as Primary Supervisor of the Activity for another email address and records each withdrawal in the Security Audit Log (BR-006), gives a replaced Primary Supervisor the remaining access chosen in A4 (BR-003), makes the Activity available to that person, closes the open notification group that the Activity has no Primary Supervisor as Completed Elsewhere (UC-040 BR-008), and records the role change in the Security Audit Log.
2. Use case continues at step 6.

### A7: Existing Pending Assignment

**Trigger:** An unclaimed Pending Assignment for the email address of the User Account already exists in the Activity, and the User Account is invited or disabled (step 4)  
**Flow:**

1. System changes the role of that Pending Assignment to Primary Supervisor instead of recording a second one, with the remaining access chosen in A4 for a replaced Primary Supervisor (PENDING_ASSIGNMENT.former_primary_keeps_member), which is applied when the Pending Assignment is claimed (UC-010 step 6, UC-011 step 6), withdraws every unclaimed Pending Assignment as Primary Supervisor of the Activity for another email address and records each withdrawal in the Security Audit Log (BR-006), and records the change in the Security Audit Log.
2. When the User Account is invited, Email Service delivers a new single-use Invitation of BR-008 for the Primary Supervisor role that names the Activity and is valid for 14 days, System makes every earlier Invitation link of that User Account invalid at once (UC-043 BR-002), and states the message of A2; for a disabled User Account no email is sent, and System adds the Platform-Level Notification of A3 to the Notification Centre of every Platform Host (FR-113) and states the message of A3 (BR-004).
3. Use case ends.

### A8: Active User Account With A Pending Assignment

**Trigger:** The active User Account found has an unclaimed Pending Assignment in the Activity (step 4)  
**Flow:**

1. System replaces that Pending Assignment with the Primary Supervisor role in one operation, instead of recording a second one, withdraws every unclaimed Pending Assignment as Primary Supervisor of the Activity for another email address and records each withdrawal in the Security Audit Log (BR-006), gives a replaced Primary Supervisor the remaining access chosen in A4 (BR-003), makes the Activity available to that person, closes the open notification group that the Activity has no Primary Supervisor as Completed Elsewhere (UC-040 BR-008), sends no Invitation, and records the role change in the Security Audit Log.
2. Use case continues at step 6.

### A9: Email Not Accepted

**Trigger:** Email Service does not accept the appointment email, or the Invitation of A1, A2 or A7, when System hands it over (step 6)  
**Flow:**

1. System keeps the appointment or the Pending Assignment; for a refused Invitation it records no Invitation and leaves every earlier Invitation link of the User Account as it was (UC-009 BR-004), so that the Platform Host can resend the Invitation (UC-043 A1).
2. System states the message of step 7, A1, A2 or A7, followed by "De e-mail kon niet verstuurd worden; probeer het later opnieuw.".
3. Use case ends.

### A10: Already The Primary Supervisor

**Trigger:** The User Account found already is the Primary Supervisor of the Activity (step 4)  
**Flow:**

1. System changes nothing, sends no email and states "<naam> is al hoofdleiding van <activiteit>.".
2. Use case ends.

### A11: Remaining Access Not Chosen

**Trigger:** Platform Host confirms the replacement in A4 without choosing the remaining access, after selecting the Activity (step 1)  
**Flow:**

1. System refuses to continue and marks the choice with "Kies wat de huidige hoofdleiding blijft" (BR-003).
2. Platform Host chooses the remaining access and confirms the replacement, as in A4 step 2.
3. Use case continues at step 2.

## Postconditions

### Success Postconditions

- The Activity has exactly one Primary Supervisor and is available to that person.
- A replaced Primary Supervisor no longer has that role and has exactly the remaining access the Platform Host chose.
- The role change is recorded in the Security Audit Log.
- A User Account that had a Member or Assistant Supervisor role in the Activity has only the Primary Supervisor role there (A6).
- After A8 the User Account has the Primary Supervisor role at once, as in step 5.
- After A9 the appointment or the Pending Assignment is in place as without the refusal.
- After A1, A2, A3 or A7, one Pending Assignment as Primary Supervisor exists instead; it becomes the role when the person completes the Invitation (UC-010), signs in (UC-011) or, for a disabled User Account, is restored (UC-014) and then signs in or, when never completed, completes the Invitation.

### Failure Postconditions

- An Activity never has more than one Primary Supervisor.
- The current Primary Supervisor stays in place until the replacement assignment is complete.
- No second User Account is created for an email address, and no second Pending Assignment for the same email address and Activity.
- No expired or used Invitation link becomes valid again.
- No Invitation is recorded for an email the Email Service did not accept, and the earlier Invitation links stay as they were (A9).
- When the person appointed already is the Primary Supervisor, nothing changes and no email is sent (A10).
- Without a chosen remaining access nothing is appointed and nothing changes (A11).

## Business Rules

### BR-001: One Primary Supervisor

Every Activity has at most one Primary Supervisor at any time. An Activity in status Active, Completed or Interrupted always has one until Anonymisation; only an Activity in status Preparation, or Cancelled from Preparation, may have none.

### BR-002: Availability After Assignment

An Activity is available to Supervisors only once its Primary Supervisor assignment is complete. UC-002 and UC-003 cite this rule.

### BR-003: Replacement

The former Primary Supervisor loses that role when the replacement assignment is complete; until then the former Primary Supervisor stays in place. Whether they remain a Member or lose all access to the Activity is chosen explicitly during the replacement, never by default. A former Primary Supervisor who loses all access receives the acknowledgement-only notification "Je bent niet langer hoofdleiding van <activiteit> en hebt geen toegang meer. Is dit een vergissing? Neem contact op met de Platform Host.", without operational data, and their other notifications of the Activity are hidden (UC-040 BR-007).

### BR-004: Pending Assignment

An appointment of a User Account in status invited or disabled is a Pending Assignment. It becomes the active role when the person completes the Invitation (UC-010) or signs in (UC-011); for a disabled User Account no email is sent until it is restored (UC-014).

### BR-005: Existing Role Replaced

A User Account has one role per Activity. When the appointed User Account already is a Member or Assistant Supervisor of the Activity, that role is replaced by the Primary Supervisor role and the old role is removed; BR-001 still applies.

### BR-006: Existing Pending Assignment Promoted

An email address has at most one Pending Assignment per Activity. When the appointed email address already has an unclaimed Pending Assignment in the Activity, that Pending Assignment becomes the Pending Assignment as Primary Supervisor; no second one is recorded, and an invited User Account receives a new Invitation for the Primary Supervisor role that makes every earlier Invitation link invalid; a disabled User Account receives nothing until it is restored (BR-004). BR-001 and BR-003 still apply when it is claimed. For an active User Account the Pending Assignment is not promoted but replaced at once by the Primary Supervisor role, without an Invitation, with the notification and email of step 6 (A8). Every unclaimed Pending Assignment as Primary Supervisor of the Activity for another email address is withdrawn: the latest appointment counts.

### BR-007: Search All User Accounts

The Platform Host can search all User Accounts of the platform by name or email address, whatever their status and their roles in any Activity. A deleted User Account has no name or email address and is not found.

### BR-008: Appointment Emails

The emails of this use case are written in Dutch (C-012) and name the Activity. The appointment email of step 6 has the subject "Je bent hoofdleiding van <activiteit>" and the text "Dag <naam>, je bent nu hoofdleiding van <activiteit> op Bar op Kamp. Meld je aan via <link> om de activiteit voor te bereiden.". The Invitation of A1, A2 and A7 has the expiry moment of UC-009 BR-003, is recorded only after the Email Service accepted it (UC-009 BR-004), and has the subject "Uitnodiging: hoofdleiding van <activiteit>" and the text of the Invitation of UC-009 BR-002 with "Je wordt hoofdleiding van <activiteit>." after its first sentence.
