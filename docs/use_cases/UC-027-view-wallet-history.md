# Use Case: View Wallet History

## Overview

**Use Case ID:** UC-027  
**Use Case Name:** View Wallet History  
**Primary Actor:** Supervisor  
**Goal:** Explain the balance of a Wallet from all its entries.  
**Trigger:** Supervisor needs to explain or check the balance of a Wallet.  
**Status:** Draft  

**Requirements:** [FR-058, NFR-008](../requirements.md)

## Preconditions

- Supervisor is signed in and the Selected Activity is not Anonymised.

## Main Success Scenario

1. Supervisor selects a Participant or a Family Wallet and chooses its history.
2. System shows the balance, the Available Balance, and every Top-up, Sale, Reservation, Refund and Correction in time sequence, each with amount, date and time and the Staff User who recorded it.
3. Supervisor selects an entry.
4. System shows the details of the entry with its Corrections.

## Alternative Flows

_None — the history only shows recorded entries; no step can fail or branch._

## Postconditions

### Success Postconditions

- The Supervisor sees every entry that makes up the balance of the Wallet.

### Failure Postconditions

_None — the use case changes no data._

## Business Rules

### BR-001: Available Balance

The Available Balance is the balance minus the amounts of all open Reservations on the Wallet.
