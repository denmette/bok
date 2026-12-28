# Markers of cucumber-use-case-test

The rows this skill keeps in the Markers table of the stack file (`docs/architecture/stack.md`). Copy them exactly.

| Layer | Skill                  | Kind | Marker to grep for |
|-------|------------------------|------|--------------------|
| UI    | cucumber-use-case-test | Test | Gherkin tags: `@UC-XXX` on the Feature; on a scenario `@A1` … for an alternative flow, `@BR-YYY` for a business rule of the use case, `@NFR-XXX`/`@C-XXX` for a requirement whose limit it checks; a scenario without a flow tag covers the Main Success Scenario |
| UI    | cucumber-use-case-test | Name | `src/test/resources/features/UC-XXX-<use-case-name>.feature` with `Feature: UC-XXX <Use Case Name>`; steps in `dev.casteels.baropkamp.usecase.<area>.<UseCaseName>Steps`, run by `UseCaseScenariosTest` |
