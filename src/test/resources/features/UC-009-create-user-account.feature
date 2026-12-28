# Scenarios of docs/use_cases/UC-009-create-user-account.md.
# Tags: @UC-XXX for the use case, @A1 ... for an alternative flow, @BR-XXX for a business rule of this
# use case, @NFR-XXX and @C-XXX for a requirement whose limit the scenario checks.
@UC-009
Feature: UC-009 Create User Account
  As a Platform Host, I create a User Account for a new person and invite them to complete it,
  so that access can be granted to them.

  Background:
    Given the Platform Host "Paula Host" with email address "paula.host@example.test" is signed in
    And the browser prefers English

  Scenario: The Platform Host creates a User Account and the Invitation is sent
    When the Platform Host creates a User Account for "Nora New" with email address "nora.new@example.test"
    Then the confirmation "User Account created and Invitation sent to nora.new@example.test" is shown
    And a User Account for "nora.new@example.test" exists in status invited without the Platform Host role
    And the User Account of "nora.new@example.test" has one Invitation that is not used
    And the Security Audit Log records that "paula.host@example.test" created the User Account of "nora.new@example.test"

  @BR-002 @BR-003 @NFR-009 @C-012
  Scenario: The Invitation states the exact moment its link stops being valid, in Dutch first, then in English
    When the Platform Host creates a User Account for "Nora New" with email address "nora.new@example.test"
    Then an Invitation email is sent to "nora.new@example.test"
    And the Invitation expires exactly 14 days after it was handed to the Email Service
    And the Invitation email states that moment with date, time and time zone Europe/Brussels in Dutch before it states it in English

  @C-012
  Scenario: The confirmation is in Dutch when the browser prefers Dutch
    Given the browser prefers Dutch
    When the Platform Host creates a User Account for "Nora New" with email address "nora.new@example.test"
    Then the confirmation "Gebruikersaccount aangemaakt en uitnodiging verstuurd naar nora.new@example.test" is shown

  Scenario: A Platform Host reaches Create User Account
    When the Platform Host opens Create User Account
    Then Create User Account is shown

  Scenario: Only a Platform Host reaches Create User Account
    Given a member with email address "mia.member@example.test" is signed in
    When they open Create User Account
    Then Create User Account is not shown

  @A1 @BR-001
  Scenario Outline: An email address that is already used shows the existing User Account
    Given a User Account of "Ilse Invited" with email address "ilse.invited@example.test" exists in status invited
    When the Platform Host creates a User Account for "Ilse Again" with email address "<entered email address>"
    Then the message "A User Account already exists for this email address: Ilse Invited (ilse.invited@example.test), status Invited." is shown
    And there is exactly one User Account for "ilse.invited@example.test"
    And no Invitation email is sent

    Examples:
      | entered email address     |
      | ilse.invited@example.test |
      | ILSE.INVITED@EXAMPLE.TEST |

  @A1 @BR-001 @C-012
  Scenario: The existing User Account is shown in Dutch when the browser prefers Dutch
    Given the browser prefers Dutch
    And a User Account of "Ilse Invited" with email address "ilse.invited@example.test" exists in status invited
    When the Platform Host creates a User Account for "Ilse Again" with email address "ilse.invited@example.test"
    Then the message "Er bestaat al een gebruikersaccount voor dit e-mailadres: Ilse Invited (ilse.invited@example.test), status Uitgenodigd." is shown

  @A2
  Scenario Outline: An invalid email address is refused
    When the Platform Host creates a User Account for "Nora New" with email address "<email address>"
    Then the email address is refused with the message "<message>"
    And no User Account is created for that email address

    Examples:
      | email address         | message                               |
      |                       | Enter the email address of the person |
      | nora.new.example.test | Enter a valid email address           |

  @A2
  Scenario: An email address longer than 254 characters is refused
    When the Platform Host creates a User Account for "Nora New" with an email address of 255 characters
    Then the email address is refused with the message "The email address is at most 254 characters"
    And no User Account is created for that email address

  @A2
  Scenario: An email address of 254 characters is accepted
    When the Platform Host creates a User Account for "Nora New" with an email address of 254 characters
    Then a User Account for that email address exists in status invited

  @A3 @BR-004
  Scenario: The User Account stays invited without an Invitation when the Email Service does not accept it
    Given the Email Service does not accept emails
    When the Platform Host creates a User Account for "Nora New" with email address "nora.new@example.test"
    Then the message "The User Account of nora.new@example.test was created, but the Invitation email could not be sent. Resend it later." is shown
    And a User Account for "nora.new@example.test" exists in status invited without the Platform Host role
    And no Invitation is recorded for "nora.new@example.test"

  @A2 @A4
  Scenario: A missing name and an invalid email address are both refused at once
    When the Platform Host creates a User Account for "" with email address "nora.new.example.test"
    Then the name is refused with the message "Enter the name of the person"
    And the email address is refused with the message "Enter a valid email address"
    And no User Account is created for that email address

  @A4
  Scenario: A missing name is refused
    When the Platform Host creates a User Account for "" with email address "nora.new@example.test"
    Then the name is refused with the message "Enter the name of the person"
    And no User Account is created for that email address

  @A4
  Scenario: A name longer than 100 characters is refused
    When the Platform Host creates a User Account with a name of 101 characters and email address "nora.new@example.test"
    Then the name is refused with the message "The name is at most 100 characters"
    And no User Account is created for that email address

  @A4
  Scenario: A name of 100 characters is accepted
    When the Platform Host creates a User Account with a name of 100 characters and email address "nora.new@example.test"
    Then a User Account for that email address exists in status invited
