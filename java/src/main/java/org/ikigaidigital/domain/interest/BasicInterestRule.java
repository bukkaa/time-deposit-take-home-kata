package org.ikigaidigital.domain.interest;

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
