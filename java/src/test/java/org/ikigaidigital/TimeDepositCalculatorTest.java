package org.ikigaidigital;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Characterization tests: they pin what the production calculator does today. */
class TimeDepositCalculatorTest {
    private static final LocalDate OPENED = LocalDate.of(2025, 1, 1);

    private final TimeDepositCalculator calculator = new TimeDepositCalculator();

    @ParameterizedTest(name = "{0} at {1} days: 1200.00 becomes {2}")
    @CsvSource({
        "basic,   29,  1200.00",
        "basic,   30,  1200.00",
        "basic,   31,  1201.00",
        "basic,   44,  1201.00",
        "basic,   45,  1201.00",
        "basic,   46,  1201.00",
        "basic,   365, 1201.00",
        "basic,   366, 1201.00",
        "basic,   367, 1201.00",
        "student, 29,  1200.00",
        "student, 30,  1200.00",
        "student, 31,  1203.00",
        "student, 44,  1203.00",
        "student, 45,  1203.00",
        "student, 46,  1203.00",
        "student, 365, 1203.00",
        "student, 366, 1200.00",
        "student, 367, 1200.00",
        "premium, 29,  1200.00",
        "premium, 30,  1200.00",
        "premium, 31,  1200.00",
        "premium, 44,  1200.00",
        "premium, 45,  1200.00",
        "premium, 46,  1205.00",
        "premium, 365, 1205.00",
        "premium, 366, 1205.00",
        "premium, 367, 1205.00"
    })
    void addsOneMonthOfInterestOnlyInsideThePlanAgeWindow(String plan, int ageInDays, double expectedBalance) {
        TimeDeposit deposit = new TimeDeposit(1, plan, 1200.00, OPENED);

        calculator.updateBalance(List.of(deposit), OPENED.plusDays(ageInDays));

        assertThat(deposit.getBalance()).isEqualTo(expectedBalance);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "exact half cent rounds up,                    basic,   150.00,     150.13",
        "half cent just below in binary rounds down,   basic,   18.00,      18.01",
        "rate is multiplied before dividing by 12,     premium, 3.60,       3.62",
        "only the interest is rounded not the balance, basic,   1234.567,   1235.597",
        "large balance,                                basic,   1234567.00, 1235595.81"
    })
    void roundsTheInterestHalfUpUsingItsExactDoubleValue(String quirk, String plan, double balance,
                                                         double expectedBalance) {
        TimeDeposit deposit = new TimeDeposit(1, plan, balance, OPENED);

        calculator.updateBalance(List.of(deposit), OPENED.plusDays(60));

        assertThat(deposit.getBalance()).isEqualTo(expectedBalance);
    }
}
