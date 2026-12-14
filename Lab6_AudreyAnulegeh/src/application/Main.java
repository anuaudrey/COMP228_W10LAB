package application;

import controller.LottoController;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.image.Image;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {

        LottoController controller =
                new LottoController();

        Scene scene = new Scene(
                controller.createView(),
                550,
                780
        );

        scene.getStylesheets().add(
                getClass()
                .getResource("application.css")
                .toExternalForm()
        );

        primaryStage.setTitle(
                "JavaFX Lotto Number Generator"
        );

        primaryStage.setScene(scene);
        primaryStage.getIcons().add(
        	    new Image(
        	        getClass().getResourceAsStream("/application/logo (2).png")
        	    )
        	);
        primaryStage.show();
    }

    public static void main(String[] args) {

        launch(args);
    }
}