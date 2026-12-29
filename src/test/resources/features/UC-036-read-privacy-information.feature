# Scenarios of docs/use_cases/UC-036-read-privacy-information.md.
# Tags: @UC-XXX for the use case, @A1 ... for an alternative flow, @BR-XXX for a business rule of this
# use case, @NFR-XXX and @C-XXX for a requirement whose limit the scenario checks.
# The Platform Host is a test User Account of src/test/resources/db/migration/R__uc011_sign_in.sql. The contact
# address of the platform is the default of application.properties, contact@localhost.
@UC-036
Feature: UC-036 Read Privacy Information
  As a Staff User or Requester, I read in plain language which personal data the platform processes, why, who sees
  it and how long it is kept.

  @BR-001 @BR-002 @BR-003 @C-012 @C-020
  Scenario: The Privacy Information shows its sections in Dutch
    Given a Requester who is not signed in opens the public website
    When the Requester opens the Privacy Information
    Then the Privacy Information has the title "Privacy"
    And the Privacy Information shows the text "Bar op Kamp helpt de leiding van een activiteit om de bar zonder cash te laten draaien. We verwerken zo weinig persoonsgegevens als mogelijk. Hier lees je welke, waarom, wie ze ziet en hoe lang we ze bewaren."
    And the Privacy Information shows these sections, one after the other:
      | Welke gegevens we verwerken          |
      | Wanneer deelnemers worden toegevoegd |
      | Wie de gegevens ziet                 |
      | Hoe lang we gegevens bewaren         |
      | Waar we gegevens bewaren             |
      | Cookies                              |
      | Vragen                               |

  @BR-001 @BR-003 @C-013 @C-016 @C-019 @C-026
  Scenario: The Privacy Information says which data is processed, when Participants are added and who sees it
    Given a Requester who is not signed in opens the public website
    When the Requester opens the Privacy Information
    Then the Privacy Information shows the text "Van wie een activiteit aanvraagt: de naam van de voorgestelde verantwoordelijke en een e-mailadres voor contact, om de aanvraag te beoordelen en de beslissing te laten weten."
    And the Privacy Information shows the text "Van de leiding: naam, e-mailadres en wat nodig is om veilig aan te melden, om toegang te geven tot de eigen activiteiten."
    And the Privacy Information shows the text "Van de deelnemers: voornaam, achternaam en geboortedatum, en hun tegoed en aankopen aan de bar, om te verkopen binnen de regels die de leiding instelt."
    And the Privacy Information shows the text "De leiding voegt deelnemers ten vroegste 14 dagen voor de start van de activiteit toe. Deelnemers en ouders krijgen geen account en geen e-mails van Bar op Kamp."
    And the Privacy Information shows the text "Alleen de leiding van een activiteit ziet de gegevens van haar deelnemers, en elk alleen wat nodig is: de hoofdleiding en de assistenten zien de volledige naam en de geboortedatum; de andere leiding ziet alleen de voornaam en de eerste letter van de achternaam, en nooit de geboortedatum of de leeftijd. De gegevens van een activiteit worden nooit gekoppeld aan andere activiteiten of andere jaren. De Platform Host beheert het platform en ziet de accounts en activiteiten, maar geen gegevens van deelnemers."

  @BR-001 @BR-003 @C-017 @C-018 @C-021
  Scenario: The Privacy Information says how long data is kept, how Extensions work and where data is kept
    Given a Requester who is not signed in opens the public website
    When the Requester opens the Privacy Information
    Then the Privacy Information shows the text "14 dagen na de geplande einddatum van een activiteit, of na de dag waarop ze geannuleerd of onderbroken werd, worden alle persoonsgegevens van de activiteit automatisch en onomkeerbaar verwijderd."
    And the Privacy Information shows the text "De leiding kan dat tot twee keer met 7 dagen uitstellen, tot ten hoogste 28 dagen, bijvoorbeeld om terugbetalingen af te ronden."
    And the Privacy Information shows the text "Daarna blijven alleen samengevatte cijfers over, zoals verkopen per product en per leeftijdsgroep, die niet naar een persoon te herleiden zijn."
    And the Privacy Information shows the text "Een aanvraag die niet binnen 7 dagen bevestigd wordt, verwijderen we."
    And the Privacy Information shows the text "De contactgegevens van een beslist aanvraag bewaren we 12 maanden na de beslissing."
    And the Privacy Information shows the text "De gegevens van de leiding bewaren we zolang het account bestaat. Wordt het account verwijderd, dan blijft alleen over wat geanonimiseerd nodig is voor de beveiliging."
    And the Privacy Information shows the text "Het beveiligingslogboek bewaren we 12 maanden."
    And the Privacy Information shows the text "Alle gegevens worden bewaard en verwerkt binnen de Europese Economische Ruimte."

  @BR-003 @C-025
  Scenario: The Privacy Information lists every cookie with its purpose and lifetime
    Given a Requester who is not signed in opens the public website
    When the Requester opens the Privacy Information
    Then the Privacy Information shows the text "We gebruiken alleen cookies die nodig zijn om de website en de toepassing te laten werken. We meten je bezoek niet en volgen je niet."
    And the Privacy Information shows the text "JSESSIONID: houdt je bezoek bij; verdwijnt wanneer je de browser sluit."
    And the Privacy Information shows the text "bok-signed-in: onthoudt tot je de browser sluit dat je aangemeld was, zodat we kunnen melden dat je automatisch afgemeld bent."
    And the Privacy Information shows the text "bok-device: herkent je toestel een jaar lang, zodat we je een e-mail sturen wanneer iemand vanaf een nieuw toestel met je account aanmeldt."
    And the Privacy Information shows the text "Willen we later het gebruik van de website meten, dan doen we dat alleen met je toestemming."

  @BR-003
  Scenario: The Privacy Information tells the reader how to write to the Platform Host
    Given a Requester who is not signed in opens the public website
    When the Requester opens the Privacy Information
    Then the Privacy Information shows the text "Vragen over je gegevens, of wil je ze laten verwijderen? Mail de Platform Host op contact@localhost."
    And "contact@localhost" writes an email to "contact@localhost"

  Scenario: A Staff User opens the Privacy Information from the operational application
    Given the Platform Host "Paula Host" with email address "paula.host@example.test" is signed in
    When the Staff User chooses "Privacy" in the navigation of the operational application
    Then the Privacy Information is shown
