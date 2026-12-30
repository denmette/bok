# Scenarios of docs/use_cases/UC-049-grant-platform-host-role.md.
# Tags: @UC-XXX for the use case, @A1 ... for an alternative flow, @BR-XXX for a business rule of this
# use case, @NFR-XXX and @C-XXX for a requirement whose limit the scenario checks.
# The User Accounts and Platform-Level Notifications are in src/test/resources/db/migration/R__uc049_grant_platform_host_role.sql.
# A deleted User Account has no name or email address and is not found (UC-004 BR-007), so no scenario selects one.
@UC-049
Feature: UC-049 Grant Platform Host Role
  As a Platform Host, I give another Staff User the Platform Host role, so that more than one person can run the
  platform.

  Background:
    Given the Platform Host "Paula Host" with email address "paula.host@example.test" is signed in

  @BR-001 @BR-004 @NFR-021
  Scenario: An active User Account becomes Platform Host and receives the open Platform-Level Notifications
    Given a User Account of "Gert Gewoon" with email address "gert.gewoon@example.test" exists in status active
    And an open Platform-Level Notification and a handled one exist
    When the Platform Host chooses to grant the Platform Host role to "gert.gewoon@example.test"
    Then the confirmation "Gert Gewoon (gert.gewoon@example.test) wordt Platform Host en krijgt toegang tot alle platformfuncties." is asked for
    When the Platform Host confirms
    Then the message "Gert Gewoon is nu Platform Host." is shown
    And "gert.gewoon@example.test" has the Platform Host role
    And the Security Audit Log records the Role Change of "gert.gewoon@example.test" to Platform Host by "paula.host@example.test"
    And "gert.gewoon@example.test" has a copy of every open Platform-Level Notification
    And "gert.gewoon@example.test" has no copy of a handled Platform-Level Notification

  @BR-003 @NFR-009 @C-012
  Scenario: The new Platform Host is told by email who granted the role and when it gives access
    When the Platform Host grants the Platform Host role to "gert.gewoon@example.test"
    Then an email with the subject "Je bent Platform Host" and the text "Paula Host heeft je de rol Platform Host gegeven. Je krijgt toegang tot alle platformfuncties bij je volgende aanmelding. Herken je dit niet? Neem dan contact op via <contactadres van het platform>." is sent to "gert.gewoon@example.test"

  @BR-002
  Scenario: The role gives access from the next sign-in, never in a session that started before the grant
    Given "gert.gewoon@example.test" has signed in
    When the Platform Host grants the Platform Host role to "gert.gewoon@example.test"
    Then the session of "gert.gewoon@example.test" that started before the grant does not reach the platform functions
    When "gert.gewoon@example.test" signs in again
    Then the platform functions are offered

  @A1 @BR-001 @BR-003 @BR-004
  Scenario: An invited User Account receives the role, which takes effect when the Invitation is completed
    Given a User Account of "Ina Nodig" with email address "ina.nodig@example.test" exists in status invited
    And an open Platform-Level Notification and a handled one exist
    When the Platform Host chooses to grant the Platform Host role to "ina.nodig@example.test"
    Then the confirmation "Ina Nodig (ina.nodig@example.test) wordt Platform Host en krijgt toegang tot alle platformfuncties. De rol gaat pas in wanneer Ina Nodig het account vervolledigt via de uitnodiging." is asked for
    When the Platform Host confirms
    Then the message "Ina Nodig is nu Platform Host." is shown
    And "ina.nodig@example.test" has the Platform Host role
    And the Security Audit Log records the Role Change of "ina.nodig@example.test" to Platform Host by "paula.host@example.test"
    And "ina.nodig@example.test" has no Platform-Level Notification
    And an email with the subject "Je bent Platform Host" and the text "Paula Host heeft je de rol Platform Host gegeven. Je krijgt toegang tot alle platformfuncties zodra je je account vervolledigt via de uitnodiging. Herken je dit niet? Neem dan contact op via <contactadres van het platform>." is sent to "ina.nodig@example.test"

  @A2 @BR-001
  Scenario: A disabled User Account cannot become Platform Host
    Given a User Account of "Dirk Disabled" with email address "dirk.disabled@example.test" exists in status disabled
    When the Platform Host chooses to grant the Platform Host role to "dirk.disabled@example.test"
    Then the message "Dit account kan geen Platform Host worden, omdat het uitgeschakeld of verwijderd is." is shown
    And no confirmation is asked for
    And "dirk.disabled@example.test" does not have the Platform Host role
    And no Role Change is recorded for "dirk.disabled@example.test"
    And no email is sent

  @A2 @BR-001
  Scenario: A User Account disabled before the confirmation does not become Platform Host
    When the Platform Host chooses to grant the Platform Host role to "gert.gewoon@example.test"
    And the User Account of "gert.gewoon@example.test" is disabled meanwhile
    And the Platform Host confirms
    Then the message "Dit account kan geen Platform Host worden, omdat het uitgeschakeld of verwijderd is." is shown
    And "gert.gewoon@example.test" does not have the Platform Host role
    And no Role Change is recorded for "gert.gewoon@example.test"
    And no email is sent

  @A3
  Scenario: A Platform Host is not granted the role again
    When the Platform Host chooses to grant the Platform Host role to "hugo.host@example.test"
    Then the message "Hugo Host is al Platform Host." is shown
    And no confirmation is asked for
    And no Role Change is recorded for "hugo.host@example.test"
    And no email is sent

  @A4
  Scenario: Without the confirmation nothing changes
    When the Platform Host chooses to grant the Platform Host role to "gert.gewoon@example.test"
    And the Platform Host does not confirm
    Then "gert.gewoon@example.test" does not have the Platform Host role
    And no Role Change is recorded for "gert.gewoon@example.test"
    And "gert.gewoon@example.test" has no Platform-Level Notification
    And no email is sent

  @A5
  Scenario: The role stays granted when the Email Service does not accept the email
    Given the Email Service does not accept emails
    When the Platform Host grants the Platform Host role to "gert.gewoon@example.test"
    Then the message "Gert Gewoon is nu Platform Host, maar de e-mail kon niet verstuurd worden." is shown
    And "gert.gewoon@example.test" has the Platform Host role
    And the Security Audit Log records the Role Change of "gert.gewoon@example.test" to Platform Host by "paula.host@example.test"

  Scenario: A Platform Host reaches Grant Platform Host Role
    When the Platform Host opens Grant Platform Host Role
    Then Grant Platform Host Role is shown

  Scenario: Only a Platform Host reaches Grant Platform Host Role
    Given a member with email address "mia.member@example.test" is signed in
    When they open Grant Platform Host Role
    Then Grant Platform Host Role is not shown
