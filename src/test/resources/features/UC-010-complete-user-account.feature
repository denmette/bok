# Scenarios of docs/use_cases/UC-010-complete-user-account.md.
# Tags: @UC-XXX for the use case, @A1 ... for an alternative flow, @BR-XXX for a business rule of this
# use case, @NFR-XXX and @C-XXX for a requirement whose limit the scenario checks.
# The invited User Accounts, their Invitations and Pending Assignments are in
# src/test/resources/db/migration/R__uc010_complete_user_account.sql; the steps read the secret of the Second Factor
# from the screen and compute its code. The Passkey device is the test device of TestBrowser, which answers the
# WebAuthn ceremony as a browser does.
# The Identity Provider is UC-050 (OQ-219). The Invitation of a Platform Bootstrap
# is UC-000 A7 and A8 (OQ-221).
@UC-010
Feature: UC-010 Complete User Account
  As a Staff User, I turn my Invitation into an active User Account with a sign-in method and get the access it grants.

  @A2 @BR-003 @BR-004 @NFR-012 @NFR-021 @C-024
  Scenario: A Staff User completes the User Account with a password and a Second Factor and gets the role of the Pending Assignment
    Given "ivo.uitgenodigd@example.test" has a valid Invitation
    And "ivo.uitgenodigd@example.test" has a Pending Assignment as "Member" in "Meikamp 2027"
    When the Staff User opens the link of the Invitation of "ivo.uitgenodigd@example.test"
    Then the name "Ivo Uitgenodigd" and the email address "ivo.uitgenodigd@example.test" are shown
    When the Staff User chooses the password "Kampvuur-2027!"
    And the Staff User sets up the Second Factor with the verification code of the secret shown
    Then 10 Recovery Codes of 10 letters and digits are shown with the text "Bewaar deze herstelcodes op een veilige plek. Ben je je authenticator-app kwijt, dan meld je je aan met je wachtwoord en een van deze codes. Elke code werkt één keer."
    And the Recovery Codes are offered with the choices "Kopiëren", "Downloaden" and "Ik heb mijn herstelcodes bewaard"
    And "ivo.uitgenodigd@example.test" has 10 unused Recovery Codes, the ones shown, stored only as a one-way hash
    And no dashboard is shown
    When the Staff User chooses "Ik heb mijn herstelcodes bewaard"
    Then the Recovery Codes are no longer shown
    And the dashboard of "Meikamp 2027" is shown
    And the confirmation "Tweestapsverificatie is ingeschakeld. Voortaan vragen we je bij het aanmelden naast je wachtwoord ook om een verificatiecode." is not shown
    And no reminder is shown
    And the screen shows no message about two-step verification
    And the User Account of "ivo.uitgenodigd@example.test" is active, with the moment its Invitation was completed
    And the Invitation of "ivo.uitgenodigd@example.test" is used
    And the password of "ivo.uitgenodigd@example.test" is stored only as an Argon2id hash with at least 19456 KiB memory, 2 iterations and 1 lane
    And the Second Factor of "ivo.uitgenodigd@example.test" is stored encrypted, never as it was shown
    And "ivo.uitgenodigd@example.test" holds the role "Member" in "Meikamp 2027"
    And no Pending Assignment remains for "ivo.uitgenodigd@example.test"
    And the Security Audit Log records the sign-in of "ivo.uitgenodigd@example.test"
    And the Security Audit Log records that "ivo.uitgenodigd@example.test" set up a Second Factor
    And the Security Audit Log records the role change of "ivo.uitgenodigd@example.test" to "Member" in "Meikamp 2027"
    And the moment of the last sign-in of "ivo.uitgenodigd@example.test" is set
    And this browser is known to "ivo.uitgenodigd@example.test"

  @BR-003 @BR-004 @NFR-021
  Scenario: A Staff User completes the User Account with a Passkey and gets the role of the Pending Assignment
    Given "ivo.uitgenodigd@example.test" has a valid Invitation
    And "ivo.uitgenodigd@example.test" has a Pending Assignment as "Member" in "Meikamp 2027"
    When the Staff User opens the link of the Invitation of "ivo.uitgenodigd@example.test"
    And the Staff User registers a Passkey on the device
    Then the dashboard of "Meikamp 2027" is shown
    And no reminder is shown
    And the Passkey of "ivo.uitgenodigd@example.test" is named "Firefox op macOS" and was last used at the completion
    And the screen shows no message about two-step verification
    And the User Account of "ivo.uitgenodigd@example.test" is active, with the moment its Invitation was completed
    And the Invitation of "ivo.uitgenodigd@example.test" is used
    And the only sign-in method of "ivo.uitgenodigd@example.test" is the Passkey registered on the device
    And the User Account of "ivo.uitgenodigd@example.test" keeps the random user handle the device knows it by
    And "ivo.uitgenodigd@example.test" holds the role "Member" in "Meikamp 2027"
    And "ivo.uitgenodigd@example.test" holds no role in "Lentekamp 2027"
    And "ivo.uitgenodigd@example.test" holds no role in "Junikamp 2027"
    And the platform functions are not offered
    And no Pending Assignment remains for "ivo.uitgenodigd@example.test"
    And the Security Audit Log records the sign-in of "ivo.uitgenodigd@example.test"
    And the Security Audit Log records the role change of "ivo.uitgenodigd@example.test" to "Member" in "Meikamp 2027"
    And no Second Factor Set Up is recorded for "ivo.uitgenodigd@example.test"
    And the moment of the last sign-in of "ivo.uitgenodigd@example.test" is set
    And this browser is known to "ivo.uitgenodigd@example.test"

  @C-012
  Scenario: The new Passkey is suggested the browser and operating system as its name, which the Staff User changes
    Given "ivo.uitgenodigd@example.test" has a valid Invitation
    When the Staff User opens the link of the Invitation of "ivo.uitgenodigd@example.test"
    And the device registers a Passkey
    Then the Passkey is suggested the name "Firefox op macOS"
    And "ivo.uitgenodigd@example.test" has no sign-in method
    When the Staff User names the Passkey "  Laptop van Ivo  "
    Then the dashboard of "Meikamp 2027" is shown
    And the Passkey of "ivo.uitgenodigd@example.test" is named "Laptop van Ivo" and was last used at the completion

  @BR-004 @C-012
  Scenario Outline: An invalid name of the Passkey is marked, and the Passkey stays aside until the name is corrected
    Given "ivo.uitgenodigd@example.test" has a valid Invitation
    When the Staff User opens the link of the Invitation of "ivo.uitgenodigd@example.test"
    And the device registers a Passkey
    And the Staff User names the Passkey <name>
    Then the name of the Passkey is marked with the message "<message>"
    And "ivo.uitgenodigd@example.test" has no sign-in method
    And the Invitation of "ivo.uitgenodigd@example.test" is still unused
    When the Staff User names the Passkey "Laptop van Ivo"
    Then the dashboard of "Meikamp 2027" is shown
    And the Passkey of "ivo.uitgenodigd@example.test" is named "Laptop van Ivo" and was last used at the completion

    Examples:
      | name                       | message                       |
      | "   "                      | Geef de passkey een naam      |
      | with 51 characters         | De naam is maximaal 50 tekens |

  @BR-004
  Scenario: A name of the Passkey of 50 characters is accepted
    Given "ivo.uitgenodigd@example.test" has a valid Invitation
    When the Staff User opens the link of the Invitation of "ivo.uitgenodigd@example.test"
    And the device registers a Passkey
    And the Staff User names the Passkey with 50 characters
    Then the dashboard of "Meikamp 2027" is shown
    And the Passkey of "ivo.uitgenodigd@example.test" has a name of 50 characters

  @A2 @C-012
  Scenario: The code field of the setup is marked for one-time codes, so that a password manager fills no email address there
    Given "ivo.uitgenodigd@example.test" has a valid Invitation
    When the Staff User opens the link of the Invitation of "ivo.uitgenodigd@example.test"
    And the Staff User chooses the password "Kampvuur-2027!"
    Then a password manager is offered the verification code as a one-time code, with "ivo.uitgenodigd@example.test" as the hidden username

  @A4 @BR-004 @C-012
  Scenario: A Passkey registration the Staff User does not complete stores nothing, and the sign-in methods are offered again
    Given "iris.uitgenodigd@example.test" has a valid Invitation
    And password sign-in for "iris.uitgenodigd@example.test" has failed 2 times
    When the Staff User opens the link of the Invitation of "iris.uitgenodigd@example.test"
    And the Staff User does not complete the registration of the Passkey on the device
    Then the Invitation shows the message "Aanmelden is niet voltooid. Kies een manier om aan te melden.", and the sign-in methods are offered again
    And the name "Iris Uitgenodigd" and the email address "iris.uitgenodigd@example.test" are shown
    And no dashboard is shown
    And "iris.uitgenodigd@example.test" has no sign-in method
    And no user handle for a Passkey is stored for "iris.uitgenodigd@example.test"
    And the User Account of "iris.uitgenodigd@example.test" is still in status "Invited"
    And the Invitation of "iris.uitgenodigd@example.test" is still unused
    And 2 failed password sign-ins count for "iris.uitgenodigd@example.test"

  @A2 @BR-002
  Scenario: "Later" completes the User Account without a Second Factor, and the screen tells that two-step verification is not enabled
    Given "iris.uitgenodigd@example.test" has a valid Invitation
    And password sign-in for "iris.uitgenodigd@example.test" has failed 2 times
    When the Staff User opens the link of the Invitation of "iris.uitgenodigd@example.test"
    And the Staff User chooses the password "Kampvuur-2027!"
    Then the setup of a Second Factor is offered, with the choice "Later"
    When the Staff User chooses "Later" instead of setting up the Second Factor
    Then the Staff User is signed in and sees the message "Er is je nog geen activiteit toegewezen."
    And no reminder is shown
    And the screen shows the message "Je hebt tweestapsverificatie nog niet ingeschakeld." with the choice "Nu instellen"
    And the password of "iris.uitgenodigd@example.test" is stored only as an Argon2id hash with at least 19456 KiB memory, 2 iterations and 1 lane
    And the password sign-in method of "iris.uitgenodigd@example.test" has no Second Factor
    And no Second Factor Set Up is recorded for "iris.uitgenodigd@example.test"
    And the User Account of "iris.uitgenodigd@example.test" is active, with the moment its Invitation was completed
    And 0 failed password sign-ins count for "iris.uitgenodigd@example.test"

  @A2
  Scenario Outline: A password of fewer than 12 characters is refused, one of 12 is accepted
    Given "iris.uitgenodigd@example.test" has a valid Invitation
    When the Staff User opens the link of the Invitation of "iris.uitgenodigd@example.test"
    And the Staff User chooses the password "<password>"
    Then <outcome>

    Examples:
      | password     | outcome                                                                     |
      | Kampvuur-27  | the password is marked with the message "Het wachtwoord is minimaal 12 tekens." |
      | Kampvuur-272 | the setup of a Second Factor is offered, with the choice "Later"            |

  @A2
  Scenario: The password shows the hint of the password rule
    Given "iris.uitgenodigd@example.test" has a valid Invitation
    When the Staff User opens the link of the Invitation of "iris.uitgenodigd@example.test"
    Then the password shows the hint "Minstens 12 tekens."

  @A2 @NFR-026
  Scenario: A password known from a data leak is refused
    Given "iris.uitgenodigd@example.test" has a valid Invitation
    And the password "Kampvuur-Lek-2027" is known from a data leak
    When the Staff User opens the link of the Invitation of "iris.uitgenodigd@example.test"
    And the Staff User chooses the password "Kampvuur-Lek-2027"
    Then the password is marked with the message "Dit wachtwoord komt voor in een gekend datalek. Kies een ander wachtwoord."
    And "iris.uitgenodigd@example.test" has no sign-in method

  @A2 @NFR-026
  Scenario: Without an answer of the Leaked Password Service the password is accepted and the skip is logged
    Given "iris.uitgenodigd@example.test" has a valid Invitation
    And the Leaked Password Service does not answer within 2 seconds
    When the Staff User opens the link of the Invitation of "iris.uitgenodigd@example.test"
    And the Staff User chooses the password "Kampvuur-2027!"
    Then the setup of a Second Factor is offered, with the choice "Later"
    And the skipped check at the Leaked Password Service is written to the application log, without the password "Kampvuur-2027!"

  @A2
  Scenario: A wrong verification code is marked, the same secret stays, and nothing is stored
    Given "iris.uitgenodigd@example.test" has a valid Invitation
    When the Staff User opens the link of the Invitation of "iris.uitgenodigd@example.test"
    And the Staff User chooses the password "Kampvuur-2027!"
    And the Staff User enters a wrong verification code in the setup of the Second Factor
    Then the verification code in the setup is marked with the message "De verificatiecode is ongeldig. Probeer het opnieuw."
    And the same secret is still shown in the setup
    And "iris.uitgenodigd@example.test" has no sign-in method
    And the User Account of "iris.uitgenodigd@example.test" is still in status "Invited"

  @BR-003
  Scenario: A Pending Assignment as Primary Supervisor replaces the current Primary Supervisor with the access chosen at the appointment
    Given "paula.primair@example.test" has a valid Invitation
    And "paula.primair@example.test" has a Pending Assignment as "Primary Supervisor" in "Lentekamp 2027"
    And "otto.oud@example.test" holds the role "Primary Supervisor" in "Lentekamp 2027"
    When "paula.primair@example.test" completes the User Account with the password "Kampvuur-2027!" and "Later"
    Then the dashboard of "Lentekamp 2027" is shown
    And "paula.primair@example.test" holds the role "Primary Supervisor" in "Lentekamp 2027"
    And "otto.oud@example.test" holds the role "Member" in "Lentekamp 2027"
    And the Security Audit Log records the role change of "paula.primair@example.test" to "Primary Supervisor" in "Lentekamp 2027"
    And the Security Audit Log records the role change of "otto.oud@example.test" to "Member" in "Lentekamp 2027"

  @BR-003 @NFR-021
  Scenario: A replaced Primary Supervisor who does not keep the role Member loses access to the Activity
    Given "fien.uitgenodigd@example.test" has a valid Invitation
    And "fien.uitgenodigd@example.test" has a Pending Assignment as "Primary Supervisor" in "Oogstkamp 2027"
    And "frans.vroeger@example.test" holds the role "Primary Supervisor" in "Oogstkamp 2027"
    When "fien.uitgenodigd@example.test" completes the User Account with the password "Kampvuur-2027!" and "Later"
    Then the dashboard of "Oogstkamp 2027" is shown
    And "fien.uitgenodigd@example.test" holds the role "Primary Supervisor" in "Oogstkamp 2027"
    And "frans.vroeger@example.test" holds no role in "Oogstkamp 2027"
    And no Pending Assignment remains for "fien.uitgenodigd@example.test"
    And the Security Audit Log records the role change of "fien.uitgenodigd@example.test" to "Primary Supervisor" in "Oogstkamp 2027"
    And the Security Audit Log records that the access of "frans.vroeger@example.test" to "Oogstkamp 2027" was removed

  @BR-003
  Scenario: Claiming the Primary Supervisor appointment closes the notification that the Activity has no Primary Supervisor
    Given "greet.uitgenodigd@example.test" has a valid Invitation
    And "greet.uitgenodigd@example.test" has a Pending Assignment as "Primary Supervisor" in "Najaarskamp 2027"
    When "greet.uitgenodigd@example.test" completes the User Account with the password "Kampvuur-2027!" and "Later"
    Then the dashboard of "Najaarskamp 2027" is shown
    And "greet.uitgenodigd@example.test" holds the role "Primary Supervisor" in "Najaarskamp 2027"
    And the notification that "Najaarskamp 2027" has no Primary Supervisor is closed as "Completed Elsewhere"

  @BR-003
  Scenario: With several Activities from Pending Assignments, the Staff User is asked to choose one
    Given "wout.uitgenodigd@example.test" has a valid Invitation
    When "wout.uitgenodigd@example.test" completes the User Account with the password "Kampvuur-2027!" and "Later"
    Then the Staff User is asked to choose one of "Meikamp 2027" and "Junikamp 2027"
    And "wout.uitgenodigd@example.test" holds the role "Member" in "Meikamp 2027"
    And "wout.uitgenodigd@example.test" holds the role "Member" in "Junikamp 2027"

  @A3 @BR-001 @C-012
  Scenario: An Invitation whose expiry moment has passed is refused
    Given the Invitation of "evi.verlopen@example.test" reached its expiry moment
    When the Staff User opens the link of the Invitation of "evi.verlopen@example.test"
    Then the Invitation is refused with the message "Deze uitnodiging is niet meer geldig. Vraag wie je uitnodigde om je een nieuwe uitnodiging te sturen."
    And no name or email address is shown
    And the User Account of "evi.verlopen@example.test" is still in status "Invited"

  @A3 @BR-001
  Scenario Outline: An Invitation is valid only before its expiry moment
    Given "iris.uitgenodigd@example.test" has a valid Invitation
    And the expiry moment of the Invitation of "iris.uitgenodigd@example.test" is <moment>
    When the Staff User opens the link of the Invitation of "iris.uitgenodigd@example.test"
    Then <outcome>

    Examples:
      | moment               | outcome                                                                                                                                                  |
      | one minute from now  | the name "Iris Uitgenodigd" and the email address "iris.uitgenodigd@example.test" are shown                                                              |
      | reached just now     | the Invitation is refused with the message "Deze uitnodiging is niet meer geldig. Vraag wie je uitnodigde om je een nieuwe uitnodiging te sturen." |

  @A3 @BR-001
  Scenario: A used Invitation cannot be used again
    Given the Invitation of "uma.gebruikt@example.test" was used before
    When the Staff User opens the link of the Invitation of "uma.gebruikt@example.test"
    Then the Invitation is refused with the message "Deze uitnodiging is niet meer geldig. Vraag wie je uitnodigde om je een nieuwe uitnodiging te sturen."
    And no name or email address is shown

  @A3 @BR-001
  Scenario: A newer Invitation makes the link of the earlier one invalid
    Given "vera.vervangen@example.test" was sent a newer Invitation
    When the Staff User opens the link of the earlier Invitation of "vera.vervangen@example.test"
    Then the Invitation is refused with the message "Deze uitnodiging is niet meer geldig. Vraag wie je uitnodigde om je een nieuwe uitnodiging te sturen."
    When the Staff User opens the link of the newer Invitation of "vera.vervangen@example.test"
    Then the name "Vera Vervangen" and the email address "vera.vervangen@example.test" are shown

  @A3 @BR-001 @BR-004
  Scenario: An Invitation replaced while the Staff User completes it stores nothing
    Given "nora.nogmaals@example.test" has a valid Invitation
    And "nora.nogmaals@example.test" has a Pending Assignment as "Member" in "Meikamp 2027"
    When the Staff User opens the link of the Invitation of "nora.nogmaals@example.test"
    And the Staff User chooses the password "Kampvuur-2027!"
    And a newer Invitation is sent to "nora.nogmaals@example.test" meanwhile
    And the Staff User sets up the Second Factor with the verification code of the secret shown
    Then the Invitation is refused with the message "Deze uitnodiging is niet meer geldig. Vraag wie je uitnodigde om je een nieuwe uitnodiging te sturen."
    And no dashboard is shown
    And "nora.nogmaals@example.test" has no sign-in method
    And the User Account of "nora.nogmaals@example.test" is still in status "Invited"
    And the earlier Invitation of "nora.nogmaals@example.test" is still unused
    And nothing is recorded in the Security Audit Log for "nora.nogmaals@example.test"
    And "nora.nogmaals@example.test" holds no role in "Meikamp 2027"
    And "nora.nogmaals@example.test" still has a Pending Assignment as "Member" in "Meikamp 2027"

  @A3 @BR-001 @BR-004
  Scenario: An Invitation replaced while the Staff User registers a Passkey stores no Passkey
    Given "nora.nogmaals@example.test" has a valid Invitation
    And "nora.nogmaals@example.test" has a Pending Assignment as "Member" in "Meikamp 2027"
    When the Staff User opens the link of the Invitation of "nora.nogmaals@example.test"
    And a newer Invitation is sent to "nora.nogmaals@example.test" while the Staff User registers a Passkey on the device
    Then the Invitation is refused with the message "Deze uitnodiging is niet meer geldig. Vraag wie je uitnodigde om je een nieuwe uitnodiging te sturen."
    And no dashboard is shown
    And "nora.nogmaals@example.test" has no sign-in method
    And no user handle for a Passkey is stored for "nora.nogmaals@example.test"
    And the User Account of "nora.nogmaals@example.test" is still in status "Invited"
    And the earlier Invitation of "nora.nogmaals@example.test" is still unused
    And nothing is recorded in the Security Audit Log for "nora.nogmaals@example.test"
    And "nora.nogmaals@example.test" holds no role in "Meikamp 2027"
    And "nora.nogmaals@example.test" still has a Pending Assignment as "Member" in "Meikamp 2027"

  @A5 @C-012
  Scenario: The Invitation of a disabled User Account is refused
    Given the User Account of "dirk.uitgeschakeld@example.test" is disabled
    When the Staff User opens the link of the Invitation of "dirk.uitgeschakeld@example.test"
    Then the Invitation is refused with the message "Dit account is uitgeschakeld. Een Platform Host beslist of het account hersteld wordt."
    And no name or email address is shown
    And the User Account of "dirk.uitgeschakeld@example.test" is still in status "Disabled"
    And the Invitation of "dirk.uitgeschakeld@example.test" is still unused

  @A6
  Scenario: A link that matches no Invitation shows no name or email address
    When the Staff User opens an Invitation link that matches no Invitation
    Then the Invitation is refused with the message "Deze uitnodiging is niet meer geldig. Vraag wie je uitnodigde om je een nieuwe uitnodiging te sturen."
    And no name or email address is shown

  @A2 @BR-002
  Scenario: A User Account granted the Platform Host role while invited is not offered "Later" for a password
    Given "helga.host@example.test" has a valid Invitation
    When the Staff User opens the link of the Invitation of "helga.host@example.test"
    And the Staff User chooses the password "Kampvuur-2027!"
    Then the setup of a Second Factor is offered, without the choice "Later"
    And "helga.host@example.test" has no sign-in method
    And the User Account of "helga.host@example.test" is still in status "Invited"

  @A2 @BR-002 @NFR-013 @NFR-021
  Scenario: The Platform Host role granted while invited takes effect on completion, with the open Platform-Level Notifications
    Given "helga.host@example.test" has a valid Invitation
    And an open Platform-Level Notification and a handled one exist
    When the Staff User opens the link of the Invitation of "helga.host@example.test"
    And the Staff User chooses the password "Kampvuur-2027!"
    And the Staff User sets up the Second Factor with the verification code of the secret shown
    And the Staff User chooses "Ik heb mijn herstelcodes bewaard"
    Then the Staff User is signed in and sees the message "Er is je nog geen activiteit toegewezen."
    And the platform functions are offered
    And the User Account of "helga.host@example.test" is active, with the moment its Invitation was completed
    And the Second Factor of "helga.host@example.test" is stored encrypted, never as it was shown
    And the Security Audit Log records the Role Change of "helga.host@example.test" to Platform Host
    And "helga.host@example.test" has a copy of every open Platform-Level Notification
    And "helga.host@example.test" has no copy of a handled Platform-Level Notification
