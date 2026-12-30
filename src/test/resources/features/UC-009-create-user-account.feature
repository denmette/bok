# Scenarios of docs/use_cases/UC-009-create-user-account.md.
# Tags: @UC-XXX for the use case, @A1 ... for an alternative flow, @BR-XXX for a business rule of this
# use case, @NFR-XXX and @C-XXX for a requirement whose limit the scenario checks.
@UC-009
Feature: UC-009 Create User Account
  As a Platform Host, I create a User Account in status invited for a new person and invite them
  to complete it; roles on the platform are granted to it in other use cases.

  Background:
    Given the Platform Host "Paula Host" with email address "paula.host@example.test" is signed in

  @NFR-021
  Scenario: The Platform Host creates a User Account and the Invitation is sent
    When the Platform Host creates a User Account for "Nora New" with email address "nora.new@example.test"
    Then the confirmation "Account aangemaakt en uitnodiging verstuurd naar nora.new@example.test" is shown
    And a User Account for "nora.new@example.test" exists in status invited without the Platform Host role
    And the User Account of "nora.new@example.test" has one Invitation that is not used
    And the Security Audit Log records that "paula.host@example.test" created the User Account of "nora.new@example.test"

  @BR-002 @BR-003 @NFR-009 @C-012
  Scenario: The Invitation is in Dutch and states the exact moment its link stops being valid
    When the Platform Host creates a User Account for "Nora New" with email address "nora.new@example.test"
    Then an Invitation email is sent to "nora.new@example.test"
    And the Invitation expires exactly 14 days after it was handed to the Email Service
    And the Invitation email states that moment as "<dag> <maand> <jaar> om <uu:mm:ss> (Europe/Brussels)"
    And the Invitation email has the subject "Uitnodiging voor Bar op Kamp"
    And the Invitation email reads "Dag Nora New, er is een account voor je aangemaakt op Bar op Kamp. Vervolledig je account via deze link. De link kan één keer gebruikt worden en is geldig tot <moment>: <link>"

  @C-012
  Scenario: The screens are in Dutch also when the browser prefers English
    Given the browser prefers English
    When the Platform Host creates a User Account for "Nora New" with email address "nora.new@example.test"
    Then the confirmation "Account aangemaakt en uitnodiging verstuurd naar nora.new@example.test" is shown

  # NFR-008, WCAG 2.1 AA: the outcome of an action is a toast that the Platform Host can close; the tag @NFR-008
  # follows once the Requirements line of UC-009 links NFR-008 (OQ-237)
  Scenario: The confirmation has a cross with a Dutch name that closes it
    When the Platform Host creates a User Account for "Nora New" with email address "nora.new@example.test"
    Then the confirmation "Account aangemaakt en uitnodiging verstuurd naar nora.new@example.test" can be closed with a cross named "Melding sluiten"
    When the Platform Host closes the confirmation with its cross
    Then no confirmation is shown any more

  Scenario: A confirmation closes by itself after 8 seconds
    When the Platform Host creates a User Account for "Nora New" with email address "nora.new@example.test"
    Then the confirmation "Account aangemaakt en uitnodiging verstuurd naar nora.new@example.test" closes by itself after 8 seconds

  Scenario: A refusal stays until it is closed and is announced at once
    Given a User Account of "Ilse Invited" with email address "ilse.invited@example.test" exists in status invited
    When the Platform Host creates a User Account for "Iemand Anders" with email address "ilse.invited@example.test"
    Then the refusal "Er bestaat al een account voor dit e-mailadres: Ilse Invited (ilse.invited@example.test), status Uitgenodigd." stays until it is closed and is announced at once

  Scenario: A Platform Host reaches Create User Account
    When the Platform Host opens Create User Account
    Then Create User Account is shown

  Scenario: Only a Platform Host reaches Create User Account
    Given a member with email address "mia.member@example.test" is signed in
    When they open Create User Account
    Then Create User Account is not shown

  @A1 @BR-001
  Scenario Outline: An email address that is already used shows the existing User Account
    Given a User Account of "<name>" with email address "<email address>" exists in status <status>
    When the Platform Host creates a User Account for "Iemand Anders" with email address "<entered email address>"
    Then the message "Er bestaat al een account voor dit e-mailadres: <name> (<email address>), status <shown status>." is shown
    And the email address is refused with the message "Dit e-mailadres wordt al gebruikt"
    And there is exactly one User Account for "<email address>"
    And no Invitation email is sent

    Examples:
      | name          | email address              | status   | shown status  | entered email address      |
      | Ilse Invited  | ilse.invited@example.test  | invited  | Uitgenodigd   | ilse.invited@example.test  |
      | Ilse Invited  | ilse.invited@example.test  | invited  | Uitgenodigd   | ILSE.INVITED@EXAMPLE.TEST  |
      | Arne Actief   | arne.actief@example.test   | active   | Actief        | arne.actief@example.test   |
      | Dirk Disabled | dirk.disabled@example.test | disabled | Uitgeschakeld | dirk.disabled@example.test |

  @A2
  Scenario Outline: An invalid email address is refused
    When the Platform Host creates a User Account for "Nora New" with email address "<email address>"
    Then the email address is refused with the message "<message>"
    And no User Account is created for that email address

    Examples:
      | email address         | message                             |
      |                       | Geef het e-mailadres van de persoon in |
      | nora.new.example.test | Geef een geldig e-mailadres in      |

  @A2
  Scenario: An email address longer than 254 characters is refused
    When the Platform Host creates a User Account for "Nora New" with an email address of 255 characters
    Then the email address is refused with the message "Het e-mailadres is maximaal 254 tekens"
    And no User Account is created for that email address

  @A2
  Scenario: An email address of 254 characters is accepted
    When the Platform Host creates a User Account for "Nora New" with an email address of 254 characters
    Then a User Account for that email address exists in status invited

  @A3 @BR-004
  Scenario: The User Account stays invited without an Invitation when the Email Service does not accept it
    Given the Email Service does not accept emails
    When the Platform Host creates a User Account for "Nora New" with email address "nora.new@example.test"
    Then the message "Het account van nora.new@example.test is aangemaakt, maar de uitnodigingsmail kon niet verstuurd worden. Verstuur ze later opnieuw." is shown
    And a User Account for "nora.new@example.test" exists in status invited without the Platform Host role
    And no Invitation is recorded for "nora.new@example.test"

  @A2 @A4
  Scenario: A missing name and an invalid email address are both refused at once
    When the Platform Host creates a User Account for "" with email address "nora.new.example.test"
    Then the name is refused with the message "Geef de naam van de persoon in"
    And the email address is refused with the message "Geef een geldig e-mailadres in"
    And no User Account is created for that email address

  @A4
  Scenario: A missing name is refused
    When the Platform Host creates a User Account for "" with email address "nora.new@example.test"
    Then the name is refused with the message "Geef de naam van de persoon in"
    And no User Account is created for that email address

  @A4
  Scenario: A name longer than 100 characters is refused
    When the Platform Host creates a User Account with a name of 101 characters and email address "nora.new@example.test"
    Then the name is refused with the message "De naam is maximaal 100 tekens"
    And no User Account is created for that email address

  @A4
  Scenario: A name of 100 characters is accepted
    When the Platform Host creates a User Account with a name of 100 characters and email address "nora.new@example.test"
    Then a User Account for that email address exists in status invited
