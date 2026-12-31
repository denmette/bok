# Use Case: Configure Activity Settings

## Overview

**Use Case ID:** UC-005  
**Use Case Name:** Configure Activity Settings  
**Primary Actor:** Supervisor  
**Goal:** Set the general bar settings of an Activity before or during the Activity, without entering personal data.  
**Trigger:** Supervisor chooses to configure the settings of the Selected Activity.  
**Status:** Implemented  

**Requirements:** [FR-011, FR-012, FR-013, FR-014, NFR-008, NFR-015, C-012, C-022](../requirements.md)

## Preconditions

- Supervisor is signed in and has a Selected Activity.

## Main Success Scenario

1. Supervisor opens the settings of the Selected Activity.
2. System displays the Bar Session duration in minutes, the multiple-units setting, the End-of-Activity Policy and the time zone of the Activity, with the labels of BR-008, and allows them to be changed (BR-006); in status Active the time zone is shown but cannot be changed, with the message of BR-008 (BR-005).
3. Supervisor changes one or more settings and saves them.
4. System checks that the Bar Session duration is a whole number of minutes greater than zero, that the time zone is an IANA time zone name of at most 50 characters, and that a changed time zone is saved only while the Activity is in status Preparation (BR-005).
5. System stores all changed settings together and confirms them with the message of BR-008 (BR-007).

## Alternative Flows

### A1: Time Zone Changed After Preparation

**Trigger:** The time zone was changed while the Activity is in status Active (step 4)  
**Flow:**

1. System refuses the save with the message of BR-008, stores none of the changed settings and keeps the stored time zone (BR-005, BR-007).
2. Use case continues at step 3.

### A2: Invalid Duration

**Trigger:** The Bar Session duration is not a whole number of minutes greater than zero (step 4)  
**Flow:**

1. System refuses the save, stores none of the changed settings and marks the duration with the message of BR-008 (BR-007).
2. Use case continues at step 3.

### A3: Invalid Time Zone

**Trigger:** The time zone is not an IANA time zone name of at most 50 characters (step 4)  
**Flow:**

1. System refuses the save, stores none of the changed settings and marks the time zone with the message of BR-008 (BR-007).
2. Use case continues at step 3.

### A4: Activity Ended

**Trigger:** The Selected Activity is in status Completed, Cancelled or Interrupted (step 2)  
**Flow:**

1. System displays the settings without allowing them to be changed, with the message of BR-008 (BR-006).
2. Use case ends.

### A5: Activity Ended Before The Save

**Trigger:** The Activity is no longer in status Preparation or Active when the Supervisor saves (step 4)  
**Flow:**

1. System refuses the save with the message of A4, stores none of the changed settings (BR-006, BR-007).
2. System displays the settings without allowing them to be changed.
3. Use case ends.

### A6: Another Activity Selected Before The Save

**Trigger:** Another Activity became the Selected Activity after the settings were opened (step 4)  
**Flow:**

1. System refuses the save with the message of BR-008 and stores none of the changed settings, neither on the Activity whose settings were shown nor on the Activity now selected (BR-007).
2. Use case ends.

## Postconditions

### Success Postconditions

- The Activity carries the stored Bar Session duration, multiple-units setting, End-of-Activity Policy and time zone.

### Failure Postconditions

- The previously stored settings remain unchanged.

## Business Rules

### BR-001: Default Duration

A new Activity has a Bar Session duration of 90 minutes until a Supervisor changes it. The product sets no business minimum or maximum; the check of step 4 is input validation only.

### BR-002: Change Applies To The Next Bar Session

A changed duration applies to Bar Sessions that start after the change; an open Bar Session keeps the duration it started with.

### BR-003: End-of-Activity Policy Values

The End-of-Activity Policy is either "Refund" (the remaining balance is refunded) or "Encourage Spending" (Participants are encouraged to spend the remaining balance).

### BR-004: Multiple Units

When the multiple-units setting is off, a Sale contains at most one unit of each Product unless the Product sets its own Sale Quantity Maximum (UC-021 BR-004).

### BR-005: Time Zone

The time zone of an Activity is Europe/Brussels unless a Supervisor sets another one while the Activity is in status Preparation; UC-006 BR-001 evaluates its dates in that time zone.

### BR-006: Settings Changeable Before The End

The settings of an Activity can be changed only while it is in status Preparation or Active; in status Completed, Cancelled or Interrupted they are shown but cannot be changed.

### BR-007: All Or Nothing

A save stores either all changed settings or none of them: when one change is refused, no change of that save is stored.

### BR-008: Texts

The screen is in Dutch (C-012). The labels are "Duur van een barsessie (minuten)", "Meerdere stuks van een product per verkoop toestaan", "Na de activiteit" with the choices "Resterend tegoed terugbetalen" (Refund) and "Aanmoedigen om het tegoed op te maken" (Encourage Spending), and "Tijdzone"; the screen is titled "Instellingen van de activiteit" and saves with "Opslaan". The messages are: step 5 "De instellingen zijn opgeslagen."; A2 "Geef een geheel aantal minuten groter dan 0 in."; A3 "Geef een geldige tijdzone in, zoals Europe/Brussels."; A1, and next to the time zone in status Active, "De tijdzone kan alleen gewijzigd worden tijdens de voorbereiding."; A4 "De activiteit is afgelopen; de instellingen kunnen niet meer gewijzigd worden."; A6 "Er is intussen een andere activiteit gekozen; de instellingen zijn niet opgeslagen." The texts are proposed and approved when the product owner validates the application.
