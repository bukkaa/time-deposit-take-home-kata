-- Sample data. Opening dates are relative to today, so every plan rule can be seen at any time.
INSERT INTO "timeDeposits" ("id", "planType", "openedDate", "balance")
VALUES (1, 'basic',   CURRENT_DATE - 60,  1200.00),
       (2, 'student', CURRENT_DATE - 100, 2400.00),
       (3, 'student', CURRENT_DATE - 400, 2400.00),
       (4, 'premium', CURRENT_DATE - 40,  5000.00),
       (5, 'premium', CURRENT_DATE - 90,  5000.00),
       (6, 'basic',   CURRENT_DATE - 10,   300.00);

INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date")
VALUES (1, 1, 100.00, CURRENT_DATE - 30),
       (2, 1,  50.00, CURRENT_DATE - 5),
       (3, 5, 250.00, CURRENT_DATE - 20);
