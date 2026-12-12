package org.ikigaidigital;

import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.containers.PostgreSQLContainer;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Clock;

/**
 * Runs the application against a throwaway Postgres container with sample data. Only Docker is needed.
 * It lives with the tests so that Testcontainers and the sample data stay out of the application.
 */
public final class LocalApp {
    private LocalApp() {
    }

    public static void main(String[] args) throws IOException, SQLException {
        PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");
        postgres.start();
        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setUrl(postgres.getJdbcUrl());
        dataSource.setUser(postgres.getUsername());
        dataSource.setPassword(postgres.getPassword());

        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        App.start(dataSource, Clock.systemUTC(), "localhost", port);

        try (InputStream seed = LocalApp.class.getResourceAsStream("/seed.sql");
             Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(new String(seed.readAllBytes(), StandardCharsets.UTF_8));
        }
        System.out.println("Swagger UI: http://localhost:" + port + "/swagger (stop with Ctrl+C)");
    }
}
