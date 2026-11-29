package com.aerolinea.dostorres.aerolineadostorres.controller;

import com.aerolinea.dostorres.aerolineadostorres.model.VueloOperacion;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class DashboardController {

    @FXML private TableView<VueloOperacion> tablaOperaciones;
    @FXML private TableColumn<VueloOperacion, String> colVuelo, colTrayecto, colTipo, colPrevisto, colActual, colPasajeros, colEstado;

    private final ObservableList<VueloOperacion> listaCompleta = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colVuelo.setCellValueFactory(new PropertyValueFactory<>("numeroVuelo"));
        colTrayecto.setCellValueFactory(new PropertyValueFactory<>("trayecto"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colPrevisto.setCellValueFactory(new PropertyValueFactory<>("horarioPrevisto"));
        colActual.setCellValueFactory(new PropertyValueFactory<>("estadoActual"));
        colPasajeros.setCellValueFactory(new PropertyValueFactory<>("pasajeros"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estadoBadge"));

        cargarDatosIniciales();
    }

    private void cargarDatosIniciales() {
        listaCompleta.setAll(
                new VueloOperacion("AE 410", "MEX → MID", "Salida real 08:52", "Salida", "08:50–10:45", "ETA 10:47", "132", "En vuelo"),
                new VueloOperacion("AE 101", "GDL → MEX", "En posición 24", "Llegada", "07:20–08:40", "Real 08:36", "116", "Llegado"),
                new VueloOperacion("AE 204", "MEX → CUN", "Puerta 12", "Salida", "10:30–13:45", "Sin cambios", "120", "Programado"),
                new VueloOperacion("AE 318", "MEX → MTY", "Revisión técnica", "Salida", "09:15–10:55", "10:00–11:40", "144", "Retraso +45 min"),
                new VueloOperacion("AE 126", "MEX → GDL", "Meteorología en destino", "Salida", "11:15–12:35", "Sin operación", "—", "Cancelado")
        );
        tablaOperaciones.setItems(listaCompleta);
    }

    @FXML
    private void filtrarTodos() {
        tablaOperaciones.setItems(listaCompleta);
    }

    @FXML
    private void filtrarSalidas() {
        tablaOperaciones.setItems(listaCompleta.filtered(v -> v.getTipo().equals("Salida")));
    }

    @FXML
    private void filtrarLlegadas() {
        tablaOperaciones.setItems(listaCompleta.filtered(v -> v.getTipo().equals("Llegada")));
    }

    @FXML
    private void exportarReporte() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Exportar reporte operativo");
        alert.setHeaderText("Reporte generado");
        alert.setContentText("El resumen de operaciones del día se ha preparado correctamente.");
        alert.showAndWait();
    }
}