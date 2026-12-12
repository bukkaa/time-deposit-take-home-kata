package org.ikigaidigital.application;

import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.Withdrawal;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GetAllTimeDepositsUseCaseTest {
    private static final LocalDate OPENED = LocalDate.of(2025, 1, 1);

    @Test
    void returnsEveryDepositWithItsOwnWithdrawals() {
        TimeDeposit first = new TimeDeposit(1, "basic", 1200.00, OPENED);
        TimeDeposit second = new TimeDeposit(2, "student", 500.00, OPENED);
        TimeDeposit untouched = new TimeDeposit(3, "premium", 900.00, OPENED);
        Withdrawal a = new Withdrawal(10, 2, new BigDecimal("25.00"), OPENED);
        Withdrawal b = new Withdrawal(11, 1, new BigDecimal("40.00"), OPENED);
        Withdrawal c = new Withdrawal(12, 2, new BigDecimal("5.00"), OPENED);
        var transaction = new InMemoryTransactionRunner();
        var repository = new InMemoryTimeDepositRepository(transaction,
            List.of(first, second, untouched), List.of(a, b, c));

        List<TimeDepositDetails> result = new GetAllTimeDepositsUseCase(repository, transaction).execute();

        assertThat(result).containsExactly(
            new TimeDepositDetails(first, List.of(b)),
            new TimeDepositDetails(second, List.of(a, c)),
            new TimeDepositDetails(untouched, List.of()));
    }
}
