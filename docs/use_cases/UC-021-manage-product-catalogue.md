# Use Case: Manage Product Catalogue

## Overview

**Use Case ID:** UC-021  
**Use Case Name:** Manage Product Catalogue  
**Primary Actor:** Supervisor  
**Goal:** Maintain the Categories and Products of the Selected Activity with prices and Purchase Rules, so that the bar shows exactly what can be sold and under which rules.  
**Trigger:** Supervisor chooses to work on the catalogue of the Selected Activity.  
**Status:** Draft  

**Requirements:** [FR-038, FR-039, FR-040, FR-041, FR-042, FR-043, FR-044, FR-045, C-011, NFR-022, FR-118](../requirements.md)

## Preconditions

- Supervisor is signed in and the Selected Activity is in status Preparation or Active.

## Main Success Scenario

1. Supervisor opens the catalogue.
2. System shows the Categories with their Products, prices, active or inactive status, Purchase Limits, Sale Quantity Maximums and Age Restrictions.
3. Supervisor adds a Category with a name, active status and an optional Purchase Limit.
4. Supervisor adds a Product to the Category with a name, a price, active status and an optional Purchase Limit, Sale Quantity Maximum and minimum age.
5. System checks the Category and Product details.
6. System stores the Category and the Product and shows the active Product at the bar.

## Alternative Flows

### A1: Change A Category Or Product

**Trigger:** Supervisor selects an existing Category or Product (step 3)  
**Flow:**

1. Supervisor changes its name, price, status, Purchase Limit, Sale Quantity Maximum or minimum age.
2. System checks the details as in step 5.
3. System stores the change; a changed price applies to new Sales only.
4. Use case ends.

### A2: Remove A Category Or Product

**Trigger:** Supervisor chooses to remove a Category or Product (step 3)  
**Flow:**

1. System checks that no Sale and no Approval Request contains the Product, or any Product of the Category.
2. System removes the Category or Product.
3. Use case ends.

### A3: Removal Of A Sold Or Requested Product

**Trigger:** A Sale or an Approval Request contains the Product, or a Product of the Category (step 3)  
**Flow:**

1. System refuses the removal and offers to set the Product or the Category to inactive instead.
2. Use case ends.

### A4: Invalid Details

**Trigger:** A name is missing, a price is negative or has more than 2 decimals, or a Purchase Limit, Sale Quantity Maximum or minimum age is not a whole number greater than zero (step 5)  
**Flow:**

1. System marks each invalid detail with the reason.
2. Use case continues at step 4.

## Postconditions

### Success Postconditions

- The catalogue contains the Categories and Products with the stored prices and Purchase Rules.
- Members see only active Products of active Categories at the bar, with price and Purchase Rules.

### Failure Postconditions

- Completed Sales keep the Products and prices they were recorded with.
- No Category or Product that a Sale or an Approval Request refers to is removed.

## Business Rules

### BR-001: Price

A price is an amount in euro of 0.00 or more with at most 2 decimals.

### BR-002: Purchase Limit Per Bar Session

A Purchase Limit caps the units a Participant buys during one Bar Session; a Category limit counts the units of all its Products together. A new Bar Session starts a new limit period.

### BR-003: Strictest Rule Wins

When several Purchase Rules apply to a Product, the one that allows the fewest units, or the highest minimum age, applies.

### BR-004: Sale Quantity Maximum

The Sale Quantity Maximum caps the units of one Product in a single Sale. When a Product sets none, the multiple-units setting of the Activity applies (UC-005 BR-004). It is separate from the Purchase Limit.

### BR-005: Price Change

A changed price applies only to Sales recorded after the change.

### BR-006: Removal

A Category or Product that a historical Sale or an Approval Request refers to, directly or through one of its Products, is never removed; it can only be set to inactive, so that every Sale and Exception keeps its Product (FR-084). A Category or Product that no Sale and no Approval Request refers to can be removed.

### BR-007: Inactive Category

No Product of an inactive Category is shown or sold at the bar, even when the Product itself is active (FR-118).
