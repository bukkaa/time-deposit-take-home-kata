package org.ikigaidigital.adapter.out.persistence;

import org.ikigaidigital.application.port.TimeDepositRepository;
import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.Withdrawal;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JdbcTimeDepositRepository implements TimeDepositRepository {
    private static final String SELECT_DEPOSITS = """
        SELECT "id", "planType", "balance", "openedDate", "lastInterestAppliedDate"
        FROM "timeDeposits"
        ORDER BY "id"
        """;
    private static final String SELECT_WITHDRAWALS = """
        SELECT "id", "timeDepositId", "amount", "date"
        FROM "withdrawals"
        ORDER BY "id"
        """;
    private static final String UPDATE_DEPOSIT = """
        UPDATE "timeDeposits"
        SET "balance" = ?, "lastInterestAppliedDate" = ?
        WHERE "id" = ?
        """;

    private final JdbcTransactionRunner transaction;

    public JdbcTimeDepositRepository(JdbcTransactionRunner transaction) {
        this.transaction = transaction;
    }

    @Override
    public List<TimeDeposit> findAll() {
        return query(SELECT_DEPOSITS, JdbcTimeDepositRepository::toDeposit);
    }

    @Override
    public List<TimeDeposit> findAllForUpdate() {
        return query(SELECT_DEPOSITS + "FOR UPDATE", JdbcTimeDepositRepository::toDeposit);
    }

    @Override
    public List<Withdrawal> findAllWithdrawals() {
        return query(SELECT_WITHDRAWALS, JdbcTimeDepositRepository::toWithdrawal);
    }

    @Override
    public void saveAll(List<TimeDeposit> deposits) {
        try (PreparedStatement update = transaction.currentConnection().prepareStatement(UPDATE_DEPOSIT)) {
            for (TimeDeposit deposit : deposits) {
                // valueOf, not new BigDecimal: round the decimal value the double stands for
                update.setBigDecimal(1, BigDecimal.valueOf(deposit.getBalance()).setScale(2, RoundingMode.HALF_UP));
                update.setObject(2, deposit.getLastInterestAppliedDate());
                update.setInt(3, deposit.getId());
                update.addBatch();
            }
            update.executeBatch();
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    private <T> List<T> query(String sql, RowMapper<T> mapper) {
        try (PreparedStatement statement = transaction.currentConnection().prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            List<T> result = new ArrayList<>();
            while (rows.next()) {
                result.add(mapper.map(rows));
            }
            return result;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    private static TimeDeposit toDeposit(ResultSet row) throws SQLException {
        return new TimeDeposit(
            row.getInt("id"),
            row.getString("planType"),
            row.getBigDecimal("balance").doubleValue(),
            row.getObject("openedDate", LocalDate.class),
            row.getObject("lastInterestAppliedDate", LocalDate.class));
    }

    private static Withdrawal toWithdrawal(ResultSet row) throws SQLException {
        return new Withdrawal(
            row.getInt("id"),
            row.getInt("timeDepositId"),
            row.getBigDecimal("amount"),
            row.getObject("date", LocalDate.class));
    }

    @FunctionalInterface
    private interface RowMapper<T> {
        T map(ResultSet row) throws SQLException;
    }
}
