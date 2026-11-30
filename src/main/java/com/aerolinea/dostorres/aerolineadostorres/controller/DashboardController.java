package com.aerolinea.dostorres.aerolineadostorres.controller;

import com.aerolinea.dostorres.aerolineadostorres.model.Vuelo;
import com.aerolinea.dostorres.aerolineadostorres.model.VueloOperacion;
import com.aerolinea.dostorres.aerolineadostorres.service.VueloRepository;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.ArrayList;
import java.util.List;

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

        tablaOperaciones.setItems(listaCompleta);
        cargarOperacionesDesdeFirestore();
    }

    private void cargarOperacionesDesdeFirestore() {
        new Thread(() -> {
            try {
                List<Vuelo> vuelos = VueloRepository.obtenerTodos();
                List<VueloOperacion> operaciones = new ArrayList<>();

                for (Vuelo v : vuelos) {
                    String origen = v.getOrigenCodigo() != null ? v.getOrigenCodigo() : "MEX";
                    String destino = v.getDestinoCodigo() != null ? v.getDestinoCodigo() : "CUN";
                    String trayecto = origen + " → " + destino;
                    String tipo = "MEX".equalsIgnoreCase(destino) && !"MEX".equalsIgnoreCase(origen)
                            ? "Llegada"
                            : "Salida";

                    String salida = v.getHoraSalida() != null ? v.getHoraSalida() : "00:00";
                    String llegada = v.getHoraLlegada() != null ? v.getHoraLlegada() : "00:00";
                    String horarioPrevisto = salida + "–" + llegada;

                    String estado = v.getEstado() != null ? v.getEstado() : "Programado";
                    String detalleEstado = switch (estado) {
                        case "Cancelado" -> "Sin operación";
                        case "Retrasado" -> "Demora reportada";
                        case "En vuelo" -> "ETA " + llegada;
                        case "Aterrizado" -> "Real " + llegada;
                        default -> v.getPuerta() != null ? v.getPuerta() : "Sin cambios";
                    };

                    int ocupados = v.getAsientosOcupados() != null ? v.getAsientosOcupados().size() : 0;
                    String pasajerosStr = "Cancelado".equalsIgnoreCase(estado) ? "—" : ocupados + " pax";
                    String subtexto = v.getAeronave() != null ? v.getAeronave() : "Base MEX";

                    operaciones.add(new VueloOperacion(
                            v.getNumeroVuelo(),
                            trayecto,
                            subtexto,
                            tipo,
                            horarioPrevisto,
                            detalleEstado,
                            pasajerosStr,
                            estado
                    ));
                }

                Platform.runLater(() -> listaCompleta.setAll(operaciones));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    private void filtrarTodos() {
        tablaOperaciones.setItems(listaCompleta);
    }

    @FXML
    private void filtrarSalidas() {
        tablaOperaciones.setItems(listaCompleta.filtered(v -> "Salida".equalsIgnoreCase(v.getTipo())));
    }

    @FXML
    private void filtrarLlegadas() {
        tablaOperaciones.setItems(listaCompleta.filtered(v -> "Llegada".equalsIgnoreCase(v.getTipo())));
    }

    @FXML
    private void exportarReporte() {
        long total = listaCompleta.size();
        long salidas = listaCompleta.stream().filter(v -> "Salida".equalsIgnoreCase(v.getTipo())).count();
        long llegadas = listaCompleta.stream().filter(v -> "Llegada".equalsIgnoreCase(v.getTipo())).count();
        long cancelados = listaCompleta.stream().filter(v -> "Cancelado".equalsIgnoreCase(v.getEstadoBadge())).count();

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Exportar reporte operativo · Firestore");
        alert.setHeaderText("Resumen de operaciones sincronizado en tiempo real");
        alert.setContentText(
                "Total de vuelos registrados en Firestore: " + total + "\n" +
                        "Salidas programadas: " + salidas + "\n" +
                        "Llegadas programadas: " + llegadas + "\n" +
                        "Vuelos cancelados: " + cancelados
        );
        alert.showAndWait();
    }
}