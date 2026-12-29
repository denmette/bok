# Scenarios of docs/use_cases/UC-047-visit-public-website.md.
# Tags: @UC-XXX for the use case, @A1 ... for an alternative flow, @BR-XXX for a business rule of this
# use case, @NFR-XXX and @C-XXX for a requirement whose limit the scenario checks.
# The home page shows no data, so these scenarios need no test data. The contact address of the platform is the
# default of application.properties, contact@localhost.
@UC-047
Feature: UC-047 Visit Public Website
  As a Requester or Staff User, I learn what the platform does and go on to request an Activity, to sign in or to
  read the Privacy Information.

  @BR-001 @BR-002 @C-012
  Scenario: The home page shows the line, the three steps and the choices in Dutch
    Given a Requester who is not signed in opens the public website
    When the Requester opens the home page
    Then the home page shows the heading "Jij draait het kamp, wij de bar"
    And the home page shows the text "Verkoop aan de bar zonder kassa of kleingeld. De leiding ziet altijd wat elke deelnemer nog heeft."
    And the home page shows these sections:
      | Zo werkt het        |
      | Voor de leiding     |
      | Privacy             |
      | Veelgestelde vragen |
    And the home page shows these steps:
      | title                    | text                                                                                                              |
      | Vraag je activiteit aan  | Vul het formulier in met de naam, de data en de locatie van je activiteit. We vragen geen gegevens over deelnemers. |
      | Wij keuren goed          | De Platform Host bekijkt je aanvraag en antwoordt per e-mail. Na goedkeuring krijgt de verantwoordelijke toegang. |
      | Draai je bar zonder cash | De leiding registreert het geld dat binnenkomt als tegoed per deelnemer en verkoopt aan de bar zonder kleingeld.  |
    And the home page offers "Activiteit aanvragen" as the main choice and "Aanmelden"

  @BR-001
  Scenario: The home page tells the leaders what they get, the privacy promise and the frequently asked questions
    Given a Requester who is not signed in opens the public website
    When the Requester opens the home page
    Then the home page shows the text "Snel verkopen: deelnemer zoeken, product kiezen, bevestigen."
    And the home page shows the text "Altijd zicht op het tegoed van elke deelnemer."
    And the home page shows the text "Een duidelijk overzicht bij het afsluiten van de activiteit."
    And the home page shows the text "Bij een aanvraag vragen we geen gegevens over deelnemers. Na afloop van een activiteit worden alle persoonsgegevens automatisch en onomkeerbaar verwijderd; alleen samengevatte cijfers die niet naar een persoon te herleiden zijn blijven over."
    And the home page shows these questions:
      | question                                       | answer                                                                                                                   |
      | Hebben de deelnemers een account nodig?        | Nee. Alleen de leiding meldt zich aan; deelnemers hebben geen account.                                                   |
      | Welke gegevens vragen jullie bij een aanvraag? | Alleen de naam van de activiteit, de geplande data, de locatie, de voorgestelde verantwoordelijke en een e-mailadres voor contact. |
      | Wat gebeurt er met het tegoed dat overblijft?  | De verantwoordelijke kiest of het resterende tegoed wordt terugbetaald of op de activiteit nog mag worden opgemaakt.     |

  @BR-001
  Scenario: The footer links the Privacy Information and the contact address of the platform
    Given a Requester who is not signed in opens the public website
    When the Requester opens the home page
    Then "Privacy" opens the Privacy Information
    And "Contact" writes an email to "contact@localhost"

  @BR-001
  Scenario: The home page never mentions families or parents
    Given a Requester who is not signed in opens the public website
    When the Requester opens the home page
    Then no text of the home page contains "ouder", "gezin" or "familie"

  @BR-002
  Scenario: The Requester chooses "Activiteit aanvragen" and gets the request form
    Given a Requester who is not signed in opens the public website
    When the Requester opens the home page
    And the Requester chooses "Activiteit aanvragen" on the home page
    Then the public form of the Activity Registration Request is shown

  @BR-002
  Scenario: The home page asks for no data
    Given a Requester who is not signed in opens the public website
    When the Requester opens the home page
    Then the home page asks the Requester for no data

  @A1
  Scenario: A Staff User chooses "Aanmelden" and gets the sign-in
    Given a Requester who is not signed in opens the public website
    When the Requester opens the home page
    And the Requester chooses "Aanmelden" on the home page
    Then the sign-in of the operational application is shown

  @A2
  Scenario: The link of the privacy promise opens the Privacy Information
    Given a Requester who is not signed in opens the public website
    When the Requester opens the home page
    And the Requester chooses "Lees hoe we met gegevens omgaan" on the home page
    Then the Privacy Information is shown
