# Use Case: Register Sale

## Overview

**Use Case ID:** UC-028  
**Use Case Name:** Register Sale  
**Primary Actor:** Member, Supervisor  
**Secondary Actors:** Platform Host, Email Service  
**Goal:** Sell Products to a Participant at the bar, paid from their Wallet, within the Purchase Rules and the Available Balance.  
**Trigger:** A Participant asks at the bar to buy one or more Products.  
**Status:** Approved  

**Requirements:** [FR-059, FR-060, FR-061, FR-062, FR-063, FR-064, FR-065, FR-066, FR-067, FR-069, FR-071, FR-118, NFR-006, NFR-008, NFR-017, NFR-018, NFR-022, C-012, C-022, C-026](../requirements.md)

## Preconditions

- The Staff User is signed in and is a Member or a Supervisor of the Selected Activity.
- The catalogue of the Activity has active Products in active Categories (UC-021).

## Main Success Scenario

1. Staff User searches for the Participant by first name, or also by surname when the Staff User is a Supervisor (BR-011).
2. System shows the matching Participants of the Selected Activity, named as BR-011 says.
3. Staff User selects the Participant.
4. System closes an overdue Bar Session of the Activity, one whose duration has passed (UC-029 BR-001), as UC-029 steps 2 to 4 do, in a transaction of its own (BR-007); it then checks that the Activity is in status Active and does not count as Completed (UC-006 BR-002), that the Participant has a date of birth and that the Available Balance of the Individual Wallet is not negative, and shows the Participant with the Available Balance of the Individual Wallet and, when the Participant is linked to a Family Wallet, the Available Balance of the Family Wallet.
5. System shows the active Products of the active Categories with price and Purchase Rules.
6. Staff User selects one or more Products and their quantities.
7. System checks the Sale Quantity Maximum, the Purchase Limits for the current Bar Session and the Age Restrictions of every selected Product.
8. System shows the total of the Sale and the Available Balance of the Individual Wallet after the Sale and, when the Sale takes a remainder from the Family Wallet (A5), also the Available Balance of the Family Wallet after the Sale.
9. Staff User confirms the Sale.
10. System checks that the Activity is in status Active and does not count as Completed (UC-006 BR-002), that every selected Product and its Category are still active (BR-010), and that the total does not exceed the Available Balance of the Individual Wallet.
11. System starts a new Bar Session for the Activity when none is open (BR-007).
12. System records the Sale, reduces the balance of the Individual Wallet by the total, and shows the confirmation with the remaining Available Balance; the check of step 10 and this reduction are one operation (BR-012).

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
2. Staff User removes the blocked Product from the Sale.
3. Use case continues at step 6.

### A5: Remainder From The Family Wallet

**Trigger:** The total exceeds the Available Balance of the Individual Wallet and the Participant is linked to a Family Wallet whose Available Balance covers the remainder (step 10)  
**Flow:**

1. System shows the amount from the Individual Wallet, the remainder from the Family Wallet, and asks for explicit confirmation to use the Family Wallet.
2. Staff User confirms the use of the Family Wallet.
3. System checks again that the Activity is in status Active and does not count as Completed (UC-006 BR-002, BR-008), that every Product and its Category are still active (BR-010, A13), and checks both Available Balances again, starts a new Bar Session as step 11 does, records the Sale with both amounts, reduces both balances in one operation with that check (BR-012) and shows the confirmation.
4. Use case ends.

### A6: Family Wallet Not Confirmed

**Trigger:** Staff User does not confirm the use of the Family Wallet that A5 offers (step 10)  
**Flow:**

1. System records no Sale.
2. Use case continues at step 6.

### A7: Available Balance Too Low

**Trigger:** The total exceeds the Available Balance of the Individual Wallet, and of the Family Wallet together with it when linked (step 10)  
**Flow:**

1. System refuses the Sale and shows the shortfall.
2. Use case continues at step 6.

### A8: Activity Stopped During The Sale

**Trigger:** The Activity is no longer in status Active, or counts as Completed (UC-006 BR-002), when the Sale is confirmed (step 10, A5 step 3)  
**Flow:**

1. System refuses the Sale and states that Sales are possible only while the Activity is Active.
2. Use case ends.

### A9: Individual Wallet Negative

**Trigger:** The Available Balance of the Individual Wallet of the selected Participant is less than 0.00 (step 4)  
**Flow:**

1. System states that the Participant can neither buy nor request an Exception, also not from a Family Wallet, until a Supervisor resolves the negative Available Balance (UC-025 or UC-026).
2. Use case ends.

### A10: Activity Not Active When The Participant Is Shown

**Trigger:** The Activity is not in status Active, or counts as Completed (UC-006 BR-002) (step 4)  
**Flow:**

1. System states that Sales are possible only while the Activity is Active.
2. Use case ends.

### A11: Exception Requested For A Blocked Product

**Trigger:** Staff User chooses to request an Exception for a Product that A4 marks as blocked, instead of removing it (step 7)  
**Flow:**

1. System records no Sale.
2. Staff User requests the Exception (UC-030) and continues with the next Participant, as UC-030 step 8 states.
3. Use case ends.

