# AGENTS.md

Guidance for coding agents (Claude Code, Codex, Copilot and others) working on Bar op Kamp. Read it before changing
anything. The [README](README.md) and [CONTRIBUTING.md](CONTRIBUTING.md) apply as well.

## What this project is

A platform for youth activities with real-value digital Wallets and bar sales. The product is specified before it is
built, with the AI Unified Process: the documents under `docs/` are the source of truth, and code realizes them.

## Where things are

| Path                                  | Content                                                              |
|---------------------------------------|----------------------------------------------------------------------|
| `docs/vision.md`                      | Product vision                                                       |
| `docs/requirements.md`                | Requirements (`FR-`, `NFR-`, `C-`) and the decision traceability table |
| `docs/glossary.md`                    | Domain terms and the words to avoid                                  |
| `docs/use_cases.puml`                 | Use case diagram; colours show the status of each specification      |
| `docs/use_cases/UC-XXX-*.md`          | Use case specifications with business rules `BR-XXX`                 |
| `docs/entity_model.md`                | Entities, attributes, constraints                                    |
| `docs/open_questions.md`              | Product decisions (`OQ-XXX`) and open questions                      |
| `docs/architecture/stack.md`          | Layers, layer skills, module layout, commands, markers               |
| `docs/architecture/decisions/`        | Architecture decision records (`ADR-XXX`)                            |
| `src/main/java/dev/casteels/baropkamp/` | Code, one package per business area, Vaadin views in `<area>.ui`   |
| `src/main/resources/db/migration/`    | Flyway migrations                                                    |
| `src/test/resources/features/`        | Use case scenarios in Gherkin, one `UC-XXX-*.feature` per use case   |

## Commands

| Purpose                     | Command                                            |
|-----------------------------|----------------------------------------------------|
| Build, all tests            | `./mvnw verify`                                    |
| Unit tests                  | `./mvnw test`                                      |
| Use case scenarios          | `./mvnw test -Dtest=UseCaseScenariosTest`          |
| End-to-end tests            | `./mvnw verify -Pe2e`                              |
| Build without Docker        | `./mvnw verify -Djooq.codegen.skip=true -DskipITs` |

Java 25 and Docker are required: jOOQ code generation and the integration tests run PostgreSQL with Testcontainers.
Always use `./mvnw`, never a locally installed Maven.

## Rules

### Specification

- Implement only use cases whose `**Status:**` is `Approved` or later. A `Draft` or `Reviewed` use case is not ready.
- Never invent business rules or product decisions. When the specification is silent or ambiguous, stop and ask, or
  record the question in `docs/open_questions.md`; do not guess.
- Never edit a specification to make code pass. A change of behaviour starts in the use case.
- A product decision is recorded as an `OQ-XXX` entry with status Resolved, the person who answered it and the date,
  and gets a row in the decision traceability table of `docs/requirements.md`.
- Use the glossary's terms everywhere, in code as well; never a word from its Avoid column.
- Say "platform", never "organisation", and never "household".
- Do not cite GDPR article numbers.
- Keep optional modules out of the MVP.
- Write documentation and code in English.

### Code

- Follow the layers of `docs/architecture/stack.md`: Flyway migration, jOOQ repository, Spring service, Vaadin Flow
  view. Vaadin views call the services directly; there is no REST API.
- Give every class one job, changed for one use case and one actor; split a class by job when a second one
  arrives, never by line count.
- Keep dependencies pointing one way: views on services, services on repositories and components, never back;
  no cycle between packages. Shared screens (the layout, the menu) know no feature: a view declares its own
  menu entry with `@Menu`.
- Make code open for extension only where a second variant exists or the specification names one; otherwise keep
  it closed and concrete. An interface needs a second implementation (a test fake counts) or an outside
  boundary, and holds only the methods every caller needs.
- Mark every business rule directly above the code that enforces it: `// UC-XXX BR-YYY: <short description>`.
- New schema changes are new migrations; never edit a migration that was committed.
- Query with the generated jOOQ classes; no SQL strings for what the DSL can express.
- Never put real personal data, secrets or credentials in code, tests or configuration.
- Write the tests of a use case as Gherkin scenarios in `src/test/resources/features/UC-XXX-*.feature`, following
  the skill `.agents/skills/cucumber-use-case-test/SKILL.md`: tagged `@UC-XXX`, `@A1` … and `@BR-YYY`, with
  expected values taken from the use case, never from the code.

### Git

- `main` keeps a linear history: no merge commits.
- Use Conventional Commits (`feat`, `fix`, `docs`, `test`, `refactor`, `build`, `ci`, `chore`), one logical change
  per commit.
- Commit or push only when the user asks.
- No AI attribution lines in commit messages or pull requests.
- A status change of a use case (`Reviewed`, `Approved`, ...) is a commit of its own, together with the matching
  colour in `docs/use_cases.puml`.

## Checks before you finish

- `./mvnw verify` passes.
- For changes to feature files, `python3 .agents/skills/cucumber-use-case-test/scripts/check_features.py` reports no
  errors.
- For changes under `docs/`, the AI Unified Process checks pass: the strict use case validator, the specification lint
  and the PlantUML syntax check of `docs/use_cases.puml`.
  `scripts/check-docs.sh` runs all of them, with the feature file checker.
