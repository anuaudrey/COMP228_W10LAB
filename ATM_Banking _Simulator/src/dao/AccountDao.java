package dao;

import java.sql.*;
import java.math.BigDecimal;

import model.Account;
import util.PinUtils;

/*
 * Description:
 * Handles database operations related to accounts.
 */
public class AccountDao {

    // Verify login credentials
    public Account login(String accountNumber, String pin)
            throws SQLException {

        String sql = """
                SELECT account_id, account_number,
                       customer_name, pin_hash, balance
                FROM accounts
                WHERE account_number = ?
                """;

        try (Connection conn =
                     DatabaseConnection.getConnection();

             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setString(1, accountNumber);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    String storedHash =
                            rs.getString("pin_hash");

                    if (PinUtils.verifyPin(pin, storedHash)) {

                        return new Account(
                                rs.getInt("account_id"),
                                rs.getString("account_number"),
                                rs.getString("customer_name"),
                                rs.getBigDecimal("balance")
                        );
                    }
                }
            }
        }

        return null;
    }

    // Retrieve the current balance
    public BigDecimal getBalance(int accountId)
            throws SQLException {

        String sql = """
                SELECT balance
                FROM accounts
                WHERE account_id = ?
                """;

        try (Connection conn =
                     DatabaseConnection.getConnection();

             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setInt(1, accountId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getBigDecimal("balance");
                }
            }
        }

        throw new SQLException("Account not found.");
    }

    // Lock the account before processing a transaction
    public BigDecimal lockAndGetBalance(
            Connection conn, int accountId)
            throws SQLException {

        String sql = """
                SELECT balance
                FROM accounts
                WHERE account_id = ?
                FOR UPDATE
                """;

        try (PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setInt(1, accountId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getBigDecimal("balance");
                }
            }
        }

        throw new SQLException("Account not found.");
    }

    // Update the account balance
    public void updateBalance(Connection conn,
                              int accountId,
                              BigDecimal balance)
            throws SQLException {

        String sql = """
                UPDATE accounts
                SET balance = ?
                WHERE account_id = ?
                """;

        try (PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setBigDecimal(1, balance);
            stmt.setInt(2, accountId);

            if (stmt.executeUpdate() != 1) {
                throw new SQLException(
                        "Balance update failed."
                );
            }
        }
    }
}