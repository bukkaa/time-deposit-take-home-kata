package org.ikigaidigital;

import io.undertow.Undertow;
import org.ikigaidigital.adapter.in.rest.HttpApi;
import org.ikigaidigital.adapter.in.rest.TimeDepositController;
import org.ikigaidigital.adapter.out.persistence.JdbcTimeDepositRepository;
import org.ikigaidigital.adapter.out.persistence.JdbcTransactionRunner;
import org.ikigaidigital.adapter.out.persistence.Schema;
import org.ikigaidigital.application.GetAllTimeDepositsUseCase;
import org.ikigaidigital.application.UpdateAllBalancesUseCase;
import org.ikigaidigital.domain.TimeDepositCalculator;
import org.postgresql.ds.PGSimpleDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;

/** Composition root: the only place that knows every implementation. */
public final class App {
    private App() {
    }

    public static void main(String[] args) {
        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setUrl(env("DB_URL", "jdbc:postgresql://localhost:5432/postgres"));
        dataSource.setUser(env("DB_USER", "postgres"));
        dataSource.setPassword(env("DB_PASSWORD", "postgres"));
        // the API has no authentication, so it listens on localhost unless told otherwise
        start(dataSource, Clock.systemUTC(), env("HOST", "localhost"), Integer.parseInt(env("PORT", "8080")));
    }

    public static Undertow start(DataSource dataSource, Clock clock, String host, int port) {
        requireConnection(dataSource);
        Schema.create(dataSource);
        JdbcTransactionRunner transaction = new JdbcTransactionRunner(dataSource);
        JdbcTimeDepositRepository repository = new JdbcTimeDepositRepository(transaction);
        TimeDepositController controller = new TimeDepositController(
            new GetAllTimeDepositsUseCase(repository, transaction),
            new UpdateAllBalancesUseCase(repository, transaction, new TimeDepositCalculator(), clock));

        Undertow server = Undertow.builder()
            .addHttpListener(port, host)
            .setHandler(HttpApi.handler(controller.routes()))
            .build();
        server.start();
        return server;
    }

    private static void requireConnection(DataSource dataSource) {
        try (Connection connection = dataSource.getConnection()) {
            // opening it is the whole check
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot connect to Postgres. Set DB_URL, DB_USER and DB_PASSWORD, "
                + "or for a local run start LocalApp instead (see README).", e);
        }
    }

    private static String env(String name, String defaultValue) {
        return System.getenv().getOrDefault(name, defaultValue);
    }
}
