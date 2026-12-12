package org.ikigaidigital.adapter.out.persistence;

import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.Withdrawal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JdbcTimeDepositRepositoryTest {
    private final DataSource dataSource = PostgresContainer.dataSource();
    private final JdbcTransactionRunner transaction = new JdbcTransactionRunner(dataSource);
    private final JdbcTimeDepositRepository repository = new JdbcTimeDepositRepository(transaction);

    @BeforeEach
    void seed() {
        PostgresContainer.clear();
        PostgresContainer.execute("""
            INSERT INTO "timeDeposits" ("id", "planType", "openedDate", "lastInterestAppliedDate", "balance")
            VALUES (2, 'student', '2025-02-01', '2025-03-01', 500.50),
                   (1, 'basic', '2025-01-01', NULL, 1200.00)
            """);
        PostgresContainer.execute("""
            INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date")
            VALUES (10, 2, 25.00, '2025-02-15')
            """);
    }

    @Test
    void readsDepositsInIdOrder() {
        assertThat(findAll())
            .usingRecursiveFieldByFieldElementComparator()
            .containsExactly(
                new TimeDeposit(1, "basic", 1200.00, LocalDate.of(2025, 1, 1)),
                new TimeDeposit(2, "student", 500.50, LocalDate.of(2025, 2, 1), LocalDate.of(2025, 3, 1)));
    }

    @Test
    void readsWithdrawals() {
        List<Withdrawal> withdrawals = new ArrayList<>();
        transaction.inReadOnlyTransaction(() -> withdrawals.addAll(repository.findAllWithdrawals()));

        assertThat(withdrawals)
            .containsExactly(new Withdrawal(10, 2, new BigDecimal("25.00"), LocalDate.of(2025, 2, 15)));
    }

    @ParameterizedTest
    @CsvSource({
        "1235.597, 1235.60",
        "18.015,   18.02"
    })
    void storesTheBalanceRoundedHalfUpToCents(double balance, BigDecimal stored) {
        save(new TimeDeposit(1, "basic", balance, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 4, 1)));

        TimeDeposit reloaded = findAll().get(0);
        assertThat(BigDecimal.valueOf(reloaded.getBalance())).isEqualByComparingTo(stored);
        assertThat(reloaded.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2025, 4, 1));
    }

    @Test
    void refusesANegativeBalance() {
        assertThatThrownBy(() -> save(new TimeDeposit(1, "basic", -0.01, LocalDate.of(2025, 1, 1))))
            .hasStackTraceContaining("violates check constraint");
    }

    @Test
    void rollsBackEverythingWhenTheWorkFails() {
        assertThatThrownBy(() -> transaction.inTransaction(() -> {
            repository.saveAll(List.of(new TimeDeposit(1, "basic", 9.00, LocalDate.of(2025, 1, 1))));
            throw new IllegalStateException("boom");
        })).hasMessage("boom");

        assertThat(findAll().get(0).getBalance()).isEqualTo(1200.00);
    }

    @Test
    void refusesToWorkOutsideATransaction() {
        assertThatThrownBy(repository::findAll).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(repository::findAllForUpdate).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> repository.saveAll(List.of())).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void readsOneSnapshotInAReadOnlyTransaction() {
        transaction.inReadOnlyTransaction(() -> {
            assertThat(repository.findAllWithdrawals()).hasSize(1);
            PostgresContainer.execute("""
                INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date")
                VALUES (11, 1, 5.00, '2025-02-16')
                """);

            assertThat(repository.findAllWithdrawals()).hasSize(1);
        });
    }

    @Test
    void makesASecondUpdateWaitUntilTheFirstCommits() throws Exception {
        CountDownLatch locked = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        CompletableFuture<Void> first = CompletableFuture.runAsync(() -> transaction.inTransaction(() -> {
            List<TimeDeposit> deposits = repository.findAllForUpdate();
            locked.countDown();
            await(release);
            deposits.get(0).setBalance(1300.00);
            repository.saveAll(deposits);
        }));
        await(locked);

        CompletableFuture<Double> second = CompletableFuture.supplyAsync(() -> {
            double[] seen = new double[1];
            transaction.inTransaction(() -> seen[0] = repository.findAllForUpdate().get(0).getBalance());
            return seen[0];
        });

        assertThatThrownBy(() -> second.get(500, TimeUnit.MILLISECONDS)).isInstanceOf(TimeoutException.class);
        release.countDown();
        first.get(10, TimeUnit.SECONDS);
        assertThat(second.get(10, TimeUnit.SECONDS)).isEqualTo(1300.00);
    }

    private List<TimeDeposit> findAll() {
        List<TimeDeposit> deposits = new ArrayList<>();
        transaction.inReadOnlyTransaction(() -> deposits.addAll(repository.findAll()));
        return deposits;
    }

    private void save(TimeDeposit deposit) {
        transaction.inTransaction(() -> repository.saveAll(List.of(deposit)));
    }

    private static void await(CountDownLatch latch) {
        try {
            if (!latch.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Timed out");
            }
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }
}
