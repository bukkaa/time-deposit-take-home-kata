package org.ikigaidigital.domain;

public class BasicInterestRule implements InterestRule {
    @Override
    public String planType() {
        return "basic";
    }

    @Override
    public double monthlyInterest(double balance, long ageInDays) {
        return ageInDays > 30 ? InterestRule.oneMonth(balance, 0.01) : 0;
    }
}
