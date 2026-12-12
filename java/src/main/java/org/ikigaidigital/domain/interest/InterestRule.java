package org.ikigaidigital.domain.interest;

/** How one plan earns interest. A new plan is a new implementation. */
public interface InterestRule {
    String planType();

    /** Unrounded interest for one month; 0 when the deposit is not eligible at this age. */
    double monthlyInterest(double balance, long ageInDays);

    /** One month of an annual rate. The operation order affects the rounded result, so keep it. */
    static double oneMonth(double balance, double annualRate) {
        return balance * annualRate / 12;
    }
}
