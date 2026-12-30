# Use Case: Manage Family Wallets

## Overview

**Use Case ID:** UC-024  
**Use Case Name:** Manage Family Wallets  
**Primary Actor:** Supervisor  
**Goal:** Decide which Participants share one Family Wallet, so that money brought for several family members need not be divided per child.  
**Trigger:** Supervisor learns that money is brought for several Participants together, or that a Family Wallet, its name or its links must change.  
**Status:** Approved  

**Requirements:** [FR-054, FR-055, FR-108, FR-109, NFR-008, NFR-017](../requirements.md)

## Preconditions

- Supervisor is signed in and the Selected Activity is in status Preparation or Active.
- The Selected Activity has Participants.

## Main Success Scenario

1. Supervisor opens the Family Wallets of the Selected Activity, which System offers only to a Supervisor of the Selected Activity and never to a Member (BR-004).
2. System lists the Family Wallets that have not ended (BR-006) with their linked Participants and balances.
3. Supervisor creates a Family Wallet with a name and selects the Participants who share it.
4. System checks that the name is entered and has at most 100 characters, that at least two Participants are selected (BR-002), that all selected Participants are linked as members of one Family, that none is linked to another Family Wallet, and that the Family has no Family Wallet that has not ended (BR-007).
5. System creates the Family Wallet with balance 0.00, links the Participants and shows the Family Wallet with them at the bar.

## Alternative Flows

### A1: Participant Already Linked

**Trigger:** A selected Participant is linked to another Family Wallet (step 4)  
**Flow:**

1. System marks the Participant and names the other Family Wallet.
2. Use case continues at step 3.

### A2: Not Linked As One Family

**Trigger:** A selected Participant is not linked as a member of the same Family as the others (step 4)  
**Flow:**

1. System marks the Participant and states that the Family relationship is recorded first (UC-023).
2. Use case continues at step 3.

### A9: Invalid Name Or Too Few Participants

**Trigger:** The name of the new Family Wallet is missing or longer than 100 characters, or fewer than two Participants are selected (step 4)  
**Flow:**

1. System marks the name with the reason, or states that a new Family Wallet is shared by at least two Participants, and creates nothing.
2. Use case continues at step 3.

### A3: Link Another Participant

**Trigger:** Supervisor selects an existing Family Wallet and links another Participant (step 3)  
**Flow:**

1. System checks that the Participant is a member of the same Family and not linked to another Family Wallet, and stores the link.
2. Use case ends.

### A7: Participant Cannot Be Linked

**Trigger:** The Participant to link to an existing Family Wallet is not a member of the same Family, or is linked to another Family Wallet (step 3)  
**Flow:**

1. System refuses the link and states the reason: record the Family relationship first (UC-023), or remove the Participant from the other Family Wallet first.
2. Use case continues at step 3.

### A4: Remove A Participant From The Family Wallet

**Trigger:** Supervisor removes a Participant from a Family Wallet to which at least one other Participant stays linked (step 3)  
**Flow:**

1. System checks that the Participant has no Approval Request waiting for decision with a Reservation on the Family Wallet.
2. System removes the link of that Participant; the Family Wallet and its balance stay with the remaining linked Participants.
3. Use case ends.

### A5: Remove The Last Participant Or The Family Wallet

**Trigger:** Supervisor removes the last linked Participant from a Family Wallet, or removes the Family Wallet (step 3)  
**Flow:**

1. System checks that the Family Wallet has balance 0.00, no open Reservation and no financial entries; a released Reservation does not block the removal.
2. System removes the Family Wallet and the links of its Participants; a released Reservation on it keeps its amount and loses its link to the Family Wallet.
3. Use case ends.

### A6: Family Wallet In Use

**Trigger:** The Family Wallet whose last Participant is removed, or which is removed, has a balance, an open Reservation or financial entries (step 3)  
**Flow:**

1. System refuses the removal and names the reason.
2. Use case ends.

### A8: Reservation Still Open

**Trigger:** The Participant to remove from the Family Wallet has an Approval Request waiting for decision with a Reservation on it (step 3)  
**Flow:**

1. System refuses the removal and names the Approval Request, which is decided (UC-031) or cancelled (UC-033) first.
2. Use case ends.

### A10: Rename A Family Wallet

**Trigger:** Supervisor selects an existing Family Wallet and changes its name, for example after System gave it a neutral name when a Participant was removed (UC-023 A3) (step 3)  
**Flow:**

