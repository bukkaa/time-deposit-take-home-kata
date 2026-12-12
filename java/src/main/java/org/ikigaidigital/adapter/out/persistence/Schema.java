package org.ikigaidigital.adapter.out.persistence;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class Schema {
    private Schema() {
    }

    /** Creates the tables that do not exist yet. */
    public static void create(DataSource dataSource) {
        try (InputStream sql = Schema.class.getResourceAsStream("/schema.sql");
             Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(new String(sql.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException | SQLException e) {
            throw new DataAccessException(e);
        }
    }
}
