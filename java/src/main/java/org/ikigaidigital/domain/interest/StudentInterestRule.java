package org.ikigaidigital.domain.interest;

public class StudentInterestRule implements InterestRule {
    @Override
    public String planType() {
        return "student";
    }

    @Override
    public double monthlyInterest(double balance, long ageInDays) {
        return ageInDays > 30 && ageInDays < 366 ? InterestRule.oneMonth(balance, 0.03) : 0;
    }
}