### A12: Closing The Overdue Bar Session Fails

**Trigger:** Closing the overdue Bar Session cannot be completed, as in UC-029 A1 (step 4)  
**Flow:**

1. System undoes the close as UC-029 A1 step 1 does, records no Sale and shows "Er ging iets mis bij het afsluiten van de vorige barsessie. Probeer het opnieuw."
2. System tells every Platform Host as UC-029 A1 step 2 does.
3. Use case continues at step 3.

### A13: Product Taken Off Sale

**Trigger:** A selected Product or its Category was set inactive after it was shown and before the Sale is confirmed (step 10, A5 step 3)  
**Flow:**

1. System records no Sale and shows "<Product> wordt niet meer verkocht" with the name of that Product, and the active Products of the active Categories as step 5 does (BR-010).
2. Use case continues at step 5.

## Postconditions

### Success Postconditions

- The Sale is recorded with Wallet or Wallets and their amounts, Products, quantities, unit prices, total, date and time, Bar Session and the Staff User who recorded it.
- The balance of each Wallet used is lower by the amount taken from it.
- A Bar Session of the Activity is open.

### Failure Postconditions

- No Sale is recorded and no balance changes.
- No Available Balance becomes less than 0.00.
- No Family Wallet is used without explicit confirmation.
- When the close of the overdue Bar Session fails (A12), that Bar Session stays open in the records with its Approval Requests waiting for decision and their Reservations open, as UC-029 A1 leaves it.

## Business Rules

### BR-001: Search Scope

The search finds only Participants of the Selected Activity.

### BR-002: Age On The Date Of The Sale

The age of the Participant is calculated from the date of birth and the date of the Sale in the time zone of the Activity.

### BR-003: Units Counted For A Purchase Limit

A Purchase Limit counts the units of the Product, or of the Category, in the Participant's completed Sales of the current Bar Session with the quantities after every Correction (UC-026), plus the units in the Sale being registered. When no Bar Session is open or the open one's duration has passed (UC-029 BR-001), only the units in the Sale being registered count. A cancelled Sale counts no units, and units sold through an approved Exception do not count.

### BR-004: Strictest Rule

UC-021 BR-003 applies.

### BR-005: No Negative Balance

On the balance, a Sale is refused only when its total exceeds the Available Balance of the Individual Wallet together with that of the linked Family Wallet, or of the Individual Wallet alone when no Family Wallet is linked. While the Available Balance of the Individual Wallet is negative after a Correction (UC-026 BR-003), the Participant can make no Sale and no Approval Request, also not paid from a Family Wallet. A Family Wallet whose Available Balance is negative contributes nothing to a Sale.

### BR-006: Family Wallet Remainder

When the Available Balance of the Individual Wallet does not cover the total, that Available Balance is used first in full, but only as far as it is positive, and only the remainder is taken from the Family Wallet, after explicit confirmation in the Sale. One Sale records both amounts.

### BR-007: Bar Session Start

An overdue Bar Session, one whose duration has passed and that counts as closed (UC-029 BR-001), is closed when the Participant is shown (step 4), before any balance check, as UC-029 steps 2 to 4 do: its waiting Approval Requests are rejected with the reason that the Bar Session closed, shown as "Barsessie gesloten", their Reservations are released and the notifications are added, in a transaction of its own. When that close fails, no Sale is recorded (A12). When no Bar Session of the Activity is open, the Sale starts a new one for all Members of the Activity, as the first Approval Request does (UC-030); it lasts the Bar Session duration of UC-005. A Sale belongs to the Bar Session that was open when the Participant was shown (step 4), even when its duration passes before the Sale is recorded (step 12); its units count toward that Bar Session (BR-003).

### BR-008: Sales Only While Active

Sales can be recorded only while the Activity is in status Active and does not count as Completed (UC-006 BR-002).

### BR-009: Price At The Time Of The Sale

UC-021 BR-005 applies: a Sale keeps the unit prices that applied when it was recorded.

### BR-010: Only Active Products Of Active Categories

UC-021 BR-007 applies: only an active Product of an active Category is shown and sold; this is checked again when the Sale is confirmed (step 10, A13).

### BR-011: What A Member Sees Of A Participant

A Member sees a Participant as the first name and the first letter of the surname with a full stop ("Lotte V."), finds Participants by first name only, and never sees the date of birth or the age (C-026); a Product an Age Restriction blocks shows only "Nog geen <minimum age>" ("Nog geen 16"). A Supervisor, Primary or Assistant, sees the full name and finds Participants by first name or surname.

### BR-012: No Double Spending

Concurrent Sales and Approval Requests on the same Wallet never spend or reserve more than its Available Balance (NFR-018); the balance check of step 10 and the reduction of step 12, or of A5 step 3, happen as one operation, as UC-030 BR-006 does for a Reservation. A Sale that a concurrent Sale or Reservation leaves uncovered is checked against the Available Balance that remains: it gets the remainder offer of A5 when the Family Wallet covers it, and otherwise the refusal of A7.
