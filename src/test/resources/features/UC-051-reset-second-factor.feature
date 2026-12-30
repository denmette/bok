# Scenarios of docs/use_cases/UC-051-reset-second-factor.md.
# Tags: @UC-XXX for the use case, @A1 ... for an alternative flow, @BR-XXX for a business rule of this
# use case, @NFR-XXX and @C-XXX for a requirement whose limit the scenario checks.
# The User Accounts, their Second Factor, Recovery Codes, Passkey and role are in
# src/test/resources/db/migration/R__uc051_reset_second_factor.sql; the Platform Host Paula Host is in
# R__uc009_create_user_account.sql. How the Platform Host checks the identity is left to the Platform Host (BR-002).
@UC-051
Feature: UC-051 Reset Second Factor
  As a Platform Host, I let another Staff User who lost the Second Factor and its Recovery Codes sign in with the
  password again.

  Background:
    Given the Platform Host "Paula Host" with email address "paula.host@example.test" is signed in

  @BR-002 @BR-003 @NFR-021
  Scenario: The Platform Host resets the Second Factor of a Staff User after checking the identity
    When the Platform Host chooses to reset the Second Factor of "rob.reset@example.test"
    Then the confirmation "Bevestig dat je hebt nagegaan dat deze vraag echt van Rob Reset (rob.reset@example.test) komt. Na de reset meldt Rob Reset zich aan met het wachtwoord, zonder verificatiecode." is asked for
    When the Platform Host confirms
    Then the message "De tweestapsverificatie van Rob Reset is gereset." is shown
    And the password sign-in method of "rob.reset@example.test" has no Second Factor and no Recovery Codes
    And the password, the Passkey, the status and the role of "rob.reset@example.test" are unchanged
    And the Security Audit Log records the Second Factor Reset of "rob.reset@example.test" by "paula.host@example.test"

  @BR-004 @NFR-009 @C-012
  Scenario: The Staff User is told by email who reset the Second Factor, when, and what to do
    When the Platform Host resets the Second Factor of "rob.reset@example.test"
    Then the reset email is sent to "rob.reset@example.test" with the subject "Je tweestapsverificatie is gereset" and the text "Dag Rob Reset, Paula Host heeft op <moment> de tweestapsverificatie van je account gereset. Je meldt je nu aan met je wachtwoord, zonder verificatiecode. Stel daarna een nieuwe tweestapsverificatie in via Mijn account. Herken je dit niet? Neem dan contact op via <contactadres van het platform>."

  @BR-003
  Scenario: After the reset the Staff User signs in with the password alone and is reminded
    When the Platform Host resets the Second Factor of "rob.reset@example.test"
    And the Staff User signs in as "rob.reset@example.test" with the right password
    Then the reminder "Beveilig je account met tweestapsverificatie. Zo kan niemand zich aanmelden met alleen je wachtwoord." is shown with the choices "Nu instellen" and "Later"

  @A1 @BR-001
  Scenario: A Platform Host cannot reset the Second Factor of their own User Account
    When the Platform Host chooses to reset the Second Factor of "paula.host@example.test"
    Then the message "Je kunt je eigen tweestapsverificatie niet resetten. Vraag het aan een andere Platform Host." is shown
    And no confirmation is asked for
    And no Second Factor Reset is recorded for "paula.host@example.test"

  @A2
  Scenario: A User Account without a Second Factor is not reset
    When the Platform Host chooses to reset the Second Factor of "gina.geen@example.test"
    Then the message "Gina Geen heeft geen tweestapsverificatie ingesteld." is shown
    And no confirmation is asked for
    And no Second Factor Reset is recorded for "gina.geen@example.test"

  @A3 @BR-001 @BR-003 @BR-004
  Scenario: Another Platform Host is reset, told that the next password sign-in sets up a new Second Factor at once
    When the Platform Host chooses to reset the Second Factor of "hilde.host@example.test"
    Then the confirmation "Bevestig dat je hebt nagegaan dat deze vraag echt van Hilde Host (hilde.host@example.test) komt. Na de reset meldt Hilde Host zich aan met het wachtwoord, zonder verificatiecode. Hilde Host is Platform Host en moet bij de volgende aanmelding met wachtwoord meteen een nieuwe tweestapsverificatie instellen." is asked for
    When the Platform Host confirms
    Then the message "De tweestapsverificatie van Hilde Host is gereset." is shown
    And the password sign-in method of "hilde.host@example.test" has no Second Factor and no Recovery Codes
    And the reset email is sent to "hilde.host@example.test" with the subject "Je tweestapsverificatie is gereset" and the text "Dag Hilde Host, Paula Host heeft op <moment> de tweestapsverificatie van je account gereset. Je meldt je nu aan met je wachtwoord, zonder verificatiecode. Bij je volgende aanmelding met wachtwoord stel je meteen een nieuwe tweestapsverificatie in. Herken je dit niet? Neem dan contact op via <contactadres van het platform>."
    When the Staff User signs in as "hilde.host@example.test" with the right password
    Then the message "Als Platform Host moet je tweestapsverificatie instellen voordat je verdergaat." is shown with the setup of a Second Factor, without the choice "Later"

  @A4 @BR-002
  Scenario: Without the confirmation nothing changes
    When the Platform Host chooses to reset the Second Factor of "rob.reset@example.test"
    And the Platform Host does not confirm
    Then the Second Factor and the 10 Recovery Codes of "rob.reset@example.test" are unchanged
    And no Second Factor Reset is recorded for "rob.reset@example.test"
    And no email is sent

  @A5
  Scenario: The reset stays when the Email Service does not accept the email
    Given the Email Service does not accept emails
    When the Platform Host resets the Second Factor of "rob.reset@example.test"
    Then the message "De tweestapsverificatie van Rob Reset is gereset, maar de e-mail kon niet verstuurd worden." is shown
    And the password sign-in method of "rob.reset@example.test" has no Second Factor and no Recovery Codes
    And the Security Audit Log records the Second Factor Reset of "rob.reset@example.test" by "paula.host@example.test"

  Scenario: A Platform Host reaches Reset Second Factor
    When the Platform Host opens Reset Second Factor
    Then Reset Second Factor is shown

  Scenario: Only a Platform Host reaches Reset Second Factor
    Given a member with email address "mia.member@example.test" is signed in
    When they open Reset Second Factor
    Then Reset Second Factor is not shown
