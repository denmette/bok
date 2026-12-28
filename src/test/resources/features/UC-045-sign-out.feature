# Scenarios of docs/use_cases/UC-045-sign-out.md.
# Tags: @UC-XXX for the use case, @A1 ... for an alternative flow, @BR-XXX for a business rule of this
# use case, @NFR-XXX and @C-XXX for a requirement whose limit the scenario checks.
# The test User Accounts are in src/test/resources/db/migration/R__uc011_sign_in.sql. The steps cannot keep a
# second browser of the same User Account signed in while one signs out (Browserless signs the User Account out
# in every window), so step 2's other browsers are not checked here.
@UC-045
Feature: UC-045 Sign Out
  As a Staff User, I end my session so that nobody continues with my account on this device.

  @C-012
  Scenario: The Staff User signs out and sees the sign-in
    Given "lars.laatst@example.test" has signed in
    When the Staff User chooses "Afmelden" in the header
    Then the sign-in is shown with the message "Je bent afgemeld."
    And no screen of the operational application opens in this browser any more
    And "Winterkamp 2027" is remembered as the Activity selected last of "lars.laatst@example.test"

  Scenario: Every screen after sign-in offers "Afmelden"
    Given "willem.wachtwoord@example.test" has signed in with a password without a Second Factor
    Then the screen offers "Afmelden"
    When the Staff User chooses "Nu instellen" on the reminder
    Then the screen offers "Afmelden"
    When the Staff User chooses "Later" in the setup
    Then the screen offers "Afmelden"
    When the Staff User chooses "Winterkamp 2027"
    Then the dashboard of "Winterkamp 2027" is shown
    And the screen offers "Afmelden"

  @A1 @BR-001 @NFR-025 @C-012
  Scenario: After 30 minutes without an action the Staff User is signed out automatically
    Given "lars.laatst@example.test" has signed in
    When the Staff User does nothing in the operational application for 30 minutes
    And the Staff User opens the operational application again in the same browser
    Then the sign-in is shown with the message "Je bent automatisch afgemeld omdat je 30 minuten niet actief was."
    And no dashboard is shown

  @BR-001 @NFR-025
  Scenario: An action less than 30 minutes after the last one keeps the session open
    Given a Staff User's session in which the last action was just now
    When the Staff User acts again 29 minutes and 59 seconds after the last action
    Then the session is still open
    When the Staff User acts again 29 minutes and 59 seconds after the last action
    Then the session is still open

  @BR-001 @NFR-025
  Scenario: An action 30 minutes after the last one finds the session ended
    Given a Staff User's session in which the last action was just now
    When the Staff User acts again 30 minutes and 0 seconds after the last action
    Then the session has ended before the action is handled

  @BR-001 @NFR-025
  Scenario: What an open screen sends by itself does not keep the session open
    Given a Staff User's session in which the last action was just now
    When the open screen sends by itself every 5 minutes for 25 minutes
    Then the session is still open
    When the Staff User acts again 30 minutes and 0 seconds after the last action
    Then the session has ended before the action is handled
