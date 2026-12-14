package controller;

import java.sql.SQLException;
import java.util.Hashtable;

import dao.LottoDao;
import service.LottoGenerator;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class LottoController {

    private final TextField minimumField =
            new TextField();

    private final TextField maximumField =
            new TextField();

    private final TextField quantityField =
            new TextField();

    private final Button generateButton =
            new Button("Generate Lotto Numbers");

    private final Label latestResult =
            new Label("No draw completed yet.");

    private final TextArea historyArea =
            new TextArea();

    private final Label statusLabel =
            new Label("Enter your lotto settings.");

    private final Label runCountLabel =
            new Label("Completed runs: 0 / 5");

    private final ProgressIndicator progress =
            new ProgressIndicator();

    private final Hashtable<Integer, String> runResults =
            new Hashtable<>();

    private final LottoDao lottoDao = new LottoDao();

    private int completedRuns = 0;

    private static final int MAX_RUNS = 5;

    public VBox createView() {
    	
    	Image logoImage = new Image(
    		    getClass().getResourceAsStream("/application/logo (2).png")
    		);

    		ImageView logo = new ImageView(logoImage);

    		logo.setFitWidth(120);
    		logo.setFitHeight(120);
    		logo.setPreserveRatio(true);

        Label title = new Label("LOTTO QUICK PICK");
        title.getStyleClass().add("title");

        minimumField.setPromptText("0 - 100");
        maximumField.setPromptText("0 - 100");
        quantityField.setPromptText("Quantity");

        GridPane form = new GridPane();

        form.setHgap(15);
        form.setVgap(12);
        form.setAlignment(Pos.CENTER);

        form.add(new Label("Minimum Number:"), 0, 0);
        form.add(minimumField, 1, 0);

        form.add(new Label("Maximum Number:"), 0, 1);
        form.add(maximumField, 1, 1);

        form.add(new Label("Quantity of Balls:"), 0, 2);
        form.add(quantityField, 1, 2);

        generateButton.setMaxWidth(Double.MAX_VALUE);

        generateButton.setOnAction(
                event -> generateLotto()
        );

        latestResult.setWrapText(true);
        latestResult.getStyleClass().add("result");

        historyArea.setEditable(false);
        historyArea.setWrapText(true);
        historyArea.setPrefRowCount(5);

        statusLabel.setWrapText(true);

        progress.setMaxSize(30, 30);
        progress.setVisible(false);
        progress.managedProperty().bind(
                progress.visibleProperty()
        );

        VBox root = new VBox(
                15,
                logo,
                title,
                runCountLabel,
                form,
                generateButton,
                progress,
                new Label("Latest Result"),
                latestResult,
                new Label("Run History"),
                historyArea,
                new Label("Status Message"),
                statusLabel
        );

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        return root;
    }

    private void generateLotto() {

        if (completedRuns >= MAX_RUNS) {

            statusLabel.setText(
                    "Maximum of five runs reached. "
                    + "Restart the application to play again."
            );

            return;
        }

        int minimum;
        int maximum;
        int quantity;

        try {

            minimum = Integer.parseInt(
                    minimumField.getText().trim()
            );

            maximum = Integer.parseInt(
                    maximumField.getText().trim()
            );

            quantity = Integer.parseInt(
                    quantityField.getText().trim()
            );

        } catch (NumberFormatException e) {

            statusLabel.setText(
                    "Please enter valid whole numbers "
                    + "in all fields."
            );

            return;
        }

        if (minimum < 0 || minimum > 100
                || maximum < 0 || maximum > 100) {

            statusLabel.setText(
                    "Minimum and maximum must be "
                    + "between 0 and 100."
            );

            return;
        }

        if (minimum > maximum) {

            statusLabel.setText(
                    "Minimum cannot exceed maximum."
            );

            return;
        }

        if (quantity <= 0) {

            statusLabel.setText(
                    "Quantity must be greater than zero."
            );

            return;
        }

        if (quantity > maximum - minimum + 1) {

            statusLabel.setText(
                    "Quantity exceeds the available "
                    + "unique numbers."
            );

            return;
        }

        setBusy(true);

        statusLabel.setText(
                "Generating and saving lotto numbers..."
        );

        Runnable task = () -> {

            try {

                LottoGenerator generator =
                        new LottoGenerator();

                String result = generator.generate(
                        minimum, maximum, quantity
                );

                lottoDao.saveResult(
                        minimum, maximum, quantity, result
                );

                Platform.runLater(() -> {

                    completedRuns++;

                    runResults.put(completedRuns, result);

                    latestResult.setText(result);

                    updateHistory();

                    runCountLabel.setText(
                            "Completed runs: "
                            + completedRuns + " / 5"
                    );

                    statusLabel.setText(
                            "Run " + completedRuns
                            + " successfully saved "
                            + "to the database."
                    );

                    if (completedRuns == MAX_RUNS) {

                        statusLabel.setText(
                                "Run 5 successfully saved. "
                                + "Maximum of five runs reached."
                        );
                    }

                    setBusy(false);
                });

            } catch (SQLException e) {

                e.printStackTrace();

                Platform.runLater(() -> {

                    statusLabel.setText(
                            "Database error: Unable to save "
                            + "the lotto result."
                    );

                    setBusy(false);
                });

            } catch (Exception e) {

                e.printStackTrace();

                Platform.runLater(() -> {

                    statusLabel.setText(
                            "An error occurred while "
                            + "generating lotto numbers."
                    );

                    setBusy(false);
                });
            }
        };

        Thread worker = new Thread(task);

        worker.setDaemon(true);
        worker.start();
    }

    private void updateHistory() {

        StringBuilder history = new StringBuilder();

        for (int i = 1; i <= completedRuns; i++) {

            history.append("Run ")
                   .append(i)
                   .append(": ")
                   .append(runResults.get(i))
                   .append("\n");
        }

        historyArea.setText(history.toString());
    }

    private void setBusy(boolean busy) {

        generateButton.setDisable(busy);

        minimumField.setDisable(busy);
        maximumField.setDisable(busy);
        quantityField.setDisable(busy);

        progress.setVisible(busy);
    }
}