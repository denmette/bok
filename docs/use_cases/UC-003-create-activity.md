# Use Case: Create Activity

## Overview

**Use Case ID:** UC-003  
**Use Case Name:** Create Activity  
**Primary Actor:** Platform Host  
**Goal:** Create an Activity directly, without an Activity Registration Request.  
**Trigger:** Platform Host decides to set up an Activity that was agreed outside the platform.  
**Status:** Implemented  

**Requirements:** [FR-008, FR-012, NFR-008, C-012, C-022](../requirements.md)

## Preconditions

- Platform Host is signed in.

## Main Success Scenario

1. Platform Host chooses to create an Activity.
2. System displays the form "Activiteit aanmaken" with the fields "Naam van de activiteit", "Geplande startdatum", "Geplande einddatum" and "Locatie", the labels of UC-001.
3. Platform Host enters the details and confirms with "Activiteit aanmaken".
4. System checks that every detail is present and not too long and that the dates are valid (BR-001).
5. System creates the Activity in status Preparation with the settings of BR-003, shows "Activiteit <naam> aangemaakt in status Voorbereiding.", with <naam> the activity name as entered, and offers to appoint its Primary Supervisor (UC-004).

## Alternative Flows

### A1: Missing Or Invalid Details

**Trigger:** A detail is missing or too long, or a date is invalid (step 4)  
**Flow:**

1. System creates nothing and marks every refused detail at once with its message of UC-001 A2: "Vul dit veld in" for a missing detail; "De naam van de activiteit is maximaal 100 tekens" or "De locatie is maximaal 200 tekens" for a detail that is too long; "De startdatum mag niet in het verleden liggen" for a planned start date before today; and "De einddatum mag niet voor de startdatum liggen" for a planned end date before the planned start date (BR-001).
2. Use case continues at step 3.

## Postconditions

### Success Postconditions

- An Activity in status Preparation exists with the settings of BR-003, without Participant data and without a Primary Supervisor.

### Failure Postconditions

- No Activity is created.

## Business Rules

### BR-001: Valid Dates

The dates follow UC-001 BR-002.

### BR-002: Available Only After Assignment

The Activity becomes available to a Supervisor as UC-002 BR-002 states.

### BR-003: Settings Of A New Activity

A new Activity starts with the time zone Europe/Brussels, a Bar Session duration of 90 minutes, the multiple-units setting off (UC-005 BR-004) and the End-of-Activity Policy Refund. A Supervisor can change them (UC-005).
