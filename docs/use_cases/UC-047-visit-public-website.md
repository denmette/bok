# Use Case: Visit Public Website

## Overview

**Use Case ID:** UC-047  
**Use Case Name:** Visit Public Website  
**Primary Actor:** Requester, Staff User  
**Goal:** Learn what the platform does for the Supervisors and Members of an Activity and go on to request an Activity, to sign in or to read the Privacy Information.  
**Trigger:** A person wants to know what the platform offers before requesting an Activity or signing in.  
**Status:** Implemented  

**Requirements:** [FR-001, FR-122, FR-123, NFR-007, NFR-008, C-012](../requirements.md)

## Preconditions

_None — the public website is open to everyone, without a User Account._

## Main Success Scenario

1. Requester opens the home page of the public website.
2. System shows the menu of the public website (BR-003) and the home page in Dutch (BR-001), with "Activiteit aanvragen" as the main choice (BR-002).
3. Requester chooses "Activiteit aanvragen".
4. System shows the public form of the Activity Registration Request (UC-001).

## Alternative Flows

### A1: Sign In

**Trigger:** A Staff User chooses "Aanmelden" in the menu instead (step 3)  
**Flow:**

1. System shows the sign-in of the operational application (UC-011).
2. Use case ends.

### A2: Read The Privacy Information

**Trigger:** The person chooses the link of the privacy promise or "Privacy" in the footer instead (step 3)  
**Flow:**

1. System shows the Privacy Information (UC-036).
2. Use case ends.

### A3: How It Works

**Trigger:** The person chooses "Hoe het werkt" in the menu, or "Hoe werkt het?" or "Bekijk alle stappen" on the home page, instead (step 3)  
**Flow:**

1. System shows the page "Hoe het werkt" with its first step chosen (BR-004).
2. The person chooses another step, or "Vorige" or "Volgende".
3. System shows the drawing and the text of that step.
4. Use case continues at step 3.

### A4: For The Leaders

**Trigger:** The person chooses "Voor de leiding" in the menu or "Probeer de tegoed-demo" on the home page instead (step 3)  
**Flow:**

1. System shows the page "Voor de leiding" with the demo of a Wallet (BR-005).
2. The person chooses a role, a product, a sale or a Top-up in the demo.
3. System shows the result in the demo and keeps nothing.
4. Use case continues at step 3.

### A5: Frequently Asked Questions

**Trigger:** The person chooses "Vragen" in the menu instead (step 3)  
**Flow:**

1. System shows the page "Veelgestelde vragen" with the first question open (BR-006).
2. The person opens another question; System closes the one that was open.
3. Use case continues at step 3.

## Postconditions

### Success Postconditions

- The person has seen what the platform offers and reached the form, the sign-in or the Privacy Information they chose.

### Failure Postconditions

_None — the use case changes no data._

## Business Rules

### BR-001: Content

The public website addresses the Supervisors and Members of an Activity and never mentions families or parents. Its drawings show a camp, a bar, a Wallet and a phone, never people or faces. The home page shows, in Dutch (C-012):

- the label "Voor jeugdkampen en activiteiten", the line "Jij draait het kamp, wij de bar" with the sub-line "Verkoop aan de bar zonder kassa of kleingeld. De leiding ziet altijd wat elke deelnemer nog heeft.", the choices "Activiteit aanvragen" and "Hoe werkt het?", and a drawing of a camp with the example "Verkocht: frisdrank" and "Nog € 8,50 tegoed";
- under "Zo werkt het", three steps: "Vraag je activiteit aan" with "Vul het formulier in met de naam, de data en de locatie van je activiteit. We vragen geen gegevens over deelnemers."; "Wij keuren goed" with "De Platform Host bekijkt je aanvraag en antwoordt per e-mail. Na goedkeuring krijgt de verantwoordelijke toegang."; and "Draai je bar zonder cash" with "De hoofdleiding of een assistent registreert het geld dat binnenkomt als tegoed per deelnemer. Alle leiding verkoopt aan de bar zonder kleingeld."; and the link "Bekijk alle stappen";
- under "Voor de leiding": "Snel verkopen: deelnemer zoeken, product kiezen, bevestigen.", "Altijd zicht op het tegoed van elke deelnemer." and "Een duidelijk overzicht bij het afsluiten van de activiteit.", the tiles "Kassa of kleingeld" with "Niet nodig" and "Deelnemer zoeken, product kiezen, bevestigen" with "3 stappen", and the choice "Probeer de tegoed-demo";
- under "Privacy": "Bij een aanvraag vragen we geen gegevens over deelnemers. Na afloop van een activiteit worden alle persoonsgegevens automatisch en onomkeerbaar verwijderd; alleen samengevatte cijfers die niet naar een persoon te herleiden zijn blijven over.", with the link "Lees hoe we met gegevens omgaan";
- under "Klaar voor je volgende kamp?": "Een aanvraag vraagt alleen de gegevens van je activiteit, geen gegevens over deelnemers.", with the choice "Activiteit aanvragen".

