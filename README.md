# Bar op Kamp

[![Build](https://github.com/denmette/bok/actions/workflows/build.yml/badge.svg)](https://github.com/denmette/bok/actions/workflows/build.yml)
[![License: LGPL v3](https://img.shields.io/badge/License-LGPL_v3-blue.svg)](LICENSE)

A platform for youth activities, such as camps, courses and weekends, that replaces paper bar cards, tick lists and
cash at the bar. Participants get a real-value digital Wallet, Supervisors run the bar and approve exceptions from
anywhere, and personal data is anonymised automatically once an Activity is over.

## Status

The specification is in progress and the first use cases are being implemented. See
[`docs/vision.md`](docs/vision.md) for the product vision.

## Documentation

The project follows the [AI Unified Process](https://unifiedprocess.ai). Everything the code implements is specified
under [`docs/`](docs):

| Document                                                     | Content                                                 |
|--------------------------------------------------------------|---------------------------------------------------------|
| [`docs/vision.md`](docs/vision.md)                           | Problem, solution and scope                             |
| [`docs/requirements.md`](docs/requirements.md)               | Functional and non-functional requirements, constraints |
| [`docs/glossary.md`](docs/glossary.md)                       | Domain terms and the words to avoid                     |
| [`docs/use_cases.puml`](docs/use_cases.puml)                 | Use case diagram, coloured by specification status      |
| [`docs/use_cases/`](docs/use_cases)                          | One specification per use case (`UC-XXX`)               |
| [`docs/entity_model.md`](docs/entity_model.md)               | Entities, attributes and constraints                    |
| [`docs/open_questions.md`](docs/open_questions.md)           | Product decisions and the questions still open          |
| [`docs/architecture/stack.md`](docs/architecture/stack.md)   | Technical layers and the commands to build and test     |

## Tech stack

| Layer       | Technology                                      |
|-------------|-------------------------------------------------|
| Runtime     | Java 25                                         |
| Framework   | Spring Boot 4                                   |
| UI          | Vaadin Flow 25                                  |
| Persistence | jOOQ, with classes generated from the migrations |
| Migrations  | Flyway                                          |
| Database    | PostgreSQL                                      |
| Build       | Maven 4, through the Maven Wrapper              |
| Tests       | JUnit, Testcontainers, Vaadin Browserless, Playwright (Drama Finder) |

## Getting started

### Prerequisites

- JDK 25
- Docker: jOOQ code generation and the integration tests start PostgreSQL in a container with Testcontainers, and
  a local run starts the services of `compose.yaml`

No Maven installation is needed: `./mvnw` downloads the version the project uses.

### Build and test

| Purpose                     | Command                                      |
|-----------------------------|----------------------------------------------|
| Build, all tests            | `./mvnw verify`                              |
| Unit tests only             | `./mvnw test`                                |
| End-to-end tests            | `./mvnw verify -Pe2e`                        |
| Production build            | `./mvnw package -Pproduction`                |
| Build without Docker        | `./mvnw verify -Djooq.codegen.skip=true -DskipITs` |

### Run

```bash
./mvnw spring-boot:run        # empty database
./mvnw spring-boot:test-run   # with the test data of src/test/resources/db/migration
```

The application encrypts the secrets of Second Factors with a key from the settings (C-024, ADR-003) and does not
start without it. Set `SECOND_FACTOR_KEY` to 32 random bytes in Base64, for example `openssl rand -base64 32`, and
keep it with the other secrets of the installation: a lost key makes every Second Factor unusable. The tests and
`spring-boot:test-run` use a fixed key that exists only for them, in `src/test/resources/config/application.properties`.

Spring Boot starts the services of `compose.yaml` itself and connects to them: PostgreSQL, and Mailpit as the Email
Service, which catches every email at <http://localhost:8025>. This needs the `docker` command with Compose v2;
with Podman, install the Docker CLI and the Compose plugin (`brew install docker docker-compose`) and point
`DOCKER_HOST` at the Podman socket. Open the application at <http://localhost:8080>.

With the test data, every test User Account signs in with the password and the Second Factor secret that
`src/test/resources/db/migration/R__uc011_sign_in.sql` names; add the secret to an authenticator app to get the
codes. `paula.host@example.test` is a Platform Host, `lena.leider@example.test` has two Activities to choose from,
and the `*.wachtwoord@example.test` accounts have no Second Factor yet, to try the reminder and the setup.

## Project layout

```text
docs/                               specification (see above)
src/main/java/dev/casteels/baropkamp/
    <feature>/                      services and repositories per business area
    <feature>/ui/                   Vaadin Flow views
src/main/resources/db/migration/    Flyway migrations
src/test/java/dev/casteels/baropkamp/
                                    tests, mirroring the main packages
```

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md).

## License

Copyright © 2026 Maarten Casteels.

Bar op Kamp is free software: you can redistribute it and/or modify it under the terms of the GNU Lesser General
Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any
later version. See [LICENSE](LICENSE) for the GNU Lesser General Public License and [COPYING](COPYING) for the GNU
General Public License it builds on.

The fonts Fredoka and Nunito Sans in `src/main/resources/META-INF/resources/css/fonts` are licensed under the
SIL Open Font License 1.1; their license files sit next to them.

This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied
warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
