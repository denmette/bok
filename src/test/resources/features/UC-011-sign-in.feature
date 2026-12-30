# Scenarios of docs/use_cases/UC-011-sign-in.md.
# Tags: @UC-XXX for the use case, @A1 ... for an alternative flow, @BR-XXX for a business rule of this
# use case, @NFR-XXX and @C-XXX for a requirement whose limit the scenario checks.
# The test password of every test User Account is in src/test/resources/db/migration/R__uc011_sign_in.sql;
# the steps compute the code of the Second Factor from the secret stored there (encrypted, C-024). The Passkeys of
# the test data are held by the test device of TestBrowser, which answers the WebAuthn ceremony as a browser does.
# Sign-in through an Identity Provider is UC-050 (OQ-220).
@UC-011
Feature: UC-011 Sign In
  As a Staff User, I get access to the operational application with my own User Account.

  @A2 @BR-001 @BR-004 @NFR-021
  Scenario: A Staff User signs in with a password and a second factor and sees the dashboard of their Activity
    When the Staff User signs in as "sam.staff@example.test" with the right password and second factor
    Then the dashboard of "Zomerkamp 2027" is shown
    And the Security Audit Log records the sign-in of "sam.staff@example.test"
    And the moment of the last sign-in of "sam.staff@example.test" is set
    And "Zomerkamp 2027" is remembered as the Activity selected last of "sam.staff@example.test"

  @A2 @BR-001 @BR-005
  Scenario: The verification code is asked for only after the right password
    When the Staff User enters the email address "sam.staff@example.test" and the right password
    Then the Staff User is asked for the verification code
    And no dashboard is shown
    When the Staff User enters the right verification code
    Then the dashboard of "Zomerkamp 2027" is shown

  @A2 @A14
  Scenario: The verification code is asked for with the choice of a Recovery Code
    When the Staff User enters the email address "rik.herstel@example.test" and the right password
    Then the verification code is asked for with the choice "Herstelcode gebruiken"
    And a password manager is offered the verification code as a one-time code, with "rik.herstel@example.test" as the hidden username
    When the Staff User chooses "Herstelcode gebruiken"
    Then a Recovery Code is asked for with the label "Herstelcode"
    And a password manager is offered the Recovery Code as no one-time code, with "rik.herstel@example.test" as the hidden username

  @A14 @BR-011 @BR-001 @NFR-021 @NFR-009 @C-012
  Scenario: A Staff User who lost the Second Factor signs in with a Recovery Code, which is used up
    When the Staff User signs in as "rik.herstel@example.test" with the right password and the Recovery Code "abcde23456"
    Then the Staff User is signed in and sees the message "Er is je nog geen activiteit toegewezen."
    And the Recovery Code "abcde23456" of "rik.herstel@example.test" is used
    And "rik.herstel@example.test" has 8 unused Recovery Codes
    And the Security Audit Log records the event "Recovery Code Used" of "rik.herstel@example.test"
    And the Security Audit Log records the sign-in of "rik.herstel@example.test"
    And the Recovery Code notification is sent to "rik.herstel@example.test" with the subject "Herstelcode gebruikt bij Bar op Kamp" and the text "Dag Rik Herstel, je account is aangemeld met een herstelcode op <moment> vanaf Firefox op macOS. Je hebt nog 8 ongebruikte herstelcodes. Was jij dit niet? Neem dan contact op met een Platform Host."
    And the password sign-in method of "rik.herstel@example.test" has a Second Factor
    And no reminder is shown

  @A14 @BR-011
  Scenario: A Recovery Code is entered ignoring upper and lower case, spaces and hyphens
    When the Staff User signs in as "rik.herstel@example.test" with the right password and the Recovery Code "ABCDE-23 456"
    Then the Staff User is signed in and sees the message "Er is je nog geen activiteit toegewezen."
    And the Recovery Code "abcde23456" of "rik.herstel@example.test" is used

  @A14 @A3 @BR-011 @BR-005 @BR-002
  Scenario: A used Recovery Code is refused as a wrong code and counted
    When the Staff User signs in as "rik.herstel@example.test" with the right password and the Recovery Code "fghjk34567"
    Then the sign-in is refused with the message "Aanmelden mislukt. Controleer je gegevens en probeer opnieuw."
    And the Staff User is asked for the verification code
    And 1 failed password sign-in counts for "rik.herstel@example.test"
    And the Security Audit Log records a Failed Sign-in for "rik.herstel@example.test"
    And no Recovery Code notification is sent

  @A14 @A3 @BR-011
  Scenario: An unknown Recovery Code is refused as a wrong code and counted
    When the Staff User signs in as "rik.herstel@example.test" with the right password and the Recovery Code "kampvuur22"
    Then the sign-in is refused with the message "Aanmelden mislukt. Controleer je gegevens en probeer opnieuw."
    And 1 failed password sign-in counts for "rik.herstel@example.test"
    And "rik.herstel@example.test" has 9 unused Recovery Codes

  @A14 @BR-011
  Scenario: A Recovery Code never signs in twice
    Given the Staff User signs in as "rik.herstel@example.test" with the right password and the Recovery Code "abcde23456"
    When the Staff User signs in as "rik.herstel@example.test" with the right password and the Recovery Code "abcde23456"
    Then the sign-in is refused with the message "Aanmelden mislukt. Controleer je gegevens en probeer opnieuw."

  @A14 @A7 @BR-011 @BR-002
  Scenario: The fifth failure with a wrong Recovery Code blocks password sign-in
    Given password sign-in for "rik.herstel@example.test" has failed 4 times
    When the Staff User signs in as "rik.herstel@example.test" with the right password and the Recovery Code "kampvuur22"
    Then the sign-in is refused with the message "Te veel mislukte pogingen. Probeer opnieuw over 15 minuten."
    And password sign-in for "rik.herstel@example.test" is blocked for 15 minutes

  @A14 @BR-011
  Scenario: The sign-in with a Recovery Code goes on when the Email Service does not accept the notification
    Given the Email Service does not accept emails
    When the Staff User signs in as "rik.herstel@example.test" with the right password and the Recovery Code "abcde23456"
    Then the Staff User is signed in and sees the message "Er is je nog geen activiteit toegewezen."
    And the Recovery Code "abcde23456" of "rik.herstel@example.test" is used

  @A3 @BR-005
  Scenario: After a wrong password no verification code is asked for
    When the Staff User enters the email address "sam.staff@example.test" and a wrong password
    Then the sign-in is refused with the message "Aanmelden mislukt. Controleer je gegevens en probeer opnieuw."
    And no verification code is asked for

  @A3 @BR-001
  Scenario: After a wrong verification code the code is asked for again
    When the Staff User enters the email address "sam.staff@example.test" and the right password
    And the Staff User enters a wrong verification code
    Then the sign-in is refused with the message "Aanmelden mislukt. Controleer je gegevens en probeer opnieuw."
    And the Staff User is asked for the verification code
    When the Staff User enters the right verification code
    Then the dashboard of "Zomerkamp 2027" is shown

  @A2 @BR-001 @BR-009
  Scenario: A password without a Second Factor signs in with the password alone and the Staff User is reminded
    When the Staff User signs in as "wim.wachtwoord@example.test" with the right password
    Then no verification code is asked for
    And the reminder "Beveilig je account met tweestapsverificatie. Zo kan niemand zich aanmelden met alleen je wachtwoord." is shown with the choices "Nu instellen" and "Later"
    And no dashboard is shown
    And the Security Audit Log records the sign-in of "wim.wachtwoord@example.test"

  @A12 @BR-009
  Scenario: After "Later" the dashboard tells that two-step verification is not enabled
    When the Staff User signs in as "wim.wachtwoord@example.test" with the right password
    And the Staff User chooses "Later" on the reminder
    Then the dashboard of "Zomerkamp 2027" is shown
    And the screen shows the message "Je hebt tweestapsverificatie nog niet ingeschakeld." with the choice "Nu instellen"

  @A12 @A6 @BR-009
  Scenario: The reminder comes before the message that no Activity is assigned
    When the Staff User signs in as "wanda.wachtwoord@example.test" with the right password
    Then the reminder "Beveilig je account met tweestapsverificatie. Zo kan niemand zich aanmelden met alleen je wachtwoord." is shown with the choices "Nu instellen" and "Later"
    When the Staff User chooses "Later" on the reminder
    Then the Staff User is signed in and sees the message "Er is je nog geen activiteit toegewezen."
    And the screen shows the message "Je hebt tweestapsverificatie nog niet ingeschakeld." with the choice "Nu instellen"

  @A12 @A9 @BR-009
  Scenario: The reminder comes before the choice of an Activity
    When the Staff User signs in as "willem.wachtwoord@example.test" with the right password
    Then the reminder "Beveilig je account met tweestapsverificatie. Zo kan niemand zich aanmelden met alleen je wachtwoord." is shown with the choices "Nu instellen" and "Later"
    When the Staff User chooses "Later" on the reminder
    Then the Staff User is asked to choose one of "Zomerkamp 2027" and "Winterkamp 2027"

  @BR-009
  Scenario: A Staff User with a Second Factor sees no reminder
    When the Staff User signs in as "sam.staff@example.test" with the right password and second factor
    Then no reminder is shown
    And the dashboard of "Zomerkamp 2027" is shown
    And the screen shows no message about two-step verification

  @A13 @BR-001 @BR-009 @NFR-013
  Scenario: A Platform Host whose password has no Second Factor must set one up first, without "Later"
    When the Staff User signs in as "pia.platform@example.test" with the right password
    Then no reminder is shown
    And the message "Als Platform Host moet je tweestapsverificatie instellen voordat je verdergaat." is shown with the setup of a Second Factor, without the choice "Later"
    And nothing of the operational application or the platform functions is shown
    When the Staff User opens the operational application
    Then the message "Als Platform Host moet je tweestapsverificatie instellen voordat je verdergaat." is shown with the setup of a Second Factor, without the choice "Later"
    And nothing of the operational application or the platform functions is shown

  @A13 @A6 @BR-001
  Scenario: After setting up the Second Factor the Platform Host continues to the platform functions
    When the Staff User signs in as "pia.platform@example.test" with the right password
    And the Staff User enters the verification code of the secret shown
    Then two-step verification is confirmed with "Tweestapsverificatie is ingeschakeld. Voortaan vragen we je bij het aanmelden naast je wachtwoord ook om een verificatiecode."
    And 10 Recovery Codes of 10 letters and digits are shown with the text "Bewaar deze herstelcodes op een veilige plek. Ben je je authenticator-app kwijt, dan meld je je aan met je wachtwoord en een van deze codes. Elke code werkt één keer."
    When the Staff User chooses "Ik heb mijn herstelcodes bewaard"
    Then the Staff User is signed in and sees the message "Er is je nog geen activiteit toegewezen."
    And the platform functions are offered
    And the password sign-in method of "pia.platform@example.test" has a Second Factor, stored encrypted

  @BR-001
  Scenario: The Platform Host role gives access from the next sign-in after it was granted, never in the session before
    Given "gert.gewoon@example.test" has signed in
    And the Platform Host role is granted to "gert.gewoon@example.test" meanwhile
    Then the session of "gert.gewoon@example.test" that started before the grant does not reach the platform functions
    When "gert.gewoon@example.test" signs in again
    Then the platform functions are offered

  Scenario: Only a signed-in Staff User reaches the dashboard
    When a visitor who is not signed in opens the operational application
    Then the sign-in is offered
    And no dashboard is shown

  @A3
  Scenario: A refusal is closed once a later sign-in succeeds
    When the Staff User signs in as "sam.staff@example.test" with a wrong password
    Then the sign-in is refused with the message "Aanmelden mislukt. Controleer je gegevens en probeer opnieuw."
    When the Staff User signs in as "sam.staff@example.test" with the right password and second factor
    Then the refusal is no longer shown

  @A3 @BR-005
  Scenario: A wrong password is refused without saying which part was wrong
    When the Staff User signs in as "sam.staff@example.test" with a wrong password
    Then the sign-in is refused with the message "Aanmelden mislukt. Controleer je gegevens en probeer opnieuw."
    And no dashboard is shown
    And the Security Audit Log records a Failed Sign-in for "sam.staff@example.test"
    And 1 failed password sign-in counts for "sam.staff@example.test"

  @A3 @BR-001 @BR-005
  Scenario: The right password with a wrong second factor is refused with the same message
    When the Staff User signs in as "sam.staff@example.test" with a wrong second factor
    Then the sign-in is refused with the message "Aanmelden mislukt. Controleer je gegevens en probeer opnieuw."
    And no dashboard is shown
    And 1 failed password sign-in counts for "sam.staff@example.test"

  @A3 @BR-002 @BR-005
  Scenario: An email address without a User Account is refused with the same message and counted
    When the Staff User signs in as "niemand@example.test" with the right password and second factor
    Then the sign-in is refused with the message "Aanmelden mislukt. Controleer je gegevens en probeer opnieuw."
    And the Security Audit Log records a Failed Sign-in for "niemand@example.test"
    And 1 failed password sign-in counts for "niemand@example.test"

  @A3 @BR-002 @BR-005
  Scenario: A User Account without a password sign-in method is refused with the same message and counted
    When the Staff User signs in as "iris.idp@example.test" with the right password and second factor
    Then the sign-in is refused with the message "Aanmelden mislukt. Controleer je gegevens en probeer opnieuw."
    And the Security Audit Log records a Failed Sign-in for "iris.idp@example.test"
    And 1 failed password sign-in counts for "iris.idp@example.test"

  @A3 @BR-002 @BR-005
  Scenario: A User Account that is not active is refused with the same message, counted, and keeps its status
    When the Staff User signs in as "dora.disabled@example.test" with the right password and second factor
    Then the sign-in is refused with the message "Aanmelden mislukt. Controleer je gegevens en probeer opnieuw."
    And no dashboard is shown
    And the Security Audit Log records a Failed Sign-in for "dora.disabled@example.test"
    And 1 failed password sign-in counts for "dora.disabled@example.test"
    And the User Account of "dora.disabled@example.test" is still in status "Disabled"

  @A11 @BR-002
  Scenario Outline: An invalid email address is marked at once, and no password is asked for or checked
    When the Staff User enters the email address "<email address>"
    Then the email address is marked with the message "Geef een geldig e-mailadres in"
    And the password is not asked for
    And no Failed Sign-in is recorded for "<email address>"
    And 0 failed password sign-ins count for "<email address>"

    Examples:
      | email address  |
      |                |
      | geen-adres     |
      | twee@@adres.be |

  @A11
  Scenario: An email address of 254 characters is checked
    When the Staff User asks to sign in with an email address of 254 characters
    Then the sign-in is refused with the message "Aanmelden mislukt. Controleer je gegevens en probeer opnieuw."

  @A11
  Scenario: An email address of 255 characters is marked
    When the Staff User asks to sign in with an email address of 255 characters
    Then the email address is marked with the message "Geef een geldig e-mailadres in"
    And the password is not asked for

  @BR-010 @BR-005
  Scenario Outline: The screen after the email address is the same for every address
    When the Staff User enters the email address "<email address>"
    Then the screen offers the Passkey and the password
    And the screen is the same as after the email address "niemand@example.test"

    Examples:
      | email address              | the address                                   |
      | sam.staff@example.test     | has an active User Account without a Passkey  |
      | pia.passkey@example.test   | has an active User Account with a Passkey     |
      | iris.idp@example.test      | has a User Account without a password         |
      | dora.disabled@example.test | has a User Account that is not active         |
      | nog.niemand@example.test   | has no User Account                           |

  @BR-010
  Scenario: The email address offers the Passkeys of the device, and a Passkey chosen there signs in
    Given this device holds the Passkey of "pia.passkey@example.test"
    When a visitor who is not signed in opens the operational application
    Then the sign-in is offered
    And the email address offers the Passkeys of this device
    And the password is not asked for
    When the Staff User chooses the Passkey that this device offers on the email address
    Then the dashboard of "Zomerkamp 2027" is shown
    And no reminder is shown
    And the Security Audit Log records the sign-in of "pia.passkey@example.test"
    And the moment of the last sign-in of "pia.passkey@example.test" is set

  @BR-010
  Scenario: The device chooses the Passkey among its own, not from the email address entered
    Given this device holds the Passkey of "pia.passkey@example.test"
    When the Staff User enters the email address "sam.staff@example.test"
    And the Staff User chooses the Passkey that this device offers on the email address
    Then the dashboard of "Zomerkamp 2027" is shown
    And the Security Audit Log records the sign-in of "pia.passkey@example.test"
    And the Security Audit Log records no sign-in of "sam.staff@example.test"

  @BR-010 @A4 @BR-005
  Scenario: A Passkey chosen in the autofill that no User Account is linked to is refused as a wrong password
    Given this device holds a Passkey the platform does not know
    When a visitor who is not signed in opens the operational application
    And the Staff User chooses the Passkey that this device offers on the email address
    Then the sign-in is refused with the message "Aanmelden mislukt. Controleer je gegevens en probeer opnieuw."
    And no dashboard is shown
    And the email address offers the Passkeys of this device

  @A7 @BR-002 @BR-008 @C-012 @NFR-014
  Scenario: The fifth failure within 15 minutes blocks password sign-in and is reported to every Platform Host
    Given password sign-in for "sam.staff@example.test" has failed 4 times
    When the Staff User signs in as "sam.staff@example.test" with a wrong password
    Then the sign-in is refused with the message "Te veel mislukte pogingen. Probeer opnieuw over 15 minuten."
    And the Security Audit Log records a Failed Sign-in for "sam.staff@example.test"
    And password sign-in for "sam.staff@example.test" is blocked for 15 minutes
    And every Platform Host receives the acknowledgement-only notification "Aanmelden met wachtwoord voor het account van Sam Staff is geblokkeerd op <moment> na 5 mislukte pogingen. De blokkering duurt 15 minuten en stopt vanzelf; het account uitschakelen is een aparte beslissing."
    And every Platform Host is sent an email with the subject "Aanmelden geblokkeerd" and the text "Aanmelden met wachtwoord voor het account van Sam Staff is geblokkeerd op <moment> na 5 mislukte pogingen. De blokkering duurt 15 minuten en stopt vanzelf; het account uitschakelen is een aparte beslissing."
    And the User Account of "sam.staff@example.test" is still in status "Active"

  @A7 @BR-002
  Scenario: During a block even the right password and second factor are refused, and the block is not extended
    Given password sign-in for "sam.staff@example.test" is blocked
    When the Staff User signs in as "sam.staff@example.test" with the right password and second factor
    Then the sign-in is refused with the message "Te veel mislukte pogingen. Probeer opnieuw over 15 minuten."
    And no dashboard is shown
    And the Security Audit Log records a Failed Sign-in for "sam.staff@example.test"
    And 0 failed password sign-ins count for "sam.staff@example.test"
    And the block of "sam.staff@example.test" still ends 15 minutes after the fifth failure

  @A7 @BR-002
  Scenario: An attempt less than 15 minutes after the fifth failure is blocked
    Given password sign-in for "sam.staff@example.test" is blocked
    And the fifth failure for "sam.staff@example.test" was 14 minutes and 59 seconds ago
    When the Staff User signs in as "sam.staff@example.test" with the right password and second factor
    Then the sign-in is refused with the message "Te veel mislukte pogingen. Probeer opnieuw over 15 minuten."

  @A14 @A7 @BR-002
  Scenario: A block that starts while the Recovery Code is asked for refuses the right Recovery Code
    When the Staff User enters the email address "rik.herstel@example.test" and the right password
    And the Staff User chooses "Herstelcode gebruiken"
    And password sign-in for "rik.herstel@example.test" becomes blocked from another browser
    And the Staff User enters the Recovery Code "abcde23456"
    Then the sign-in is refused with the message "Te veel mislukte pogingen. Probeer opnieuw over 15 minuten."
    And no dashboard is shown
    And the Recovery Code "abcde23456" of "rik.herstel@example.test" is still unused

  @A2 @A7 @BR-002
  Scenario: A block that starts while the code is asked for refuses the right code
    When the Staff User enters the email address "sam.staff@example.test" and the right password
    Then the Staff User is asked for the verification code
    When password sign-in for "sam.staff@example.test" becomes blocked from another browser
    And the Staff User enters the right verification code
    Then the sign-in is refused with the message "Te veel mislukte pogingen. Probeer opnieuw over 15 minuten."
    And no dashboard is shown

  @BR-002
  Scenario: An attempt 15 minutes after the fifth failure is not blocked
    Given password sign-in for "sam.staff@example.test" is blocked
    And the fifth failure for "sam.staff@example.test" was 15 minutes and 0 seconds ago
    When the Staff User signs in as "sam.staff@example.test" with the right password and second factor
    Then the dashboard of "Zomerkamp 2027" is shown

  @BR-002
  Scenario: A failure 15 minutes old no longer counts toward a block
    Given password sign-in for "sam.staff@example.test" has failed 4 times
    And those failures are 15 minutes old
    When the Staff User signs in as "sam.staff@example.test" with a wrong password
    Then the sign-in is refused with the message "Aanmelden mislukt. Controleer je gegevens en probeer opnieuw."
    And 1 failed password sign-in counts for "sam.staff@example.test"

  @A7 @BR-002
  Scenario: Four failures less than 15 minutes old still count toward a block
    Given password sign-in for "sam.staff@example.test" has failed 4 times
    And those failures are 14 minutes and 59 seconds old
    When the Staff User signs in as "sam.staff@example.test" with a wrong password
    Then the sign-in is refused with the message "Te veel mislukte pogingen. Probeer opnieuw over 15 minuten."

  @BR-002
  Scenario: A successful sign-in sets the count back to zero
    Given password sign-in for "sam.staff@example.test" has failed 4 times
    When the Staff User signs in as "sam.staff@example.test" with the right password and second factor
    Then 0 failed password sign-ins count for "sam.staff@example.test"

  @BR-002
  Scenario: Failures count per email address, ignoring upper and lower case
    Given password sign-in for "Sam.Staff@Example.test" has failed 4 times
    When the Staff User signs in as "sam.staff@example.test" with a wrong password
    Then the sign-in is refused with the message "Te veel mislukte pogingen. Probeer opnieuw over 15 minuten."

  @A7 @BR-002 @BR-005
  Scenario: An email address without a User Account is blocked in the same way, without a report
    Given password sign-in for "niemand@example.test" has failed 4 times
    When the Staff User signs in as "niemand@example.test" with a wrong password
    Then the sign-in is refused with the message "Te veel mislukte pogingen. Probeer opnieuw over 15 minuten."
    And password sign-in for "niemand@example.test" is blocked for 15 minutes
    And no Platform Host is told about a block

  @A7
  Scenario: The block report stands when the Email Service does not accept its email
    Given password sign-in for "sam.staff@example.test" has failed 4 times
    And the Email Service does not accept emails
    When the Staff User signs in as "sam.staff@example.test" with a wrong password
    Then the sign-in is refused with the message "Te veel mislukte pogingen. Probeer opnieuw over 15 minuten."
    And every Platform Host receives the acknowledgement-only notification "Aanmelden met wachtwoord voor het account van Sam Staff is geblokkeerd op <moment> na 5 mislukte pogingen. De blokkering duurt 15 minuten en stopt vanzelf; het account uitschakelen is een aparte beslissing."

  @BR-005
  Scenario: A password sign-in takes the same time whether or not the email address belongs to an active User Account
    When password sign-ins are measured, each for another email address: 20 without a User Account, 20 of User Accounts that are not active, and 20 with a wrong password for active User Accounts
    Then the median answer times differ from each other by less than 100 ms

  @BR-005
  Scenario: An attempt that starts a block takes the same time whether or not the email address belongs to a User Account
    When attempts that start a block are measured, each for another email address: 20 of User Accounts and 20 without a User Account
    Then the median answer times differ from each other by less than 100 ms

  @A5 @BR-006 @BR-007 @NFR-009 @C-012
  Scenario: A sign-in from a new device sends the sign-in notification
    Given the Staff User uses a browser that reports "Mozilla/5.0 (Macintosh; Intel Mac OS X 14_5; rv:128.0) Gecko/20100101 Firefox/128.0"
    When the Staff User signs in as "sam.staff@example.test" with the right password and second factor
    Then the dashboard of "Zomerkamp 2027" is shown
    And the sign-in notification is sent to "sam.staff@example.test" with the subject "Nieuwe aanmelding bij Bar op Kamp" and the text "Dag Sam Staff, je account is aangemeld op <moment> vanaf Firefox op macOS. Was jij dit niet? Neem dan contact op met een Platform Host."

  @BR-006
  Scenario: A second sign-in from the same browser sends no sign-in notification
    Given "sam.staff@example.test" has signed in from this browser before
    When the Staff User signs in as "sam.staff@example.test" with the right password and second factor
    Then the dashboard of "Zomerkamp 2027" is shown
    And no sign-in notification is sent

  @BR-006
  Scenario: Another browser is a new device
    Given "sam.staff@example.test" has signed in from this browser before
    And the Staff User uses another browser
    When the Staff User signs in as "sam.staff@example.test" with the right password and second factor
    Then a sign-in notification is sent to "sam.staff@example.test"

  @BR-006
  Scenario: A browser is known separately for each User Account
    Given "sam.staff@example.test" has signed in from this browser before
    When the Staff User signs in as "lars.laatst@example.test" with the right password and second factor
    Then a sign-in notification is sent to "lars.laatst@example.test"

  @BR-006
  Scenario: A device not used for a year is a new device again
    Given "sam.staff@example.test" has signed in from this browser before
    And the last sign-in of "sam.staff@example.test" from this browser was 365 days ago
    When the Staff User signs in as "sam.staff@example.test" with the right password and second factor
    Then a sign-in notification is sent to "sam.staff@example.test"

  @BR-006
  Scenario: A device used within the year stays known
    Given "sam.staff@example.test" has signed in from this browser before
    And the last sign-in of "sam.staff@example.test" from this browser was 364 days ago
    When the Staff User signs in as "sam.staff@example.test" with the right password and second factor
    Then no sign-in notification is sent
    And this browser stays known to "sam.staff@example.test" for another year

  @A10 @BR-006
  Scenario: When the Email Service does not accept the sign-in notification, the next sign-in sends it again
    Given the Email Service does not accept emails
    When the Staff User signs in as "sam.staff@example.test" with the right password and second factor
    Then the dashboard of "Zomerkamp 2027" is shown
    When the Email Service accepts emails again
    And the Staff User signs in as "sam.staff@example.test" with the right password and second factor
    Then a sign-in notification is sent to "sam.staff@example.test"

  @BR-007
  Scenario Outline: The sign-in notification names the browser and operating system from the table
    Given the Staff User uses a browser that reports "<the browser reports>"
    When the Staff User signs in as "sam.staff@example.test" with the right password and second factor
    Then the sign-in notification names the device "<device>"

    Examples:
      | the browser reports                                                                                                             | device                                         |
      | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36 Edg/126.0.0.0  | Edge op Windows                                |
      | Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36 OPR/111.0.0.0  | onbekende browser op Windows                   |
      | Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) SamsungBrowser/25.0 Chrome/121.0.0.0 Mobile Safari/537.36 | onbekende browser op Android                 |
      | Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36          | Chrome op Android                              |
      | Mozilla/5.0 (iPhone; CPU iPhone OS 17_5 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) CriOS/126.0 Mobile/15E148 Safari/604.1 | Chrome op iOS                           |
      | Mozilla/5.0 (iPhone; CPU iPhone OS 17_5 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.5 Mobile/15E148 Safari/604.1 | Safari op iOS                          |
      | Mozilla/5.0 (iPad; CPU OS 17_5 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) FxiOS/127.0 Mobile/15E148 Safari/605.1.15 | Firefox op iPadOS                             |
      | Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.5 Safari/605.1.15          | Safari op macOS                                |
      | Mozilla/5.0 (X11; Linux x86_64; rv:128.0) Gecko/20100101 Firefox/128.0                                                          | Firefox op Linux                               |
      | Lynx/2.9.0 libwww-FM/2.14                                                                                                       | onbekende browser op onbekend besturingssysteem |

  @A6
  Scenario: A Staff User without an Activity is signed in and told so
    When the Staff User signs in as "nina.nieuw@example.test" with the right password and second factor
    Then the Staff User is signed in and sees the message "Er is je nog geen activiteit toegewezen."
    And the platform functions are not offered

  @A6
  Scenario: A Platform Host without an Activity also sees the platform functions
    When the Staff User signs in as "paula.host@example.test" with the right password and second factor
    Then the Staff User is signed in and sees the message "Er is je nog geen activiteit toegewezen."
    And the platform functions are offered

  @BR-004
  Scenario: An Anonymised Activity selected last is not selected again; the only other Activity is
    When the Staff User signs in as "anouk.anoniem@example.test" with the right password and second factor
    Then the dashboard of "Zomerkamp 2027" is shown
    And "Zomerkamp 2027" is remembered as the Activity selected last of "anouk.anoniem@example.test"

  @A9 @BR-004
  Scenario: A Staff User with several Activities and none selected last chooses one
    When the Staff User signs in as "lena.leider@example.test" with the right password and second factor
    Then the Staff User is asked to choose one of "Winterkamp 2027" and "Zomerkamp 2027"
    And no dashboard is shown
    And the platform functions are not offered
    When the Staff User chooses "Winterkamp 2027"
    Then the dashboard of "Winterkamp 2027" is shown
    And "Winterkamp 2027" is remembered as the Activity selected last of "lena.leider@example.test"

  @A9 @NFR-015
  Scenario: A Platform Host with several Activities keeps the platform functions while choosing one
    When the Staff User signs in as "hugo.host@example.test" with the right password and second factor
    Then the Staff User is asked to choose one of "Zomerkamp 2027" and "Winterkamp 2027"
    And no dashboard is shown
    And the platform functions are offered

  @BR-004
  Scenario: The Activity selected last is selected again
    When the Staff User signs in as "lars.laatst@example.test" with the right password and second factor
    Then the dashboard of "Winterkamp 2027" is shown

  @BR-004
  Scenario: The Activity selected last is not selected again when the Staff User no longer has a role in it
    Given "lars.laatst@example.test" no longer holds a role in "Winterkamp 2027"
    When the Staff User signs in as "lars.laatst@example.test" with the right password and second factor
    Then the dashboard of "Zomerkamp 2027" is shown
    And "Zomerkamp 2027" is remembered as the Activity selected last of "lars.laatst@example.test"

  @BR-003
  Scenario: A Pending Assignment for the email address becomes an active role at sign-in
    When the Staff User signs in as "pim.pending@example.test" with the right password and second factor
    Then "pim.pending@example.test" holds the role "Member" in "Winterkamp 2027"
    And no Pending Assignment remains for "pim.pending@example.test"
    And the Security Audit Log records the role change of "pim.pending@example.test" to "Member" in "Winterkamp 2027"
    And the dashboard of "Winterkamp 2027" is shown

  @BR-003
  Scenario: A Pending Assignment as Primary Supervisor replaces the Primary Supervisor, who stays a Member
    When the Staff User signs in as "bo.baas@example.test" with the right password and second factor
    Then "bo.baas@example.test" holds the role "Primary Supervisor" in "Paaskamp 2027"
    And "pieter.primair@example.test" holds the role "Member" in "Paaskamp 2027"
    And the Security Audit Log records the role change of "bo.baas@example.test" to "Primary Supervisor" in "Paaskamp 2027"
    And the Security Audit Log records the role change of "pieter.primair@example.test" to "Member" in "Paaskamp 2027"

  @BR-003
  Scenario: A replaced Primary Supervisor who loses all access no longer sees the Activity's notifications
    When the Staff User signs in as "kim.kerst@example.test" with the right password and second factor
    Then "kim.kerst@example.test" holds the role "Primary Supervisor" in "Kerstkamp 2027"
    And "karel.kerst@example.test" holds no role in "Kerstkamp 2027"
    And the Security Audit Log records that the access of "karel.kerst@example.test" to "Kerstkamp 2027" was removed
    And the notifications of "karel.kerst@example.test" about "Kerstkamp 2027" are hidden

  @BR-003
  Scenario: The notification that an Activity has no Primary Supervisor is closed when one signs in
    When the Staff User signs in as "hanne.herfst@example.test" with the right password and second factor
    Then "hanne.herfst@example.test" holds the role "Primary Supervisor" in "Herfstkamp 2027"
    And the notification that "Herfstkamp 2027" has no Primary Supervisor is closed as "Completed Elsewhere"

  @BR-002 @BR-004 @BR-009
  Scenario: A Staff User signs in with a Passkey through the same step 6 as a password, without a reminder
    Given password sign-in for "pia.passkey@example.test" has failed 2 times
    And this device holds the Passkey of "pia.passkey@example.test"
    When the Staff User signs in with the Passkey on this device
    Then the dashboard of "Zomerkamp 2027" is shown
    And no reminder is shown
    And the screen shows the message "Je hebt tweestapsverificatie nog niet ingeschakeld." with the choice "Nu instellen"
    And the Security Audit Log records the sign-in of "pia.passkey@example.test"
    And the moment of the last sign-in of "pia.passkey@example.test" is set
    And 0 failed password sign-ins count for "pia.passkey@example.test"
    And "Zomerkamp 2027" is remembered as the Activity selected last of "pia.passkey@example.test"
    And a sign-in notification is sent to "pia.passkey@example.test"
    And the Passkey of "pia.passkey@example.test" holds the signature counter the device reported
    And the Passkey of "pia.passkey@example.test" was last used now

  @A4 @BR-005
  Scenario: A Passkey that no User Account is linked to is refused with the same message as a wrong password
    Given this device holds a Passkey the platform does not know
    When the Staff User signs in with the Passkey on this device
    Then the sign-in is refused with the message "Aanmelden mislukt. Controleer je gegevens en probeer opnieuw."
    And no dashboard is shown
    And the Security Audit Log records a Failed Sign-in without a User Account

  @A4 @BR-002 @BR-005
  Scenario: The Passkey of a User Account that is not active is refused with the same message, and the status stays
    Given this device holds the Passkey of "dora.disabled@example.test"
    When the Staff User signs in with the Passkey on this device
    Then the sign-in is refused with the message "Aanmelden mislukt. Controleer je gegevens en probeer opnieuw."
    And no dashboard is shown
    And the Security Audit Log records a Failed Sign-in for "dora.disabled@example.test"
    And the User Account of "dora.disabled@example.test" is still in status "Disabled"
    And 0 failed password sign-ins count for "dora.disabled@example.test"

  @A8 @BR-002
  Scenario: A Passkey the Staff User does not confirm signs no one in, records nothing and does not count
    Given this device holds the Passkey of "pia.passkey@example.test"
    When the Staff User does not confirm the Passkey on this device
    Then the sign-in is refused with the message "Aanmelden is niet voltooid. Kies een manier om aan te melden."
    And the sign-in is offered
    And no dashboard is shown
    And the Security Audit Log records no sign-in of "pia.passkey@example.test"
    And no Failed Sign-in is recorded for "pia.passkey@example.test"
    And 0 failed password sign-ins count for "pia.passkey@example.test"

  @A8 @BR-002
  Scenario: A Passkey whose signature does not hold signs no one in and records nothing
    Given this device holds the Passkey of "pia.passkey@example.test"
    When the device answers with a signature that does not belong to the Passkey
    Then the sign-in is refused with the message "Aanmelden is niet voltooid. Kies een manier om aan te melden."
    And no dashboard is shown
    And the Security Audit Log records no sign-in of "pia.passkey@example.test"
    And no Failed Sign-in is recorded for "pia.passkey@example.test"
    And 0 failed password sign-ins count for "pia.passkey@example.test"
