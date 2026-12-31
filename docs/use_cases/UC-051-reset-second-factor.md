# Use Case: Reset Second Factor

## Overview

**Use Case ID:** UC-051  
**Use Case Name:** Reset Second Factor  
**Primary Actor:** Platform Host  
**Secondary Actors:** Email Service  
**Goal:** Let another Staff User who lost the Second Factor and its Recovery Codes sign in with the password again.  
**Trigger:** A Staff User asks a Platform Host to reset the Second Factor of their User Account.  
**Status:** Implemented  

**Requirements:** [FR-128, NFR-008, NFR-009, NFR-013, NFR-021, C-012](../requirements.md)

## Preconditions

- Platform Host is signed in.

## Main Success Scenario

1. Platform Host selects a User Account and chooses "Tweestapsverificatie resetten".
2. System checks that the User Account is not the one of the Platform Host (BR-001) and that its password sign-in method has a Second Factor, and asks for confirmation with the text "Bevestig dat je hebt nagegaan dat deze vraag echt van <naam> (<e-mailadres>) komt. Na de reset meldt <naam> zich aan met het wachtwoord, zonder verificatiecode." (BR-002).
3. Platform Host confirms having checked the identity of the person.
4. System removes the Second Factor and voids its Recovery Codes (BR-003), records the event Second Factor Reset in the Security Audit Log with the Platform Host who confirmed the check (NFR-021), and hands the email of BR-004 to the Email Service.
5. System shows the message "De tweestapsverificatie van <naam> is gereset."

## Alternative Flows

### A1: Own User Account

**Trigger:** The selected User Account is the one of the Platform Host (step 2)  
**Flow:**

1. System refuses with the message "Je kunt je eigen tweestapsverificatie niet resetten. Vraag het aan een andere Platform Host." and changes nothing (BR-001).
2. Use case ends.

### A2: No Second Factor

**Trigger:** The User Account has no password sign-in method with a Second Factor (step 2)  
**Flow:**

1. System shows the message "<naam> heeft geen tweestapsverificatie ingesteld." and changes nothing.
2. Use case ends.

### A3: User Account Of A Platform Host

**Trigger:** The selected User Account has the Platform Host role (step 2)  
**Flow:**

1. System adds to the confirmation the sentence "<naam> is Platform Host en moet bij de volgende aanmelding met wachtwoord meteen een nieuwe tweestapsverificatie instellen." (BR-003, UC-011 A13).
2. Use case continues at step 3.

### A4: Platform Host Cancels

**Trigger:** Platform Host does not confirm (step 3)  
**Flow:**

1. System changes nothing.
2. Use case ends.

### A5: Email Not Sent

**Trigger:** Email Service does not accept the email when System hands it over (step 4)  
**Flow:**

1. System keeps the Second Factor reset and the event recorded, and shows the message "De tweestapsverificatie van <naam> is gereset, maar de e-mail kon niet verstuurd worden."
2. Use case ends.

## Postconditions

### Success Postconditions

- The password sign-in method of the User Account has no Second Factor and no Recovery Codes; its password, Passkeys and roles are unchanged.
- The reset is recorded in the Security Audit Log with the Platform Host who confirmed the check of the identity.
- The email of BR-004 was handed to the Email Service, unless the Email Service refused it (A5).

### Failure Postconditions

- The Second Factor and the Recovery Codes of the User Account remain unchanged.
- No Platform Host resets the Second Factor of their own User Account.
- No Second Factor is reset without the confirmation of the Platform Host that the identity was checked.

## Business Rules

### BR-001: Never One's Own

A Platform Host never resets the Second Factor of their own User Account, so that the Second Factor of a Platform Host is reset only by another Platform Host. A Platform Host who lost the Second Factor signs in with a Recovery Code (UC-011 A14), with a Passkey, or asks another Platform Host. When the only Platform Host lost both the Second Factor and the Recovery Codes, the Deployment Operator handles it outside the application (OQ-233), and UC-048 step 2 advises a lone Platform Host to add a Passkey or a second Platform Host.

### BR-002: Identity Checked

The reset requires the confirmation of the Platform Host of having checked that the request comes from the person of the User Account. How the Platform Host checks the identity, by a call, in person or otherwise, is left to the Platform Host (OQ-232); this use case records only the confirmation.

### BR-003: What The Reset Changes

The reset removes the Second Factor of the password sign-in method and voids all its Recovery Codes, used or not. The password, the Passkeys, the status and the roles of the User Account stay as they are. Every later password sign-in shows the reminder of UC-011 BR-009; for a User Account with the Platform Host role, the next password sign-in requires a new Second Factor before anything else (UC-011 A13, NFR-013).

### BR-004: Reset Email

The email is written in Dutch (C-012) to the address of the User Account, with the subject "Je tweestapsverificatie is gereset" and the text "Dag <naam>, <naam Platform Host> heeft op <moment> de tweestapsverificatie van je account gereset. Je meldt je nu aan met je wachtwoord, zonder verificatiecode. Stel daarna een nieuwe tweestapsverificatie in via Mijn account. Herken je dit niet? Neem dan contact op via <contactadres van het platform>." The moment is written as in UC-011 BR-007. For a User Account with the Platform Host role (A3), the third sentence is "Bij je volgende aanmelding met wachtwoord stel je meteen een nieuwe tweestapsverificatie in." The email names what happened and the action required (NFR-009).
