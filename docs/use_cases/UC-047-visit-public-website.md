# Use Case: Visit Public Website

## Overview

**Use Case ID:** UC-047  
**Use Case Name:** Visit Public Website  
**Primary Actor:** Requester, Staff User  
**Goal:** Learn what the platform does for the Supervisors and Members of an Activity and go on to request an Activity, to sign in or to read the Privacy Information.  
**Trigger:** A person wants to know what the platform offers before requesting an Activity or signing in.  
**Status:** Approved  

**Requirements:** [FR-122, FR-123, FR-001, C-012, NFR-007](../requirements.md)

## Preconditions

_None — the public website is open to everyone, without a User Account._

## Main Success Scenario

1. Requester opens the home page of the public website.
2. System shows the home page in Dutch: the line and sub-line, how it works in three steps, what the platform offers the Supervisors and Members, the privacy promise and the frequently asked questions (BR-001), with the choices "Activiteit aanvragen" and "Aanmelden" (BR-002).
3. Requester chooses "Activiteit aanvragen".
4. System shows the public form of the Activity Registration Request (UC-001).

## Alternative Flows

### A1: Sign In

**Trigger:** A Staff User chooses "Aanmelden" instead (step 3)  
**Flow:**

1. System shows the sign-in of the operational application (UC-011).
2. Use case ends.

### A2: Read The Privacy Information

**Trigger:** The person chooses the link of the privacy promise instead (step 3)  
**Flow:**

1. System shows the Privacy Information (UC-036).
2. Use case ends.

## Postconditions

### Success Postconditions

- The person has seen what the platform offers and reached the form, the sign-in or the Privacy Information they chose.

### Failure Postconditions

_None — the use case changes no data._

## Business Rules

### BR-001: Content

The home page addresses the Supervisors and Members of an Activity and never mentions families or parents. It shows, in Dutch (C-012):

- the line "Jij draait het kamp, wij de bar" with the sub-line "Verkoop aan de bar zonder kassa of kleingeld. De leiding ziet altijd wat elke deelnemer nog heeft.";
- under "Zo werkt het", three steps: "Vraag je activiteit aan" with "Vul het formulier in met de naam, de data en de locatie van je activiteit. We vragen geen gegevens over deelnemers."; "Wij keuren goed" with "De Platform Host bekijkt je aanvraag en antwoordt per e-mail. Na goedkeuring krijgt de verantwoordelijke toegang."; and "Draai je bar zonder cash" with "De leiding registreert het geld dat binnenkomt als tegoed per deelnemer en verkoopt aan de bar zonder kleingeld.";
- under "Voor de leiding": "Snel verkopen: deelnemer zoeken, product kiezen, bevestigen.", "Altijd zicht op het tegoed van elke deelnemer." and "Een duidelijk overzicht bij het afsluiten van de activiteit.";
- under "Privacy": "Bij een aanvraag vragen we geen gegevens over deelnemers. Na afloop van een activiteit worden alle persoonsgegevens automatisch en onomkeerbaar verwijderd; alleen samengevatte cijfers die niet naar een persoon te herleiden zijn blijven over.", with the link "Lees hoe we met gegevens omgaan";
- under "Veelgestelde vragen": "Hebben de deelnemers een account nodig?" with "Nee. Alleen de leiding meldt zich aan; deelnemers hebben geen account."; "Welke gegevens vragen jullie bij een aanvraag?" with "Alleen de naam van de activiteit, de geplande data, de locatie, de voorgestelde verantwoordelijke en een e-mailadres voor contact."; and "Wat gebeurt er met het tegoed dat overblijft?" with "De verantwoordelijke kiest of het resterende tegoed wordt terugbetaald of op de activiteit nog mag worden opgemaakt.";
- in the footer, the links "Privacy" and "Contact"; "Contact" writes an email to the contact address of the platform from the server settings (FR-123).

### BR-002: Choices

"Activiteit aanvragen" is the main choice of the page; "Aanmelden" leads to the sign-in and asks no User Account to view the page. The home page asks for no data at all.
