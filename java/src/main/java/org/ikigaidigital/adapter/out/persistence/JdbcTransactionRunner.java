package org.ikigaidigital.adapter.out.persistence;

import org.ikigaidigital.application.port.TransactionRunner;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class JdbcTransactionRunner implements TransactionRunner {
    private final DataSource dataSource;
    /** One transaction per thread: request threads share this runner but never a connection. */
    private final ThreadLocal<Connection> current = new ThreadLocal<>();

    public JdbcTransactionRunner(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void inTransaction(Runnable work) {
        // READ COMMITTED lets a waiting FOR UPDATE continue with the newly committed rows
        run(Connection.TRANSACTION_READ_COMMITTED, false, work);
    }

    @Override
    public void inReadOnlyTransaction(Runnable work) {
        // under READ COMMITTED every statement would see its own snapshot
        run(Connection.TRANSACTION_REPEATABLE_READ, true, work);
    }

    private void run(int isolation, boolean readOnly, Runnable work) {
        try (Connection connection = dataSource.getConnection()) {
            connection.setTransactionIsolation(isolation);
            connection.setReadOnly(readOnly);
            connection.setAutoCommit(false);
            current.set(connection);
            try {
                work.run();
                connection.commit();
            } catch (RuntimeException | Error e) {
                connection.rollback();
                throw e;
            } finally {
                current.remove();
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    Connection currentConnection() {
        Connection connection = current.get();
        if (connection == null) {
            throw new IllegalStateException("No active transaction");
        }
        return connection;
    }
}
