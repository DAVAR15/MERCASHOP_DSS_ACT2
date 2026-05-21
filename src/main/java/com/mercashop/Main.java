package com.mercashop;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        URL fxmlLocation = getClass().getResource("/view/Main.fxml");
        if (fxmlLocation == null) {
            System.err.println("Error: No se pudo encontrar /view/Main.fxml");
            System.exit(-1);
        }
        
        FXMLLoader loader = new FXMLLoader(fxmlLocation);
        Parent root = loader.load();
        
        Scene scene = new Scene(root, 1100, 700);
        
        URL cssLocation = getClass().getResource("/styles/styles.css");
        if (cssLocation != null) {
            scene.getStylesheets().add(cssLocation.toExternalForm());
        } else {
            System.err.println("Advertencia: No se pudo encontrar /styles/styles.css");
        }

        primaryStage.setTitle("MERCASHOP - Dashboard Concurrente");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
