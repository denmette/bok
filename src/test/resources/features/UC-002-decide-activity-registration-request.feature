# Scenarios of docs/use_cases/UC-002-decide-activity-registration-request.md.
# Tags: @UC-XXX for the use case, @A1 ... for an alternative flow, @BR-XXX for a business rule of this
# use case, @NFR-XXX and @C-XXX for a requirement whose limit the scenario checks.
# The texts are those UC-002 states; dates and the period are written as BR-006 says.
# The test data is in src/test/resources/db/migration/R__uc002_decide_activity_registration_request.sql.
@UC-002
Feature: UC-002 Decide Activity Registration Request
  As a Platform Host, I approve or reject a pending Activity Registration Request with an explanation the
  Requester receives.

  Background:
    Given the Platform Host "Paula Host" with email address "paula.host@example.test" is signed in

  @BR-006
  Scenario: Every pending request is listed with its submission date
    When the Platform Host opens the list of pending Activity Registration Requests
    Then the page "Aanvragen van activiteiten" is shown
    And the list has the columns "Ingediend op", "Activiteit", "Periode" and "Locatie"
    And the list shows "Herfstkamp KSA" at "Kampplaats Lommel"
    And the list shows "Krokuskamp Scouts" at "Hopper Hut"
    And the list shows "Herfstkamp KSA", submitted on "2 november 2026"
    And the list shows "Krokuskamp Scouts", submitted on "5 november 2026"
    And the list shows "Herfstkamp KSA" for the period "25 oktober 2027 – 29 oktober 2027"
    And the list does not show "Zomerbivak Gidsen" or "Paaskamp Chiro"

  @BR-006
  Scenario: The details of a selected request are shown
    When the Platform Host selects the request "Herfstkamp KSA"
    Then the details show "Herfstkamp KSA", "Kampplaats Lommel", "25 oktober 2027", "29 oktober 2027", "Hilde Herfst" and "hilde.herfst@example.test"
    And the details show:
      | Naam van de activiteit         | Herfstkamp KSA            |
      | Geplande startdatum            | 25 oktober 2027           |
      | Geplande einddatum             | 29 oktober 2027           |
      | Locatie                        | Kampplaats Lommel         |
      | Voorgestelde verantwoordelijke | Hilde Herfst              |
      | E-mailadres voor contact       | hilde.herfst@example.test |
      | Ingediend op                   | 2 november 2026           |
    And the details are followed by the explanation "Toelichting" and the choices "Goedkeuren" and "Afwijzen"

  Scenario: After the approval, the Platform Host can appoint the Primary Supervisor of the new Activity
    When the Platform Host approves the request "Herfstkamp KSA" with the explanation "Welkom op het platform."
    And the Platform Host chooses to appoint the Primary Supervisor of the new Activity
    Then the appointment of the Primary Supervisor opens with the Activity "Herfstkamp KSA" chosen

  Scenario: The Platform Host approves a request and its Activity is created
    When the Platform Host approves the request "Herfstkamp KSA" with the explanation "Welkom op het platform."
    Then the confirmation "Aanvraag goedgekeurd. De activiteit Herfstkamp KSA is aangemaakt in status Voorbereiding." is shown
    And the request "Herfstkamp KSA" is approved with the explanation "Welkom op het platform." by "paula.host@example.test"
    And an Activity "Herfstkamp KSA" exists in status Preparation at "Kampplaats Lommel" from "2027-10-25" to "2027-10-29", created from the request
    And an email to "hilde.herfst@example.test" has the subject "Je aanvraag voor Herfstkamp KSA is goedgekeurd"
    And that email reads:
      """
      Hallo, de Platform Host heeft je aanvraag voor de activiteit Herfstkamp KSA goedgekeurd. Je hoeft niets te doen.

      Toelichting:
      Welkom op het platform.
      """
    And the request "Herfstkamp KSA" is no longer listed

  @C-022
  Scenario: The Activity of an approved request starts with the settings of a new Activity
    When the Platform Host approves the request "Herfstkamp KSA" with the explanation "Welkom op het platform."
    Then the Activity "Herfstkamp KSA" has a Bar Session duration of 90 minutes and the time zone "Europe/Brussels"
    And the Activity "Herfstkamp KSA" allows one unit of a Product per Sale and refunds remaining balance

  @BR-002
  Scenario: The Activity of an approved request is not available to any Supervisor
    When the Platform Host approves the request "Herfstkamp KSA" with the explanation "Welkom op het platform."
    Then nobody holds a role in the Activity "Herfstkamp KSA"

  Scenario: A Requester with a User Account also finds the decision in the Notification Centre
    When the Platform Host approves the request "Krokuskamp Scouts" with the explanation "Veel plezier."
    Then "rob.requester@example.test" has the acknowledgement-only notification "De Platform Host heeft je aanvraag voor de activiteit Krokuskamp Scouts goedgekeurd. Je hoeft niets te doen. Toelichting: Veel plezier."
    And an email to "rob.requester@example.test" has the subject "Je aanvraag voor Krokuskamp Scouts is goedgekeurd"

  @BR-005
  Scenario: A Requester without a User Account gets no notification
    When the Platform Host approves the request "Herfstkamp KSA" with the explanation "Welkom op het platform."
    Then no notification of the decision on "Herfstkamp KSA" is added

  @BR-005
  Scenario: A public request gets no notification, also when its contact email address is that of a User Account
    Given "lotte.leiding@example.test" is the email address of a User Account
    When the Platform Host approves the request "Lentekamp Leiding" with the explanation "Welkom op het platform."
    Then no notification of the decision on "Lentekamp Leiding" is added
    And an email to "lotte.leiding@example.test" has the subject "Je aanvraag voor Lentekamp Leiding is goedgekeurd"

  Scenario: A Requester whose User Account is Deleted gets the email but no notification
    Given the Requester of the request "Winterkamp Chiro" has a User Account that is Deleted
    When the Platform Host approves the request "Winterkamp Chiro" with the explanation "Veel plezier."
    Then no notification of the decision on "Winterkamp Chiro" is added
    And an email to "dirk.deleted@example.test" has the subject "Je aanvraag voor Winterkamp Chiro is goedgekeurd"

  @BR-004
  Scenario: A notification of 500 characters keeps the whole explanation
    When the Platform Host approves the request "Krokuskamp Scouts" with an explanation that makes the notification 500 characters
    Then "rob.requester@example.test" has the acknowledgement-only notification "De Platform Host heeft je aanvraag voor de activiteit Krokuskamp Scouts goedgekeurd. Je hoeft niets te doen. Toelichting: " followed by the whole explanation

  @BR-004
  Scenario: A longer notification is shortened to 500 characters ending in "…"
    When the Platform Host approves the request "Krokuskamp Scouts" with an explanation of 1000 characters
    Then "rob.requester@example.test" has the acknowledgement-only notification "De Platform Host heeft je aanvraag voor de activiteit Krokuskamp Scouts goedgekeurd. Je hoeft niets te doen. Toelichting: " followed by the explanation, shortened to 500 characters ending in "…"

  @A1
  Scenario: The Platform Host rejects a request and no Activity is created
    When the Platform Host rejects the request "Herfstkamp KSA" with the explanation "De kampplaats is dan al bezet."
    Then the confirmation "Aanvraag afgewezen." is shown
    And the request "Herfstkamp KSA" is rejected with the explanation "De kampplaats is dan al bezet." by "paula.host@example.test"
    And no Activity exists for the request "Herfstkamp KSA"
    And an email to "hilde.herfst@example.test" has the subject "Je aanvraag voor Herfstkamp KSA is afgewezen"
    And that email reads:
      """
      Hallo, de Platform Host heeft je aanvraag voor de activiteit Herfstkamp KSA afgewezen. Je hoeft niets te doen.

      Toelichting:
      De kampplaats is dan al bezet.
      """

  @A1
  Scenario: A Requester with a User Account also finds the rejection in the Notification Centre
    When the Platform Host rejects the request "Krokuskamp Scouts" with the explanation "De kampplaats is dan al bezet."
    Then "rob.requester@example.test" has the acknowledgement-only notification "De Platform Host heeft je aanvraag voor de activiteit Krokuskamp Scouts afgewezen. Je hoeft niets te doen. Toelichting: De kampplaats is dan al bezet."
    And an email to "rob.requester@example.test" has the subject "Je aanvraag voor Krokuskamp Scouts is afgewezen"

  @A2 @BR-001
  Scenario Outline: A decision without an explanation is refused
    When the Platform Host <decides> the request "Herfstkamp KSA" with the explanation ""
    Then the explanation is marked with "Geef een toelichting"
    And the request "Herfstkamp KSA" is still pending
    And no Activity exists for the request "Herfstkamp KSA"
    And no email is sent

    Examples:
      | decides  |
      | approves |
      | rejects  |

  @A2 @BR-001
  Scenario: An explanation of only spaces is no explanation
    When the Platform Host approves the request "Herfstkamp KSA" with the explanation "   "
    Then the explanation is marked with "Geef een toelichting"
    And the request "Herfstkamp KSA" is still pending

  @A2 @BR-001
  Scenario: An explanation of 1000 characters is accepted
    When the Platform Host rejects the request "Herfstkamp KSA" with an explanation of 1000 characters
    Then the request "Herfstkamp KSA" is rejected

  @A2 @BR-001
  Scenario: An explanation of 1001 characters is refused
    When the Platform Host rejects the request "Herfstkamp KSA" with an explanation of 1001 characters
    Then the explanation is marked with "De toelichting is maximaal 1000 tekens"
    And the request "Herfstkamp KSA" is still pending
    And no email is sent

  @A2 @BR-001
  Scenario: An explanation takes at most 1000 characters
    When the Platform Host selects the request "Herfstkamp KSA"
    Then the explanation takes at most 1000 characters

  @A3
  Scenario: No request waits for a decision
    Given no Activity Registration Request is pending
    When the Platform Host opens the list of pending Activity Registration Requests
    Then the message "Er wacht geen aanvraag op een beslissing." is shown instead of the list

  @A5 @BR-003
  Scenario: A request decided by another Platform Host cannot be decided again
    Given the Platform Host has selected the request "Herfstkamp KSA"
    And "hanna.host@example.test" has meanwhile rejected the request "Herfstkamp KSA" with the explanation "Al besproken."
    When the Platform Host approves the selected request with the explanation "Welkom op het platform."
    Then the message "Deze aanvraag is al beslist." is shown
    And the request "Herfstkamp KSA" is rejected with the explanation "Al besproken." by "hanna.host@example.test"
    And no Activity exists for the request "Herfstkamp KSA"
    And no email is sent
    And no notification of the decision on "Herfstkamp KSA" is added

  @A5 @BR-003
  Scenario: After a refused second decision the list is shown again without the decided request
    Given the Platform Host has selected the request "Herfstkamp KSA"
    And "hanna.host@example.test" has meanwhile rejected the request "Herfstkamp KSA" with the explanation "Al besproken."
    When the Platform Host approves the selected request with the explanation "Welkom op het platform."
    Then the message "Deze aanvraag is al beslist." is shown
    And the request "Herfstkamp KSA" is no longer listed
    And the list shows "Krokuskamp Scouts" at "Hopper Hut"

  @A4
  Scenario: The decision and the Activity stay when the Email Service does not accept the email
    Given the Email Service does not accept emails
    When the Platform Host approves the request "Herfstkamp KSA" with the explanation "Welkom op het platform."
    Then the message "De beslissing is opgeslagen, maar de e-mail aan hilde.herfst@example.test kon niet verstuurd worden. Laat het de aanvrager zelf weten." is shown
    And the request "Herfstkamp KSA" is approved with the explanation "Welkom op het platform." by "paula.host@example.test"
    And an Activity "Herfstkamp KSA" exists in status Preparation at "Kampplaats Lommel" from "2027-10-25" to "2027-10-29", created from the request

  @A4
  Scenario: The notification stays and the appointment is offered when the Email Service does not accept the email
    Given the Email Service does not accept emails
    When the Platform Host approves the request "Krokuskamp Scouts" with the explanation "Veel plezier."
    Then the message "De beslissing is opgeslagen, maar de e-mail aan rob.requester@example.test kon niet verstuurd worden. Laat het de aanvrager zelf weten." is shown
    And "rob.requester@example.test" has the acknowledgement-only notification "De Platform Host heeft je aanvraag voor de activiteit Krokuskamp Scouts goedgekeurd. Je hoeft niets te doen. Toelichting: Veel plezier."
    When the Platform Host chooses to appoint the Primary Supervisor of the new Activity
    Then the appointment of the Primary Supervisor opens with the Activity "Krokuskamp Scouts" chosen

  @A1 @A4
  Scenario: A rejection stays when the Email Service does not accept the email
    Given the Email Service does not accept emails
    When the Platform Host rejects the request "Krokuskamp Scouts" with the explanation "De kampplaats is dan al bezet."
    Then the message "De beslissing is opgeslagen, maar de e-mail aan rob.requester@example.test kon niet verstuurd worden. Laat het de aanvrager zelf weten." is shown
    And the request "Krokuskamp Scouts" is rejected with the explanation "De kampplaats is dan al bezet." by "paula.host@example.test"
    And no Activity exists for the request "Krokuskamp Scouts"
    And "rob.requester@example.test" has the acknowledgement-only notification "De Platform Host heeft je aanvraag voor de activiteit Krokuskamp Scouts afgewezen. Je hoeft niets te doen. Toelichting: De kampplaats is dan al bezet."

  Scenario: A Platform Host reaches the pending requests
    When the Platform Host opens the list of pending Activity Registration Requests
    Then the pending requests are shown

  Scenario: Only a Platform Host reaches the pending requests
    Given a member with email address "mia.member@example.test" is signed in
    When they open the list of pending Activity Registration Requests
    Then the pending requests are not shown
