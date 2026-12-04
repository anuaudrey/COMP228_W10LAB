package controller;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import application.Main;
import model.Account;
import service.AtmService;

/*
 * Description:
 * Displays the login page and verifies credentials
 * using a background thread.
 */
public class LoginController {

    private final Main main;
    private final AtmService service = new AtmService();

    private TextField accountField = new TextField();
    private PasswordField pinField = new PasswordField();

    private Button loginButton = new Button("Login");
    private Label statusLabel = new Label();

    private ProgressIndicator progress =
            new ProgressIndicator();

    public LoginController(Main main) {
        this.main = main;
    }

    public Parent createView() {

        Label title = new Label("CAMPUS BANK");
        title.getStyleClass().add("title");

        Label subtitle = new Label(
                "Welcome to the ATM Banking Simulator"
        );

        accountField.setPromptText("Account number");
        pinField.setPromptText("Enter PIN");

        accountField.setMaxWidth(300);
        pinField.setMaxWidth(300);

        loginButton.setPrefWidth(300);

        progress.setVisible(false);
        progress.setManaged(false);
        progress.setMaxSize(35, 35);

        statusLabel.setWrapText(true);

        loginButton.setOnAction(e -> login());

        VBox root = new VBox(
                15,
                title,
                subtitle,
                new Label("Account Number"),
                accountField,
                new Label("PIN"),
                pinField,
                loginButton,
                progress,
                statusLabel
        );

        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        return root;
    }

    private void login() {

        // Read user input on the JavaFX thread
        String accountNumber =
                accountField.getText().trim();

        String pin = pinField.getText();

        // Validate user input
        if (accountNumber.isEmpty() || pin.isEmpty()) {

            statusLabel.setText(
                    "Please enter your account number and PIN."
            );

            return;
        }

        if (!pin.matches("[0-9]{4}")) {

            statusLabel.setText(
                    "PIN must contain four digits."
            );

            return;
        }

        loginButton.setDisable(true);
        accountField.setDisable(true);
        pinField.setDisable(true);

        progress.setManaged(true);
        progress.setVisible(true);

        statusLabel.setText("Processing...");

        // Perform JDBC work in the background
        Task<Account> loginTask = new Task<>() {

            @Override
            protected Account call() throws Exception {

                return service.login(accountNumber, pin);
            }
        };

        // Execute after successful background work
        loginTask.setOnSucceeded(e -> {

            resetControls();

            Account account = loginTask.getValue();

            if (account != null) {

                pinField.clear();
                main.showDashboard(account);

            } else {

                statusLabel.setText(
                        "Invalid account number or PIN."
                );

                pinField.clear();
            }
        });

        // Execute if background work fails
        loginTask.setOnFailed(e -> {

            resetControls();

            statusLabel.setText(
                    "Unable to connect to the database. "
                    + "Please try again."
            );
        });

        Thread thread = new Thread(loginTask);
        thread.setDaemon(true);
        thread.start();
    }

    private void resetControls() {

        loginButton.setDisable(false);
        accountField.setDisable(false);
        pinField.setDisable(false);

        progress.setVisible(false);
        progress.setManaged(false);
    }
}