# Scenarios of docs/use_cases/UC-003-create-activity.md.
# Tags: @UC-XXX for the use case, @A1 ... for an alternative flow, @BR-XXX for a business rule of this
# use case, @NFR-XXX and @C-XXX for a requirement whose limit the scenario checks.
# The screen texts are those of UC-003 steps 2, 3 and 5; the labels and field messages those of UC-001 (A1).
@UC-003
Feature: UC-003 Create Activity
  As a Platform Host, I create an Activity directly, without an Activity Registration Request.

  Background:
    Given the Platform Host "Paula Host" with email address "paula.host@example.test" is signed in

  Scenario: The Platform Host creates an Activity in status Preparation
    When the Platform Host creates the Activity "Bivak Kajotters" at "Kampplaats Westmalle" from 30 to 33 days from today
    Then the confirmation "Activiteit Bivak Kajotters aangemaakt in status Voorbereiding." is shown
    And the Activity "Bivak Kajotters" exists in status Preparation at "Kampplaats Westmalle" from 30 to 33 days from today
    And the Activity "Bivak Kajotters" was created without an Activity Registration Request
    And the Activity "Bivak Kajotters" has no Primary Supervisor

  Scenario: After the creation, the Platform Host can appoint the Primary Supervisor of the new Activity
    When the Platform Host creates the Activity "Bivak Kajotters" at "Kampplaats Westmalle" from 30 to 33 days from today
    And the Platform Host chooses to appoint the Primary Supervisor of the new Activity
    Then the appointment of the Primary Supervisor opens with the Activity "Bivak Kajotters" chosen

  @BR-003
  Scenario: A new Activity starts with the settings of a new Activity
    When the Platform Host creates the Activity "Bivak Kajotters" at "Kampplaats Westmalle" from 30 to 33 days from today
    Then the Activity "Bivak Kajotters" has a Bar Session duration of 90 minutes and the time zone "Europe/Brussels"
    And the Activity "Bivak Kajotters" allows one unit of a Product per Sale and refunds remaining balance

  @BR-002
  Scenario: The new Activity is not available to any Supervisor
    When the Platform Host creates the Activity "Bivak Kajotters" at "Kampplaats Westmalle" from 30 to 33 days from today
    Then nobody holds a role in the Activity "Bivak Kajotters"

  @A1
  Scenario: Missing details are marked and nothing is created
    When the Platform Host creates an Activity without any details
    Then the name, the location, the planned start date and the planned end date are each marked with "Vul dit veld in"
    And no Activity is created

  @A1 @BR-001
  Scenario: An Activity may start today
    When the Platform Host creates the Activity "Bivak Kajotters" at "Kampplaats Westmalle" from 0 to 0 days from today
    Then the Activity "Bivak Kajotters" exists in status Preparation at "Kampplaats Westmalle" from 0 to 0 days from today

  @A1 @BR-001
  Scenario: A planned start date in the past is refused
    When the Platform Host creates the Activity "Bivak Kajotters" at "Kampplaats Westmalle" from -1 to 3 days from today
    Then the planned start date is marked with "De startdatum mag niet in het verleden liggen"
    And no Activity "Bivak Kajotters" exists

  @A1 @BR-001
  Scenario: A planned end date before the planned start date is refused
    When the Platform Host creates the Activity "Bivak Kajotters" at "Kampplaats Westmalle" from 30 to 29 days from today
    Then the planned end date is marked with "De einddatum mag niet voor de startdatum liggen"
    And no Activity "Bivak Kajotters" exists

  @A1
  Scenario Outline: A name of up to 100 characters and a location of up to 200 characters are accepted
    When the Platform Host creates an Activity with a name of <name> characters and a location of <location> characters
    Then <outcome>

    Examples:
      | name | location | outcome                                                                             |
      | 100  | 200      | an Activity with that name exists in status Preparation                             |
      | 101  | 20       | the name is marked with "De naam van de activiteit is maximaal 100 tekens"          |
      | 20   | 201      | the location is marked with "De locatie is maximaal 200 tekens"                     |

  Scenario: A Platform Host reaches Create Activity
    When the Platform Host opens Create Activity
    Then Create Activity is shown
    And the form "Activiteit aanmaken" is shown, confirmed with "Activiteit aanmaken"

  Scenario: Only a Platform Host reaches Create Activity
    Given a member with email address "mia.member@example.test" is signed in
    When they open Create Activity
    Then Create Activity is not shown
