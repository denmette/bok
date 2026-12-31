# Scenarios of docs/use_cases/UC-005-configure-activity-settings.md.
# Tags: @UC-XXX for the use case, @A1 ... for an alternative flow, @BR-XXX for a business rule of this
# use case, @NFR-XXX and @C-XXX for a requirement whose limit the scenario checks.
# The test Activities, Supervisors and the Member are in src/test/resources/db/migration/
# R__uc005_configure_activity_settings.sql: "Bosklassen 2027" is in Preparation, "Sneeuwkamp 2027" in Active,
# "Pinksterkamp 2026" in Completed; Sara Instellingen also assists in "Sneeuwkamp 2027". BR-002 and BR-004 apply to Bar Sessions and Sales, which no screen offers yet.
@UC-005
Feature: UC-005 Configure Activity Settings
  As a Supervisor, I set the general bar settings of an Activity before or during the Activity.

  @BR-003 @BR-005 @BR-007 @BR-008 @C-012
  Scenario: A Supervisor changes every setting of an Activity in Preparation and they are stored together
    Given "sara.instellingen@example.test" has signed in
    When the Supervisor opens the settings of the Selected Activity
    Then the settings screen "Instellingen van de activiteit" shows "Duur van een barsessie (minuten)" 90, "Meerdere stuks van een product per verkoop toestaan" off, "Na de activiteit" "Resterend tegoed terugbetalen" and "Tijdzone" "Europe/Brussels"
    And the End-of-Activity Policy offers "Resterend tegoed terugbetalen" and "Aanmoedigen om het tegoed op te maken"
    And the time zone can be changed
    When the Supervisor sets the Bar Session duration to 120 minutes, allows multiple units, chooses "Aanmoedigen om het tegoed op te maken" and the time zone "Europe/Amsterdam", and saves with "Opslaan"
    Then the Supervisor sees the confirmation "De instellingen zijn opgeslagen."
    And "Bosklassen 2027" has a Bar Session duration of 120 minutes, multiple units allowed, the End-of-Activity Policy "Encourage Spending" and the time zone "Europe/Amsterdam"

  @BR-001 @BR-005
  Scenario: A new Activity has a Bar Session duration of 90 minutes and the time zone Europe/Brussels
    Given the Platform Host "Paula Host" with email address "paula.host@example.test" is signed in
    When the Platform Host creates the Activity "Instellingenkamp 2027" at "Kampterrein De Heide" from 30 to 33 days from today
    Then the Activity "Instellingenkamp 2027" has a Bar Session duration of 90 minutes and the time zone "Europe/Brussels"

  @BR-005 @BR-006
  Scenario: In an Active Activity the settings change, but the time zone is shown without allowing a change
    Given "ada.assistent@example.test" has signed in
    When the Supervisor opens the settings of the Selected Activity
    Then the time zone "Europe/Brussels" is shown without allowing a change, with the message "De tijdzone kan alleen gewijzigd worden tijdens de voorbereiding."
    When the Supervisor sets the Bar Session duration to 45 minutes and saves with "Opslaan"
    Then the Supervisor sees the confirmation "De instellingen zijn opgeslagen."
    And "Sneeuwkamp 2027" has a Bar Session duration of 45 minutes, multiple units not allowed, the End-of-Activity Policy "Refund" and the time zone "Europe/Brussels"

  @A1 @BR-005 @BR-007
  Scenario: A changed time zone is refused when the Activity became Active, and nothing of the save is stored
    Given "sara.instellingen@example.test" has signed in
    And the Supervisor opens the settings of the Selected Activity
    And the Supervisor sets the Bar Session duration to 120 minutes and the time zone "Europe/Amsterdam"
    And "Bosklassen 2027" has become Active meanwhile
    When the Supervisor saves with "Opslaan"
    Then the Supervisor sees the refusal "De tijdzone kan alleen gewijzigd worden tijdens de voorbereiding."
    And "Bosklassen 2027" has a Bar Session duration of 90 minutes, multiple units not allowed, the End-of-Activity Policy "Refund" and the time zone "Europe/Brussels"

  @A2 @BR-007
  Scenario Outline: A Bar Session duration that is not a whole number of minutes greater than 0 is refused
    Given "sara.instellingen@example.test" has signed in
    And the Supervisor opens the settings of the Selected Activity
    When the Supervisor sets the Bar Session duration to "<duration>", allows multiple units and saves with "Opslaan"
    Then the duration is marked with "Geef een geheel aantal minuten groter dan 0 in."
    And "Bosklassen 2027" has a Bar Session duration of 90 minutes, multiple units not allowed, the End-of-Activity Policy "Refund" and the time zone "Europe/Brussels"

    Examples:
      | duration |
      | 0        |
      | -5       |
      |          |

  @BR-001
  Scenario: A Bar Session duration of 1 minute is the smallest one accepted
    Given "sara.instellingen@example.test" has signed in
    And the Supervisor opens the settings of the Selected Activity
    When the Supervisor sets the Bar Session duration to 1 minutes and saves with "Opslaan"
    Then the Supervisor sees the confirmation "De instellingen zijn opgeslagen."
    And "Bosklassen 2027" has a Bar Session duration of 1 minutes, multiple units not allowed, the End-of-Activity Policy "Refund" and the time zone "Europe/Brussels"

  @BR-001
  Scenario: A long Bar Session duration is accepted, because the product sets no maximum
    Given "sara.instellingen@example.test" has signed in
    And the Supervisor opens the settings of the Selected Activity
    When the Supervisor sets the Bar Session duration to 1440 minutes and saves with "Opslaan"
    Then the Supervisor sees the confirmation "De instellingen zijn opgeslagen."
    And "Bosklassen 2027" has a Bar Session duration of 1440 minutes, multiple units not allowed, the End-of-Activity Policy "Refund" and the time zone "Europe/Brussels"

  @A3 @BR-007
  Scenario: A time zone that is no IANA time zone name is refused
    Given "sara.instellingen@example.test" has signed in
    And the Supervisor opens the settings of the Selected Activity
    When the Supervisor sets the Bar Session duration to 120 minutes and the time zone "Europe/Gent", and saves with "Opslaan"
    Then the time zone is marked with "Geef een geldige tijdzone in, zoals Europe/Brussels."
    And "Bosklassen 2027" has a Bar Session duration of 90 minutes, multiple units not allowed, the End-of-Activity Policy "Refund" and the time zone "Europe/Brussels"

  @A4 @BR-006
  Scenario: The settings of a Completed Activity are shown without allowing a change
    Given "cor.compleet@example.test" has signed in
    When the Supervisor opens the settings of the Selected Activity
    Then the message "De activiteit is afgelopen; de instellingen kunnen niet meer gewijzigd worden." is shown on the settings
    And the settings "Duur van een barsessie (minuten)" 75, multiple units on, "Aanmoedigen om het tegoed op te maken" and "Europe/Brussels" are shown without allowing a change

  @A5 @BR-006 @BR-007
  Scenario: A save after the Activity ended is refused and the settings are shown without allowing a change
    Given "sara.instellingen@example.test" has signed in
    And the Supervisor opens the settings of the Selected Activity
    And the Supervisor sets the Bar Session duration to 120 minutes
    And "Bosklassen 2027" has become Completed meanwhile
    When the Supervisor saves with "Opslaan"
    Then the Supervisor sees the refusal "De activiteit is afgelopen; de instellingen kunnen niet meer gewijzigd worden."
    And the settings "Duur van een barsessie (minuten)" 90, multiple units off, "Resterend tegoed terugbetalen" and "Europe/Brussels" are shown without allowing a change
    And "Bosklassen 2027" has a Bar Session duration of 90 minutes, multiple units not allowed, the End-of-Activity Policy "Refund" and the time zone "Europe/Brussels"

  @A6 @BR-007 @NFR-015
  Scenario: A save after another Activity was selected in a second window is refused, and neither Activity changes
    Given "sara.instellingen@example.test" has signed in
    And the Supervisor opens the settings of the Selected Activity
    And the Supervisor sets the Bar Session duration to 120 minutes
    And in a second window of the same session the Staff User switches to "Sneeuwkamp 2027 (Assistent)"
    When the Supervisor saves with "Opslaan"
    Then the Supervisor sees the refusal "Er is intussen een andere activiteit gekozen; de instellingen zijn niet opgeslagen."
    And "Bosklassen 2027" has a Bar Session duration of 90 minutes, multiple units not allowed, the End-of-Activity Policy "Refund" and the time zone "Europe/Brussels"
    And "Sneeuwkamp 2027" has a Bar Session duration of 90 minutes, multiple units not allowed, the End-of-Activity Policy "Refund" and the time zone "Europe/Brussels"

  @NFR-015
  Scenario: A Supervisor of the Selected Activity finds the settings under "Leiding"
    Given "sara.instellingen@example.test" has signed in
    Then the menu offers "Instellingen van de activiteit" under "Leiding"

  @NFR-015
  Scenario: A Member of the Selected Activity does not reach the settings
    Given "mona.member@example.test" has signed in
    Then the menu does not offer "Instellingen van de activiteit"
    When the Staff User opens the settings by their address
    Then the settings of the Selected Activity are not shown
