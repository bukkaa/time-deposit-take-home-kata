package org.ikigaidigital.domain;

import org.ikigaidigital.domain.interest.BasicInterestRule;
import org.ikigaidigital.domain.interest.InterestRule;
import org.ikigaidigital.domain.interest.PremiumInterestRule;
import org.ikigaidigital.domain.interest.StudentInterestRule;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class TimeDepositCalculator {
    private final Map<String, InterestRule> rulesByPlan;

    public TimeDepositCalculator() {
        this(List.of(new BasicInterestRule(), new StudentInterestRule(), new PremiumInterestRule()));
    }

    public TimeDepositCalculator(List<InterestRule> rules) {
        this.rulesByPlan = rules.stream()
            .collect(Collectors.toMap(InterestRule::planType, Function.identity()));
    }

    public void updateBalance(List<TimeDeposit> deposits, LocalDate asOfDate) {
        for (TimeDeposit deposit : deposits) {
            double interest = monthlyInterest(deposit, asOfDate);
            // new BigDecimal(double), not valueOf: production rounds the exact binary value
            double rounded = new BigDecimal(interest).setScale(2, RoundingMode.HALF_UP).doubleValue();
            deposit.setBalance(deposit.getBalance() + rounded);
            if (interest > 0) {
                deposit.setLastInterestAppliedDate(asOfDate);
            }
        }
    }

    private double monthlyInterest(TimeDeposit deposit, LocalDate asOfDate) {
        InterestRule rule = rulesByPlan.get(deposit.getPlanType());
        if (rule == null) {
            return 0;
        }
        long ageInDays = ChronoUnit.DAYS.between(deposit.getOpenedDate(), asOfDate);
        return rule.monthlyInterest(deposit.getBalance(), ageInDays);
    }
}
