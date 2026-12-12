package org.ikigaidigital;

import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;

import java.time.Clock;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AppTest {
    @Test
    void saysHowToRunLocallyWhenPostgresCannotBeReached() {
        PGSimpleDataSource nothingListensHere = new PGSimpleDataSource();
        nothingListensHere.setUrl("jdbc:postgresql://localhost:1/postgres");

        assertThatThrownBy(() -> App.start(nothingListensHere, Clock.systemUTC(), "localhost", 0))
            .hasMessageContaining("Cannot connect to Postgres")
            .hasMessageContaining("LocalApp");
    }
}
