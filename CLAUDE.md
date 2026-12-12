# CLAUDE.md

## Git rule
- Never commit or push unless the user explicitly says so or gives a new instruction. Leave changes uncommitted in the working tree for review. This applies to all threads and sessions.
- When asked to commit, make atomic commits with descriptive messages.
- Before every commit, run the `pre-commit-check` skill (build and tests, which the hook also enforces, plus the requirements checklist). Never commit if it reports a violation.

## Stack (Java only, `java/` folder)
- Java 17, Maven.
- Light hexagonal architecture: `domain` / `application` / `adapter` (in: REST, out: persistence).
- No Spring, no JPA, no servlets. Manual DI in a single `App` class (composition root).
- HTTP server: undertow-core. JSON: Jackson. Persistence: plain JDBC.
