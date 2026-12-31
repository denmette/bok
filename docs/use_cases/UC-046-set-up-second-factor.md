# Use Case: Set Up Second Factor

## Overview

**Use Case ID:** UC-046  
**Use Case Name:** Set Up Second Factor  
**Primary Actor:** Staff User  
**Goal:** Protect one's password sign-in with a Second Factor, so that nobody can sign in with the password alone.  
**Trigger:** Staff User chooses "Nu instellen" in the reminder of UC-011 BR-009, on the dashboard, or on the screen of UC-011 A6.  
**Status:** Implemented  

**Requirements:** [FR-120, FR-127, NFR-008, NFR-013, NFR-021, C-012, C-024](../requirements.md)

## Preconditions

- Staff User is signed in (UC-011) with a User Account that has a password sign-in method without a Second Factor.

## Main Success Scenario

1. System creates a new secret for the Second Factor.
2. System shows the secret as a code to scan and as text to type, with the instruction "Voeg Bar op Kamp toe aan je authenticator-app of wachtwoordmanager en geef de verificatiecode in die je daar te zien krijgt.", the help text "Je kunt hiervoor bijvoorbeeld Microsoft Authenticator, Google Authenticator of een wachtwoordmanager met ondersteuning voor verificatiecodes gebruiken." and the choice "Later" (BR-003, C-012).
3. Staff User adds the secret to an authenticator app or password manager and enters the verification code that it shows.
4. System checks that the code belongs to the secret at the moment it is entered (BR-001).
5. System stores the secret of the Second Factor with the password sign-in method (BR-002), makes its Recovery Codes (BR-004), records the event Second Factor Set Up in the Security Audit Log (NFR-021), shows "Tweestapsverificatie is ingeschakeld. Voortaan vragen we je bij het aanmelden naast je wachtwoord ook om een verificatiecode." (C-012) with the Recovery Codes as BR-004 describes, and, once the Staff User chooses "Ik heb mijn herstelcodes bewaard", goes back to where the setup started: the dashboard, the screen of UC-011 A6, or after the reminder what UC-011 A12 step 3 shows.

## Alternative Flows

### A1: Wrong Code

**Trigger:** The entered code does not belong to the secret at that moment (step 4)  
**Flow:**

1. System stores nothing and marks the code with the message "De verificatiecode is ongeldig. Probeer het opnieuw.", keeping the same secret.
2. Use case continues at step 3.

### A2: Setup Cancelled

**Trigger:** Staff User chooses "Later" instead of entering a code (step 3)  
**Flow:**

1. System stores nothing, forgets the secret and goes back to where the setup started, as in step 5; the dashboard and the screen of UC-011 A6 keep showing the message "Je hebt tweestapsverificatie nog niet ingeschakeld." of UC-011 BR-009.
2. Use case ends.

## Postconditions

### Success Postconditions

- The password sign-in method has a Second Factor, and every later password sign-in asks for its code (UC-011 BR-001).
- The password sign-in method has 10 unused Recovery Codes, shown once (BR-004).
- The setup is recorded in the Security Audit Log.

### Failure Postconditions

- No Second Factor is stored without a code that belongs to its secret.
- No Recovery Code is stored in a readable form or shown after the screen that shows it once.

## Business Rules

### BR-001: Code Of The Moment

An authenticator app shows a new code every 30 seconds. A code belongs to the secret when it is the code of the 30 seconds in which it is entered, or of the 30 seconds just before or just after, so that a small difference between the clocks of the device and the platform does not refuse it. UC-011 checks the code of a password sign-in in the same way.

### BR-002: Secret Shown Once

The secret is shown only during the setup; after step 5 it is never shown again. It is stored encrypted, as C-024 requires.

### BR-003: Authenticator Apps And Password Managers

The secret follows the common standard for time-based verification codes, so that every authenticator app and every password manager that generates verification codes can use it, such as Microsoft Authenticator, Google Authenticator or a password manager with verification codes.

### BR-004: Recovery Codes

Every Second Factor comes with 10 Recovery Codes, each 10 random letters and digits, which System shows once, at the setup and when a new set is made (UC-048 A3, A17), with the text "Bewaar deze herstelcodes op een veilige plek. Ben je je authenticator-app kwijt, dan meld je je aan met je wachtwoord en een van deze codes. Elke code werkt één keer." and the choices "Kopiëren" and "Downloaden"; after that screen they are never shown again. System stores them only securely, never in a readable form. Each Recovery Code can be used once, at a password sign-in in place of the verification code (UC-011 A14). A new set voids every code of the earlier set; removing or resetting the Second Factor voids them all (UC-048 A4, UC-051 BR-003).
