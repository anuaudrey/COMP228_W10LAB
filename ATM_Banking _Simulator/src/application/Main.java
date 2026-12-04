package application;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import controller.LoginController;
import controller.DashboardController;
import model.Account;

/*
 * Description:
 * Launches the ATM Banking Simulator and manages
 * navigation between login and dashboard screens.
 */
public class Main extends Application {

    private Stage primaryStage;

    @Override
    public void start(Stage stage) {

        primaryStage = stage;

        primaryStage.setTitle(
                "Campus Bank - ATM Simulator"
        );

        showLogin();

        primaryStage.show();
    }

    // Display the login page
    public void showLogin() {

        LoginController controller =
                new LoginController(this);

        setScene(controller.createView(), 550, 500);
    }

    // Display the account dashboard
    public void showDashboard(Account account) {

        DashboardController controller =
                new DashboardController(this, account);

        setScene(controller.createView(), 900, 700);
    }

    // Create a scene and apply CSS
    private void setScene(
            Parent root, double width, double height) {

        Scene scene = new Scene(root, width, height);

        var css = getClass().getResource("application.css");

        if (css != null) {

            scene.getStylesheets().add(
                    css.toExternalForm()
            );
        }

        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) {

        launch(args);
    }
}