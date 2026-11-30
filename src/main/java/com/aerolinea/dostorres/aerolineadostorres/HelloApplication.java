package com.aerolinea.dostorres.aerolineadostorres;

import com.aerolinea.dostorres.aerolineadostorres.service.FirebaseService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class HelloApplication extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        FirebaseService.inicializar();

        primaryStage = stage;
        primaryStage.setTitle("Aerolíneas 2Torres · Sistema de Gestión");
        primaryStage.setMinWidth(1150);
        primaryStage.setMinHeight(720);
        cargarVista("Login.fxml");
        primaryStage.show();
    }

    public static void cargarVista(String fxmlNombre) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    Objects.requireNonNull(HelloApplication.class.getResource("/fxml/" + fxmlNombre))
            );
            Parent root = loader.load();
            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root, 1280, 800);
                scene.getStylesheets().add(
                        Objects.requireNonNull(HelloApplication.class.getResource("/css/styles.css")).toExternalForm()
                );
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch();
    }
}