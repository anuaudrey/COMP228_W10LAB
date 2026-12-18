package application;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {

        // 1. Create the main BorderPane
        BorderPane root = new BorderPane();

        // 2. Create the top HBox
        Label title = new Label("College Student Registration");

        title.setStyle(
            "-fx-font-size: 24px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: white;"
        );

        HBox header = new HBox(10, title);
        header.setPadding(new Insets(20));
        header.setAlignment(Pos.CENTER);
        header.setStyle("-fx-background-color: #142c48;");

        root.setTop(header);

        // 3. Create the left navigation VBox
        Button dashboard = new Button("Dashboard");
        Button registration = new Button("Registration");
        Button courses = new Button("Courses");
        Button help = new Button("Help");

        dashboard.setMaxWidth(Double.MAX_VALUE);
        registration.setMaxWidth(Double.MAX_VALUE);
        courses.setMaxWidth(Double.MAX_VALUE);
        help.setMaxWidth(Double.MAX_VALUE);

        VBox navigation = new VBox(
            15, dashboard, registration, courses, help
        );

        navigation.setPadding(new Insets(20));
        navigation.setPrefWidth(160);
        navigation.setStyle("-fx-background-color: #e2e8f0;");

        root.setLeft(navigation);

        // 4. Create registration form fields
        TextField studentId = new TextField();
        TextField fullName = new TextField();
        TextField email = new TextField();
        TextField program = new TextField();

        studentId.setPromptText("Enter student ID");
        fullName.setPromptText("Enter full name");
        email.setPromptText("Enter email");
        program.setPromptText("Enter program");

        // 5. Create the GridPane form
        GridPane form = new GridPane();

        form.setHgap(15);
        form.setVgap(15);
        form.setPadding(new Insets(15));

        form.add(new Label("Student ID:"), 0, 0);
        form.add(studentId, 1, 0);

        form.add(new Label("Full Name:"), 0, 1);
        form.add(fullName, 1, 1);

        form.add(new Label("Email:"), 0, 2);
        form.add(email, 1, 2);

        form.add(new Label("Program:"), 0, 3);
        form.add(program, 1, 3);

        // Allow input fields to expand
        ColumnConstraints inputColumn =
                new ColumnConstraints();

        inputColumn.setHgrow(Priority.ALWAYS);

        form.getColumnConstraints().addAll(
            new ColumnConstraints(), inputColumn
        );

        // 6. Create action buttons and status label
        Button register = new Button("Register");
        Button clear = new Button("Clear");

        Label status = new Label();
        status.setWrapText(true);

        register.setStyle(
            "-fx-background-color: #0f766e;" +
            "-fx-text-fill: white;"
        );

        HBox actions = new HBox(15, register, clear);
        actions.setAlignment(Pos.CENTER);
        actions.setPadding(new Insets(10));

        // 7. Register button event
        register.setOnAction(event -> {

            if (studentId.getText().trim().isEmpty()
                || fullName.getText().trim().isEmpty()
                || email.getText().trim().isEmpty()
                || program.getText().trim().isEmpty()) {

                status.setStyle("-fx-text-fill: red;");
                status.setText(
                    "Please complete all required fields."
                );

            } else {

                status.setStyle("-fx-text-fill: green;");
                status.setText(
                    "Registration successful for "
                    + fullName.getText().trim() + "!"
                );
            }
        });

        // 8. Clear button event
        clear.setOnAction(event -> {

            studentId.clear();
            fullName.clear();
            email.clear();
            program.clear();

            status.setText("");
        });

        // 9. Create the centre VBox
        Label formTitle = new Label(
            "Student Registration Form"
        );

        formTitle.setStyle(
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;"
        );

        VBox center = new VBox(
            15, formTitle, form, actions, status
        );

        center.setPadding(new Insets(25));
        center.setAlignment(Pos.TOP_CENTER);

        root.setCenter(center);

        // 10. Create and display the scene
        Scene scene = new Scene(root, 750, 450);

        primaryStage.setTitle(
            "College Student Registration"
        );

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}