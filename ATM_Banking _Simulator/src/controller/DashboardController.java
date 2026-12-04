package controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import application.Main;
import model.Account;
import model.BankTransaction;
import service.AtmService;

/*
 * Description:
 * Displays the ATM dashboard and performs banking
 * operations using background tasks.
 */
public class DashboardController {

    private final Main main;
    private final Account account;

    private final AtmService service = new AtmService();

    private Label balanceLabel = new Label();
    private Label statusLabel = new Label();

    private TextField amountField = new TextField();

    private Button depositButton = new Button("Deposit");
    private Button withdrawButton = new Button("Withdraw");

    private Button refreshButton =
            new Button("Refresh Balance");

    private Button historyButton =
            new Button("Transaction History");

    private Button logoutButton = new Button("Logout");

    private ProgressIndicator progress =
            new ProgressIndicator();

    private TableView<BankTransaction> historyTable =
            new TableView<>();

    public DashboardController(Main main, Account account) {

        this.main = main;
        this.account = account;
    }

    public Parent createView() {

        Label title = new Label("CAMPUS BANK");
        title.getStyleClass().add("title");

        Label welcome = new Label(
                "Welcome, " + account.getCustomerName()
        );

        String number = account.getAccountNumber();

        String maskedNumber = "****"
                + number.substring(
                        Math.max(0, number.length() - 4)
                );

        Label accountLabel = new Label(
                "Account: " + maskedNumber
        );

        updateBalance(account.getBalance());

        balanceLabel.getStyleClass().add("balance");

        amountField.setPromptText("Enter amount");
        amountField.setMaxWidth(300);

        progress.setVisible(false);
        progress.setManaged(false);
        progress.setMaxSize(35, 35);

        statusLabel.setWrapText(true);

        // Configure button actions
        depositButton.setOnAction(
                e -> processMoney(true)
        );

        withdrawButton.setOnAction(
                e -> processMoney(false)
        );

        refreshButton.setOnAction(
                e -> refreshBalance()
        );

        historyButton.setOnAction(
                e -> loadHistory()
        );

        logoutButton.setOnAction(
                e -> main.showLogin()
        );

        HBox moneyButtons = new HBox(
                10, depositButton, withdrawButton
        );

        moneyButtons.setAlignment(Pos.CENTER);

        HBox otherButtons = new HBox(
                10,
                refreshButton,
                historyButton,
                logoutButton
        );

        otherButtons.setAlignment(Pos.CENTER);

        configureTable();

        VBox root = new VBox(
                15,
                title,
                welcome,
                accountLabel,
                new Label("Available Balance"),
                balanceLabel,
                amountField,
                moneyButtons,
                otherButtons,
                progress,
                statusLabel,
                new Label("Transaction History"),
                historyTable
        );

        root.setPadding(new Insets(25));
        root.setAlignment(Pos.CENTER);

        VBox.setVgrow(historyTable, Priority.ALWAYS);

        return root;
    }

    // Validate and process deposits or withdrawals
    private void processMoney(boolean deposit) {

        String input = amountField.getText().trim();

        if (!input.matches("[0-9]+(\\.[0-9]{1,2})?")) {

            statusLabel.setText(
                    "Enter a valid amount with "
                    + "at most two decimal places."
            );

            return;
        }

        BigDecimal amount = new BigDecimal(input);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {

            statusLabel.setText(
                    "Amount must be greater than zero."
            );

            return;
        }

        int accountId = account.getAccountId();

        Task<BigDecimal> task = new Task<>() {

            @Override
            protected BigDecimal call() throws Exception {

                if (deposit) {

                    return service.deposit(
                            accountId, amount
                    );

                } else {

                    return service.withdraw(
                            accountId, amount
                    );
                }
            }
        };

        runTask(task, newBalance -> {

            updateBalance(newBalance);

            amountField.clear();

            statusLabel.setText(
                    deposit
                    ? "Deposit successful!"
                    : "Withdrawal successful!"
            );
        });
    }

    // Refresh the account balance
    private void refreshBalance() {

        int accountId = account.getAccountId();

        Task<BigDecimal> task = new Task<>() {

            @Override
            protected BigDecimal call() throws Exception {

                return service.getBalance(accountId);
            }
        };

        runTask(task, balance -> {

            updateBalance(balance);

            statusLabel.setText("Balance refreshed.");
        });
    }

    // Retrieve transaction history
    private void loadHistory() {

        int accountId = account.getAccountId();

        Task<List<BankTransaction>> task = new Task<>() {

            @Override
            protected List<BankTransaction> call()
                    throws Exception {

                return service.getHistory(accountId);
            }
        };

        runTask(task, transactions -> {

            historyTable.getItems().setAll(transactions);

            statusLabel.setText(
                    "Transaction history loaded."
            );
        });
    }

    // Update the displayed balance
    private void updateBalance(BigDecimal balance) {

        account.setBalance(balance);

        balanceLabel.setText(
                "$" + balance.setScale(2).toPlainString()
        );
    }

    // Execute database operations in a background thread
    private <T> void runTask(
            Task<T> task, Consumer<T> onSuccess) {

        setBusy(true);

        statusLabel.setText("Processing...");

        task.setOnSucceeded(e -> {

            setBusy(false);

            onSuccess.accept(task.getValue());
        });

        task.setOnFailed(e -> {

            setBusy(false);

            Throwable error = task.getException();

            if (error instanceof IllegalArgumentException) {

                statusLabel.setText(error.getMessage());

            } else {

                statusLabel.setText(
                        "Database operation failed. "
                        + "Refresh your balance before retrying."
                );
            }
        });

        Thread thread = new Thread(task);

        thread.setDaemon(true);
        thread.start();
    }

    // Prevent duplicate operations while processing
    private void setBusy(boolean busy) {

        depositButton.setDisable(busy);
        withdrawButton.setDisable(busy);
        refreshButton.setDisable(busy);
        historyButton.setDisable(busy);
        logoutButton.setDisable(busy);
        amountField.setDisable(busy);

        progress.setManaged(busy);
        progress.setVisible(busy);
    }

    // Configure transaction history columns
    private void configureTable() {

        TableColumn<BankTransaction, Long> idColumn =
                new TableColumn<>("ID");

        idColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getTransactionId()
                )
        );

        TableColumn<BankTransaction, String> typeColumn =
                new TableColumn<>("Type");

        typeColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getTransactionType()
                )
        );

        TableColumn<BankTransaction, BigDecimal> amountColumn =
                new TableColumn<>("Amount");

        amountColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getAmount()
                )
        );

        TableColumn<BankTransaction, BigDecimal> balanceColumn =
                new TableColumn<>("Balance After");

        balanceColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getBalanceAfter()
                )
        );

        TableColumn<BankTransaction, LocalDateTime> dateColumn =
                new TableColumn<>("Date / Time");

        dateColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getTransactionTime()
                )
        );

        historyTable.getColumns().add(idColumn);
        historyTable.getColumns().add(typeColumn);
        historyTable.getColumns().add(amountColumn);
        historyTable.getColumns().add(balanceColumn);
        historyTable.getColumns().add(dateColumn);

        historyTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        historyTable.setPlaceholder(
                new Label("Click Transaction History to load records.")
        );
    }
}