# Use Case: Register Sale

## Overview

**Use Case ID:** UC-028  
**Use Case Name:** Register Sale  
**Primary Actor:** Member  
**Goal:** Sell Products to a Participant at the bar, paid from their Wallet, within the Purchase Rules and the Available Balance.  
**Trigger:** A Participant asks at the bar to buy one or more Products.  
**Status:** Draft  

**Requirements:** [FR-059, FR-060, FR-061, FR-062, FR-063, FR-064, FR-065, FR-066, FR-067, FR-069, FR-071, FR-118, NFR-017, NFR-018, NFR-022, C-026](../requirements.md)

## Preconditions

- Member is signed in and has a role in the Selected Activity.
- The catalogue of the Activity has active Products in active Categories (UC-021).

## Main Success Scenario

1. Member searches for the Participant by first name, or by surname when the Member is a Supervisor (BR-011).
2. System shows the matching Participants of the Selected Activity, named as BR-011 says.
3. Member selects the Participant.
4. System checks that the Activity is in status Active and that the Individual Wallet is not negative, and shows the Participant with the Available Balance of the Individual Wallet and, when the Participant is linked to a Family Wallet, the Available Balance of the Family Wallet.
5. System shows the active Products of the active Categories with price and Purchase Rules.
6. Member selects one or more Products and their quantities.
7. System checks the Sale Quantity Maximum, the Purchase Limits for the current Bar Session and the Age Restrictions of every selected Product.
8. System shows the total of the Sale and the Available Balance after the Sale.
9. Member confirms the Sale.
10. System checks that the Activity is in status Active and that the total does not exceed the Available Balance of the Individual Wallet.
11. System starts a new Bar Session for the Activity when none is open.
12. System records the Sale, reduces the balance of the Individual Wallet by the total, and shows the confirmation with the remaining Available Balance.

## Alternative Flows

### A1: No Matching Participant

**Trigger:** No Participant of the Selected Activity matches the search (step 2)  
**Flow:**

1. System states that no Participant matches.
2. Use case continues at step 1.

### A2: Date Of Birth Missing

**Trigger:** The selected Participant has no date of birth (step 4)  
**Flow:**

1. System states that the Participant cannot buy until a Supervisor completes the date of birth (UC-023).
2. Use case ends.

### A3: Quantity Above The Sale Quantity Maximum

**Trigger:** A quantity exceeds the Sale Quantity Maximum of the Product (step 7)  
**Flow:**

1. System refuses the quantity and shows the maximum.
2. Use case continues at step 6.

### A4: Product Blocked By A Purchase Rule

**Trigger:** A selected Product would exceed a Purchase Limit for the current Bar Session, or the Participant is younger than its minimum age (step 7)  
**Flow:**

1. System marks the Product as blocked and names the rule that blocks it.
2. Member removes the blocked Product from the Sale and may request an Exception for it (UC-030).
3. Use case continues at step 6.

### A5: Remainder From The Family Wallet

**Trigger:** The total exceeds the Available Balance of the Individual Wallet and the Participant is linked to a Family Wallet whose Available Balance covers the remainder (step 10)  
**Flow:**

1. System shows the amount from the Individual Wallet, the remainder from the Family Wallet, and asks for explicit confirmation to use the Family Wallet.
2. Member confirms the use of the Family Wallet.
3. System starts a new Bar Session when none is open, records the Sale with both amounts, reduces both balances and shows the confirmation.
4. Use case ends.

### A6: Family Wallet Not Confirmed

**Trigger:** Member does not confirm the use of the Family Wallet that A5 offers (step 10)  
**Flow:**

1. System records no Sale.
2. Use case continues at step 6.

### A7: Available Balance Too Low

**Trigger:** The total exceeds the Available Balance of the Individual Wallet, and of the Family Wallet together with it when linked (step 10)  
**Flow:**

1. System refuses the Sale and shows the shortfall.
2. Use case continues at step 6.

### A8: Activity Stopped During The Sale

**Trigger:** The Activity is no longer in status Active when the Sale is confirmed (step 10)  
**Flow:**

1. System refuses the Sale and states that Sales are possible only while the Activity is Active.
2. Use case ends.

### A9: Individual Wallet Negative

**Trigger:** The balance of the Individual Wallet of the selected Participant is less than 0.00 (step 4)  
**Flow:**

1. System states that the Participant can neither buy nor request an Exception, also not from a Family Wallet, until a Supervisor resolves the negative balance (UC-025 or UC-026).
2. Use case ends.

### A10: Activity Not Active When The Participant Is Shown

**Trigger:** The Activity is not in status Active (step 4)  
**Flow:**

1. System states that Sales are possible only while the Activity is Active.
2. Use case ends.

## Postconditions

### Success Postconditions

- The Sale is recorded with Wallet or Wallets and their amounts, Products, quantities, unit prices, total, date and time, Bar Session and the Staff User who recorded it.
- The balance of each Wallet used is lower by the amount taken from it.
- A Bar Session of the Activity is open.

### Failure Postconditions

- No Sale is recorded and no balance changes.
- No Available Balance becomes less than 0.00.
- No Family Wallet is used without explicit confirmation.

## Business Rules

### BR-001: Search Scope

The search finds only Participants of the Selected Activity.

### BR-002: Age On The Date Of The Sale

The age of the Participant is calculated from the date of birth and the date of the Sale in the time zone of the Activity.

### BR-003: Units Counted For A Purchase Limit

A Purchase Limit counts the units of the Product, or of the Category, in the Participant's completed Sales of the current Bar Session with the quantities after every Correction (UC-026), plus the units in the Sale being registered. A cancelled Sale counts no units, and units sold through an approved Exception do not count.

### BR-004: Strictest Rule

UC-021 BR-003 applies.

### BR-005: No Negative Balance

A Sale is refused when its total exceeds the Available Balance of the Individual Wallet, or of the Individual Wallet and the linked Family Wallet together. While the Individual Wallet is negative after a Correction (UC-026 BR-003), the Participant can make no Sale and no Approval Request, also not paid from a Family Wallet. A negative Family Wallet contributes nothing to a Sale.

### BR-006: Family Wallet Remainder

When the Individual Wallet does not cover the total, its whole Available Balance is used first and only the remainder is taken from the Family Wallet, after explicit confirmation in the Sale. One Sale records both amounts.

### BR-007: Bar Session Start

When no Bar Session of the Activity is open, the Sale starts one for all Members of the Activity, as the first Approval Request does (UC-030); it lasts the Bar Session duration of UC-005.

### BR-008: Sales Only While Active

Sales can be recorded only while the Activity is in status Active.

### BR-009: Price At The Time Of The Sale

A Sale keeps the unit prices that applied when it was recorded.

### BR-010: Only Active Products Of Active Categories

UC-021 BR-007 applies: only an active Product of an active Category is shown and sold.

### BR-011: What A Member Sees Of A Participant

A Member who is not a Supervisor of the Activity sees a Participant as the first name and the first letter of the surname with a full stop ("Lotte V."), finds Participants by first name only, and never sees the date of birth or the age (C-026); a Product an Age Restriction blocks shows only "Nog geen <minimum age>" ("Nog geen 16"). A Supervisor sees the full name and finds Participants by first name or surname.
