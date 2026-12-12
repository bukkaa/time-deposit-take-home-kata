package org.ikigaidigital.adapter.in.rest;

import org.ikigaidigital.application.TimeDepositDetails;
import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.Withdrawal;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/** The JSON shape of openapi.yaml; the component order is the field order. */
record TimeDepositResponse(int id, String planType, BigDecimal balance, LocalDate openedDate,
                           LocalDate lastInterestAppliedDate, List<WithdrawalResponse> withdrawals) {

    record WithdrawalResponse(int id, BigDecimal amount, LocalDate date) {
        private static WithdrawalResponse from(Withdrawal withdrawal) {
            return new WithdrawalResponse(withdrawal.id(), withdrawal.amount(), withdrawal.date());
        }
    }

    static TimeDepositResponse from(TimeDepositDetails details) {
        TimeDeposit deposit = details.deposit();
        return new TimeDepositResponse(
            deposit.getId(),
            deposit.getPlanType(),
            BigDecimal.valueOf(deposit.getBalance()).setScale(2, RoundingMode.HALF_UP),
            deposit.getOpenedDate(),
            deposit.getLastInterestAppliedDate(),
            details.withdrawals().stream().map(WithdrawalResponse::from).toList());
    }
}
