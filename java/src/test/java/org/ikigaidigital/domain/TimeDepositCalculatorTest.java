package org.ikigaidigital.domain;

import org.ikigaidigital.domain.interest.InterestRule;
import org.junit.jupiter.api.Test;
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
        "basic,   366, 1201.00",
        "student, 29,  1200.00",
        "student, 30,  1200.00",
        "student, 31,  1203.00",
        "student, 365, 1203.00",
        "student, 366, 1200.00",
        "student, 367, 1200.00",
        "premium, 44,  1200.00",
        "premium, 45,  1200.00",
        "premium, 46,  1205.00",
        "premium, 366, 1205.00"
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
        "only the interest is rounded not the balance, basic,   1234.567,   1235.597"
    })
    void roundsTheInterestHalfUpUsingItsExactDoubleValue(String quirk, String plan, double balance,
                                                         double expectedBalance) {
        TimeDeposit deposit = new TimeDeposit(1, plan, balance, OPENED);

        calculator.updateBalance(List.of(deposit), OPENED.plusDays(60));

        assertThat(deposit.getBalance()).isEqualTo(expectedBalance);
    }

    @ParameterizedTest(name = "plan \"{0}\" earns nothing")
    @CsvSource({"gold", "Basic"})
    void leavesUnrecognisedPlansUntouched(String plan) {
        TimeDeposit deposit = new TimeDeposit(1, plan, 1200.00, OPENED);

        calculator.updateBalance(List.of(deposit), OPENED.plusDays(60));

        assertThat(deposit.getBalance()).isEqualTo(1200.00);
        assertThat(deposit.getLastInterestAppliedDate()).isNull();
    }

    @Test
    void recordsTheAsOfDateWhenInterestIsEarned() {
        TimeDeposit deposit = new TimeDeposit(1, "basic", 1200.00, OPENED, LocalDate.of(2025, 2, 1));

        calculator.updateBalance(List.of(deposit), LocalDate.of(2025, 3, 1));

        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2025, 3, 1));
    }

    @Test
    void recordsTheAsOfDateEvenWhenInterestRoundsToZero() {
        TimeDeposit deposit = new TimeDeposit(1, "basic", 0.01, OPENED);

        calculator.updateBalance(List.of(deposit), LocalDate.of(2025, 3, 1));

        assertThat(deposit.getBalance()).isEqualTo(0.01);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2025, 3, 1));
    }

    @Test
    void keepsThePreviousDateWhenNoInterestIsEarned() {
        TimeDeposit deposit = new TimeDeposit(1, "student", 1200.00, OPENED, LocalDate.of(2025, 12, 1));

        calculator.updateBalance(List.of(deposit), LocalDate.of(2026, 1, 2));

        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2025, 12, 1));
    }

    @Test
    void chargesNegativeInterestOnANegativeBalanceWithoutRecordingADate() {
        TimeDeposit deposit = new TimeDeposit(1, "basic", -1200.00, OPENED);

        calculator.updateBalance(List.of(deposit), LocalDate.of(2025, 3, 1));

        assertThat(deposit.getBalance()).isEqualTo(-1201.00);
        assertThat(deposit.getLastInterestAppliedDate()).isNull();
    }

    @Test
    void earnsNothingWhenTheAsOfDateIsBeforeTheOpeningDate() {
        TimeDeposit deposit = new TimeDeposit(1, "basic", 1200.00, OPENED);

        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 1, 1));

        assertThat(deposit.getBalance()).isEqualTo(1200.00);
        assertThat(deposit.getLastInterestAppliedDate()).isNull();
    }

    @Test
    void addsInterestAgainWhenRunTwiceForTheSameDate() {
        TimeDeposit deposit = new TimeDeposit(1, "basic", 1200.00, OPENED);

        calculator.updateBalance(List.of(deposit), LocalDate.of(2025, 3, 1));
        calculator.updateBalance(List.of(deposit), LocalDate.of(2025, 3, 1));

        assertThat(deposit.getBalance()).isEqualTo(1202.00);
    }

    @Test
    void carriesTheUnroundedDoubleBalanceFromMonthToMonth() {
        TimeDeposit deposit = new TimeDeposit(1, "basic", 17.89, OPENED);

        for (int month = 0; month < 12; month++) {
            calculator.updateBalance(List.of(deposit), OPENED.plusDays(60));
        }

        // exact decimal addition would end at 18.01
        assertThat(deposit.getBalance()).isEqualTo(18.020000000000017);
    }

    @Test
    void updatesEveryDepositIndependently() {
        List<TimeDeposit> deposits = List.of(
            new TimeDeposit(1, "premium", 1200.00, OPENED),
            new TimeDeposit(2, "gold", 1200.00, OPENED),
            new TimeDeposit(3, "basic", 2400.00, OPENED),
            new TimeDeposit(4, "student", 1200.00, LocalDate.of(2025, 2, 15)),
            new TimeDeposit(5, "student", 1200.00, OPENED));

        calculator.updateBalance(deposits, LocalDate.of(2025, 3, 1));

        assertThat(deposits)
            .extracting(TimeDeposit::getBalance)
            .containsExactly(1205.00, 1200.00, 2402.00, 1200.00, 1203.00);
    }

    @Test
    void appliesTheRuleSuppliedForANewPlan() {
        InterestRule flatBonus = new InterestRule() {
            @Override
            public String planType() {
                return "gold";
            }

            @Override
            public double monthlyInterest(double balance, long ageInDays) {
                return 7.00;
            }
        };
        TimeDeposit deposit = new TimeDeposit(1, "gold", 1200.00, OPENED);

        new TimeDepositCalculator(List.of(flatBonus)).updateBalance(List.of(deposit), OPENED.plusDays(1));

        assertThat(deposit.getBalance()).isEqualTo(1207.00);
    }
}
