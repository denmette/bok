# Scenarios of docs/use_cases/UC-001-submit-activity-registration-request.md.
# Tags: @UC-XXX for the use case, @A1 ... for an alternative flow, @BR-XXX for a business rule of this
# use case, @NFR-XXX and @C-XXX for a requirement whose limit the scenario checks.
@UC-001
Feature: UC-001 Submit Activity Registration Request
  As a Requester, I ask the Platform Host to run a new Activity on the platform, without entering any
  Participant data.

  Rule: On the public website

    Background:
      Given a Requester who is not signed in opens the public website

    Scenario: A confirmed public request is pending and waits for the Platform Host
      When the Requester submits an Activity Registration Request with contact email address "sofie.scout@example.test"
      Then the Requester sees "Bedankt. We hebben een bevestigingslink gestuurd naar sofie.scout@example.test. Open de link binnen 7 dagen om je aanvraag te bevestigen."
      And the Activity Registration Request of "sofie.scout@example.test" is stored as unconfirmed
      And it is not in the review queue
      When the Requester opens the confirmation link
      Then the Requester sees "Je aanvraag is bevestigd. De Platform Host bekijkt ze en antwoordt per e-mail."
      And the Activity Registration Request is pending with the moment of the confirmation recorded

    @BR-001
    Scenario: The form asks for no Participant data
      Then the form is shown under the text "Vraag de Platform Host om een nieuwe activiteit op het platform. We vragen geen gegevens over deelnemers."
      And the form asks for exactly "Naam van de activiteit, Locatie, Geplande startdatum, Geplande einddatum, Voorgestelde verantwoordelijke, E-mailadres voor contact"

    @BR-003 @BR-004 @NFR-009 @C-012
    Scenario: The confirmation email is in Dutch and states the exact moment its link stops being valid
      When the Requester submits an Activity Registration Request with contact email address "sofie.scout@example.test"
      Then a confirmation email is sent to "sofie.scout@example.test" with the subject "Bevestig je aanvraag bij Bar op Kamp"
      And the confirmation link expires exactly 7 days after it was handed to the Email Service
      And the confirmation email reads "Hallo, bevestig je aanvraag voor de activiteit <activiteit> via deze link. De link kan één keer gebruikt worden en is geldig tot <moment>: <link> Heb je niets aangevraagd? Dan mag je deze e-mail negeren."

    @C-012
    Scenario: The screens are in Dutch also when the browser prefers English
      Given the browser prefers English
      When the Requester submits an Activity Registration Request with contact email address "sofie.scout@example.test"
      Then the Requester sees "Bedankt. We hebben een bevestigingslink gestuurd naar sofie.scout@example.test. Open de link binnen 7 dagen om je aanvraag te bevestigen."

    @A2
    Scenario: Missing details are all marked at once and nothing is stored or sent
      When the Requester submits an Activity Registration Request without any details
      Then every detail is refused with the message "Vul dit veld in"
      And no confirmation email is sent

    @A2
    Scenario: An invalid contact email address is refused
      When the Requester submits an Activity Registration Request with contact email address "sofie.scout@"
      Then the detail "E-mailadres voor contact" is refused with the message "Geef een geldig e-mailadres in"
      And no Activity Registration Request is stored for that contact email address
      And no confirmation email is sent

    @A2
    Scenario Outline: A detail longer than its maximum is refused with its message
      When the Requester submits an Activity Registration Request with <detail> of <length> characters
      Then the detail "<label>" is refused with the message "<message>"
      And no Activity Registration Request is stored for that contact email address
      And no confirmation email is sent

      Examples:
        | detail                    | length | label                          | message                                                             |
        | an activity name          | 101    | Naam van de activiteit         | De naam van de activiteit is maximaal 100 tekens                    |
        | a location                | 201    | Locatie                        | De locatie is maximaal 200 tekens                                   |
        | a proposed Supervisor name | 101   | Voorgestelde verantwoordelijke | De naam van de voorgestelde verantwoordelijke is maximaal 100 tekens |
        | a contact email address   | 255    | E-mailadres voor contact       | Het e-mailadres is maximaal 254 tekens                              |

    @A2
    Scenario Outline: A detail of exactly its maximum length is accepted
      When the Requester submits an Activity Registration Request with <detail> of <length> characters
      Then an Activity Registration Request is stored for that contact email address
      And a confirmation email is sent

      Examples:
        | detail                     | length |
        | an activity name           | 100    |
        | a location                 | 200    |
        | a proposed Supervisor name | 100    |
        | a contact email address    | 254    |

    @A2 @BR-002
    Scenario: A planned start date before today is refused
      When the Requester submits an Activity Registration Request that starts yesterday
      Then the detail "Geplande startdatum" is refused with the message "De startdatum mag niet in het verleden liggen"
      And no Activity Registration Request is stored for that contact email address
      And no confirmation email is sent

    @A2 @BR-002
    Scenario: A planned end date before the planned start date is refused
      When the Requester submits an Activity Registration Request that starts 10 days from today and ends 9 days from today
      Then the detail "Geplande einddatum" is refused with the message "De einddatum mag niet voor de startdatum liggen"
      And no Activity Registration Request is stored for that contact email address
      And no confirmation email is sent

    @BR-002
    Scenario: An Activity that starts and ends today is accepted
      When the Requester submits an Activity Registration Request that starts and ends today
      Then an Activity Registration Request is stored for that contact email address
      And a confirmation email is sent

    @A3 @BR-003
    Scenario: A confirmation link works only once
      When the Requester submits an Activity Registration Request with contact email address "sofie.scout@example.test"
      And the Requester opens the confirmation link
      And the Requester opens the confirmation link again
      Then the Requester sees "Deze link is niet meer geldig."
      And the Activity Registration Request is still pending with the moment of the first confirmation

    @A3 @BR-003
    Scenario: A confirmation link that has expired confirms nothing
      When the Requester submits an Activity Registration Request with contact email address "sofie.scout@example.test"
      And the confirmation link was handed to the Email Service 7 days and 1 second ago
      And the Requester opens the confirmation link
      Then the Requester sees "Deze link is niet meer geldig."
      And the Activity Registration Request is still unconfirmed

    @BR-003
    Scenario: A confirmation link is still valid shortly before it expires
      When the Requester submits an Activity Registration Request with contact email address "sofie.scout@example.test"
      And the confirmation link was handed to the Email Service 6 days, 23 hours and 59 minutes ago
      And the Requester opens the confirmation link
      Then the Requester sees "Je aanvraag is bevestigd. De Platform Host bekijkt ze en antwoordt per e-mail."
      And the Activity Registration Request is pending with the moment of the confirmation recorded

    @A3
    Scenario: A confirmation link that belongs to no request is not valid
      When the Requester opens a confirmation link that belongs to no request
      Then the Requester sees "Deze link is niet meer geldig."

    @A4
    Scenario: Nothing is stored when the Email Service does not accept the confirmation email
      Given the Email Service does not accept emails
      When the Requester submits an Activity Registration Request with contact email address "sofie.scout@example.test"
      Then the Requester sees "De bevestigingsmail kon niet verstuurd worden. Probeer het later opnieuw."
      And no Activity Registration Request is stored for that contact email address

    @A5 @BR-005
    Scenario: A fourth unconfirmed request for an address shows the same thanks but stores and sends nothing
      Given "vera.veel@example.test" has 3 unconfirmed Activity Registration Requests whose link has not expired
      When the Requester submits an Activity Registration Request with contact email address "Vera.Veel@example.test"
      Then the Requester sees "Bedankt. We hebben een bevestigingslink gestuurd naar Vera.Veel@example.test. Open de link binnen 7 dagen om je aanvraag te bevestigen."
      And "vera.veel@example.test" still has 3 unconfirmed Activity Registration Requests
      And no confirmation email is sent

    @BR-005
    Scenario: Expired and confirmed requests do not count toward the limit
      Given "eva.even@example.test" has 2 unconfirmed Activity Registration Requests whose link has not expired
      And "eva.even@example.test" has 1 unconfirmed Activity Registration Request whose link has expired
      And "eva.even@example.test" has 1 pending Activity Registration Request
      When the Requester submits an Activity Registration Request with contact email address "eva.even@example.test"
      Then an Activity Registration Request is stored for that contact email address
      And a confirmation email is sent

  Rule: In the operational application (A1)

    Background:
      Given "sam.staff@example.test" has signed in

    @A1 @BR-006
    Scenario: The form in the application is prefilled from the User Account
      When the Staff User opens the request form in the application
      Then the proposed Supervisor is "Sam Staff" and the contact email address is "sam.staff@example.test"

    @A1 @BR-006
    Scenario Outline: A request with the address of the User Account is pending at once
      When the Staff User submits an Activity Registration Request in the application with contact email address "<contact email address>"
      Then the Staff User sees "Je aanvraag is ingediend. De Platform Host bekijkt ze en antwoordt per e-mail."
      And the Activity Registration Request is pending, submitted in the application by "sam.staff@example.test", without a confirmation link
      And no confirmation email is sent

      Examples:
        | contact email address  |
        | sam.staff@example.test |
        | SAM.STAFF@EXAMPLE.TEST |

    @A1 @BR-003 @BR-006
    Scenario: A request with another contact email address needs the confirmation link
      When the Staff User submits an Activity Registration Request in the application with contact email address "sofie.scout@example.test"
      Then the Staff User sees "Bedankt. We hebben een bevestigingslink gestuurd naar sofie.scout@example.test. Open de link binnen 7 dagen om je aanvraag te bevestigen."
      And the Activity Registration Request is unconfirmed, submitted in the application by "sam.staff@example.test", with a confirmation link
      And a confirmation email is sent

    @A1 @A2
    Scenario: A missing detail is refused in the application as on the public website
      When the Staff User submits an Activity Registration Request in the application without an activity name
      Then the detail "Naam van de activiteit" is refused with the message "Vul dit veld in"
      And no Activity Registration Request is stored for that contact email address
