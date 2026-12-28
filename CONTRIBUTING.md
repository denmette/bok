# Contributing to Bar op Kamp

Thank you for your interest in Bar op Kamp. This guide explains how the project works and what a contribution needs.

## Before you start

- **Open an issue first** for anything larger than a small fix, so the change can be discussed before you spend time
  on it.
- **Specification first.** Behaviour is specified in [`docs/`](docs) before it is built: requirements, glossary, use
  cases and the entity model. A change of behaviour starts with a change of its use case, not with the code. The
  project follows the [AI Unified Process](https://unifiedprocess.ai).
- **Use the glossary.** Names in code, documents and commits use the terms of [`docs/glossary.md`](docs/glossary.md),
  never a word from its Avoid column.

## Development setup

You need JDK 25 and Docker. Build and run every test with:

```bash
./mvnw verify
```

See the [README](README.md#build-and-test) for the other commands.

## Making a change

1. Fork the repository and create a branch from `main`.
2. Keep the change focused: one use case, one fix or one improvement per pull request.
3. Add or update tests. Every business rule a change enforces carries a marker comment directly above the code that
   enforces it:

   ```java
   // UC-009 BR-001: ...
   ```

4. Make sure `./mvnw verify` passes.
5. Open a pull request against `main` and describe what changes and why. Link the issue and the use cases it touches.

## Commit messages

Commits follow [Conventional Commits](https://www.conventionalcommits.org):

```text
<type>(<optional scope>): <summary in the imperative, lower case>
```

| Type       | Use for                                           |
|------------|---------------------------------------------------|
| `feat`     | New behaviour                                     |
| `fix`      | A bug fix                                         |
| `docs`     | Specification and documentation                   |
| `test`     | Tests only                                        |
| `refactor` | Code changes that keep the behaviour              |
| `build`    | Maven, dependencies, wrapper                      |
| `ci`       | GitHub Actions and other automation               |
| `chore`    | Anything else that touches no code or behaviour   |

Examples: `feat(account): create user account (UC-009)`, `docs: approve UC-009 Create User Account`.

## History

The `main` branch keeps a linear history: pull requests are rebased or squashed, never merged with a merge commit.
Rebase your branch on `main` rather than merging `main` into it.

## Code style

- Java 25, with the root package `dev.casteels.baropkamp` and one package per business area; Vaadin views live in the
  `ui` subpackage of their area.
- Database changes are new Flyway migrations in `src/main/resources/db/migration`; never edit a migration that has
  been merged.
- Database access goes through jOOQ classes generated from the migrations; no hand-written SQL strings.
- Documentation and code are written in English.

## Privacy

The product handles personal data of minors. Never commit real personal data, production exports, credentials or
secrets, not even in tests: use invented test data.

## License

By contributing, you agree that your contributions are licensed under the
[GNU Lesser General Public License v3.0 or later](LICENSE), the license of this project.
