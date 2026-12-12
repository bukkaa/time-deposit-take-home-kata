package org.ikigaidigital.application;

import org.ikigaidigital.application.port.TimeDepositRepository;
import org.ikigaidigital.application.port.TransactionRunner;
import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.TimeDepositCalculator;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

public class UpdateAllBalancesUseCase {
    private final TimeDepositRepository repository;
    private final TransactionRunner transaction;
    private final TimeDepositCalculator calculator;
    private final Clock clock;

    public UpdateAllBalancesUseCase(TimeDepositRepository repository, TransactionRunner transaction,
                                    TimeDepositCalculator calculator, Clock clock) {
        this.repository = repository;
        this.transaction = transaction;
        this.calculator = calculator;
        this.clock = clock;
    }

    public void execute() {
        execute(LocalDate.now(clock.withZone(ZoneOffset.UTC)));
    }

    public void execute(LocalDate asOfDate) {
        transaction.inTransaction(() -> {
            List<TimeDeposit> deposits = repository.findAllForUpdate();
            calculator.updateBalance(deposits, asOfDate);
            repository.saveAll(deposits);
        });
    }
}
