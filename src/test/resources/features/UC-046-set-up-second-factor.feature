# Scenarios of docs/use_cases/UC-046-set-up-second-factor.md.
# Tags: @UC-XXX for the use case, @A1 ... for an alternative flow, @BR-XXX for a business rule of this
# use case, @NFR-XXX and @C-XXX for a requirement whose limit the scenario checks.
# The Staff Users without a Second Factor and their password are in
# src/test/resources/db/migration/R__uc011_sign_in.sql; the steps read the secret from the screen, as a person
# types it into an authenticator app, and compute its code.
@UC-046
Feature: UC-046 Set Up Second Factor
  As a Staff User who signs in with a password, I protect my account with two-step verification.

  @BR-003 @C-012
  Scenario: The setup shows the secret as a code to scan and as text, with the instruction and the help text
    Given "wim.wachtwoord@example.test" has signed in with a password without a Second Factor
    When the Staff User chooses "Nu instellen" on the reminder
    Then the setup shows the secret as a code to scan and as text to type
    And the code to scan holds the secret shown as a standard time-based key with periods of 30 seconds
    And the setup shows the instruction "Voeg Bar op Kamp toe aan je authenticator-app of wachtwoordmanager en geef de verificatiecode in die je daar te zien krijgt."
    And the setup shows the help text "Je kunt hiervoor bijvoorbeeld Microsoft Authenticator, Google Authenticator of een wachtwoordmanager met ondersteuning voor verificatiecodes gebruiken."
    And the setup offers the choice "Later"

  @BR-002 @BR-003 @BR-004 @NFR-021 @C-024
  Scenario: The Staff User sets up a Second Factor after the reminder
    Given "wim.wachtwoord@example.test" has signed in with a password without a Second Factor
    When the Staff User chooses "Nu instellen" on the reminder
    And the Staff User enters the verification code of the secret shown
    Then two-step verification is confirmed with "Tweestapsverificatie is ingeschakeld. Voortaan vragen we je bij het aanmelden naast je wachtwoord ook om een verificatiecode."
    And 10 Recovery Codes of 10 letters and digits are shown with the text "Bewaar deze herstelcodes op een veilige plek. Ben je je authenticator-app kwijt, dan meld je je aan met je wachtwoord en een van deze codes. Elke code werkt één keer."
    When the Staff User chooses "Ik heb mijn herstelcodes bewaard"
    Then the dashboard of "Zomerkamp 2027" is shown
    And the screen shows no message about two-step verification
    And the password sign-in method of "wim.wachtwoord@example.test" has a Second Factor, stored encrypted
    And the Security Audit Log records that "wim.wachtwoord@example.test" set up a Second Factor

  @BR-002 @NFR-013
  Scenario: Every later password sign-in asks for the code of the new Second Factor
    Given "wim.wachtwoord@example.test" has set up a Second Factor
    When the Staff User enters the email address "wim.wachtwoord@example.test" and the right password
    Then the Staff User is asked for the verification code
    When the Staff User enters the code of the new Second Factor
    Then no reminder is shown
    And the dashboard of "Zomerkamp 2027" is shown

  Scenario: The setup started from the dashboard goes back to the dashboard
    Given "wim.wachtwoord@example.test" has signed in with a password without a Second Factor
    And the Staff User chooses "Later" on the reminder
    When the Staff User chooses "Nu instellen" on the screen
    And the Staff User enters the verification code of the secret shown
    And the Staff User chooses "Ik heb mijn herstelcodes bewaard"
    Then the dashboard of "Zomerkamp 2027" is shown
    And the screen shows no message about two-step verification

  Scenario: The setup started from the screen without an Activity goes back to that screen
    Given "wanda.wachtwoord@example.test" has signed in with a password without a Second Factor
    When the Staff User chooses "Nu instellen" on the reminder
    And the Staff User enters the verification code of the secret shown
    And the Staff User chooses "Ik heb mijn herstelcodes bewaard"
    Then the Staff User is signed in and sees the message "Er is je nog geen activiteit toegewezen."
    And the screen shows no message about two-step verification

  Scenario: The setup after the reminder goes on to the choice of an Activity
    Given "willem.wachtwoord@example.test" has signed in with a password without a Second Factor
    When the Staff User chooses "Nu instellen" on the reminder
    And the Staff User enters the verification code of the secret shown
    And the Staff User chooses "Ik heb mijn herstelcodes bewaard"
    Then the Staff User is asked to choose one of "Zomerkamp 2027" and "Winterkamp 2027"

  @A1 @BR-001
  Scenario: A wrong code is marked, nothing is stored, and the same secret stays
    Given "wim.wachtwoord@example.test" has signed in with a password without a Second Factor
    When the Staff User chooses "Nu instellen" on the reminder
    And the Staff User enters a wrong verification code for the secret shown
    Then the verification code is marked with the message "De verificatiecode is ongeldig. Probeer het opnieuw."
    And the same secret is still shown
    And the password sign-in method of "wim.wachtwoord@example.test" has no Second Factor
    When the Staff User enters the verification code of the secret shown
    Then the password sign-in method of "wim.wachtwoord@example.test" has a Second Factor, stored encrypted

  @BR-001
  Scenario Outline: A code of the 30 seconds just before or just after is accepted
    Given "wim.wachtwoord@example.test" has signed in with a password without a Second Factor
    When the Staff User chooses "Nu instellen" on the reminder
    And the Staff User enters the code of the secret shown from <offset> periods of 30 seconds
    Then the password sign-in method of "wim.wachtwoord@example.test" has a Second Factor, stored encrypted

    Examples:
      | offset |
      | -1     |
      | 1      |

  @A1 @BR-001
  Scenario Outline: A code of an earlier or later period is refused
    Given "wim.wachtwoord@example.test" has signed in with a password without a Second Factor
    When the Staff User chooses "Nu instellen" on the reminder
    And the Staff User enters the code of the secret shown from <offset> periods of 30 seconds
    Then the verification code is marked with the message "De verificatiecode is ongeldig. Probeer het opnieuw."
    And the password sign-in method of "wim.wachtwoord@example.test" has no Second Factor

    Examples:
      | offset |
      | -3     |
      | 3      |

  @A2
  Scenario: "Later" stores nothing and the dashboard keeps telling that two-step verification is not enabled
    Given "wim.wachtwoord@example.test" has signed in with a password without a Second Factor
    When the Staff User chooses "Nu instellen" on the reminder
    And the Staff User chooses "Later" in the setup
    Then the dashboard of "Zomerkamp 2027" is shown
    And the screen shows the message "Je hebt tweestapsverificatie nog niet ingeschakeld." with the choice "Nu instellen"
    And the password sign-in method of "wim.wachtwoord@example.test" has no Second Factor

  @BR-004
  Scenario: The Recovery Codes are shown once, with "Kopiëren" and "Downloaden", and stored only as a hash
    Given "wim.wachtwoord@example.test" has signed in with a password without a Second Factor
    When the Staff User chooses "Nu instellen" on the reminder
    And the Staff User enters the verification code of the secret shown
    Then 10 Recovery Codes of 10 letters and digits are shown with the text "Bewaar deze herstelcodes op een veilige plek. Ben je je authenticator-app kwijt, dan meld je je aan met je wachtwoord en een van deze codes. Elke code werkt één keer."
    And the Recovery Codes are offered with the choices "Kopiëren", "Downloaden" and "Ik heb mijn herstelcodes bewaard"
    And "wim.wachtwoord@example.test" has 10 unused Recovery Codes, the ones shown, stored only as a one-way hash
    When the Staff User chooses "Ik heb mijn herstelcodes bewaard"
    Then the Recovery Codes are no longer shown

  @A1 @BR-004
  Scenario: A wrong code makes no Recovery Codes
    Given "wim.wachtwoord@example.test" has signed in with a password without a Second Factor
    When the Staff User chooses "Nu instellen" on the reminder
    And the Staff User enters a wrong verification code for the secret shown
    Then "wim.wachtwoord@example.test" has no Recovery Codes

  Scenario: The code field is marked for one-time codes, so that a password manager fills no email address there
    Given "wim.wachtwoord@example.test" has signed in with a password without a Second Factor
    When the Staff User chooses "Nu instellen" on the reminder
    Then a password manager is offered the verification code as a one-time code, with "wim.wachtwoord@example.test" as the hidden username

  @BR-002
  Scenario: A Staff User who has a Second Factor is not offered the setup again
    Given "sam.staff@example.test" has signed in
    When the Staff User opens the setup of two-step verification
    Then the dashboard of "Zomerkamp 2027" is shown
