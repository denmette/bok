# Use Case: Read Privacy Information

## Overview

**Use Case ID:** UC-036  
**Use Case Name:** Read Privacy Information  
**Primary Actor:** Staff User, Requester  
**Goal:** Understand which personal data the platform collects, why, who sees it and how long it is kept.  
**Trigger:** A person wants to know how the platform handles personal data.  
**Status:** Draft  

**Requirements:** [FR-088, C-012, C-020](../requirements.md)

## Preconditions

_None — the Privacy Information is public._

## Main Success Scenario

1. Staff User or Requester opens the Privacy Information from the public website or the operational application.
2. System shows the Privacy Information in Dutch (BR-002).

## Alternative Flows

_None — no step of the main success scenario can fail or branch._

## Postconditions

### Success Postconditions

- The person has seen the Privacy Information in Dutch.

### Failure Postconditions

_None — the use case changes no data._

## Business Rules

### BR-001: Content

The Privacy Information states which personal data is collected, why each kind is needed, when Participants may be added, who can see the data, how long it is kept, how Extensions work, and what is anonymised and which aggregated results remain.

### BR-002: Languages

The Privacy Information is written in Dutch (C-012).
