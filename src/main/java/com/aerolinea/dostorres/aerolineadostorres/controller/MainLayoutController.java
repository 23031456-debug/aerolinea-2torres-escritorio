package com.aerolinea.dostorres.aerolineadostorres.controller;

import com.aerolinea.dostorres.aerolineadostorres.HelloApplication;
import com.aerolinea.dostorres.aerolineadostorres.model.UsuarioSesion;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.util.Objects;

public class MainLayoutController {

    @FXML private HBox menuContainer;
    @FXML private Label lblUsuarioActivo;
    @FXML private StackPane contentArea;

    private Button botonActivo;

    @FXML
    public void initialize() {
        UsuarioSesion sesion = UsuarioSesion.getActual();
        if (sesion == null) {
            HelloApplication.cargarVista("Login.fxml");
            return;
        }

        lblUsuarioActivo.setText(sesion.getNombre() + " · " + sesion.getRol());
        construirMenuPorRol(sesion.getRol());
    }

    private void construirMenuPorRol(String rol) {
        menuContainer.getChildren().clear();

        switch (rol) {
            case "ADMIN" -> {
                agregarBotonMenu("Inicio", "Dashboard.fxml", true);
                agregarBotonMenu("Vuelos", "Vuelos.fxml", false);
                agregarBotonMenu("Clientes", "Clientes.fxml", false);
                agregarBotonMenu("Reservaciones", "Reservaciones.fxml", false);
                agregarBotonMenu("Equipaje", "Equipaje.fxml", false);
                agregarBotonMenu("Personal", "Empleados.fxml", false);
                agregarBotonMenu("Nómina", "Nomina.fxml", false);
                agregarBotonMenu("Usuarios", "Usuarios.fxml", false);
            }
            case "EMPLEADO" -> {
                agregarBotonMenu("Mi jornada", "Dashboard.fxml", true);
                agregarBotonMenu("Vuelos", "Vuelos.fxml", false);
                agregarBotonMenu("Equipaje y check-in", "Equipaje.fxml", false);
            }
            case "CLIENTE" -> {
                agregarBotonMenu("Mis viajes", "Dashboard.fxml", true);
                agregarBotonMenu("Reservar vuelo", "Reservaciones.fxml", false);
            }
        }
    }

    private void agregarBotonMenu(String titulo, String fxmlVista, boolean inicial) {
        Button btn = new Button(titulo);
        btn.getStyleClass().add("nav-button");

        btn.setOnAction(e -> {
            marcarBotonActivo(btn);
            cargarSubVista(fxmlVista, titulo);
        });

        menuContainer.getChildren().add(btn);

        if (inicial) {
            marcarBotonActivo(btn);
            cargarSubVista(fxmlVista, titulo);
        }
    }

    private void marcarBotonActivo(Button nuevoActivo) {
        if (botonActivo != null) {
            botonActivo.getStyleClass().remove("nav-button-active");
        }
        botonActivo = nuevoActivo;
        botonActivo.getStyleClass().add("nav-button-active");
    }

    public void cargarSubVista(String fxmlVista, String tituloModulo) {
        try {
            var recurso = HelloApplication.class.getResource("/fxml/" + fxmlVista);
            if (recurso == null) {
                // Vista en construcción mientras creamos los demás módulos paso a paso
                Label placeholder = new Label("Módulo «" + tituloModulo + "» listo para conectar en el siguiente paso.");
                placeholder.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #143D2B;");
                contentArea.getChildren().setAll(placeholder);
                return;
            }
            Parent vista = FXMLLoader.load(Objects.requireNonNull(recurso));
            contentArea.getChildren().setAll(vista);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCerrarSesion() {
        UsuarioSesion.cerrarSesion();
        HelloApplication.cargarVista("Login.fxml");
    }
}