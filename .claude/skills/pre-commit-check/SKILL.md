---
name: pre-commit-check
description: Use before every git commit in this repository. Runs a clean build with all tests and audits the change against the acceptance criteria of the README and the recruiter email.
---

# Pre-commit check

A commit is allowed only when steps 1 and 2 pass and the checklist has no violation.

## 1. Build and tests

Run from the repository root:

```bash
bash .claude/skills/pre-commit-check/check.sh
```

It runs `mvn clean verify` on `java/pom.xml` (JDK 25, Java 17 target): main and test sources are compiled from scratch and every test runs. The persistence and API tests need a running Docker. Any compile error or test failure blocks the commit.

A PreToolUse hook runs the same script on every `git commit` that Claude issues. The hook does not check the list below, so do it yourself.

## 2. Confirm compile and tests

Report the `Tests run:` line. Zero tests run, or skipped tests, count as a failure.

## 3. Acceptance criteria

Check each item against the code, not from memory. Mark it `done`, `not yet` (that part is not built yet) or `VIOLATED`. A `not yet` item does not block the commit; a `VIOLATED` one does.

API and persistence (README)
- [ ] Exactly two endpoints: get all deposits, update all balances. OpenAPI/Swagger and health do not count.
- [ ] The update endpoint takes an optional date that defaults to today.
- [ ] The get endpoint returns `id`, `planType`, `balance`, `openedDate`, `lastInterestAppliedDate`, `withdrawals`.
- [ ] Tables `timeDeposits` and `withdrawals` with the README columns, types and nullability.
- [ ] Seeding is not an endpoint.

Calculator
- [ ] The same inputs give the same balances: rates, age windows, half-up rounding of the interest only, `lastInterestAppliedDate`.
- [ ] `updateBalance` behaviour and signature are unchanged.
- [ ] A new interest rule can be added without editing the calculator loop.

Tests (README and email)
- [ ] Expected values are literals; no test re-implements the formula.
- [ ] Boundaries are covered on both sides: 30/31, 45/46 (premium), 365/366 (student).
- [ ] Each test can catch a real defect; no redundant tests, no heavy mocking.
- [ ] New behaviour has a test that failed first.

Design and code (email)
- [ ] Entry point, application, domain and infrastructure are separated; dependencies point inward.
- [ ] No Spring, JPA or servlets (project decision).
- [ ] No dead code, unused members or needless abstraction.
- [ ] Every line can be explained in the live session.

Deliverables (README)
- [ ] `ASSUMPTIONS.md` records each assumption, and assumptions appear nowhere else.
- [ ] `AI_USAGE.md` has the agent setup, models and cost.
- [ ] Run instructions say how to call the endpoints through Swagger.

Repository
- [ ] Atomic commit with a descriptive message; no secrets or build output staged.
- [ ] The user explicitly asked for this commit.

## Report

List every item with its mark, then say whether the commit may proceed.