### BR-002: Choices

"Activiteit aanvragen" is the main choice of every page of the public website; "Aanmelden" leads to the sign-in and asks no User Account to view the pages. No page of the public website asks for data; the demo of BR-005 keeps nothing.

### BR-003: Menu And Footer

Every page of the public website has the same menu at the top, which stays visible while the page scrolls: the name "Bar op Kamp", which leads to the home page, the pages "Home", "Hoe het werkt", "Voor de leiding" and "Vragen", with the page shown marked, and the choices "Aanmelden" and "Activiteit aanvragen". On a screen narrower than 860 pixels the menu folds into the button "Menu", which opens and closes it (NFR-007). Every page ends with the footer, with the links "Privacy" and "Contact"; "Contact" writes an email to the contact address of the platform from the server settings (FR-123). Sections appear gently as they scroll into view and the drawings move slightly; nothing moves when the device of the person asks for reduced motion.

### BR-004: How It Works

The page "Hoe het werkt" shows the title "Van aanvraag tot afsluiten" with "Vijf stappen, van het eerste formulier tot het overzicht na het kamp. Kies een stap.", and five steps, each with a number, a title and a short line; the chosen step is marked and shows its drawing, "Stap <n> van 5", its title and its text:

| Step | Title            | Short line                           | Text |
|------|------------------|--------------------------------------|------|
| 1    | Aanvragen        | Vul het formulier in.                | Vul het formulier in met de naam, de data en de locatie van je activiteit en wie de verantwoordelijke wordt. We vragen geen gegevens over deelnemers. |
| 2    | Goedkeuring      | Je krijgt antwoord per e-mail.       | De Platform Host bekijkt je aanvraag en antwoordt per e-mail. Na goedkeuring krijgt de verantwoordelijke toegang. |
| 3    | Voorbereiden     | Zet je activiteit klaar.             | De hoofdleiding nodigt de rest van de leiding uit en zet de activiteit klaar, zodat de bar vanaf de eerste dag kan draaien. |
| 4    | Tijdens het kamp | Tegoed opladen, verkopen aan de bar. | De hoofdleiding of een assistent registreert het geld dat binnenkomt als tegoed per deelnemer. Alle leiding verkoopt aan de bar zonder kleingeld: deelnemer zoeken, product kiezen, bevestigen. |
| 5    | Afsluiten        | Overzicht en resterend tegoed.       | Bij het afsluiten krijg je een duidelijk overzicht. De verantwoordelijke kiest of het resterende tegoed wordt terugbetaald of nog mag worden opgemaakt. Daarna worden de persoonsgegevens verwijderd. |

"Vorige" and "Volgende" choose the step before and after; "Vorige" cannot be chosen at step 1, "Volgende" not at step 5.

### BR-005: For The Leaders And The Wallet Demo

The page "Voor de leiding" shows the title "Gemaakt voor de leiding" with "Minder tellen en rekenen, meer tijd voor het kamp. Alleen de leiding meldt zich aan; deelnemers hebben geen account.", and four blocks: "Snel verkopen" with "Deelnemer zoeken, product kiezen, bevestigen. Ook als er een rij aan de bar staat."; "Tegoed in zicht" with "Altijd zicht op het tegoed van elke deelnemer, zonder kassa of kleingeld."; "Afsluiten zonder rekenwerk" with "Een duidelijk overzicht bij het afsluiten van de activiteit, en een keuze voor het resterende tegoed."; and "Privacy vanzelf" with "Na afloop worden de persoonsgegevens automatisch en onomkeerbaar verwijderd.".

