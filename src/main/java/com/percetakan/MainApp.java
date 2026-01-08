package com.percetakan;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.net.URL;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Load FXML Login
            URL fxmlLocation = getClass().getResource("/fxml/auth/Login.fxml");
            if (fxmlLocation == null) {
                throw new RuntimeException("FXML file not found at /fxml/auth/Login.fxml");
            }
            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            Scene scene = new Scene(loader.load());

            // Load CSS
            URL cssLocation = getClass().getResource("/css/style.css");
            if (cssLocation != null) {
                scene.getStylesheets().add(cssLocation.toExternalForm());
            }

            primaryStage.setTitle("Sistem Percetakan - Login");
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to start application due to: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}