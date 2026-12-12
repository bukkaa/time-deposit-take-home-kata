CREATE TABLE IF NOT EXISTS "timeDeposits" (
    "id"                      INTEGER       PRIMARY KEY,
    "planType"                VARCHAR(50)   NOT NULL,
    "openedDate"              DATE          NOT NULL,
    "lastInterestAppliedDate" DATE,
    "balance"                 NUMERIC(19,2) NOT NULL CHECK ("balance" >= 0)
);

CREATE TABLE IF NOT EXISTS "withdrawals" (
    "id"            INTEGER       PRIMARY KEY,
    "timeDepositId" INTEGER       NOT NULL REFERENCES "timeDeposits" ("id"),
    "amount"        NUMERIC(19,2) NOT NULL,
    "date"          DATE          NOT NULL
);
