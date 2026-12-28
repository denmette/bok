# Use Case: Submit Activity Registration Request

## Overview

**Use Case ID:** UC-001  
**Use Case Name:** Submit Activity Registration Request  
**Primary Actor:** Requester, Supervisor  
**Secondary Actors:** Email Service  
**Goal:** Ask the Platform Host to run a new Activity on the platform, without entering any Participant data.  
**Trigger:** A Requester asks to run a new Activity on the platform.  
**Status:** Reviewed  

**Requirements:** [FR-001, FR-002, FR-003, FR-104](../requirements.md)

## Preconditions

_None — the public website is open to everyone._

## Main Success Scenario

1. Requester opens the activity registration form on the public website.
2. System displays the form for activity name, planned start date, planned end date, location, proposed Supervisor and contact email address.
3. Requester enters the details and submits the Activity Registration Request.
4. System checks that every mandatory detail is present and that the dates are valid.
5. System stores the Activity Registration Request as unconfirmed, and Email Service delivers a single-use confirmation link to the contact email address.
6. Requester opens the confirmation link.
7. System checks that the link is valid and unused, marks the Activity Registration Request as pending and confirms that the Platform Host will review it and answer by email.

## Alternative Flows

### A1: Request From The Operational Application

**Trigger:** A signed-in Supervisor opens the form from the dashboard (step 2)  
**Flow:**

1. System prefills the proposed Supervisor and the contact email address from the Supervisor's User Account.
2. Supervisor completes the details and submits the Activity Registration Request.
3. System checks the details as in step 4; when one is missing or invalid, it marks the detail and the Supervisor corrects it and submits again.
4. System stores the request as pending without a confirmation link, because the email address of the User Account is already confirmed.
5. Use case ends.

### A2: Missing Or Invalid Details

**Trigger:** A mandatory detail is missing or a date is invalid (step 4)  
**Flow:**

1. System marks each missing or invalid detail with the reason.
2. Use case continues at step 3.

### A3: Confirmation Link Expired Or Used

**Trigger:** The confirmation link is expired or already used (step 7)  
**Flow:**

1. System states that the link is no longer valid; an unconfirmed request never enters the review queue and is removed when its link expires (UC-044).
2. Use case ends.

## Postconditions

### Success Postconditions

- The Activity Registration Request is pending, with a confirmed contact email address, and appears in the review queue of the Platform Host (UC-002).
- The Activity Registration Request contains no Participant data.

### Failure Postconditions

- No unconfirmed Activity Registration Request appears in the review queue.
- No Participant data is stored.

## Business Rules

### BR-001: No Participant Data

The form asks for no data about Participants: no names, dates of birth or counts of named persons.

### BR-002: Valid Dates

The planned start date is today or later, and the planned end date is on or after the planned start date.

### BR-003: Confirmed Contact Email Address

Every Activity Registration Request contains a contact email address, to which the Platform Host's decision is sent. A public request enters the review queue only after the Requester confirmed the address through a single-use confirmation link, valid for 7 days. An unconfirmed request is removed automatically when its link expires (UC-044). The address belongs to the request and is not Participant data.
