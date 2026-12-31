# Stack

**For the agent:** read before writing code. This file is the AI Unified Process record of the technical layers,
independent of how the team documents its architecture. The Layers table says which layer skill builds and tests
each technical layer: `/use-case-implement` runs the Skill column bottom-up, `/use-case-test` runs the Test skill
column from the integration layer up, and `/use-case-coverage` searches for the markers in the last table.

**Last updated:** 2026-12-28

## Layers

| Layer       | Technology                       | Skill              | Test skill              | Location                                   |
|-------------|----------------------------------|--------------------|-------------------------|--------------------------------------------|
| Migration   | Flyway, PostgreSQL               | `flyway-schema`    | –                       | `src/main/resources/db/migration`          |
| Persistence | jOOQ                             | `jooq-persistence` | `jooq-persistence-test` | `dev.casteels.baropkamp.<feature>`         |
| Client      | Spring RestClient                | `spring-client`    | `spring-client-test`    | `dev.casteels.baropkamp.<feature>`         |
| Service     | Spring Boot                      | `spring-service`   | `spring-service-test`   | `dev.casteels.baropkamp.<feature>`         |
| API         | –                                | –                  | –                       | –                                          |
| UI          | Vaadin Flow                      | `vaadin-flow-ui`   | `cucumber-use-case-test` | `dev.casteels.baropkamp.<feature>.ui`      |
| E2E         | Playwright for Java (Vaadin)     | –                  | `vaadin-e2e-test`       | `src/test/java/dev/casteels/baropkamp/e2e` |

The technologies follow the constraints of `docs/requirements.md`: Java 25 (C-001), Spring Boot (C-002), Vaadin Flow
(C-003), jOOQ (C-004), Flyway (C-005) and PostgreSQL (C-006). Vaadin Flow calls the service layer directly and is
the only entry point for people (C-007: no native app), so the project has no API layer. The Client layer serves the
Leaked Password Service (NFR-026) through its own contract, and the Email Service through SMTP with Spring Boot's mail
support: `EmailSender` is its one adapter, and the tests replace Spring's `JavaMailSender` behind it. The Identity
Provider of UC-050 is recorded once that use case is approved.

**Integration layer:**

| Use case offered through | Tested in | Test skill            |
|--------------------------|-----------|-----------------------|
| UI                       | UI        | `cucumber-use-case-test` |
| Service                  | Service   | `spring-service-test` |

A use case is tested in the first row its `**Layers:**` line names, or in the first row when it has no such line. The
time-triggered use cases of the Scheduler (UC-006, UC-029, UC-037, UC-039 and UC-044) are offered through the
service alone and name `Service` on their `**Layers:**` line. That layer's tests run in process
against the real database and exercise every layer below it, so `/use-case-test` runs its test skill and the ones
above it and writes no tests of their own for the layers below unless a run names them
(`/use-case-test UC-001 persistence`).

**Use case tests in Gherkin:** `cucumber-use-case-test` is this project's own test skill
(`.agents/skills/cucumber-use-case-test`, linked from `.claude/skills`), in place of `vaadin-flow-ui-test`. Its tests
run in process, real database: Gherkin scenarios, one feature file per use case under
`src/test/resources/features/`, run by Cucumber (`UseCaseScenariosTest`), with steps that drive the views through
Vaadin Browserless against the real services and PostgreSQL. Its checker,
`.agents/skills/cucumber-use-case-test/scripts/check_features.py`, traces every feature file to its use case.

**E2E scope:** Test cases only

`Test cases only`: browser tests are written for the TC-* journeys alone, and a use case is tested in its
integration layer.

## External systems

| System                  | Contract                                                                         | Location                         |
|-------------------------|----------------------------------------------------------------------------------|----------------------------------|
| Email Service           | SMTP, through Spring Boot mail (`spring.mail.*` in `application.properties`)    | `dev.casteels.baropkamp.email`   |
| Leaked Password Service | Have I Been Pwned Pwned Passwords range API, https://haveibeenpwned.com/API/v3#PwnedPasswords | `dev.casteels.baropkamp.account` |

## Module layout

Flat single Maven module with root package `dev.casteels.baropkamp`, one package per business area (for example
`account`, `activity`, `catalogue`, `participant`, `wallet`, `bar`, `anonymisation`). Each feature package holds its
service and repository classes, and its Vaadin Flow views in a `ui` subpackage. Flyway migrations live in
`src/main/resources/db/migration`; tests mirror the main packages under `src/test/java`.

