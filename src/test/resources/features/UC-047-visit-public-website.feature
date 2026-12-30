# Scenarios of docs/use_cases/UC-047-visit-public-website.md.
# Tags: @UC-XXX for the use case, @A1 ... for an alternative flow, @BR-XXX for a business rule of this
# use case, @NFR-XXX and @C-XXX for a requirement whose limit the scenario checks.
# The public website shows no data, so these scenarios need no test data. The contact address of the platform is
# the default of application.properties, contact@localhost. The motion of BR-003 and the width at which the menu
# folds are styles a browser applies; no scenario here can see them.
@UC-047
Feature: UC-047 Visit Public Website
  As a Requester or Staff User, I learn what the platform does and go on to request an Activity, to sign in or to
  read the Privacy Information.

  @BR-001 @BR-002 @C-012
  Scenario: The home page shows the line, the three steps and the main choice in Dutch
    Given a Requester who is not signed in opens the public website
    When the Requester opens the home page
    Then the page shows the heading "Jij draait het kamp, wij de bar"
    And the page shows the text "Voor jeugdkampen en activiteiten"
    And the page shows the text "Verkoop aan de bar zonder kassa of kleingeld. De leiding ziet altijd wat elke deelnemer nog heeft."
    And the page shows the text "Verkocht: frisdrank"
    And the page shows the text "Nog € 8,50 tegoed"
    And the home page shows these sections:
      | Zo werkt het                |
      | Voor de leiding             |
      | Privacy                     |
      | Klaar voor je volgende kamp? |
    And the home page shows these steps:
      | title                    | text                                                                                                                                                         |
      | Vraag je activiteit aan  | Vul het formulier in met de naam, de data en de locatie van je activiteit. We vragen geen gegevens over deelnemers.                                            |
      | Wij keuren goed          | De Platform Host bekijkt je aanvraag en antwoordt per e-mail. Na goedkeuring krijgt de verantwoordelijke toegang.                                            |
      | Draai je bar zonder cash | De hoofdleiding of een assistent registreert het geld dat binnenkomt als tegoed per deelnemer. Alle leiding verkoopt aan de bar zonder kleingeld.            |
    And the home page offers "Activiteit aanvragen" as the main choice and "Hoe werkt het?"

  @BR-001
  Scenario: The home page tells the leaders what they get and the privacy promise
    Given a Requester who is not signed in opens the public website
    When the Requester opens the home page
    Then the page shows the text "Snel verkopen: deelnemer zoeken, product kiezen, bevestigen."
    And the page shows the text "Altijd zicht op het tegoed van elke deelnemer."
    And the page shows the text "Een duidelijk overzicht bij het afsluiten van de activiteit."
    And the page shows the text "Kassa of kleingeld"
    And the page shows the text "Niet nodig"
    And the page shows the text "Deelnemer zoeken, product kiezen, bevestigen"
    And the page shows the text "3 stappen"
    And the page shows the text "Bij een aanvraag vragen we geen gegevens over deelnemers. Na afloop van een activiteit worden alle persoonsgegevens automatisch en onomkeerbaar verwijderd; alleen samengevatte cijfers die niet naar een persoon te herleiden zijn blijven over."
    And the page shows the text "Een aanvraag vraagt alleen de gegevens van je activiteit, geen gegevens over deelnemers."

  @BR-003 @NFR-007
  Scenario Outline: Every page of the public website has the same menu, with the page shown marked
    Given a Requester who is not signed in opens the public website
    When the Requester opens the page "<page>"
    Then the menu offers "Home", "Hoe het werkt", "Voor de leiding" and "Vragen", with "Aanmelden" and "Activiteit aanvragen"
    And the menu marks "<marked>"
    And the choice "Menu" opens and closes the menu

    Examples:
      | page            | marked          |
      | Home            | Home            |
      | Hoe het werkt   | Hoe het werkt   |
      | Voor de leiding | Voor de leiding |
      | Vragen          | Vragen          |

  @BR-003
  Scenario: The name "Bar op Kamp" in the menu leads to the home page
    Given a Requester who is not signed in opens the public website
    When the Requester opens the page "Vragen"
    And the Requester chooses the name "Bar op Kamp" in the menu
    Then the home page is shown

  @BR-003
  Scenario: The footer links the Privacy Information and the contact address of the platform
    Given a Requester who is not signed in opens the public website
    When the Requester opens the page "Vragen"
    Then "Privacy" opens the Privacy Information
    And "Contact" writes an email to "contact@localhost"

  @BR-001 @BR-002
  Scenario Outline: No page of the public website mentions families or parents or asks for data
    Given a Requester who is not signed in opens the public website
    When the Requester opens the page "<page>"
    Then no text of the page contains "ouder", "gezin" or "familie"
    And the page asks the Requester for no data

    Examples:
      | page            |
      | Home            |
      | Hoe het werkt   |
      | Voor de leiding |
      | Vragen          |

  @BR-002
  Scenario: The Requester chooses "Activiteit aanvragen" and gets the request form
    Given a Requester who is not signed in opens the public website
    When the Requester opens the home page
    And the Requester chooses "Activiteit aanvragen"
    Then the public form of the Activity Registration Request is shown

  @BR-002
  Scenario: "Activiteit aanvragen" in the menu leads to the request form from every page
    Given a Requester who is not signed in opens the public website
    When the Requester opens the page "Hoe het werkt"
    And the Requester chooses "Activiteit aanvragen" in the menu
    Then the public form of the Activity Registration Request is shown

  @A1
  Scenario: A Staff User chooses "Aanmelden" and gets the sign-in
    Given a Requester who is not signed in opens the public website
    When the Requester opens the home page
    And the Requester chooses "Aanmelden" in the menu
    Then the sign-in of the operational application is shown

  @A2
  Scenario: The link of the privacy promise opens the Privacy Information
    Given a Requester who is not signed in opens the public website
    When the Requester opens the home page
    And the Requester chooses "Lees hoe we met gegevens omgaan"
    Then the Privacy Information is shown

  @A3 @BR-004
  Scenario: "Hoe werkt het?" on the home page opens the page "Hoe het werkt" at its first step
    Given a Requester who is not signed in opens the public website
    When the Requester opens the home page
    And the Requester chooses "Hoe werkt het?"
    Then the page shows the heading "Van aanvraag tot afsluiten"
    And step 1 is chosen with "Stap 1 van 5", "Aanvragen" and "Vul het formulier in met de naam, de data en de locatie van je activiteit en wie de verantwoordelijke wordt. We vragen geen gegevens over deelnemers."

  @A3 @BR-004
  Scenario: "Bekijk alle stappen" opens the page "Hoe het werkt" at its first step
    Given a Requester who is not signed in opens the public website
    When the Requester opens the home page
    And the Requester chooses "Bekijk alle stappen →"
    Then the page shows the heading "Van aanvraag tot afsluiten"
    And the page shows the text "Vijf stappen, van het eerste formulier tot het overzicht na het kamp. Kies een stap."
    And step 1 is chosen with "Stap 1 van 5", "Aanvragen" and "Vul het formulier in met de naam, de data en de locatie van je activiteit en wie de verantwoordelijke wordt. We vragen geen gegevens over deelnemers."
    And "Vorige" cannot be chosen

  @A3 @BR-004
  Scenario Outline: Choosing a step shows its title, short line and text
    Given a Requester who is not signed in opens the public website
    When the Requester opens the page "Hoe het werkt"
    And the Requester chooses step <step>
    Then step <step> shows the title "<title>" and the short line "<short>"
    And step <step> is chosen with "Stap <step> van 5", "<title>" and "<text>"
    And the drawing of step <step> is shown

    Examples:
      | step | title            | short                                | text                                                                                                                                                                         |
      | 1    | Aanvragen        | Vul het formulier in.                | Vul het formulier in met de naam, de data en de locatie van je activiteit en wie de verantwoordelijke wordt. We vragen geen gegevens over deelnemers.                           |
      | 2    | Goedkeuring      | Je krijgt antwoord per e-mail.       | De Platform Host bekijkt je aanvraag en antwoordt per e-mail. Na goedkeuring krijgt de verantwoordelijke toegang.                                                            |
      | 3    | Voorbereiden     | Zet je activiteit klaar.             | De hoofdleiding nodigt de rest van de leiding uit en zet de activiteit klaar, zodat de bar vanaf de eerste dag kan draaien.                                                   |
      | 4    | Tijdens het kamp | Tegoed opladen, verkopen aan de bar. | De hoofdleiding of een assistent registreert het geld dat binnenkomt als tegoed per deelnemer. Alle leiding verkoopt aan de bar zonder kleingeld: deelnemer zoeken, product kiezen, bevestigen. |
      | 5    | Afsluiten        | Overzicht en resterend tegoed.       | Bij het afsluiten krijg je een duidelijk overzicht. De verantwoordelijke kiest of het resterende tegoed wordt terugbetaald of nog mag worden opgemaakt. Daarna worden de persoonsgegevens verwijderd. |

  @A3 @BR-004
  Scenario: "Volgende" and "Vorige" move between the steps and stop at the ends
    Given a Requester who is not signed in opens the public website
    When the Requester opens the page "Hoe het werkt"
    And the Requester chooses step 4
    And the Requester chooses "Volgende"
    Then step 5 is chosen with "Stap 5 van 5", "Afsluiten" and "Bij het afsluiten krijg je een duidelijk overzicht. De verantwoordelijke kiest of het resterende tegoed wordt terugbetaald of nog mag worden opgemaakt. Daarna worden de persoonsgegevens verwijderd."
    And "Volgende" cannot be chosen
    When the Requester chooses "Vorige"
    Then step 4 is chosen with "Stap 4 van 5", "Tijdens het kamp" and "De hoofdleiding of een assistent registreert het geld dat binnenkomt als tegoed per deelnemer. Alle leiding verkoopt aan de bar zonder kleingeld: deelnemer zoeken, product kiezen, bevestigen."

  @A4 @BR-005
  Scenario: "Probeer de tegoed-demo" opens the page "Voor de leiding" with its blocks and the demo at its start
    Given a Requester who is not signed in opens the public website
    When the Requester opens the home page
    And the Requester chooses "Probeer de tegoed-demo"
    Then the page shows the heading "Gemaakt voor de leiding"
    And the page shows the text "Minder tellen en rekenen, meer tijd voor het kamp. Alleen de leiding meldt zich aan; deelnemers hebben geen account."
    And the page shows these blocks:
      | title                      | text                                                                                                 |
      | Snel verkopen              | Deelnemer zoeken, product kiezen, bevestigen. Ook als er een rij aan de bar staat.                   |
      | Tegoed in zicht            | Altijd zicht op het tegoed van elke deelnemer, zonder kassa of kleingeld.                            |
      | Afsluiten zonder rekenwerk | Een duidelijk overzicht bij het afsluiten van de activiteit, en een keuze voor het resterende tegoed. |
      | Privacy vanzelf            | Na afloop worden de persoonsgegevens automatisch en onomkeerbaar verwijderd.                          |
    And the page shows the text "Een voorbeeld met verzonnen prijzen; er wordt niets bewaard."
    And the page shows the text "Alleen de hoofdleiding en een assistent laden tegoed op."
    And the demo shows "Noor (voorbeeld)" with a balance of "€ 8,50"
    And the demo has the role "Hoofdleiding" chosen out of "Hoofdleiding", "Assistent" and "Leiding"
    And the demo offers the products "Frisdrank" for "€ 1,50", "Chips" for "€ 1,00" and "IJsje" for "€ 1,20"
    And the demo shows these movements:
      | movement                      | amount    |
      | Verkocht: frisdrank           | − € 1,50  |
      | Opgeladen door de hoofdleiding | + € 10,00 |
    And the sale reads "Kies eerst een product" and cannot be chosen

  @A4 @BR-005
  Scenario: A sale in the demo lowers the balance
    Given a Requester who is not signed in opens the public website
    When the Requester opens the page "Voor de leiding"
    And the Requester chooses the product "Frisdrank" in the demo
    Then the sale reads "Verkoop frisdrank voor € 1,50"
    When the Requester confirms the sale in the demo
    Then the demo shows a balance of "€ 7,00" and the message "Verkocht. Nog € 7,00 tegoed."
    And the newest movement of the demo is "Verkocht: frisdrank" for "− € 1,50"
    And the sale reads "Kies eerst een product" and cannot be chosen

  @A4 @BR-005
  Scenario: A sale above the balance changes nothing
    Given a Requester who is not signed in opens the public website
    When the Requester opens the page "Voor de leiding"
    And the Requester sells "Chips" 8 times in the demo
    Then the demo shows a balance of "€ 0,50" and the message "Verkocht. Nog € 0,50 tegoed."
    When the Requester sells "Chips" 1 times in the demo
    Then the demo shows a balance of "€ 0,50" and the message "Niet genoeg tegoed. Laad eerst op."
    And the newest movement of the demo is "Verkocht: chips" for "− € 1,00"

  @A4 @BR-005
  Scenario: The demo shows only the last five movements, newest first
    Given a Requester who is not signed in opens the public website
    When the Requester opens the page "Voor de leiding"
    And the Requester sells "Chips" 8 times in the demo
    Then the demo shows these movements:
      | movement        | amount   |
      | Verkocht: chips | − € 1,00 |
      | Verkocht: chips | − € 1,00 |
      | Verkocht: chips | − € 1,00 |
      | Verkocht: chips | − € 1,00 |
      | Verkocht: chips | − € 1,00 |

  @A4 @BR-005
  Scenario Outline: The Hoofdleiding and an Assistent top up in the demo
    Given a Requester who is not signed in opens the public website
    When the Requester opens the page "Voor de leiding"
    And the Requester chooses the role "<role>" in the demo
    And the Requester chooses "<top-up>"
    Then the demo shows a balance of "<balance>"
    And the newest movement of the demo is "<movement>" for "<amount>"

    Examples:
      | role         | top-up | balance | movement                       | amount    |
      | Hoofdleiding | + € 5  | € 13,50 | Opgeladen door de hoofdleiding | + € 5,00  |
      | Assistent    | + € 10 | € 18,50 | Opgeladen door een assistent   | + € 10,00 |

  @A4 @BR-005
  Scenario: The role "Leiding" sells in the demo but cannot top up
    Given a Requester who is not signed in opens the public website
    When the Requester opens the page "Voor de leiding"
    And the Requester chooses the role "Leiding" in the demo
    Then "+ € 5" cannot be chosen
    And "+ € 10" cannot be chosen
    When the Requester sells "IJsje" 1 times in the demo
    Then the demo shows a balance of "€ 7,30" and the message "Verkocht. Nog € 7,30 tegoed."

  @A4 @BR-002 @BR-005
  Scenario: "Opnieuw beginnen" sets the demo back to its start
    Given a Requester who is not signed in opens the public website
    When the Requester opens the page "Voor de leiding"
    And the Requester chooses the role "Assistent" in the demo
    And the Requester chooses "+ € 10"
    And the Requester chooses "Opnieuw beginnen"
    Then the demo shows "Noor (voorbeeld)" with a balance of "€ 8,50"
    And the demo has the role "Hoofdleiding" chosen out of "Hoofdleiding", "Assistent" and "Leiding"
    And the demo shows these movements:
      | movement                       | amount    |
      | Verkocht: frisdrank            | − € 1,50  |
      | Opgeladen door de hoofdleiding | + € 10,00 |

  @A5 @BR-006
  Scenario: The page "Vragen" shows the questions with the first one open
    Given a Requester who is not signed in opens the public website
    When the Requester opens the page "Vragen"
    Then the page shows the heading "Veelgestelde vragen"
    And the page shows the text "Staat je vraag er niet bij? Schrijf ons via Contact onderaan de pagina."
    And the page shows these questions:
      | question                                             | answer                                                                                                                                                                       |
      | Hebben de deelnemers een account nodig?              | Nee. Alleen de leiding meldt zich aan; deelnemers hebben geen account.                                                                                                       |
      | Welke gegevens vragen jullie bij een aanvraag?       | Alleen de naam van de activiteit, de geplande data, de locatie, de voorgestelde verantwoordelijke en een e-mailadres voor contact.                                           |
      | Wat gebeurt er met het tegoed dat overblijft?        | De verantwoordelijke kiest of het resterende tegoed wordt terugbetaald of op de activiteit nog mag worden opgemaakt.                                                         |
      | Wat gebeurt er met de persoonsgegevens na afloop?    | Na afloop van een activiteit worden alle persoonsgegevens automatisch en onomkeerbaar verwijderd; alleen samengevatte cijfers die niet naar een persoon te herleiden zijn blijven over. |
      | Kan ik met één account meerdere activiteiten volgen? | Ja. Je hebt één account voor alle activiteiten en rollen waarvoor je toegang kreeg.                                                                                          |
      | Hoe neem ik contact op?                              | Via de link Contact onderaan elke pagina schrijf je ons een e-mail.                                                                                                          |
    And only the question "Hebben de deelnemers een account nodig?" is open

  @A5 @BR-006
  Scenario: Opening another question closes the one that was open
    Given a Requester who is not signed in opens the public website
    When the Requester opens the page "Vragen"
    And the Requester opens the question "Wat gebeurt er met het tegoed dat overblijft?"
    Then only the question "Wat gebeurt er met het tegoed dat overblijft?" is open

  @BR-007
  Scenario Outline: Every page of the public website describes itself to search engines and social media
    When a search engine reads the page "<page>"
    Then the page has the title "<title>" and the description "<description>"
    And the page names "<address>" of the platform as its own address
    And a share of the page shows the title "<title>", the description "<description>" and the image of Bar op Kamp
    And the linked data names the page "<title>" as part of the website "Bar op Kamp"
    And the linked data names "Maarten Casteels" as the publisher, the same person as "https://casteels.dev/#person-maarten-casteels"

    Examples:
      | page            | address          | title               | description                                                                                                       |
      | Home            | /                | Bar op Kamp         | Verkoop aan de bar zonder kassa of kleingeld. De leiding ziet altijd wat elke deelnemer nog heeft.                |
      | Hoe het werkt   | /hoe-het-werkt   | Hoe het werkt       | Van aanvraag tot afsluiten in vijf stappen: aanvragen, goedkeuring, voorbereiden, tijdens het kamp en afsluiten.  |
      | Voor de leiding | /voor-de-leiding | Voor de leiding     | Minder tellen en rekenen, meer tijd voor het kamp. Alleen de leiding meldt zich aan; deelnemers hebben geen account. |
      | Vragen          | /vragen          | Veelgestelde vragen | Antwoorden op wat de leiding het vaakst vraagt: accounts, gegevens, tegoed en contact.                            |
      | Privacy         | /privacy         | Privacy             | Welke persoonsgegevens Bar op Kamp verwerkt, waarom, wie ze ziet en hoe lang we ze bewaren.                       |

  @BR-007
  Scenario: Every page of the public website shows the icon of Bar op Kamp
    When a search engine reads the page "Hoe het werkt"
    Then the page has the icon of Bar op Kamp

  @BR-007 @BR-006
  Scenario: The linked data of the questions lists every question with its answer
    When a search engine reads the page "Vragen"
    Then the linked data lists these questions:
      | question                                             | answer                                                                                                                                                                       |
      | Hebben de deelnemers een account nodig?              | Nee. Alleen de leiding meldt zich aan; deelnemers hebben geen account.                                                                                                       |
      | Welke gegevens vragen jullie bij een aanvraag?       | Alleen de naam van de activiteit, de geplande data, de locatie, de voorgestelde verantwoordelijke en een e-mailadres voor contact.                                           |
      | Wat gebeurt er met het tegoed dat overblijft?        | De verantwoordelijke kiest of het resterende tegoed wordt terugbetaald of op de activiteit nog mag worden opgemaakt.                                                         |
      | Wat gebeurt er met de persoonsgegevens na afloop?    | Na afloop van een activiteit worden alle persoonsgegevens automatisch en onomkeerbaar verwijderd; alleen samengevatte cijfers die niet naar een persoon te herleiden zijn blijven over. |
      | Kan ik met één account meerdere activiteiten volgen? | Ja. Je hebt één account voor alle activiteiten en rollen waarvoor je toegang kreeg.                                                                                          |
      | Hoe neem ik contact op?                              | Via de link Contact onderaan elke pagina schrijf je ons een e-mail.                                                                                                          |
