package org.ikigaidigital.domain.interest;

public class PremiumInterestRule implements InterestRule {
    @Override
    public String planType() {
        return "premium";
    }

    @Override
    public double monthlyInterest(double balance, long ageInDays) {
        return ageInDays > 45 ? InterestRule.oneMonth(balance, 0.05) : 0;
    }
}
