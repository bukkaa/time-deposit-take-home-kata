package org.ikigaidigital.application;

import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.Withdrawal;

import java.util.List;

/** Read model: a deposit with its withdrawals, which {@link TimeDeposit} itself does not carry. */
public record TimeDepositDetails(TimeDeposit deposit, List<Withdrawal> withdrawals) {
}
