package dao;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import model.BankTransaction;

/*
 * Description:
 * Inserts and retrieves transaction records.
 */
public class TransactionDao {

    // Insert a transaction into the database
    public void insertTransaction(
            Connection conn,
            int accountId,
            String type,
            BigDecimal amount,
            BigDecimal balanceAfter)
            throws SQLException {

        String sql = """
                INSERT INTO transactions
                (account_id, transaction_type,
                 amount, balance_after)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setInt(1, accountId);
            stmt.setString(2, type);
            stmt.setBigDecimal(3, amount);
            stmt.setBigDecimal(4, balanceAfter);

            stmt.executeUpdate();
        }
    }

    // Retrieve the account's transaction history
    public List<BankTransaction> getTransactions(
            int accountId) throws SQLException {

        List<BankTransaction> transactions =
                new ArrayList<>();

        String sql = """
                SELECT transaction_id, transaction_type,
                       amount, balance_after, transaction_time
                FROM transactions
                WHERE account_id = ?
                ORDER BY transaction_time DESC,
                         transaction_id DESC
                """;

        try (Connection conn =
                     DatabaseConnection.getConnection();

             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setInt(1, accountId);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    BankTransaction transaction =
                            new BankTransaction(
                                rs.getLong("transaction_id"),
                                rs.getString("transaction_type"),
                                rs.getBigDecimal("amount"),
                                rs.getBigDecimal("balance_after"),
                                rs.getTimestamp("transaction_time")
                                  .toLocalDateTime()
                            );

                    transactions.add(transaction);
                }
            }
        }

        return transactions;
    }
}