Under "Probeer het zelf", with "Een voorbeeld met verzonnen prijzen; er wordt niets bewaard.", the demo shows the Participant "Noor (voorbeeld)" with a balance of € 8,50, and the last five movements, newest first, starting with "Verkocht: frisdrank" − € 1,50 and "Opgeladen door de hoofdleiding" + € 10,00:

- under "Je bent", the roles "Hoofdleiding", "Assistent" and "Leiding", with "Hoofdleiding" chosen;
- under "1. Kies een product", the products "Frisdrank" € 1,50, "Chips" € 1,00 and "IJsje" € 1,20;
- under "2. Bevestig de verkoop", the choice "Kies eerst een product", which cannot be chosen before a product is, and then reads "Verkoop <product> voor <price>". A sale lowers the balance, adds "Verkocht: <product>" and shows "Verkocht. Nog <balance> tegoed."; a sale above the balance changes nothing and shows "Niet genoeg tegoed. Laad eerst op."; every role can sell;
- under "Tegoed opladen", with "Alleen de hoofdleiding en een assistent laden tegoed op.", the choices "+ € 5" and "+ € 10": a Top-up raises the balance and adds "Opgeladen door de hoofdleiding" or "Opgeladen door een assistent"; for the role "Leiding" they cannot be chosen, as a Top-up is made by a Supervisor;
- "Opnieuw beginnen" sets the demo back to its start.

### BR-006: Frequently Asked Questions

The page "Veelgestelde vragen" shows "Staat je vraag er niet bij? Schrijf ons via Contact onderaan de pagina." and these questions, of which one at a time is open:

| Question | Answer |
|----------|--------|
| Hebben de deelnemers een account nodig? | Nee. Alleen de leiding meldt zich aan; deelnemers hebben geen account. |
| Welke gegevens vragen jullie bij een aanvraag? | Alleen de naam van de activiteit, de geplande data, de locatie, de voorgestelde verantwoordelijke en een e-mailadres voor contact. |
| Wat gebeurt er met het tegoed dat overblijft? | De verantwoordelijke kiest of het resterende tegoed wordt terugbetaald of op de activiteit nog mag worden opgemaakt. |
| Wat gebeurt er met de persoonsgegevens na afloop? | Na afloop van een activiteit worden alle persoonsgegevens automatisch en onomkeerbaar verwijderd; alleen samengevatte cijfers die niet naar een persoon te herleiden zijn blijven over. |
| Kan ik met één account meerdere activiteiten volgen? | Ja. Je hebt één account voor alle activiteiten en rollen waarvoor je toegang kreeg. |
| Hoe neem ik contact op? | Via de link Contact onderaan elke pagina schrijf je ons een e-mail. |

### BR-007: Search Engines And Social Media

Every page of the public website tells search engines and social media what it is, before anyone reads it: its title and description below, its own address as the one to show, the image of Bar op Kamp as the preview when the page is shared, and the icon of Bar op Kamp. Its linked data names the page as part of the website "Bar op Kamp", published by Maarten Casteels as the same person his website casteels.dev describes. The linked data of "Veelgestelde vragen" also lists its questions with the answers of BR-006.

| Page | Title | Description |
|------|-------|-------------|
| Home | Bar op Kamp | Verkoop aan de bar zonder kassa of kleingeld. De leiding ziet altijd wat elke deelnemer nog heeft. |
| Hoe het werkt | Hoe het werkt | Van aanvraag tot afsluiten in vijf stappen: aanvragen, goedkeuring, voorbereiden, tijdens het kamp en afsluiten. |
| Voor de leiding | Voor de leiding | Minder tellen en rekenen, meer tijd voor het kamp. Alleen de leiding meldt zich aan; deelnemers hebben geen account. |
| Vragen | Veelgestelde vragen | Antwoorden op wat de leiding het vaakst vraagt: accounts, gegevens, tegoed en contact. |
| Privacy | Privacy | Welke persoonsgegevens Bar op Kamp verwerkt, waarom, wie ze ziet en hoe lang we ze bewaren. |
