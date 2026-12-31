# Use Case: Read Privacy Information

## Overview

**Use Case ID:** UC-036  
**Use Case Name:** Read Privacy Information  
**Primary Actor:** Staff User, Requester  
**Goal:** Understand which personal data the platform collects, why, who sees it and how long it is kept.  
**Trigger:** A person wants to know how the platform handles personal data.  
**Status:** Implemented  

**Requirements:** [FR-088, FR-123, NFR-008, C-012, C-013, C-016, C-017, C-018, C-019, C-020, C-021, C-025, C-026](../requirements.md)

## Preconditions

_None — the Privacy Information is public._

## Main Success Scenario

1. Staff User or Requester opens the Privacy Information from the public website or the operational application.
2. System shows the Privacy Information in Dutch, with the text of BR-003 (BR-001, BR-002).

## Alternative Flows

_None — no step of the main success scenario can fail or branch._

## Postconditions

### Success Postconditions

- The person has seen the Privacy Information in Dutch.

### Failure Postconditions

_None — the use case changes no data._

## Business Rules

### BR-001: Content

The Privacy Information states which personal data is collected, why each kind is needed, when Participants may be added, who can see the data, how long it is kept, how Extensions work, and what is anonymised and which aggregated results remain.

### BR-002: Languages

The Privacy Information is written in Dutch (C-012).

### BR-003: Text

The Privacy Information has the title "Privacy" and this text, in plain language (C-020):

- "Bar op Kamp helpt de leiding van een activiteit om de bar zonder cash te laten draaien. We verwerken zo weinig persoonsgegevens als mogelijk. Hier lees je welke, waarom, wie ze ziet en hoe lang we ze bewaren."
- Under "Welke gegevens we verwerken": "Van wie een activiteit aanvraagt: de naam van de voorgestelde verantwoordelijke en een e-mailadres voor contact, om de aanvraag te beoordelen en de beslissing te laten weten."; "Van de leiding: naam, e-mailadres en wat nodig is om veilig aan te melden, om toegang te geven tot de eigen activiteiten."; "Van de deelnemers: voornaam, achternaam en geboortedatum, en hun tegoed en aankopen aan de bar, om te verkopen binnen de regels die de leiding instelt."
- Under "Wanneer deelnemers worden toegevoegd": "De leiding voegt deelnemers ten vroegste 14 dagen voor de start van de activiteit toe. Deelnemers en ouders krijgen geen account en geen e-mails van Bar op Kamp."
- Under "Wie de gegevens ziet": "Alleen de leiding van een activiteit ziet de gegevens van haar deelnemers, en elk alleen wat nodig is: de hoofdleiding en de assistenten zien de volledige naam en de geboortedatum; de andere leiding ziet alleen de voornaam en de eerste letter van de achternaam, en nooit de geboortedatum of de leeftijd. De gegevens van een activiteit worden nooit gekoppeld aan andere activiteiten of andere jaren. De Platform Host beheert het platform en ziet de accounts en activiteiten, maar geen gegevens van deelnemers."
- Under "Hoe lang we gegevens bewaren": "14 dagen na de geplande einddatum van een activiteit, of na de dag waarop ze geannuleerd of onderbroken werd, worden alle persoonsgegevens van de activiteit automatisch en onomkeerbaar verwijderd."; "De leiding kan dat tot twee keer met 7 dagen uitstellen, tot ten hoogste 28 dagen, bijvoorbeeld om terugbetalingen af te ronden."; "Daarna blijven alleen samengevatte cijfers over, zoals verkopen per product en per leeftijdsgroep, die niet naar een persoon te herleiden zijn."; "Een aanvraag die niet binnen 7 dagen bevestigd wordt, verwijderen we."; "De contactgegevens van een beslist aanvraag bewaren we 12 maanden na de beslissing."; "De gegevens van de leiding bewaren we zolang het account bestaat. Wordt het account verwijderd, dan blijft alleen over wat geanonimiseerd nodig is voor de beveiliging."; "Het beveiligingslogboek bewaren we 12 maanden."
- Under "Waar we gegevens bewaren": "Alle gegevens worden bewaard en verwerkt binnen de Europese Economische Ruimte."
- Under "Cookies": "We gebruiken alleen cookies die nodig zijn om de website en de toepassing te laten werken. We meten je bezoek niet en volgen je niet."; "JSESSIONID: houdt je bezoek bij; verdwijnt wanneer je de browser sluit."; "bok-signed-in: onthoudt tot je de browser sluit dat je aangemeld was, zodat we kunnen melden dat je automatisch afgemeld bent."; "bok-device: herkent je toestel een jaar lang, zodat we je een e-mail sturen wanneer iemand vanaf een nieuw toestel met je account aanmeldt."; "Willen we later het gebruik van de website meten, dan doen we dat alleen met je toestemming." (C-025)
- Under "Vragen": "Vragen over je gegevens, of wil je ze laten verwijderen? Mail de Platform Host op <the contact address of the platform>." with the address as a link that writes an email (FR-123).

