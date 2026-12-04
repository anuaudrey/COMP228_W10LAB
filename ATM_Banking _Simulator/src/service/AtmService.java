package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.List;

import dao.AccountDao;
import dao.TransactionDao;
import dao.DatabaseConnection;

import model.Account;
import model.BankTransaction;

/*
 * Description:
 * Handles ATM business operations and ensures
 * database consistency during transactions.
 */
public class AtmService {

    private final AccountDao accountDao =
            new AccountDao();

    private final TransactionDao transactionDao =
            new TransactionDao();

    private static final BigDecimal MAX_BALANCE =
            new BigDecimal("9999999999.99");

    // Login
    public Account login(String accountNumber, String pin)
            throws SQLException {

        return accountDao.login(accountNumber, pin);
    }

    // Retrieve balance
    public BigDecimal getBalance(int accountId)
            throws SQLException {

        return accountDao.getBalance(accountId);
    }

    // Deposit money
    public BigDecimal deposit(int accountId,
                              BigDecimal amount)
            throws SQLException {

        return processTransaction(
                accountId, amount, "DEPOSIT"
        );
    }

    // Withdraw money
    public BigDecimal withdraw(int accountId,
                               BigDecimal amount)
            throws SQLException {

        return processTransaction(
                accountId, amount, "WITHDRAWAL"
        );
    }

    // Validate the transaction amount
    private void validateAmount(BigDecimal amount) {

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0
                || amount.scale() > 2
                || amount.compareTo(MAX_BALANCE) > 0) {

            throw new IllegalArgumentException(
                    "Enter a valid positive amount "
                    + "with at most two decimal places."
            );
        }
    }

    // Process a deposit or withdrawal
    private BigDecimal processTransaction(
            int accountId,
            BigDecimal amount,
            String type) throws SQLException {

        validateAmount(amount);

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            // Start a database transaction
            conn.setAutoCommit(false);

            try {

                // Lock the account and retrieve its balance
                BigDecimal currentBalance =
                        accountDao.lockAndGetBalance(
                                conn, accountId
                        );

                BigDecimal newBalance;

                if (type.equals("WITHDRAWAL")) {

                    // Check for insufficient funds
                    if (amount.compareTo(currentBalance) > 0) {

                        throw new IllegalArgumentException(
                                "Insufficient funds."
                        );
                    }

                    newBalance =
                            currentBalance.subtract(amount);

                } else {

                    newBalance =
                            currentBalance.add(amount);
                }

                if (newBalance.compareTo(MAX_BALANCE) > 0) {

                    throw new IllegalArgumentException(
                            "Maximum account balance exceeded."
                    );
                }

                // Update the account balance
                accountDao.updateBalance(
                        conn, accountId, newBalance
                );

                // Insert transaction history
                transactionDao.insertTransaction(
                        conn,
                        accountId,
                        type,
                        amount,
                        newBalance
                );

                // Save both operations
                conn.commit();

                return newBalance;

            } catch (SQLException | RuntimeException e) {

                // Undo changes if an operation fails
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }

    // Retrieve transaction history
    public List<BankTransaction> getHistory(int accountId)
            throws SQLException {

        return transactionDao.getTransactions(accountId);
    }
}