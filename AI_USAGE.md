# AI usage

## Agent setup

Claude (Anthropic), used through Claude Code and claude.ai projects, as two agents with separate roles. I make all decisions, review every change and control all commits and pushes.

| Role | Model                      | What it does |
|------|----------------------------|--------------|
| Coordinator | Claude Opus 5.5            | Acts as an experienced technical product owner in banking, fintech and payments. Discusses requirements and design with me, challenges proposals, keeps decisions in one place and delegates implementation. |
| Developer | Claude Sonnet 5.5 (medium) | Acts as a senior Java backend engineer in banking, fintech and payments. Implements strictly through TDD, in small steps. |

Working rules:

- Characterization tests pin the existing calculator before any refactoring.
- The agents do not commit or push without my approval.
- All AI output is reviewed before it is accepted.

## Pre-commit check

A project skill and a Claude Code hook guard every commit the agents make.

- **Skill** `pre-commit-check` (`.claude/skills/pre-commit-check/SKILL.md`): a clean build with all tests, then a checklist of the requirements from the README and the recruiter email, each marked done, not yet or violated. A violation blocks the commit.
- **Hook** (`.claude/settings.json`, PreToolUse on Bash and PowerShell): when a command contains `git commit`, `hook.sh` runs `check.sh` (`mvn clean verify`, JDK 25, Java 17 target) and blocks the command if the build or a test fails. On success it reminds the agent to complete the checklist.

Limits: only the build and tests are enforced, the checklist is a reminder. The hook does not see commits made outside Claude Code, checks the working copy rather than the staged files, and also fires on commands that merely mention `git commit`.

## Cost

Claude Max 5x subscription (flat rate, list price USD 100 per month). No separate API spend.

## Tokens

Processed tokens are input + output + cache write. Totals come from the project usage page.

| | Processed tokens |
|--|--|
| Coordinator (discussion) | ~0.7M |
| Developer (implementation) | ~0.9M |
| **Total** | **~1.6M** |

Cache reads (~96.8M) are shown separately: they are the conversation context re-read on every turn, billed at a fraction of the price of input.

## Per-stage log

Developer figures are approximate, from local session logs. The coordinator is not split by stage.

| Stage | Decisions (discussion) | Implementation | Developer tokens |
|-------|------------------------|----------------|------------------|
| Requirements and code analysis | Java; the calculator code is the source of truth for behaviour | Read-through of the README, calculator and starter tests | ~127K |
| Characterization tests | Pin current behaviour with literal values; trim from 44 to 26 cases, keeping the three values around each boundary | Tests written, then redundant cases removed | ~98K |
| Stack and architecture | Java 17; light hexagonal architecture; Undertow, Jackson, plain JDBC; PostgreSQL via Testcontainers; no Spring, no JPA | Build configured; architecture not implemented yet | ~19K |
| Calculator refactoring | Strategy per plan, `updateBalance` signature and results unchanged | `InterestRule` with three implementations, one new extensibility test (TDD), 27 tests green | ~18K |
| Pre-commit check | Every commit must pass the build and the acceptance checklist | `pre-commit-check` skill and a PreToolUse hook | ~102K |
| Domain package | Separate step, so that the refactoring diff stays readable | Domain classes moved to `org.ikigaidigital.domain`, 27 tests green | ~19K |
| Money type analysis | Migrating to `BigDecimal` compared with the current `Double` arithmetic; kept `Double`, `BigDecimal` only at the database and API edges | One characterization test for the month-to-month double sum, 28 tests green | ~20K |
| Application layer | Withdrawals attached through a read model, `TimeDeposit` unchanged; transaction boundary in the application layer, `SELECT ... FOR UPDATE` for updates | `Withdrawal`, two use cases, repository port, `ASSUMPTIONS.md`, TDD with an in-memory fake, 31 tests green | ~32K |
| Application layer rework | UTC dates; `findAllForUpdate`/`saveAll` inside a transaction instead of a callback in the repository | `TransactionRunner` port, TDD, 32 tests green | ~15K |
| Locking and data rules | Pessimistic `SELECT ... FOR UPDATE`; negative balances rejected by the schema | Decisions recorded, atomic commits | ~17K |
| API contract | Contract-first; update returns 204; balances are JSON numbers; errors as problem details | `openapi.yaml`, update date fixed as `yyyy-MM-dd` | ~24K |
| Package layout | Layers by package; no architecture tests (my decision) | `domain.interest`, `application.port`, adapters | ~10K |
| Persistence | Quoted table names; `NUMERIC(19,2)` with `CHECK`; `SELECT ... FOR UPDATE`; no connection pool | Schema, JDBC adapter, Testcontainers tests | ~18K |
| REST API | Undertow routes in one list; strict `yyyy-MM-dd` | Controller, contract and API tests | ~12K |
| Run and Swagger | One-command launcher with a throwaway Postgres; Swagger UI from a webjar | `App`, `LocalApp`, sample data, README instructions | ~17K |
| Final checks | Dependencies and dead code reviewed | Documents updated, 54 tests green | ~17K |
| Review fixes | Deposits and withdrawals are read in one snapshot (my review) | Read-only `REPEATABLE READ` transaction, 55 tests green | ~25K |
| Final review and commits | One call is one month, recorded in `ASSUMPTIONS.md`; `LocalApp` for local runs, `App` for production | Clear error without a database, redundant tests removed, 52 tests green, atomic commits | ~161K |
| Repository setup and housekeeping | Work on `main`; history cleanup | Branches, commits, history, this log | ~141K |
| **Total** | | | **~0.9M** |
