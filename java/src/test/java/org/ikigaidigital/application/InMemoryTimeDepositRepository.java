package org.ikigaidigital.application;

import org.ikigaidigital.application.port.TimeDepositRepository;
import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.Withdrawal;

import java.util.ArrayList;
import java.util.List;

/** Behaves like a database: an update works on copies, and only what is saved is kept. */
class InMemoryTimeDepositRepository implements TimeDepositRepository {
    private final InMemoryTransactionRunner transaction;
    private final List<TimeDeposit> deposits;
    private final List<Withdrawal> withdrawals;

    InMemoryTimeDepositRepository(InMemoryTransactionRunner transaction, List<TimeDeposit> deposits,
                                  List<Withdrawal> withdrawals) {
        this.transaction = transaction;
        this.deposits = new ArrayList<>(deposits);
        this.withdrawals = withdrawals;
    }

    /** What is in the "database", for assertions. */
    List<TimeDeposit> stored() {
        return deposits;
    }

    @Override
    public List<TimeDeposit> findAll() {
        transaction.requireReadOnly();
        return deposits;
    }

    @Override
    public List<TimeDeposit> findAllForUpdate() {
        transaction.requireReadWrite();
        return deposits.stream()
            .map(d -> new TimeDeposit(d.getId(), d.getPlanType(), d.getBalance(), d.getOpenedDate(),
                d.getLastInterestAppliedDate()))
            .toList();
    }

    @Override
    public List<Withdrawal> findAllWithdrawals() {
        transaction.requireReadOnly();
        return withdrawals;
    }

    @Override
    public void saveAll(List<TimeDeposit> updated) {
        transaction.requireReadWrite();
        deposits.clear();
        deposits.addAll(updated);
    }
}
