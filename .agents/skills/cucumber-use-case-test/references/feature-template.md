# Feature File Template

The structure of a feature file. `UC-009-create-user-account.feature` in `src/test/resources/features/` is the
complete example.

```gherkin
# Scenarios of docs/use_cases/UC-XXX-<use-case-name>.md.
# Tags: @UC-XXX for the use case, @A1 ... for an alternative flow, @BR-XXX for a business rule of this
# use case, @NFR-XXX and @C-XXX for a requirement whose limit the scenario checks.
@UC-XXX
Feature: UC-XXX <Use Case Name from the diagram>
  As a <Primary Actor>, I <Goal>.

  Background:
    Given the <Primary Actor> "<name>" with email address "<address>@example.test" is signed in
    And the browser prefers English

  Scenario: <the goal achieved, in business words>
    When the <Primary Actor> <does what the main success scenario's steps do, with the data>
    Then the confirmation "<message from the specification, placeholders filled>" is shown
    And <each success postcondition, read back from the persisted state>

  @BR-001
  Scenario: <the rule allows ...>
    ...

  @A1 @BR-001
  Scenario: <the rule refuses ...: the outcome of A1>
    Given <the state that triggers A1, from the test data>
    When the <Primary Actor> <does the step A1 branches from>
    Then the message "<message of A1>" is shown
    And <each failure postcondition that holds: nothing created, nothing sent>

  @A2
  Scenario Outline: <an input is refused>
    When the <Primary Actor> <enters> "<value>"
    Then the <input> is refused with the message "<message>"

    Examples:
      | value | message |
      | ...   | ...     |

  @A2
  Scenario: <the longest allowed value is accepted>
    ...

  @C-012
  Scenario: <the outcome in Dutch>
    Given the browser prefers Dutch
    ...

  Scenario: A <Primary Actor> reaches <Use Case Name>
    When the <Primary Actor> opens <Use Case Name>
    Then <Use Case Name> is shown

  Scenario: Only a <Primary Actor> reaches <Use Case Name>
    Given a member with email address "<address>@example.test" is signed in
    When they open <Use Case Name>
    Then <Use Case Name> is not shown
```

Words in angle brackets are filled from the specification; the rest is the shape every feature file has.
