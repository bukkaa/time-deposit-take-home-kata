# Assumptions

## Calculation

| Unclear | Assumption | Why |
|---------|------------|-----|
| What happens when the update runs twice for the same date | Interest is added again | The calculator never reads `lastInterestAppliedDate`, and its behaviour must not change |
| How many months one update applies | One call adds one month of interest; the date only sets the age of each deposit. Scheduling (for example a monthly job) is the caller's responsibility, and catching up missed months is out of scope and should be discussed with the business | Existing calculator behaviour, which must not change |
| Plan name matching | Case-sensitive: `Basic` is unknown | Existing behaviour |
| Negative balances | Treated as impossible: a `CHECK (balance >= 0)` constraint on `timeDeposits` keeps them out of the database. The calculator is unchanged and would still apply negative interest | A time deposit cannot be overdrawn; the brief sets no rule, so it is enforced at the data level |
| Dates in the past or future for the update | Both are accepted; a date before the deposit was opened earns nothing | The brief sets no limit, and validating input is not required |

## API and runtime

| Unclear | Assumption | Why |
|---------|------------|-----|
| HTTP method of the update endpoint | `POST` | It changes data and repeating it has a further effect, so it is not idempotent |
| Authentication | None; the application listens on `localhost` unless `HOST` is set | The brief does not ask for it, and an open update endpoint should not be exposed by default |
| Which "today" the default date means, and the time zone of stored dates | The current date in UTC; dates in the database are UTC calendar dates | The result does not depend on where the server runs |

## Concurrent updates

Two update requests can run at the same time. We chose pessimistic locking (`SELECT ... FOR UPDATE` in one transaction) over optimistic locking:

- The update rewrites every deposit, so two concurrent runs conflict by design, not as a rare case.
- With optimistic locking one of them would fail and need the whole batch retried.
- It needs no version column, which the specified tables do not have, and no retry logic.

The second request waits for the first to commit and then applies its own month of interest. The cost is that a long update blocks other updates; reads are not blocked.

## Known legacy defect: money is calculated in `double`

The calculator computes interest and adds it to the balance in binary floating point.

- Some half-cent cases round down: a `basic` balance of 18.00 earns 0.01, not 0.02, because `18.00 * 0.01 / 12` is slightly below 0.015 as a `double`.
- Balances held in memory accumulate floating-point noise, for example `18.020000000000017`.

This is preserved deliberately, because the README requires unchanged behaviour.

**Storage.** Balances are stored in `NUMERIC(19,2)`, rounded half-up to cents from their shortest decimal representation (`BigDecimal.valueOf`). A balance with more than two decimals is therefore rounded when stored. The next month is computed from the stored, rounded value, so a multi-month chain through the database can differ by a cent from a chain kept purely in memory.

**Recommendation.** The business should review this. The domain should move to `BigDecimal` (or integer cents) with an explicitly agreed rounding policy.