## Commands

| Purpose            | Command                       |
|--------------------|-------------------------------|
| Build              | `./mvnw verify`               |
| Unit tests         | `./mvnw test`                 |
| Integration tests  | `./mvnw verify`               |
| Use case scenarios | `./mvnw test -Dtest=UseCaseScenariosTest` (report: `target/cucumber/use-cases.html`) |
| End-to-end tests   | `./mvnw verify -Pe2e`         |

## Markers

Each layer skill keeps its own rows here: on every run it checks that the rows for its layer match its marker
reference and corrects them. Do not edit the rows by hand; rerun the layer skill instead.

| Layer | Skill | Kind | Marker to grep for |
|-------|-------|------|--------------------|
| All   | –     | Code | `// UC-XXX BR-YYY:` directly above the method, query condition, or validator that enforces the rule |
| Migration | flyway-schema | Code | `-- UC-XXX BR-YYY:` directly above the `CHECK`, `UNIQUE`, index, or trigger that enforces the rule                    |
| Migration | flyway-schema | Name | `src/main/resources/db/migration/V*__*.sql`, named after the tables they change, never after a use case — search them by table and column |
| Persistence | jooq-persistence | Code | `// UC-XXX BR-YYY:` directly above the jOOQ `.where(...)`/`.and(...)` condition or query that enforces the rule |
| Persistence | jooq-persistence | Name | `<Aggregate>Repository` (`@Repository` with a `DSLContext`, or the adapter implementing that outbound port in a hexagonal layout), named after the aggregate root, never a use case |
| Client | spring-client | Code | `UC-XXX` in the Javadoc of the outbound port method that realizes a step or an alternative flow |
| Client | spring-client | Code | `// UC-XXX BR-YYY:` directly above an adapter check that enforces a rule of the external system |
| Client | spring-client | Name | `<System>Client` port interfaces; `<System>RestClient` / `<System>Publisher` adapters implementing them |
| Client | spring-client-test | Test | `@UseCase(id = "UC-XXX", scenario = "…")` on every adapter test method |
| Client | spring-client-test | Name | `<System>ClientTest` adapter tests; `<System>ClientFake` in the test sources |
| Service | spring-service | Code | `// UC-XXX BR-YYY:` directly above the service method or guard clause that enforces the rule         |
| Service | spring-service | Code | `UC-XXX` in the Javadoc of the public service method that realizes a step or an alternative flow     |
| Service | spring-service | Name | `<Entity>Service` classes annotated `@Service`; domain exceptions `<Reason>Exception`                 |
| UI    | vaadin-flow-ui | Code | `UC-XXX` in the view's class Javadoc (`/** UC-XXX <Use Case Name>. */`)                                 |
| UI    | vaadin-flow-ui | Code | `// UC-XXX BR-YYY:` directly above the `Binder` validator or UI guard that enforces the rule            |
| UI    | vaadin-flow-ui | Name | `@Route` view class `<Name>View` named after the use case (`ManagePersonsView` for "Manage Persons")    |
| UI    | cucumber-use-case-test | Test | Gherkin tags: `@UC-XXX` on the Feature; on a scenario `@A1` … for an alternative flow, `@BR-YYY` for a business rule of the use case, `@NFR-XXX`/`@C-XXX` for a requirement whose limit it checks; a scenario without a flow tag covers the Main Success Scenario |
| UI    | cucumber-use-case-test | Name | `src/test/resources/features/UC-XXX-<use-case-name>.feature` with `Feature: UC-XXX <Use Case Name>`; steps in `dev.casteels.baropkamp.usecase.<area>.<UseCaseName>Steps`, run by `UseCaseScenariosTest` |
| E2E   | – | Test | `UC-XXX NFR-008 /<route>`: the name of each dynamic test of `e2e/AccessibilityIT` (ADR-006), one per registered route, with the use case of the view's class Javadoc |

Known wrong label: `V003__create_sign_in_role_and_notification_tables.sql` marks the index
`activity_role_primary_supervisor_uk` as `UC-004 BR-003`; it enforces UC-004 BR-001. The migration is committed and
stays as it is.

Known wrong label: `V003__create_sign_in_role_and_notification_tables.sql` marks the check
`sign_in_method_password_ck` as `UC-011 BR-001: A password always comes with a second factor.`; BR-001 no longer
says so, and V004 replaced the check. The migration is committed and stays as it is.
