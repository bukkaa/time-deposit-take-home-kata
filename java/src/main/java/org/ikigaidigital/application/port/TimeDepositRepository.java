package org.ikigaidigital.application.port;

import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.Withdrawal;

import java.util.List;

public interface TimeDepositRepository {
    List<TimeDeposit> findAll();

    /** Locks the deposits until the surrounding transaction ends, so concurrent updates queue up. */
    List<TimeDeposit> findAllForUpdate();

    List<Withdrawal> findAllWithdrawals();

    void saveAll(List<TimeDeposit> deposits);
}
