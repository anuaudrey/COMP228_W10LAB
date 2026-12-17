package application;

import controller.BookingController;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {

        BookingController controller =
                new BookingController();

        Scene scene = new Scene(
                controller.createView(),
                1250,
                750
        );

        var css = getClass().getResource(
                "application.css"
        );

        if (css != null) {

            scene.getStylesheets().add(
                    css.toExternalForm()
            );
        }

        primaryStage.setTitle(
                "Vehicle Service Booking System"
        );

        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(650);

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {

        launch(args);
    }
}