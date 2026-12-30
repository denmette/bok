# Use Case: Manage Product Catalogue

## Overview

**Use Case ID:** UC-021  
**Use Case Name:** Manage Product Catalogue  
**Primary Actor:** Supervisor  
**Goal:** Maintain the Categories and Products of the Selected Activity with prices and Purchase Rules, so that the bar shows exactly what can be sold and under which rules.  
**Trigger:** Supervisor chooses to work on the catalogue of the Selected Activity.  
**Status:** Approved  

**Requirements:** [FR-038, FR-039, FR-040, FR-041, FR-042, FR-043, FR-044, FR-045, FR-118, NFR-008, NFR-022, C-011, C-014](../requirements.md)

## Preconditions

- Supervisor is signed in and the Selected Activity is in status Preparation or Active.

## Main Success Scenario

1. Supervisor opens the catalogue.
2. System shows the Categories with their Products, prices, active or inactive status, Purchase Limits, Sale Quantity Maximums and Age Restrictions.
3. Supervisor adds a Category with a name and an optional Purchase Limit; a new Category is created active.
4. Supervisor adds a Product to the new Category with a name, a price, whether it is active, and an optional Purchase Limit, Sale Quantity Maximum and minimum age.
5. System checks the Category and Product details (BR-001, BR-008).
6. System stores the Category and the Product and shows the Product at the bar when it is active; an active Product of an inactive Category is not shown (BR-007).

## Alternative Flows

### A1: Change A Category Or Product

**Trigger:** Supervisor selects an existing Category or Product instead of adding one (step 3)  
**Flow:**

1. Supervisor changes its name, price, status, Purchase Limit, Sale Quantity Maximum or minimum age, or moves a Product to another Category of the Activity.
2. System checks the changed details as in step 5; when a detail is invalid, System marks it with the reason as in A4, stores nothing, and the Supervisor corrects it in A1 step 1.
3. System stores the change; a changed price applies to new Sales only.
4. Use case ends.

### A2: Remove A Category Or Product

**Trigger:** Supervisor chooses to remove a Category or Product instead of adding one (step 3)  
**Flow:**

1. System checks that no Sale and no Approval Request contains the Product, or any Product of the Category, and that a Category has no Products left (BR-009).
2. System removes the Category or Product.
3. Use case ends.

### A3: Removal Of A Sold Or Requested Product

**Trigger:** A Sale or an Approval Request contains the Product, or a Product of the Category, that the Supervisor chose to remove in A2 (step 3)  
**Flow:**

1. System refuses the removal and offers to set the Product or the Category to inactive instead.
2. When the Supervisor accepts, System sets the Product or the Category to inactive; it stays in the catalogue and is no longer shown or sold at the bar (BR-007).
3. When the Supervisor declines, System changes nothing.
4. Use case ends.

### A4: Invalid Details

**Trigger:** A name is missing, a Category name is longer than 50 characters or a Product name longer than 100, a price is missing, negative or has more than 2 decimals, a Purchase Limit, Sale Quantity Maximum or minimum age is not a whole number greater than zero, or a Product Purchase Limit is not lower than the Purchase Limit of its Category (step 5)  
**Flow:**

1. System marks each invalid detail with the reason and stores nothing.
2. Supervisor corrects the marked details.
3. Use case continues at step 5.

### A5: Add A Product To An Existing Category

**Trigger:** Supervisor selects an existing Category to add a Product to instead of adding a Category (step 3)  
**Flow:**

1. Supervisor adds a Product to the Category with a name, a price, whether it is active, and an optional Purchase Limit, Sale Quantity Maximum and minimum age.
2. System checks the Product details as in step 5; when a detail is invalid, System marks it with the reason as in A4, stores nothing, and the Supervisor corrects it in A5 step 1.
3. System stores the Product and shows it at the bar when the Product and its Category are active (BR-007).
4. Use case ends.

### A6: Add A Category Without A Product

**Trigger:** Supervisor stores the new Category without adding a Product to it (step 4)  
**Flow:**

1. System checks the Category details as in step 5; when a detail is invalid, System marks it with the reason as in A4, stores nothing, and the Supervisor corrects it in step 3.
2. System stores the active Category without Products.
3. Use case ends.

### A7: Category Still Has Products

**Trigger:** The Category that the Supervisor chose to remove in A2 still has Products, and no Sale and no Approval Request contains any of them (step 3)  
**Flow:**

1. System refuses the removal and states that its Products must first be removed (A2) or moved to another Category (A1).
2. Use case ends.

## Postconditions

### Success Postconditions

- The catalogue contains the Categories and Products with the stored prices and Purchase Rules.
- Members see only active Products of active Categories at the bar, with price and Purchase Rules.

### Failure Postconditions

- Completed Sales keep the Products and prices they were recorded with.
- No Category or Product that a Sale or an Approval Request refers to is removed.
- No Category that still has Products is removed.
- No invalid detail is stored.

## Business Rules

### BR-001: Price

A price is an amount in euro of 0.00 or more with at most 2 decimals.

### BR-002: Purchase Limit Per Bar Session

A Purchase Limit caps the units of a Product, or of all Products of a Category together, that a Participant may buy during one Bar Session; which units count is set by UC-028 BR-003. A new Bar Session starts a new limit period.

### BR-003: Strictest Rule Wins

Each Purchase Limit that applies to a Product leaves a remainder: the Category limit minus the units of all its Products already counted in the Bar Session (BR-002), and the Product limit minus the units of that Product already counted. The smallest remainder is the number of units the Participant may still buy. Example: with a Category limit of 5, a Product limit of 3 and 4 units of other Products of the Category already bought, 1 more unit of the Product is allowed. An Age Restriction applies next to the Purchase Limits: a Product the Participant is too young for is blocked, whatever units the Purchase Limits still allow.

### BR-004: Sale Quantity Maximum

The Sale Quantity Maximum caps the units of one Product in a single Sale. When a Product sets none, the multiple-units setting of the Activity applies (UC-005 BR-004). It is separate from the Purchase Limit.

### BR-005: Price Change

A changed price applies only to Sales recorded after the change.

### BR-006: Removal

A Category or Product that a historical Sale or an Approval Request refers to, directly or through one of its Products, is never removed; it can only be set to inactive, so that every Sale and Exception keeps its Product (FR-084). A Category or Product that no Sale and no Approval Request refers to can be removed.

### BR-007: Inactive Category

No Product of an inactive Category is shown or sold at the bar, even when the Product itself is active (FR-118).

### BR-008: Product Limit Stricter Than Category Limit

A Product Purchase Limit is lower than the Purchase Limit of its Category (FR-041); an equal or higher one is refused. The check applies whenever a Product or a Category is added or changed, and when a Product is moved to another Category.

### BR-009: Category With Products

A Category that still has Products cannot be removed; its Products must first be removed or moved to another Category.
