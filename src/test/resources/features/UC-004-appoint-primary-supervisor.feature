# Scenarios of docs/use_cases/UC-004-appoint-primary-supervisor.md.
# Tags: @UC-XXX for the use case, @A1 ... for an alternative flow, @BR-XXX for a business rule of this
# use case, @NFR-XXX and @C-XXX for a requirement whose limit the scenario checks.
# The test data is in src/test/resources/db/migration/R__uc004_appoint_primary_supervisor.sql; the steps restore it
# after every scenario. The screen texts are those of UC-004 steps 1-7 and its alternative flows, the field
# messages those of UC-009 A2 and A4 (A5), and the emails those of BR-008.
@UC-004
Feature: UC-004 Appoint Primary Supervisor
  As a Platform Host, I give an Activity its one named final responsible person, so that the Activity becomes
  available to operate.

  Background:
    Given the Platform Host "Paula Host" with email address "paula.host@example.test" is signed in
    And the Platform Host opens "Hoofdleiding aanstellen"

  Scenario: The Platform Host chooses from the Activities that can get a Primary Supervisor
    Then the Activities offered include "Sinterklaaskamp 2027", "Pinksterkamp 2027" and "Allerheiligenkamp 2027"
    And the Activities offered include "Zomerkamp 2026" and "Herfstkamp 2026"
    And the Activities offered do not include "Voorjaarskamp 2024"
    And the Activities offered do not include "Kerstkamp 2026"

  @BR-002 @BR-008 @NFR-021
  Scenario: The Platform Host appoints an active User Account found by the search
    When the Platform Host chooses the Activity "Sinterklaaskamp 2027"
    And the Platform Host searches for "ali"
    And the Platform Host chooses "Ali Actief" from the search results
    Then "Naam" holds "Ali Actief" and "E-mailadres" holds "ali.actief@uc004.example.test"
    When the Platform Host confirms the appointment
    Then the screen states "Ali Actief is nu hoofdleiding van Sinterklaaskamp 2027."
    And "Ali Actief" is the Primary Supervisor of "Sinterklaaskamp 2027"
    And "Sinterklaaskamp 2027" is available to "Ali Actief"
    And the Security Audit Log records a "Role Change" to "Primary Supervisor" of "Ali Actief" in "Sinterklaaskamp 2027" by "Paula Host"
    And the Notification Centre of "Ali Actief" holds "Je bent nu hoofdleiding van Sinterklaaskamp 2027."
    And the Email Service delivered to "ali.actief@uc004.example.test" the email "Je bent hoofdleiding van Sinterklaaskamp 2027":
      """
      Dag Ali Actief, je bent nu hoofdleiding van Sinterklaaskamp 2027 op Bar op Kamp. Meld je aan via http://localhost:8080/sign-in om de activiteit voor te bereiden.
      """

  Scenario: A User Account found keeps its own name, whatever name is entered
    When the Platform Host appoints "Alexander Anders" with email address "ali.actief@uc004.example.test" for "Sinterklaaskamp 2027"
    Then the screen states "Ali Actief is nu hoofdleiding van Sinterklaaskamp 2027."
    And "Ali Actief" is the Primary Supervisor of "Sinterklaaskamp 2027"
    And a User Account "Ali Actief" with email address "ali.actief@uc004.example.test" exists in status "Active"
    And the Email Service delivered to "ali.actief@uc004.example.test" the email "Je bent hoofdleiding van Sinterklaaskamp 2027":
      """
      Dag Ali Actief, je bent nu hoofdleiding van Sinterklaaskamp 2027 op Bar op Kamp. Meld je aan via http://localhost:8080/sign-in om de activiteit voor te bereiden.
      """

  Scenario: Appointing closes the open notification that the Activity has no Primary Supervisor
    When the Platform Host appoints "Ali Actief" with email address "ali.actief@uc004.example.test" for "Sinterklaaskamp 2027"
    Then the notification "Test data: Sinterklaaskamp 2027 has no Primary Supervisor." is closed as "Completed Elsewhere"

  @BR-007
  Scenario: The search finds User Accounts of every status by name or email address
    When the Platform Host chooses the Activity "Sinterklaaskamp 2027"
    And the Platform Host searches for "uc004.example.test"
    Then the search results include:
      | Naam          | E-mailadres                      | Status        |
      | Ali Actief    | ali.actief@uc004.example.test    | Actief        |
      | Iris Invited  | iris.invited@uc004.example.test  | Uitgenodigd   |
      | Dirk Disabled | dirk.disabled@uc004.example.test | Uitgeschakeld |
    When the Platform Host searches for "Pia"
    Then the search results include:
      | Naam        | E-mailadres                    | Status |
      | Pia Primair | pia.primair@uc004.example.test | Actief |

  @BR-007
  Scenario: A deleted User Account is never found
    When the Platform Host chooses the Activity "Sinterklaaskamp 2027"
    And the Platform Host searches for "a"
    Then the search results include no deleted User Account

  @BR-006 @NFR-021
  Scenario: The latest appointment withdraws the pending Primary Supervisor of another email address
    When the Platform Host appoints "Nora Nieuw" with email address "nora.nieuw@uc004.example.test" for "Sinterklaaskamp 2027"
    And the Platform Host appoints "Ali Actief" with email address "ali.actief@uc004.example.test" for "Sinterklaaskamp 2027"
    Then "Ali Actief" is the Primary Supervisor of "Sinterklaaskamp 2027"
    And "nora.nieuw@uc004.example.test" has no Pending Assignment in "Sinterklaaskamp 2027"
    And the Security Audit Log records "Assignment Withdrawn" of "Nora Nieuw" in "Sinterklaaskamp 2027" by "Paula Host"

  @A1 @BR-002 @BR-004 @BR-008 @NFR-021
  Scenario: A person without a User Account gets an Invitation and a Pending Assignment
    When the Platform Host appoints "Nora Nieuw" with email address "nora.nieuw@uc004.example.test" for "Sinterklaaskamp 2027"
    Then the screen states "Nora Nieuw heeft een uitnodiging gekregen en wordt hoofdleiding van Sinterklaaskamp 2027 zodra het account klaar is."
    And a User Account "Nora Nieuw" with email address "nora.nieuw@uc004.example.test" exists in status "Invited"
    And "nora.nieuw@uc004.example.test" has one Pending Assignment as "Primary Supervisor" in "Sinterklaaskamp 2027"
    And "Sinterklaaskamp 2027" has no Primary Supervisor
    And "Nora Nieuw" has no role in "Sinterklaaskamp 2027"
    And the Security Audit Log records "Account Created" and "Pending Assignment" for "Nora Nieuw" by "Paula Host"
    And the Email Service delivered to "nora.nieuw@uc004.example.test" an email "Uitnodiging: hoofdleiding van Sinterklaaskamp 2027" that reads "Dag Nora Nieuw, er is een account voor je aangemaakt op Bar op Kamp. Je wordt hoofdleiding van Sinterklaaskamp 2027. Vervolledig je account via deze link. De link kan één keer gebruikt worden en is geldig tot <moment>: <link>"
    And "Nora Nieuw" has one valid Invitation

  @A2 @BR-004
  Scenario: An invited User Account gets a Pending Assignment and a new Invitation that replaces the earlier one
    When the Platform Host appoints "Iris Invited" with email address "iris.invited@uc004.example.test" for "Sinterklaaskamp 2027"
    Then the screen states "Iris Invited heeft een uitnodiging gekregen en wordt hoofdleiding van Sinterklaaskamp 2027 zodra het account klaar is."
    And "iris.invited@uc004.example.test" has one Pending Assignment as "Primary Supervisor" in "Sinterklaaskamp 2027"
    And the Email Service delivered to "iris.invited@uc004.example.test" an email "Uitnodiging: hoofdleiding van Sinterklaaskamp 2027" that reads "Dag Iris Invited, er is een account voor je aangemaakt op Bar op Kamp. Je wordt hoofdleiding van Sinterklaaskamp 2027. Vervolledig je account via deze link. De link kan één keer gebruikt worden en is geldig tot <moment>: <link>"
    And the Security Audit Log records "Pending Assignment" of "Iris Invited" in "Sinterklaaskamp 2027" by "Paula Host"
    And exactly one User Account has the email address "iris.invited@uc004.example.test"
    And "Iris Invited" has one valid Invitation
    And the new Invitation of "Iris Invited" expires 14 days after it was handed over
    And the earlier Invitation "uc004-iris-earlier" is no longer valid
    And the Invitation "uc004-iris-used" is not valid

  @A3 @BR-004
  Scenario: A disabled User Account gets a Pending Assignment, no email, and every Platform Host is told
    When the Platform Host appoints "Dirk Disabled" with email address "dirk.disabled@uc004.example.test" for "Sinterklaaskamp 2027"
    Then the screen states "Het account van Dirk Disabled is uitgeschakeld. Dirk Disabled wordt hoofdleiding van Sinterklaaskamp 2027 zodra het account hersteld is; dan krijgt Dirk Disabled bericht."
    And "dirk.disabled@uc004.example.test" has one Pending Assignment as "Primary Supervisor" in "Sinterklaaskamp 2027"
    And the Security Audit Log records "Pending Assignment" of "Dirk Disabled" in "Sinterklaaskamp 2027" by "Paula Host"
    And exactly one User Account has the email address "dirk.disabled@uc004.example.test"
    And the Email Service delivered no email to "dirk.disabled@uc004.example.test"
    And every active Platform Host has the action-required Platform-Level Notification "Dirk Disabled wordt hoofdleiding van Sinterklaaskamp 2027 zodra het uitgeschakelde account hersteld is. Herstel het account in Gebruikersbeheer om de aanstelling te voltooien."

  @A4
  Scenario: The current Primary Supervisor is shown with the choice of the remaining access
    When the Platform Host chooses the Activity "Pinksterkamp 2027"
    Then the screen shows "Huidige hoofdleiding: Pia Primair (pia.primair@uc004.example.test)"
    And the screen asks "Wat blijft Pia Primair?" with "Leiding van de activiteit" and "Geen toegang meer tot de activiteit", none chosen

  @A4 @BR-003 @NFR-021
  Scenario: The replaced Primary Supervisor stays a Member of the Activity
    When the Platform Host appoints "Ali Actief" with email address "ali.actief@uc004.example.test" for "Pinksterkamp 2027", the current one keeping "Leiding van de activiteit"
    Then "Ali Actief" is the Primary Supervisor of "Pinksterkamp 2027"
    And "Pia Primair" is a "Member" of "Pinksterkamp 2027"
    And the Security Audit Log records a "Role Change" to "Member" of "Pia Primair" in "Pinksterkamp 2027" by "Paula Host"

  @A4 @BR-003 @NFR-021
  Scenario: The replaced Primary Supervisor loses all access and gets the notice
    When the Platform Host appoints "Ali Actief" with email address "ali.actief@uc004.example.test" for "Pinksterkamp 2027", the current one keeping "Geen toegang meer tot de activiteit"
    Then "Ali Actief" is the Primary Supervisor of "Pinksterkamp 2027"
    And "Pia Primair" has no role in "Pinksterkamp 2027"
    And the Security Audit Log records "Access Removed" of "Pia Primair" in "Pinksterkamp 2027" by "Paula Host"
    And the Notification Centre of "Pia Primair" holds "Je bent niet langer hoofdleiding van Pinksterkamp 2027 en hebt geen toegang meer. Is dit een vergissing? Neem contact op met de Platform Host."
    And the notification "Test data: a notice about Pinksterkamp 2027." of "Pia Primair" is hidden

  @A11 @BR-003
  Scenario: The remaining access is never chosen by default
    When the Platform Host appoints "Ali Actief" with email address "ali.actief@uc004.example.test" for "Pinksterkamp 2027"
    Then the choice of the remaining access is marked with "Kies wat de huidige hoofdleiding blijft"
    And "Pia Primair" is the Primary Supervisor of "Pinksterkamp 2027"

  @A4 @BR-001 @BR-003
  Scenario: The current Primary Supervisor stays in place until an invited replacement completes the assignment
    When the Platform Host appoints "Iris Invited" with email address "iris.invited@uc004.example.test" for "Pinksterkamp 2027", the current one keeping "Leiding van de activiteit"
    Then "Pia Primair" is the Primary Supervisor of "Pinksterkamp 2027"
    And "iris.invited@uc004.example.test" has one Pending Assignment as "Primary Supervisor" in "Pinksterkamp 2027" in which the current one stays a Member

  @A5
  Scenario: An invalid email address is refused and marked
    When the Platform Host appoints "Nora Nieuw" with email address "nora.nieuw@uc004" for "Sinterklaaskamp 2027"
    Then the email address is marked with "Geef een geldig e-mailadres in"
    And no User Account with email address "nora.nieuw@uc004" exists
    And "Sinterklaaskamp 2027" has no Primary Supervisor

  @A5
  Scenario: A missing name is refused and marked
    When the Platform Host appoints "" with email address "nora.nieuw@uc004.example.test" for "Sinterklaaskamp 2027"
    Then the name of the person is marked with "Geef de naam van de persoon in"
    And no User Account with email address "nora.nieuw@uc004.example.test" exists
    And "Sinterklaaskamp 2027" has no Primary Supervisor

  @A5
  Scenario Outline: A name of up to 100 characters is accepted
    When the Platform Host appoints a person with a name of <length> characters and email address "nora.nieuw@uc004.example.test" for "Sinterklaaskamp 2027"
    Then <outcome>

    Examples:
      | length | outcome                                                                                           |
      | 100    | a User Account with a name of 100 characters and email address "nora.nieuw@uc004.example.test" exists |
      | 101    | the name of the person is marked with "De naam is maximaal 100 tekens"                                          |

  @A6 @BR-005
  Scenario: A Member of the Activity becomes its Primary Supervisor and keeps one role
    When the Platform Host appoints "Mo Member" with email address "mo.member@uc004.example.test" for "Pinksterkamp 2027", the current one keeping "Geen toegang meer tot de activiteit"
    Then "Mo Member" is the Primary Supervisor of "Pinksterkamp 2027"
    And "Mo Member" has exactly one role in "Pinksterkamp 2027"
    And the Security Audit Log records a "Role Change" to "Primary Supervisor" of "Mo Member" in "Pinksterkamp 2027" by "Paula Host"

  @A6 @BR-005
  Scenario: An Assistant Supervisor of the Activity becomes its Primary Supervisor and keeps one role
    When the Platform Host appoints "Anouk Assistent" with email address "anouk.assistent@uc004.example.test" for "Allerheiligenkamp 2027"
    Then the screen states "Anouk Assistent is nu hoofdleiding van Allerheiligenkamp 2027."
    And "Anouk Assistent" is the Primary Supervisor of "Allerheiligenkamp 2027"
    And "Anouk Assistent" has exactly one role in "Allerheiligenkamp 2027"
    And the Security Audit Log records a "Role Change" to "Primary Supervisor" of "Anouk Assistent" in "Allerheiligenkamp 2027" by "Paula Host"

  @A7 @BR-006
  Scenario: The Pending Assignment of an invited User Account is promoted instead of recording a second one
    When the Platform Host appoints "Ivo Invited" with email address "ivo.invited@uc004.example.test" for "Allerheiligenkamp 2027"
    Then "ivo.invited@uc004.example.test" has one Pending Assignment as "Primary Supervisor" in "Allerheiligenkamp 2027"
    And the Security Audit Log records "Pending Assignment" of "Ivo Invited" in "Allerheiligenkamp 2027" by "Paula Host"
    And exactly one User Account has the email address "ivo.invited@uc004.example.test"
    And the Email Service delivered to "ivo.invited@uc004.example.test" an email "Uitnodiging: hoofdleiding van Allerheiligenkamp 2027" that reads "Dag Ivo Invited, er is een account voor je aangemaakt op Bar op Kamp. Je wordt hoofdleiding van Allerheiligenkamp 2027. Vervolledig je account via deze link. De link kan één keer gebruikt worden en is geldig tot <moment>: <link>"
    And "Ivo Invited" has one valid Invitation
    And the new Invitation of "Ivo Invited" expires 14 days after it was handed over
    And the Invitation "uc004-ivo-expired" is not valid

  @A7 @BR-004 @BR-006
  Scenario: The Pending Assignment of a disabled User Account is promoted without an email
    When the Platform Host appoints "Daan Disabled" with email address "daan.disabled@uc004.example.test" for "Allerheiligenkamp 2027"
    Then the screen states "Het account van Daan Disabled is uitgeschakeld. Daan Disabled wordt hoofdleiding van Allerheiligenkamp 2027 zodra het account hersteld is; dan krijgt Daan Disabled bericht."
    And "daan.disabled@uc004.example.test" has one Pending Assignment as "Primary Supervisor" in "Allerheiligenkamp 2027"
    And the Security Audit Log records "Pending Assignment" of "Daan Disabled" in "Allerheiligenkamp 2027" by "Paula Host"
    And the Email Service delivered no email to "daan.disabled@uc004.example.test"
    And every active Platform Host has the action-required Platform-Level Notification "Daan Disabled wordt hoofdleiding van Allerheiligenkamp 2027 zodra het uitgeschakelde account hersteld is. Herstel het account in Gebruikersbeheer om de aanstelling te voltooien."

  @A8 @BR-006
  Scenario: An active User Account with a Pending Assignment becomes Primary Supervisor at once
    When the Platform Host appoints "Aaron Actief" with email address "aaron.actief@uc004.example.test" for "Allerheiligenkamp 2027"
    Then the screen states "Aaron Actief is nu hoofdleiding van Allerheiligenkamp 2027."
    And "Aaron Actief" is the Primary Supervisor of "Allerheiligenkamp 2027"
    And "aaron.actief@uc004.example.test" has no Pending Assignment in "Allerheiligenkamp 2027"
    And "Aaron Actief" has no Invitation
    And the Security Audit Log records a "Role Change" to "Primary Supervisor" of "Aaron Actief" in "Allerheiligenkamp 2027" by "Paula Host"
    And the Notification Centre of "Aaron Actief" holds "Je bent nu hoofdleiding van Allerheiligenkamp 2027."
    And the Email Service delivered to "aaron.actief@uc004.example.test" the email "Je bent hoofdleiding van Allerheiligenkamp 2027":
      """
      Dag Aaron Actief, je bent nu hoofdleiding van Allerheiligenkamp 2027 op Bar op Kamp. Meld je aan via http://localhost:8080/sign-in om de activiteit voor te bereiden.
      """

  @A9
  Scenario: A refused appointment email keeps the appointment
    Given the Email Service does not accept emails
    When the Platform Host appoints "Ali Actief" with email address "ali.actief@uc004.example.test" for "Sinterklaaskamp 2027"
    Then the screen states "Ali Actief is nu hoofdleiding van Sinterklaaskamp 2027. De e-mail kon niet verstuurd worden; probeer het later opnieuw."
    And "Ali Actief" is the Primary Supervisor of "Sinterklaaskamp 2027"

  @A9 @A2
  Scenario: A refused Invitation keeps the Pending Assignment and the earlier Invitation link
    Given the Email Service does not accept emails
    When the Platform Host appoints "Iris Invited" with email address "iris.invited@uc004.example.test" for "Sinterklaaskamp 2027"
    Then the screen states "Iris Invited heeft een uitnodiging gekregen en wordt hoofdleiding van Sinterklaaskamp 2027 zodra het account klaar is. De e-mail kon niet verstuurd worden; probeer het later opnieuw."
    And "iris.invited@uc004.example.test" has one Pending Assignment as "Primary Supervisor" in "Sinterklaaskamp 2027"
    And no new Invitation is recorded for "Iris Invited"
    And the earlier Invitation "uc004-iris-earlier" is still valid

  @A9 @A1
  Scenario: A refused Invitation for a new User Account keeps the User Account and the Pending Assignment
    Given the Email Service does not accept emails
    When the Platform Host appoints "Nora Nieuw" with email address "nora.nieuw@uc004.example.test" for "Sinterklaaskamp 2027"
    Then the screen states "Nora Nieuw heeft een uitnodiging gekregen en wordt hoofdleiding van Sinterklaaskamp 2027 zodra het account klaar is. De e-mail kon niet verstuurd worden; probeer het later opnieuw."
    And a User Account "Nora Nieuw" with email address "nora.nieuw@uc004.example.test" exists in status "Invited"
    And "nora.nieuw@uc004.example.test" has one Pending Assignment as "Primary Supervisor" in "Sinterklaaskamp 2027"
    And "Nora Nieuw" has no Invitation

  @A10 @BR-001
  Scenario: Appointing the current Primary Supervisor again changes nothing
    When the Platform Host appoints "Pia Primair" with email address "pia.primair@uc004.example.test" for "Pinksterkamp 2027", the current one keeping "Leiding van de activiteit"
    Then the screen states "Pia Primair is al hoofdleiding van Pinksterkamp 2027."
    And "Pia Primair" is the Primary Supervisor of "Pinksterkamp 2027"
    And the Email Service delivered no email to "pia.primair@uc004.example.test"
