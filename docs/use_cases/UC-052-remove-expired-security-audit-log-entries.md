# Use Case: Remove Expired Security Audit Log Entries

## Overview

**Use Case ID:** UC-052  
**Use Case Name:** Remove Expired Security Audit Log Entries  
**Primary Actor:** Scheduler  
**Goal:** Remove every Security Audit Log entry older than 12 months, so that security data is not kept longer than NFR-021 allows.  
**Trigger:** A new calendar day starts in the Europe/Brussels time zone, the platform default (C-022).  
**Status:** Draft  

**Requirements:** [NFR-021, C-022](../requirements.md)  
**Layers:** Service

## Preconditions

- Security Audit Log entries are stored with the time their event occurred.

## Main Success Scenario

1. Scheduler starts the daily cleanup run of the Security Audit Log.
2. System selects every Security Audit Log entry whose event occurred more than 12 months before the start of the run (BR-001).
3. System removes each selected entry.
4. System records the number of removed entries and the time of the run, without any content of the removed entries (BR-002).

## Alternative Flows

### A1: Nothing To Remove

**Trigger:** No Security Audit Log entry is older than 12 months (step 2)  
**Flow:**

1. System records the run with zero removed entries.
2. Use case ends.

## Postconditions

### Success Postconditions

- No Security Audit Log entry older than 12 months exists.
- The run is recorded with its time and the number of removed entries.

### Failure Postconditions

- No Security Audit Log entry of the last 12 months is removed.

## Business Rules

### BR-001: Twelve Months

An entry is removed once its event occurred more than 12 months before the start of the run, counted in the Europe/Brussels time zone (C-022); an entry of exactly 12 months or less stays. This is the retention period of NFR-021 that UC-036 BR-003 tells Staff Users.

### BR-002: Run Without Content

The record of the run has only its time and the number of removed entries, never a Staff User, an email address or an event of a removed entry.
