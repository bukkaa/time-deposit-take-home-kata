package org.ikigaidigital.application;

import org.ikigaidigital.application.port.TimeDepositRepository;
import org.ikigaidigital.domain.Withdrawal;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GetAllTimeDepositsUseCase {
    private final TimeDepositRepository repository;

    public GetAllTimeDepositsUseCase(TimeDepositRepository repository) {
        this.repository = repository;
    }

    public List<TimeDepositDetails> execute() {
        Map<Integer, List<Withdrawal>> withdrawalsByDeposit = repository.findAllWithdrawals().stream()
            .collect(Collectors.groupingBy(Withdrawal::timeDepositId));
        return repository.findAll().stream()
            .map(deposit -> new TimeDepositDetails(deposit,
                withdrawalsByDeposit.getOrDefault(deposit.getId(), List.of())))
            .toList();
    }
}