1. System checks that the name is entered and has at most 100 characters; when it is not, System marks the name with the reason, keeps the stored name and lets the Supervisor enter it again.
2. System stores the new name; the balance and the links do not change.
3. Use case ends.

### A11: Family Already Has A Family Wallet

**Trigger:** The Family of the selected Participants already has a Family Wallet that has not ended (step 4)  
**Flow:**

1. System creates nothing and shows "Dit gezin heeft al een gezinsportemonnee: <naam gezinsportemonnee>. Koppel de deelnemers aan die gezinsportemonnee.", with the name of that Family Wallet (BR-007).
2. Use case continues at step 3.

## Postconditions

### Success Postconditions

- The Family Wallet exists with the name and exactly the linked Participants the Supervisor chose, or is removed without balance, open Reservation and financial entries.

### Failure Postconditions

- No Participant is linked to more than one Family Wallet.
- No Family Wallet is created without a name of at most 100 characters or with fewer than two Participants.
- No Family Wallet links Participants who are not members of one Family.
- No Family has more than one Family Wallet that has not ended.
- No Family Wallet with a balance, an open Reservation or financial entries is left without a linked Participant or removed, and no Family Wallet stays without a linked Participant unless it ended when its Family dissolved (BR-006).

## Business Rules

### BR-001: One Family Wallet Per Participant

A Participant belongs to at most one Family (UC-023 BR-005), is linked to at most one Family Wallet and always keeps an Individual Wallet, which takes over the balance of the Family Wallet when the Family dissolves (BR-006).

### BR-002: Participants Of A Family Wallet

A new Family Wallet is created for at least two Participants. A Participant can be removed from a Family Wallet while at least one other Participant stays linked; the Family Wallet and its balance stay with the remaining Participants. A Family Wallet with one linked Participant left stays while its Family has at least two Participants; it ends when its Family dissolves (BR-006). Removing the last Participant, or the Family Wallet itself, is refused while the Family Wallet has a balance, an open Reservation or financial entries; a released Reservation does not block it. Removing or erasing a linked Participant from the Activity follows UC-023 A3, UC-023 BR-003, UC-023 BR-008, UC-041 and BR-006.

### BR-003: Separate From Family Relationship

A Family Wallet exists only when Participants share money brought for several family members, and only for Participants linked as members of one Family (UC-023 BR-005). Not every Family uses a Family Wallet; linking Participants as a Family creates no Family Wallet.

### BR-004: Only Supervisors Link

Only a Supervisor links Participants to a Family Wallet or removes them; a Member cannot.

### BR-005: Open Reservation Keeps The Link

A Participant stays linked to a Family Wallet while an Approval Request of that Participant waits for decision with a Reservation on the Family Wallet (UC-030 A2), so that an approval never takes money from a Family Wallet the Participant no longer shares.

### BR-006: Family Dissolves

A Family has at least two Participants. When the removal (UC-023 A3) or erasure (UC-041) of a Participant, or an unlink (UC-023 A2), leaves a Family with a single Participant, the Family dissolves in the same operation: the Family relationship of that Participant and every link to its Family Wallet end. A Family Wallet with balance 0.00, no open Reservation and no financial entries is then removed as in A5. Any other Family Wallet ends: its financial entries stay on it unchanged (NFR-017), it is renamed "Gezinsportemonnee <n>" as in UC-023 BR-003, and System records a Family Wallet Transfer that takes its whole balance, also 0.00 or a negative one, to the Individual Wallet of the remaining Participant, so that the ended Family Wallet keeps balance 0.00 and the history of that Individual Wallet shows the Family Wallet Transfer with the entries of the ended Family Wallet. A Family Wallet Transfer moves no money into or out of the totals of the Activity and is never changed or deleted before Anonymisation. A later Correction of an entry of the ended Family Wallet (UC-026) returns money to or takes money from that Individual Wallet instead, so that the ended Family Wallet keeps balance 0.00. A Family Wallet with an open Reservation does not end (BR-005): the removal or unlink that would dissolve its Family is refused until the Approval Request is decided (UC-031) or cancelled (UC-033). A Family left with no Participant ends as well; it has no Family Wallet, because a linked Participant cannot be unlinked from its Family (UC-023 BR-005).

### BR-007: One Family Wallet Per Family

A Family has at most one Family Wallet that has not ended (BR-006), which every Participant of the Family can be linked to (A3). A new Family Wallet is refused for a Family that already has one (OQ-087).
