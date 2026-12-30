# Scenarios of docs/use_cases/UC-048-manage-own-user-account.md.
# Tags: @UC-XXX for the use case, @A1 ... for an alternative flow, @BR-XXX for a business rule of this
# use case, @NFR-XXX and @C-XXX for a requirement whose limit the scenario checks.
# The Staff Users, their password, Second Factor and Passkeys are in
# src/test/resources/db/migration/R__uc048_manage_own_user_account.sql. A6 and A7 moved to UC-050 and add nothing
# here. Texts the specification leaves to the implementation (OQ-189: the confirmations of the changes other than
# A14 and A15, the reasons of A12, the email texts) are checked by what they must hold, not word for word.
@UC-048
Feature: UC-048 Manage Own User Account
  As a Staff User, I keep my name, email address and sign-in methods up to date, without ever locking myself out.

  Scenario: Every signed-in Staff User finds "Mijn account" in the navigation
    Given "olaf.open@example.test" has signed in with a password without a Second Factor
    When the Staff User chooses "Later" on the reminder
    Then the navigation offers "Mijn account"

  Scenario: Someone who is not signed in does not reach "Mijn account"
    When a visitor who is not signed in opens "Mijn account"
    Then the sign-in is offered

  @BR-006 @C-012
  Scenario: The account shows the name, the email address and the sign-in methods
    Given "mara.mijn@example.test" has signed in
    When the Staff User chooses "Mijn account" in the navigation
    Then the account shows the name "Mara Mijn" and the email address "mara.mijn@example.test"
    And the account shows the password with a Second Factor
    And the account shows the Passkey "MacBook van Mara" added on "5 maart 2026"
    And the account shows the Passkey "MacBook van Mara" last used on "8 maart 2026"
    And the account shows the message "Nog 7 ongebruikte herstelcodes." with the choice "Nieuwe herstelcodes maken"
    And the account gives no advice for the only Platform Host

  @NFR-012 @NFR-021 @BR-003 @NFR-009 @BR-006 @C-012
  Scenario: The Staff User changes the password
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User changes the password with the right current password and code to "Nieuw-Kampvuur-2028!" twice
    Then the account is shown again with a confirmation
    And the password of "mara.mijn@example.test" is "Nieuw-Kampvuur-2028!", stored only as an Argon2id hash
    And the Security Audit Log records the event "Password Changed" of "mara.mijn@example.test"
    And a change notification is sent to "mara.mijn@example.test" that names the change "wachtwoord", the moment, the device "Firefox op macOS" and "Was jij dit niet? Neem dan contact op met een Platform Host."

  @A1
  Scenario: A wrong current password changes nothing
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User changes the password with a wrong current password to "Nieuw-Kampvuur-2028!" twice
    Then the current password is marked with a message
    And the password of "mara.mijn@example.test" is still "Kampvuur-2027!"
    And the Security Audit Log records no event "Password Changed" of "mara.mijn@example.test"
    And no change notification is sent

  @A1 @NFR-021
  Scenario: A wrong current password counts toward the block of password sign-in and is recorded
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User changes the password with a wrong current password to "Nieuw-Kampvuur-2028!" twice
    Then the current password is marked with a message
    And 1 failed password sign-in counts for "mara.mijn@example.test"
    And the Security Audit Log records a Failed Sign-in for "mara.mijn@example.test"

  @A1
  Scenario: A wrong verification code counts toward the block of password sign-in
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User changes the password with the right current password and a wrong code to "Nieuw-Kampvuur-2028!" twice
    Then 1 failed password sign-in counts for "mara.mijn@example.test"
    And the Security Audit Log records a Failed Sign-in for "mara.mijn@example.test"

  @A1
  Scenario: The fifth wrong current password within 15 minutes blocks password sign-in of the email address
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    And password sign-in for "mara.mijn@example.test" has failed 4 times from another browser
    When the Staff User changes the password with a wrong current password to "Nieuw-Kampvuur-2028!" twice
    Then password sign-in for "mara.mijn@example.test" is blocked for 15 minutes
    And the password of "mara.mijn@example.test" is still "Kampvuur-2027!"

  @A1
  Scenario: During a block of password sign-in nothing is checked, also with the right current password
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    And password sign-in for "mara.mijn@example.test" becomes blocked from another browser
    When the Staff User changes the password with the right current password and code to "Nieuw-Kampvuur-2028!" twice
    Then the current password is marked with the message "Te veel mislukte pogingen. Probeer opnieuw over 15 minuten."
    And the password of "mara.mijn@example.test" is still "Kampvuur-2027!"
    And the Security Audit Log records no event "Password Changed" of "mara.mijn@example.test"
    And no change notification is sent

  @A1
  Scenario: A wrong verification code changes nothing
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User changes the password with the right current password and a wrong code to "Nieuw-Kampvuur-2028!" twice
    Then the verification code is marked with "De verificatiecode is ongeldig. Probeer het opnieuw."
    And the password of "mara.mijn@example.test" is still "Kampvuur-2027!"
    And no change notification is sent

  @A2 @BR-004
  Scenario Outline: A new password that is refused changes nothing
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User changes the password with the right current password and code to "<new>" and "<repeated>"
    Then the new password is marked with a message
    And the password of "mara.mijn@example.test" is still "Kampvuur-2027!"
    And no change notification is sent

    Examples:
      | reason                       | new                  | repeated             |
      | the two entries differ       | Nieuw-Kampvuur-2028! | Nieuw-Kampvuur-2029! |
      | 11 characters                | Kampvuur-27         | Kampvuur-27         |
      | the same as the current one  | Kampvuur-2027!       | Kampvuur-2027!       |

  @A2 @BR-004
  Scenario: A new password that is too short is marked as in UC-010
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User changes the password with the right current password and code to "Kampvuur-27" and "Kampvuur-27"
    Then the new password is marked with "Het wachtwoord is minimaal 12 tekens."

  @BR-004
  Scenario: The new password shows the hint of the password rule
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses "Wachtwoord wijzigen" on the screen
    Then the new password shows the hint "Minstens 12 tekens."

  @A2 @BR-004 @NFR-026
  Scenario: A new password known from a data leak is refused
    Given "mara.mijn@example.test" has signed in
    And the password "Kampvuur-Lek-2028" is known from a data leak
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User changes the password with the right current password and code to "Kampvuur-Lek-2028" twice
    Then the new password is marked with "Dit wachtwoord komt voor in een gekend datalek. Kies een ander wachtwoord."
    And the password of "mara.mijn@example.test" is still "Kampvuur-2027!"
    And no change notification is sent

  @BR-004 @NFR-026
  Scenario: Without an answer of the Leaked Password Service the new password is accepted and the skip is logged
    Given "mara.mijn@example.test" has signed in
    And the Leaked Password Service does not answer within 2 seconds
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User changes the password with the right current password and code to "Kampvuur2028" twice
    Then the password of "mara.mijn@example.test" is "Kampvuur2028", stored only as an Argon2id hash
    And the skipped check at the Leaked Password Service is written to the application log, without the password "Kampvuur2028"

  @BR-004
  Scenario: A new password of 12 characters is accepted
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User changes the password with the right current password and code to "Kampvuur2028" twice
    Then the password of "mara.mijn@example.test" is "Kampvuur2028", stored only as an Argon2id hash

  @BR-003
  Scenario: A change notification the Email Service does not accept leaves the change
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    And the Email Service does not accept emails
    When the Staff User changes the password with the right current password and code to "Nieuw-Kampvuur-2028!" twice
    Then the password of "mara.mijn@example.test" is "Nieuw-Kampvuur-2028!", stored only as an Argon2id hash
    And the Security Audit Log records the event "Password Changed" of "mara.mijn@example.test"

  @A3 @BR-003 @NFR-021 @C-024
  Scenario: The Staff User replaces the Second Factor
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses to replace the Second Factor
    Then the setup offers the choice "Annuleren" and not the choice "Later"
    When the Staff User enters the code of the new secret shown
    Then 10 Recovery Codes of 10 letters and digits are shown with the text "Bewaar deze herstelcodes op een veilige plek. Ben je je authenticator-app kwijt, dan meld je je aan met je wachtwoord en een van deze codes. Elke code werkt één keer."
    And "mara.mijn@example.test" has 10 unused Recovery Codes, the ones shown, stored only as a one-way hash
    And no code of the earlier set of "mara.mijn@example.test" is kept
    When the Staff User chooses "Ik heb mijn herstelcodes bewaard"
    Then the account is shown again with a confirmation
    And the Second Factor of "mara.mijn@example.test" is the new secret, stored encrypted
    And the Security Audit Log records the event "Second Factor Set Up" of "mara.mijn@example.test"
    And a change notification is sent to "mara.mijn@example.test" that names the change "tweestapsverificatie", the moment, the device "Firefox op macOS" and "Was jij dit niet? Neem dan contact op met een Platform Host."

  @A3
  Scenario: A wrong code keeps the old Second Factor and the same secret
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses to replace the Second Factor
    And the Staff User enters a wrong code for the new secret shown
    Then the verification code is marked with "De verificatiecode is ongeldig. Probeer het opnieuw."
    And the same new secret is still shown
    And the Second Factor of "mara.mijn@example.test" is still the old one
    And "mara.mijn@example.test" has 7 unused Recovery Codes

  @A3
  Scenario: "Annuleren" keeps the old Second Factor
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses to replace the Second Factor
    And the Staff User chooses "Annuleren" on the screen
    Then the account shows the password with a Second Factor
    And the Second Factor of "mara.mijn@example.test" is still the old one
    And the Security Audit Log records no event "Second Factor Set Up" of "mara.mijn@example.test"
    And no change notification is sent

  @A4 @BR-003 @NFR-021
  Scenario: The Staff User removes the Second Factor, and the next password sign-in reminds them
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses to remove the Second Factor
    And the Staff User confirms with the password and its code
    Then the account shows the message "Je hebt tweestapsverificatie nog niet ingeschakeld." with the choice "Nu instellen"
    And the password sign-in method of "mara.mijn@example.test" has no Second Factor
    And "mara.mijn@example.test" has no Recovery Codes
    And the Security Audit Log records the event "Second Factor Removed" of "mara.mijn@example.test"
    And a change notification is sent to "mara.mijn@example.test" that names the change "tweestapsverificatie", the moment, the device "Firefox op macOS" and "Was jij dit niet? Neem dan contact op met een Platform Host."
    When the Staff User signs in as "mara.mijn@example.test" with the right password
    Then the reminder "Beveilig je account met tweestapsverificatie. Zo kan niemand zich aanmelden met alleen je wachtwoord." is shown with the choices "Nu instellen" and "Later"

  @BR-001
  Scenario: The password can be changed but not removed
    Given "mara.mijn@example.test" has signed in
    When the Staff User chooses "Mijn account" in the navigation
    Then the account offers to change the password
    And the account does not offer to remove the password

  @A4 @BR-001 @NFR-013
  Scenario: A Platform Host can replace the Second Factor but not remove it
    Given "paula.platform@example.test" has signed in
    When the Staff User chooses "Mijn account" in the navigation
    Then the account offers to replace the Second Factor
    And the account does not offer to remove the Second Factor
    And the password sign-in method of "paula.platform@example.test" has a Second Factor

  @A5 @BR-003 @NFR-021
  Scenario: The Staff User adds a Passkey
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User adds a Passkey that the device creates
    Then the account is shown again with a confirmation
    And the account shows the Passkey "Firefox op macOS" added today
    And the account shows the Passkey "Firefox op macOS" as "Nog niet gebruikt"
    And "mara.mijn@example.test" has 2 Passkeys, the new one added today
    And the Security Audit Log records the event "Sign-in Method Added" of "mara.mijn@example.test"
    And a change notification is sent to "mara.mijn@example.test" that names the change "passkey", the moment, the device "Firefox op macOS" and "Was jij dit niet? Neem dan contact op met een Platform Host."

  @A13
  Scenario: A Passkey the device does not create is not stored
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User adds a Passkey but does not create it on the device
    Then "mara.mijn@example.test" has 1 Passkey
    And the Security Audit Log records no event "Sign-in Method Added" of "mara.mijn@example.test"
    And no change notification is sent

  @A8 @BR-001 @BR-003 @NFR-021
  Scenario: The Staff User removes a Passkey and keeps the password
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User removes the Passkey "MacBook van Mara"
    And the Staff User confirms with the password and its code
    Then the account is shown again with a confirmation
    And "mara.mijn@example.test" has 0 Passkeys
    And the Security Audit Log records the event "Sign-in Method Removed" of "mara.mijn@example.test"
    And a change notification is sent to "mara.mijn@example.test" that names the change "passkey", the moment, the device "Firefox op macOS" and "Was jij dit niet? Neem dan contact op met een Platform Host."

  @A8 @BR-001
  Scenario: The last sign-in method cannot be removed
    Given "piet.passkey@example.test" has signed in with the Passkey on this device
    When the Staff User chooses "Mijn account" in the navigation
    Then the account shows the Passkey "Passkey" added on "6 maart 2026"
    And the account shows the Passkey "Passkey" last used today
    And the account does not offer to remove the Passkey "Passkey"
    And "piet.passkey@example.test" has 1 Passkey

  @A9
  Scenario: The Staff User changes the name
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User changes the name to "Mara Mijnheer"
    Then the account shows the name "Mara Mijnheer" and the email address "mara.mijn@example.test"
    And the name of "mara.mijn@example.test" is "Mara Mijnheer"
    And no change notification is sent

  @A9
  Scenario Outline: A name that is refused changes nothing
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User changes the name to <name>
    Then the name is marked with the message "<message>"
    And the name of "mara.mijn@example.test" is "Mara Mijn"

    Examples:
      | name                     | message                        |
      | nothing                  | Geef je naam in                |
      | a name of 101 characters | De naam is maximaal 100 tekens |

  @A9
  Scenario: A name of 100 characters is stored
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User changes the name to a name of 100 characters
    Then the name of "mara.mijn@example.test" has 100 characters

  @A10 @BR-005 @BR-003 @NFR-021 @NFR-009
  Scenario: The email address changes once the confirmation link is opened
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User changes the email address to "mara.nieuw@example.test"
    Then a confirmation link is sent to "mara.nieuw@example.test"
    And the account shows that the address changes once the link is opened
    And the email address of "mara.mijn@example.test" is still "mara.mijn@example.test"
    And the confirmation link of "mara.mijn@example.test" is valid until exactly 24 hours after its email was handed over
    And the confirmation email to "mara.nieuw@example.test" asks to confirm the new address and names the moment the link expires
    When the Staff User uses a browser that reports "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"
    And the Staff User opens the confirmation link
    Then the email address of the User Account is "mara.nieuw@example.test"
    And the Security Audit Log records the event "Email Changed" of "mara.nieuw@example.test"
    And a change notification is sent to "mara.mijn@example.test" that names the change "e-mailadres", the moment, the device "Firefox op macOS" and "Was jij dit niet? Neem dan contact op met een Platform Host."
    And no change notification is sent to "mara.nieuw@example.test"

  @A10 @BR-005
  Scenario: A confirmation link opened signed out confirms after the sign-in
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    And the Staff User changes the email address to "mara.nieuw@example.test"
    When the confirmation link is opened in a browser that is not signed in
    Then the sign-in is offered
    And the email address of the User Account is "mara.mijn@example.test"
    When the Staff User signs in there as "mara.mijn@example.test"
    Then the email address of the User Account is "mara.nieuw@example.test"

  @A10
  Scenario: An email address another User Account uses is refused
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User changes the email address to "Tom.Taken@example.test"
    Then the new email address is marked with a message
    And no confirmation link is sent
    And "mara.mijn@example.test" has no open email change request

  @A10
  Scenario Outline: An email address that is not valid is refused as in UC-009
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User changes the email address to <address>
    Then the new email address is marked with the message "<message>"
    And no confirmation link is sent

    Examples:
      | address                           | message                                |
      | nothing                           | Geef het e-mailadres van de persoon in |
      | "mara.nieuw"                      | Geef een geldig e-mailadres in         |
      | an email address of 255 characters | Het e-mailadres is maximaal 254 tekens |

  @A12 @BR-005
  Scenario Outline: A confirmation link that is not valid keeps the email address
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    And the Staff User changes the email address to "mara.nieuw@example.test"
    And <situation>
    When the Staff User opens the confirmation link
    Then the screen shows why the link changes nothing
    And the email address of "mara.mijn@example.test" is still "mara.mijn@example.test"
    And the Security Audit Log records no event "Email Changed" of "mara.mijn@example.test"
    And no change notification is sent to "mara.mijn@example.test"

    Examples:
      | situation                                                                 |
      | the email with the link was handed to the Email Service exactly 24 hours ago |
      | the Staff User changes the email address to "mara.later@example.test"     |
      | another User Account takes the address "mara.nieuw@example.test"          |

  @A12 @BR-005
  Scenario: A confirmation link opened a second time changes nothing more
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    And the Staff User changes the email address to "mara.nieuw@example.test"
    And the Staff User opens the confirmation link
    When the Staff User opens the confirmation link
    Then the screen shows why the link changes nothing
    And the Security Audit Log records the event "Email Changed" of "mara.nieuw@example.test" once

  @A12 @BR-005
  Scenario: A confirmation link opened while signed in with another User Account changes nothing
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    And the Staff User changes the email address to "mara.nieuw@example.test"
    And "tom.taken@example.test" has signed in
    When the Staff User opens the confirmation link
    Then the screen shows why the link changes nothing
    And the email address of "mara.mijn@example.test" is still "mara.mijn@example.test"
    And the email address of "tom.taken@example.test" is still "tom.taken@example.test"

  @BR-005
  Scenario: A confirmation link opened just before 24 hours have passed changes the email address
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    And the Staff User changes the email address to "mara.nieuw@example.test"
    And the email with the link was handed to the Email Service 23 hours, 59 minutes and 50 seconds ago
    When the Staff User opens the confirmation link
    Then the email address of the User Account is "mara.nieuw@example.test"

  @A16 @BR-005 @BR-006 @C-012
  Scenario: A confirmation link the Email Service does not accept is not kept
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    And the Email Service does not accept emails
    When the Staff User changes the email address to "mara.nieuw@example.test"
    Then the account shows the message "De bevestigingsmail kon niet verstuurd worden naar mara.nieuw@example.test. Je e-mailadres is niet gewijzigd. Probeer het later opnieuw."
    And the email address of "mara.mijn@example.test" is still "mara.mijn@example.test"
    And "mara.mijn@example.test" has no open email change request
    And the Security Audit Log records no event "Email Changed" of "mara.mijn@example.test"

  @BR-002
  Scenario: A sign-in less than 10 minutes ago needs no confirmation
    Given "mara.mijn@example.test" has signed in 9 minutes and 50 seconds ago
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses "Nieuwe herstelcodes maken" on the screen
    Then no confirmation with a sign-in method is asked for
    And "mara.mijn@example.test" has 10 unused Recovery Codes

  @BR-002 @A4
  Scenario: Removing the Second Factor asks for the confirmation, also right after signing in
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses to remove the Second Factor
    Then a confirmation with a sign-in method is asked for
    When the Staff User does not confirm
    Then the password sign-in method of "mara.mijn@example.test" has a Second Factor

  @BR-002 @A8
  Scenario: Removing a Passkey asks for the confirmation, also right after signing in
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User removes the Passkey "MacBook van Mara"
    Then a confirmation with a sign-in method is asked for
    When the Staff User does not confirm
    Then "mara.mijn@example.test" has 1 Passkey

  @BR-002
  Scenario: A sign-in 10 minutes ago needs a confirmation with the password and its code
    Given "mara.mijn@example.test" has signed in 10 minutes ago
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses to remove the Second Factor
    Then a confirmation with a sign-in method is asked for
    When the Staff User confirms with the password and its code
    Then the password sign-in method of "mara.mijn@example.test" has no Second Factor

  @BR-002
  Scenario: The recent confirmation with a Passkey
    Given "mara.mijn@example.test" has signed in 10 minutes ago
    And this device holds the Passkey "MacBook van Mara" of "mara.mijn@example.test"
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User changes the email address to "mara.nieuw@example.test"
    And the Staff User confirms with the Passkey on this device
    Then a confirmation link is sent to "mara.nieuw@example.test"

  @A11 @BR-002
  Scenario Outline: Without the recent confirmation nothing changes
    Given "mara.mijn@example.test" has signed in 10 minutes ago
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses to remove the Second Factor
    And <confirmation>
    Then the password sign-in method of "mara.mijn@example.test" has a Second Factor
    And the Security Audit Log records no event "Second Factor Removed" of "mara.mijn@example.test"
    And no change notification is sent

    Examples:
      | confirmation                                                  |
      | the Staff User does not confirm                               |
      | the Staff User confirms with a wrong password and its code    |
      | the Staff User confirms with the password and a wrong code    |

  @A11
  Scenario Outline: A wrong password or code in the recent confirmation counts toward the block and is recorded
    Given "mara.mijn@example.test" has signed in 10 minutes ago
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses to remove the Second Factor
    And <confirmation>
    Then 1 failed password sign-in counts for "mara.mijn@example.test"
    And the Security Audit Log records a Failed Sign-in for "mara.mijn@example.test"
    And the password sign-in method of "mara.mijn@example.test" has a Second Factor

    Examples:
      | confirmation                                                  |
      | the Staff User confirms with a wrong password and its code    |
      | the Staff User confirms with the password and a wrong code    |

  @A11
  Scenario: During a block of password sign-in the recent confirmation checks nothing
    Given "mara.mijn@example.test" has signed in 10 minutes ago
    And the Staff User chooses "Mijn account" in the navigation
    And password sign-in for "mara.mijn@example.test" becomes blocked from another browser
    When the Staff User chooses to remove the Second Factor
    And the Staff User confirms with the password and its code
    Then the confirmation marks the password with the message "Te veel mislukte pogingen. Probeer opnieuw over 15 minuten."
    And the password sign-in method of "mara.mijn@example.test" has a Second Factor
    And the Security Audit Log records no event "Second Factor Removed" of "mara.mijn@example.test"

  @A14 @BR-001 @BR-003 @NFR-012 @NFR-021 @BR-006 @C-012
  Scenario: A Staff User without a password sets one
    Given "piet.passkey@example.test" has signed in with the Passkey on this device
    And the Staff User chooses "Mijn account" in the navigation
    Then the account shows the message "Je account heeft nog geen wachtwoord." with the choice "Wachtwoord instellen"
    When the Staff User chooses "Wachtwoord instellen" on the screen
    And the Staff User enters the new password "Piet-Kampvuur-2028" twice
    Then the account is shown again with the confirmation "Je wachtwoord is ingesteld."
    And the password of "piet.passkey@example.test" is "Piet-Kampvuur-2028", stored only as an Argon2id hash
    And the Security Audit Log records the event "Sign-in Method Added" of "piet.passkey@example.test"
    And a change notification is sent to "piet.passkey@example.test" that names the change "wachtwoord", the moment, the device "Firefox op macOS" and "Was jij dit niet? Neem dan contact op met een Platform Host."

  @A14 @BR-004 @BR-006 @C-012
  Scenario: A first password that is too short is refused
    Given "piet.passkey@example.test" has signed in with the Passkey on this device
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses "Wachtwoord instellen" on the screen
    And the Staff User enters the new password "Kampvuur-27" twice
    Then the new password is marked with "Het wachtwoord is minimaal 12 tekens."
    And "piet.passkey@example.test" has no password

  @A14 @BR-004
  Scenario: The first password shows the hint of the password rule
    Given "piet.passkey@example.test" has signed in with the Passkey on this device
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses "Wachtwoord instellen" on the screen
    Then the new password shows the hint "Minstens 12 tekens."

  @A14 @BR-004 @NFR-026
  Scenario: A first password known from a data leak is refused
    Given "piet.passkey@example.test" has signed in with the Passkey on this device
    And the password "Piet-Lek-Kampvuur-2028" is known from a data leak
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses "Wachtwoord instellen" on the screen
    And the Staff User enters the new password "Piet-Lek-Kampvuur-2028" twice
    Then the new password is marked with "Dit wachtwoord komt voor in een gekend datalek. Kies een ander wachtwoord."
    And "piet.passkey@example.test" has no password

  @A14 @BR-002
  Scenario: A first password after a sign-in 10 minutes ago needs the confirmation with a Passkey
    Given "piet.passkey@example.test" has signed in with the Passkey on this device 10 minutes ago
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses "Wachtwoord instellen" on the screen
    Then a confirmation with a Passkey is asked for, not with a password
    When the Staff User confirms with the Passkey on this device
    And the Staff User enters the new password "Piet-Kampvuur-2028" twice
    Then the password of "piet.passkey@example.test" is "Piet-Kampvuur-2028", stored only as an Argon2id hash

  @A15 @BR-002
  Scenario: Setting up the Second Factor 10 minutes after signing in needs a confirmation with the password alone
    Given "olaf.open@example.test" has signed in 10 minutes ago
    And the Staff User chooses "Later" on the reminder
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses "Nu instellen" on the screen
    Then a confirmation with a sign-in method is asked for
    When the Staff User confirms with the password alone
    Then the setup offers the choice "Later" and not the choice "Annuleren"

  @A15 @BR-002
  Scenario: Without the confirmation no Second Factor is set up from "Mijn account"
    Given "olaf.open@example.test" has signed in 10 minutes ago
    And the Staff User chooses "Later" on the reminder
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses "Nu instellen" on the screen
    And the Staff User does not confirm
    Then the password sign-in method of "olaf.open@example.test" has no Second Factor

  @A15 @BR-003 @NFR-021 @BR-006 @C-012 @C-024
  Scenario: A Staff User sets up the Second Factor from "Mijn account"
    Given "olaf.open@example.test" has signed in with a password without a Second Factor
    And the Staff User chooses "Later" on the reminder
    And the Staff User chooses "Mijn account" in the navigation
    Then the account shows the message "Je hebt tweestapsverificatie nog niet ingeschakeld." with the choice "Nu instellen"
    When the Staff User chooses "Nu instellen" on the screen
    Then the setup offers the choice "Later" and not the choice "Annuleren"
    When the Staff User enters the code of the new secret shown
    Then 10 Recovery Codes of 10 letters and digits are shown with the text "Bewaar deze herstelcodes op een veilige plek. Ben je je authenticator-app kwijt, dan meld je je aan met je wachtwoord en een van deze codes. Elke code werkt één keer."
    And "olaf.open@example.test" has 10 unused Recovery Codes, the ones shown, stored only as a one-way hash
    When the Staff User chooses "Ik heb mijn herstelcodes bewaard"
    Then the account is shown again with the confirmation "Tweestapsverificatie is ingeschakeld. Voortaan vragen we je bij het aanmelden naast je wachtwoord ook om een verificatiecode."
    And the account shows the message "Nog 10 ongebruikte herstelcodes." with the choice "Nieuwe herstelcodes maken"
    And the Second Factor of "olaf.open@example.test" is the new secret, stored encrypted
    And the Security Audit Log records the event "Second Factor Set Up" of "olaf.open@example.test"
    And a change notification is sent to "olaf.open@example.test" that names the change "tweestapsverificatie", the moment, the device "Firefox op macOS" and "Was jij dit niet? Neem dan contact op met een Platform Host."

  @A15
  Scenario: "Later" sets up nothing
    Given "olaf.open@example.test" has signed in with a password without a Second Factor
    And the Staff User chooses "Later" on the reminder
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses "Nu instellen" on the screen
    And the Staff User chooses "Later" on the screen
    Then the account shows the message "Je hebt tweestapsverificatie nog niet ingeschakeld." with the choice "Nu instellen"
    And the password sign-in method of "olaf.open@example.test" has no Second Factor
    And the Security Audit Log records no event "Second Factor Set Up" of "olaf.open@example.test"
    And no change notification is sent

  @A15
  Scenario: The code field of the setup is marked for one-time codes, so that a password manager fills no email address there
    Given "olaf.open@example.test" has signed in with a password without a Second Factor
    And the Staff User chooses "Later" on the reminder
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses "Nu instellen" on the screen
    Then a password manager is offered the verification code as a one-time code, with "olaf.open@example.test" as the hidden username

  @BR-002
  Scenario: The recent confirmation is marked for a password manager, with the code as a one-time code
    Given "mara.mijn@example.test" has signed in 10 minutes ago
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses to replace the Second Factor
    Then a confirmation with a sign-in method is asked for
    And a password manager is offered the current password, with "mara.mijn@example.test" as the hidden username
    And a password manager is offered the verification code as a one-time code, with "mara.mijn@example.test" as the hidden username

  @A17 @BR-003 @NFR-021
  Scenario: The Staff User makes new Recovery Codes, which void the old set
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses "Nieuwe herstelcodes maken" on the screen
    Then 10 Recovery Codes of 10 letters and digits are shown with the text "Bewaar deze herstelcodes op een veilige plek. Ben je je authenticator-app kwijt, dan meld je je aan met je wachtwoord en een van deze codes. Elke code werkt één keer."
    And the Recovery Codes are offered with the choices "Kopiëren", "Downloaden" and "Ik heb mijn herstelcodes bewaard"
    And "mara.mijn@example.test" has 10 unused Recovery Codes, the ones shown, stored only as a one-way hash
    And no code of the earlier set of "mara.mijn@example.test" is kept
    When the Staff User chooses "Ik heb mijn herstelcodes bewaard"
    Then the account shows the message "Nog 10 ongebruikte herstelcodes." with the choice "Nieuwe herstelcodes maken"
    And the Security Audit Log records the event "Recovery Codes Replaced" of "mara.mijn@example.test"
    And a change notification is sent to "mara.mijn@example.test" that names the change "herstelcodes", the moment, the device "Firefox op macOS" and "Was jij dit niet? Neem dan contact op met een Platform Host."
    And the Second Factor of "mara.mijn@example.test" is still the old one

  @A17 @BR-002
  Scenario: New Recovery Codes after a sign-in 10 minutes ago need the recent confirmation
    Given "mara.mijn@example.test" has signed in 10 minutes ago
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses "Nieuwe herstelcodes maken" on the screen
    Then a confirmation with a sign-in method is asked for
    And "mara.mijn@example.test" has 7 unused Recovery Codes
    When the Staff User confirms with the password and its code
    Then 10 Recovery Codes of 10 letters and digits are shown with the text "Bewaar deze herstelcodes op een veilige plek. Ben je je authenticator-app kwijt, dan meld je je aan met je wachtwoord en een van deze codes. Elke code werkt één keer."
    And "mara.mijn@example.test" has 10 unused Recovery Codes, the ones shown, stored only as a one-way hash

  @A17 @A11 @BR-002
  Scenario: New Recovery Codes without the recent confirmation change nothing
    Given "mara.mijn@example.test" has signed in 10 minutes ago
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses "Nieuwe herstelcodes maken" on the screen
    And the Staff User does not confirm
    Then "mara.mijn@example.test" has 7 unused Recovery Codes
    And the Security Audit Log records no event "Recovery Codes Replaced" of "mara.mijn@example.test"
    And no change notification is sent

  @A18 @BR-007 @BR-002 @BR-003
  Scenario: The Staff User renames a Passkey without a recent confirmation, an event or a change notification
    Given "mara.mijn@example.test" has signed in 10 minutes ago
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses to rename the Passkey "MacBook van Mara"
    Then no confirmation with a sign-in method is asked for
    When the Staff User names the Passkey "  Werklaptop  "
    Then the account shows the Passkey "Werklaptop" added on "5 maart 2026"
    And the Security Audit Log records nothing for "mara.mijn@example.test" but the sign-in
    And no change notification is sent

  @A18 @BR-007
  Scenario Outline: An invalid new name of a Passkey is marked and changes nothing
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses to rename the Passkey "MacBook van Mara"
    And the Staff User names the Passkey <name>
    Then the name of the Passkey is marked with the message "<message>"
    When the Staff User chooses "Mijn account" in the navigation
    Then the account shows the Passkey "MacBook van Mara" added on "5 maart 2026"

    Examples:
      | name               | message                       |
      | "   "              | Geef de passkey een naam      |
      | with 51 characters | De naam is maximaal 50 tekens |

  @A18 @BR-007
  Scenario: A new name of a Passkey of 50 characters is accepted
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User chooses to rename the Passkey "MacBook van Mara"
    And the Staff User names the Passkey with 50 characters
    Then the Passkey of "mara.mijn@example.test" has a name of 50 characters

  @A5 @BR-007
  Scenario: A new Passkey is suggested the browser and operating system as its name, which the Staff User changes
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User starts adding a Passkey that the device creates
    Then the Passkey is suggested the name "Firefox op macOS"
    When the Staff User names the Passkey "Telefoon van Mara"
    Then the account is shown again with a confirmation
    And the account shows the Passkey "Telefoon van Mara" added today

  @A5 @BR-007
  Scenario: An invalid name of a new Passkey is marked, and the Passkey stays aside until the name is corrected
    Given "mara.mijn@example.test" has signed in
    And the Staff User chooses "Mijn account" in the navigation
    When the Staff User starts adding a Passkey that the device creates
    And the Staff User names the Passkey with 51 characters
    Then the name of the Passkey is marked with the message "De naam is maximaal 50 tekens"
    And "mara.mijn@example.test" has 1 Passkey
    And the Security Audit Log records no event "Sign-in Method Added" of "mara.mijn@example.test"
    And no change notification is sent
    When the Staff User names the Passkey with 50 characters
    Then "mara.mijn@example.test" has 2 Passkeys, the new one added today

  Scenario: The only active Platform Host without a Passkey is advised to add one or another Platform Host
    Given "paula.platform@example.test" is the only active Platform Host
    And "paula.platform@example.test" has signed in
    When the Staff User chooses "Mijn account" in the navigation
    Then the account advises "Je bent de enige Platform Host en hebt geen passkey. Voeg een passkey toe of vraag een tweede Platform Host aan, zodat je altijd terug binnen kunt."
    When the Staff User adds a Passkey that the device creates
    Then the account gives no advice for the only Platform Host

  Scenario: A Platform Host without a Passkey next to another active Platform Host gets no advice
    Given "paula.platform@example.test" has signed in
    When the Staff User chooses "Mijn account" in the navigation
    Then the account gives no advice for the only Platform Host
