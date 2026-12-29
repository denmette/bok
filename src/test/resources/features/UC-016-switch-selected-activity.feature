# Scenarios of docs/use_cases/UC-016-switch-selected-activity.md.
# Tags: @UC-XXX for the use case, @A1 ... for an alternative flow, @BR-XXX for a business rule of this
# use case, @NFR-XXX and @C-XXX for a requirement whose limit the scenario checks.
# The test User Accounts, Activities and roles are in src/test/resources/db/migration/R__uc011_sign_in.sql.
# The role names are those of OQ-160: Hoofdleiding, Assistent, Leiding.
@UC-016
Feature: UC-016 Switch Selected Activity
  As a Staff User with roles in several Activities, I switch the Activity I work in.

  @BR-002 @NFR-015
  Scenario: The Staff User switches to another Activity and it is remembered as selected last
    Given "lars.laatst@example.test" has signed in
    Then the dashboard of "Winterkamp 2027" is shown
    And the Activities to switch between, under "Activiteit", are "Zomerkamp 2027 (Leiding)" and "Winterkamp 2027 (Leiding)"
    And "Winterkamp 2027 (Leiding)" is shown as the Selected Activity
    When the Staff User switches to "Zomerkamp 2027 (Leiding)"
    Then the dashboard of "Zomerkamp 2027" is shown
    And "Zomerkamp 2027 (Leiding)" is shown as the Selected Activity
    And "Zomerkamp 2027" is remembered as the Activity selected last of "lars.laatst@example.test"

  @BR-001
  Scenario: Each Activity is shown with the role of the Staff User in it, and the role in effect follows the switch
    Given "willem.wachtwoord@example.test" has signed in with a password without a Second Factor
    And the Staff User chooses "Later" on the reminder
    Then the Activities to switch between, under "Activiteit", are "Zomerkamp 2027 (Assistent)" and "Winterkamp 2027 (Leiding)"
    When the Staff User switches to "Zomerkamp 2027 (Assistent)"
    Then the dashboard of "Zomerkamp 2027" is shown
    And the role in effect is "Assistant Supervisor" in "Zomerkamp 2027"
    And "Zomerkamp 2027" is remembered as the Activity selected last of "willem.wachtwoord@example.test"
    When the Staff User switches to "Winterkamp 2027 (Leiding)"
    Then the dashboard of "Winterkamp 2027" is shown
    And the role in effect is "Member" in "Winterkamp 2027"

  @BR-001 @BR-002 @NFR-015
  Scenario: A Platform Host switches between the Activities of their roles and keeps the platform functions
    Given "hugo.host@example.test" has signed in
    Then the Activities to switch between, under "Activiteit", are "Zomerkamp 2027 (Leiding)" and "Winterkamp 2027 (Assistent)"
    When the Staff User switches to "Winterkamp 2027 (Assistent)"
    Then the dashboard of "Winterkamp 2027" is shown
    And the role in effect is "Assistant Supervisor" in "Winterkamp 2027"
    And the platform functions are offered
    When the Staff User switches to "Zomerkamp 2027 (Leiding)"
    Then the role in effect is "Member" in "Zomerkamp 2027"
    And the platform functions are offered

  Scenario: A role that becomes active at sign-in is offered at once, also when it is the first role
    Given "pim.pending@example.test" has signed in
    Then the only Activity to switch to, under "Activiteit", is "Winterkamp 2027 (Leiding)"
    And the role in effect is "Member" in "Winterkamp 2027"

  Scenario: The role Primary Supervisor is shown as Hoofdleiding
    Given "pieter.primair@example.test" has signed in
    Then the only Activity to switch to, under "Activiteit", is "Paaskamp 2027 (Hoofdleiding)"

  Scenario: The Activity can be switched on every screen after sign-in
    Given "willem.wachtwoord@example.test" has signed in with a password without a Second Factor
    Then the Staff User can switch the Activity
    When the Staff User chooses "Nu instellen" on the reminder
    Then the Staff User can switch the Activity

  Scenario: An Anonymised Activity is not listed
    Given "nina.nieuw@example.test" has signed in
    Then no Activity is offered to switch to

  Scenario: An Anonymised Activity is left out next to an Activity that is listed
    Given "anouk.anoniem@example.test" has signed in
    Then the only Activity to switch to, under "Activiteit", is "Zomerkamp 2027 (Leiding)"
