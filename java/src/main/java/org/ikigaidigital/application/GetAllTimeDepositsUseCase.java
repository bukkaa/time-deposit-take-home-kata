package org.ikigaidigital.application;

import org.ikigaidigital.application.port.TimeDepositRepository;
import org.ikigaidigital.application.port.TransactionRunner;
import org.ikigaidigital.domain.Withdrawal;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GetAllTimeDepositsUseCase {
    private final TimeDepositRepository repository;
    private final TransactionRunner transaction;

    public GetAllTimeDepositsUseCase(TimeDepositRepository repository, TransactionRunner transaction) {
        this.repository = repository;
        this.transaction = transaction;
    }

    public List<TimeDepositDetails> execute() {
        List<TimeDepositDetails> result = new ArrayList<>();
        transaction.inReadOnlyTransaction(() -> result.addAll(read()));
        return result;
    }

    private List<TimeDepositDetails> read() {
        Map<Integer, List<Withdrawal>> withdrawalsByDeposit = repository.findAllWithdrawals().stream()
            .collect(Collectors.groupingBy(Withdrawal::timeDepositId));
        return repository.findAll().stream()
            .map(deposit -> new TimeDepositDetails(deposit,
                withdrawalsByDeposit.getOrDefault(deposit.getId(), List.of())))
            .toList();
    }
}
