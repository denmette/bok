# Use Case: Configure Activity Settings

## Overview

**Use Case ID:** UC-005  
**Use Case Name:** Configure Activity Settings  
**Primary Actor:** Supervisor  
**Goal:** Set the general bar settings of an Activity before or during the Activity, without entering personal data.  
**Trigger:** Supervisor chooses to configure the settings of the Selected Activity.  
**Status:** Draft  

**Requirements:** [FR-011, FR-012, FR-013, FR-014, C-022](../requirements.md)

## Preconditions

- Supervisor is signed in and the Selected Activity is in status Preparation or Active.

## Main Success Scenario

1. Supervisor opens the settings of the Selected Activity.
2. System displays the Bar Session duration in minutes, the multiple-units setting, the End-of-Activity Policy and the time zone of the Activity.
3. Supervisor changes one or more settings and saves them.
4. System checks that the Bar Session duration is a whole number of minutes greater than zero.
5. System stores the settings and confirms them.

## Alternative Flows

### A1: Time Zone Changed After Preparation

**Trigger:** The Supervisor changes the time zone while the Activity is not in status Preparation (step 3)  
**Flow:**

1. System refuses the change and keeps the stored time zone.
2. Use case continues at step 3.

### A2: Invalid Duration

**Trigger:** The Bar Session duration is not a whole number of minutes greater than zero (step 4)  
**Flow:**

1. System refuses the value and marks the duration.
2. Use case continues at step 3.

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

The End-of-Activity Policy is either "refund remaining balance" or "encourage spending remaining balance".

### BR-004: Multiple Units

When the multiple-units setting is off, a Sale contains at most one unit of each Product unless the Product sets its own Sale Quantity Maximum (UC-021 BR-004).

### BR-005: Time Zone

The time zone of an Activity is Europe/Brussels unless a Supervisor sets another one while the Activity is in status Preparation; UC-006 BR-001 evaluates its dates in that time zone.
