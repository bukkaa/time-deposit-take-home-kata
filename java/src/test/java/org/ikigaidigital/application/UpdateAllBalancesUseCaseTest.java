package org.ikigaidigital.application;

import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.TimeDepositCalculator;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class UpdateAllBalancesUseCaseTest {
    private static final LocalDate OPENED = LocalDate.of(2025, 1, 1);

    private final InMemoryTransactionRunner transaction = new InMemoryTransactionRunner();
    private final InMemoryTimeDepositRepository repository = new InMemoryTimeDepositRepository(
        transaction, List.of(new TimeDeposit(1, "basic", 1200.00, OPENED)), List.of());

    @Test
    void updatesStoredBalancesAsOfTheGivenDate() {
        useCaseWithToday(OPENED).execute(LocalDate.of(2025, 3, 1));

        TimeDeposit stored = repository.findAll().get(0);
        assertThat(stored.getBalance()).isEqualTo(1201.00);
        assertThat(stored.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2025, 3, 1));
    }

    @Test
    void usesTodayWhenNoDateIsGiven() {
        useCaseWithToday(LocalDate.of(2025, 4, 1)).execute();

        TimeDeposit stored = repository.findAll().get(0);
        assertThat(stored.getBalance()).isEqualTo(1201.00);
        assertThat(stored.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2025, 4, 1));
    }

    @Test
    void takesTodayInUtcWhateverTheClockZoneIs() {
        Clock alreadyTomorrowLocally = Clock.fixed(Instant.parse("2025-04-01T23:30:00Z"), ZoneOffset.ofHours(2));

        useCase(alreadyTomorrowLocally).execute();

        assertThat(repository.findAll().get(0).getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2025, 4, 1));
    }

    private UpdateAllBalancesUseCase useCaseWithToday(LocalDate today) {
        return useCase(Clock.fixed(today.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC));
    }

    private UpdateAllBalancesUseCase useCase(Clock clock) {
        return new UpdateAllBalancesUseCase(repository, transaction, new TimeDepositCalculator(), clock);
    }
}
