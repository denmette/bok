# ADR-001: Test use cases with Gherkin scenarios run by Cucumber

**Status:** Accepted
**Date:** 2026-12-28
**Requirements:** C-023, C-003

## Context

The use cases are the source of truth of the product, and their tests are the proof that the code realizes them.
C-023 asks that these tests are scenarios in plain language that a person reads without knowing the code, that name
the use case, alternative flow and business rule they check, and that run in every build. The first tests of UC-009
were a JUnit class with Vaadin Browserless, written by the `vaadin-flow-ui-test` skill of the AI Unified Process:
they ran, but only a developer could read them, and they named the specification only in `@UseCase` annotations.

The UI is Vaadin Flow (C-003), so the use cases offered through the UI are tested in the UI layer, in process against
the real services and PostgreSQL (the integration layer of `docs/architecture/stack.md`).

## Decision

- The tests of a use case offered through the UI are Gherkin scenarios in English, one feature file per use case,
  `src/test/resources/features/UC-XXX-<use-case-name>.feature`, titled `Feature: UC-XXX <Use Case Name>` as in the
  use case diagram.
- Scenarios are tagged `@UC-XXX` (on the Feature), `@A1` … for an alternative flow, `@BR-YYY` for a business rule,
  and `@NFR-XXX`/`@C-XXX` for a requirement whose limit they check; a scenario without a flow tag covers the Main
  Success Scenario. Steps use the glossary's terms and quote the specification's messages word for word.
- Cucumber runs them through the JUnit Platform (`UseCaseScenariosTest`); the step definitions drive the views with
  Vaadin Browserless against the real services and PostgreSQL, and replace only external systems.
- The scenarios replace the JUnit test class of a use case; a use case is not tested twice.
- The project's own skill `cucumber-use-case-test` (`.agents/skills/`) writes them, in place of `vaadin-flow-ui-test`,
  and its checker `check_features.py` verifies every feature file against the use case diagram, the specifications
  and the glossary.

## Consequences

- The product owner and others read what a use case's tests check, and the HTML report of each run
  (`target/cucumber/use-cases.html`) shows which scenarios pass.
- Every scenario traces to its use case, flow and rule by its tags; the checker reports a flow or rule without a
  scenario and a tag for a flow, rule or requirement the use case does not have.
- Step definitions are a second layer of test code to keep in step with the views; steps are shared in
  `ActorSteps` and reused before new ones are written.
- Cucumber is an extra test dependency (8.1.0, through its BOM), and the project maintains a test skill of its own
  instead of following updates of `vaadin-flow-ui-test`.
- **Alternatives considered:** keeping the browserless JUnit tests of `vaadin-flow-ui-test` (runnable, not readable
  by others); Gherkin scenarios next to the JUnit tests (two suites to keep in step); scenarios that call the
  service instead of the view (simpler steps, but the messages and Dutch texts of the screens untested); feature
  files in Dutch (against the rule that code and documentation are in English).
