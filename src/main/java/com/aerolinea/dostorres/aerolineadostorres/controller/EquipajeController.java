package com.aerolinea.dostorres.aerolineadostorres.controller;

import com.aerolinea.dostorres.aerolineadostorres.model.EquipajeRegistro;
import com.aerolinea.dostorres.aerolineadostorres.service.EquipajeRepository;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.util.*;

public class EquipajeController {

    @FXML private ComboBox<String> cmbFiltroVuelo;
    @FXML private Label lblKpiCheckIn, lblKpiPiezas, lblKpiPesoTotal, lblKpiCargos;

    // Mostrador izquierdo
    @FXML private Label lblMostradorTitulo, lblBadgeCheckIn, lblPasajeroInfo, lblAsientoPuerta;
    @FXML private Spinner<Integer> spnPiezas;
    @FXML private TextField txtPesoKg;
    @FXML private VBox boxValidacionPeso;
    @FXML private Label lblEstadoPeso, lblDesgloseCargo;
    @FXML private Button btnCompletarCheckIn, btnVerPaseAbordar;

    // Tabla derecha
    @FXML private TextField txtBuscarEquipaje;
    @FXML private TableView<EquipajeRegistro> tablaEquipaje;
    @FXML private TableColumn<EquipajeRegistro, String> colLoc, colPax, colCheckIn, colEquipaje, colEtiqueta, colRastreo;

    private final ObservableList<EquipajeRegistro> listaRegistros = FXCollections.observableArrayList();
    private FilteredList<EquipajeRegistro> listaFiltrada;
    private EquipajeRegistro registroSeleccionado;

    @FXML
    public void initialize() {
        colLoc.setCellValueFactory(new PropertyValueFactory<>("localizador"));
        colPax.setCellValueFactory(new PropertyValueFactory<>("pasajero"));
        colCheckIn.setCellValueFactory(new PropertyValueFactory<>("estadoCheckIn"));
        colEquipaje.setCellValueFactory(new PropertyValueFactory<>("equipajeResumen"));
        colEtiqueta.setCellValueFactory(new PropertyValueFactory<>("codigoEtiqueta"));
        colRastreo.setCellValueFactory(new PropertyValueFactory<>("estadoRastreo"));
        tablaEquipaje.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        spnPiezas.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 4, 1));

        cmbFiltroVuelo.setItems(FXCollections.observableArrayList("Todos los vuelos"));
        cmbFiltroVuelo.setValue("Todos los vuelos");

        listaFiltrada = new FilteredList<>(listaRegistros, p -> true);
        tablaEquipaje.setItems(listaFiltrada);

        cmbFiltroVuelo.setOnAction(e -> aplicarFiltros());
        txtBuscarEquipaje.textProperty().addListener((obs, o, n) -> aplicarFiltros());

        tablaEquipaje.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                cargarEnMostrador(newSel);
            }
        });

        spnPiezas.valueProperty().addListener((obs, o, n) -> recalcularTarifaEquipaje());
        txtPesoKg.textProperty().addListener((obs, o, n) -> recalcularTarifaEquipaje());

        cargarRegistrosDesdeFirestore();
    }

    private void cargarRegistrosDesdeFirestore() {
        lblMostradorTitulo.setText("Sincronizando mostrador con Firestore...");
        new Thread(() -> {
            try {
                List<EquipajeRegistro> remotos = EquipajeRepository.obtenerRegistrosMostrador();
                Platform.runLater(() -> {
                    listaRegistros.setAll(remotos);

                    Set<String> vuelosFiltro = new LinkedHashSet<>();
                    vuelosFiltro.add("Todos los vuelos");
                    for (EquipajeRegistro r : remotos) {
                        vuelosFiltro.add(r.getVueloNumero() + " · " + r.getRuta());
                    }
                    cmbFiltroVuelo.setItems(FXCollections.observableArrayList(vuelosFiltro));
                    cmbFiltroVuelo.setValue("Todos los vuelos");

                    if (!listaRegistros.isEmpty()) {
                        tablaEquipaje.getSelectionModel().selectFirst();
                    } else {
                        lblMostradorTitulo.setText("Sin reservaciones confirmadas");
                    }
                    actualizarKpis();
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> lblMostradorTitulo.setText("Error al conectar con Firestore"));
            }
        }).start();
    }

    private void aplicarFiltros() {
        String vueloSel = cmbFiltroVuelo.getValue();
        String texto = txtBuscarEquipaje.getText() == null ? "" : txtBuscarEquipaje.getText().trim().toLowerCase();

        listaFiltrada.setPredicate(r -> {
            boolean coincideVuelo = vueloSel == null || vueloSel.startsWith("Todos")
                    || vueloSel.startsWith(r.getVueloNumero());
            boolean coincideTexto = texto.isEmpty()
                    || r.getLocalizador().toLowerCase().contains(texto)
                    || r.getPasajero().toLowerCase().contains(texto)
                    || r.getCodigoEtiqueta().toLowerCase().contains(texto);
            return coincideVuelo && coincideTexto;
        });
        actualizarKpis();
    }

    private void cargarEnMostrador(EquipajeRegistro r) {
        this.registroSeleccionado = r;
        lblMostradorTitulo.setText("Mostrador · " + r.getLocalizador());
        lblPasajeroInfo.setText(r.getPasajero() + " · Vuelo " + r.getVueloNumero() + " (" + r.getRuta() + ")");
        lblAsientoPuerta.setText("Asiento(s) " + r.getAsiento() + " · " + r.getPuerta() + " · Franquicia: 1 pieza hasta 23 kg");

        boolean listo = "Check-in listo".equalsIgnoreCase(r.getEstadoCheckIn());
        lblBadgeCheckIn.setText(r.getEstadoCheckIn());
        lblBadgeCheckIn.getStyleClass().setAll(listo ? "badge-green" : "badge-amber");

        spnPiezas.getValueFactory().setValue(r.getPiezas());
        txtPesoKg.setText(r.getPesoKg() > 0 ? String.valueOf(r.getPesoKg()) : "0");
        recalcularTarifaEquipaje();
    }

    private double[] calcularPesoYCargo() {
        int piezas = spnPiezas.getValue() != null ? spnPiezas.getValue() : 0;
        double peso = 0.0;
        try {
            String raw = txtPesoKg.getText().trim().replace(",", ".");
            if (!raw.isEmpty()) peso = Double.parseDouble(raw);
        } catch (NumberFormatException ignored) {
            peso = -1;
        }

        if (peso < 0) return new double[]{-1, 0};
        if (piezas == 0 || peso == 0) return new double[]{0, 0};

        double limitePorPieza = 23.0;
        double maximoAbsolutoPorPieza = 32.0;
        if (peso > piezas * maximoAbsolutoPorPieza) {
            return new double[]{peso, -999};
        }

        double cargo = 0;
        if (piezas > 1) {
            cargo += (piezas - 1) * 1100.0;
        }
        if (peso > piezas * limitePorPieza) {
            cargo += 850.0;
        }
        return new double[]{peso, cargo};
    }

    private void recalcularTarifaEquipaje() {
        int piezas = spnPiezas.getValue() != null ? spnPiezas.getValue() : 0;
        double[] res = calcularPesoYCargo();
        double peso = res[0];
        double cargo = res[1];

        if (peso < 0) {
            lblEstadoPeso.setText("⚠ Ingresa un peso numérico válido en kg");
            lblDesgloseCargo.setText("Ejemplo: 18.5");
            btnCompletarCheckIn.setDisable(true);
            return;
        }

        if (cargo == -999) {
            lblEstadoPeso.setText("⛔ Excede límite máximo de seguridad (32 kg por maleta)");
            lblDesgloseCargo.setText("Divide el equipaje en más piezas para poder documentarlo.");
            boxValidacionPeso.setStyle("-fx-background-color: #FCE8E9; -fx-border-color: #E7B8BC; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 12;");
            btnCompletarCheckIn.setDisable(true);
            return;
        }

        btnCompletarCheckIn.setDisable(false);
        boxValidacionPeso.setStyle("");
        boxValidacionPeso.getStyleClass().setAll("info-banner-green");

        if (piezas == 0 || peso == 0) {
            lblEstadoPeso.setText("✓ Viaja únicamente con equipaje de mano (10 kg cabina)");
            lblDesgloseCargo.setText("Sin maletas en bodega · Cargo adicional: $0 MXN");
        } else if (cargo == 0) {
            lblEstadoPeso.setText("✓ Dentro de franquicia incluida (" + piezas + " pieza · " + String.format("%.1f kg", peso) + ")");
            lblDesgloseCargo.setText("Cargo adicional: $0 MXN");
        } else {
            lblEstadoPeso.setText("⚠ Aplica cargo por pieza adicional / sobrepeso (" + String.format("%.1f kg", peso) + ")");
            lblDesgloseCargo.setText("Total a cobrar en mostrador: " + String.format("$%,.0f MXN", cargo));
        }
    }

    @FXML
    private void completarCheckIn() {
        if (registroSeleccionado == null) return;
        double[] res = calcularPesoYCargo();
        if (res[0] < 0 || res[1] == -999) return;

        int piezas = spnPiezas.getValue();
        double peso = res[0];
        double cargo = res[1];

        registroSeleccionado.setPiezas(piezas);
        registroSeleccionado.setPesoKg(piezas == 0 ? 0 : peso);
        registroSeleccionado.setCargoExtra(cargo);
        registroSeleccionado.setEstadoCheckIn("Check-in listo");

        if (piezas > 0 && peso > 0) {
            if ("Sin maleta".equals(registroSeleccionado.getCodigoEtiqueta()) || "Solo cabina".equals(registroSeleccionado.getCodigoEtiqueta())) {
                registroSeleccionado.setCodigoEtiqueta("BAG-" + (84930 + new Random().nextInt(900)));
            }
            registroSeleccionado.setEstadoRastreo("Documentada en mostrador");
        } else {
            registroSeleccionado.setCodigoEtiqueta("Solo cabina");
            registroSeleccionado.setEstadoRastreo("Sin equipaje documentado");
        }

        btnCompletarCheckIn.setDisable(true);
        new Thread(() -> {
            try {
                EquipajeRepository.guardarCheckInYEquipaje(registroSeleccionado);
                Platform.runLater(() -> {
                    btnCompletarCheckIn.setDisable(false);
                    tablaEquipaje.refresh();
                    cargarEnMostrador(registroSeleccionado);
                    actualizarKpis();
                    mostrarPaseAbordar();
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> btnCompletarCheckIn.setDisable(false));
            }
        }).start();
    }

    @FXML
    private void mostrarPaseAbordar() {
        if (registroSeleccionado == null) return;
        EquipajeRegistro r = registroSeleccionado;

        Alert pase = new Alert(Alert.AlertType.INFORMATION);
        pase.setTitle("Pase de Abordar Digital · Guardado en Firestore");
        pase.setHeaderText("BOARDING PASS · " + r.getLocalizador() + " (" + r.getEstadoCheckIn().toUpperCase() + ")");
        pase.setContentText(
                "Pasajero: " + r.getPasajero() + "\n" +
                        "Vuelo: " + r.getVueloNumero() + " · Ruta: " + r.getRuta() + "\n" +
                        "Asiento(s): " + r.getAsiento() + "   |   Puerta de embarque: " + r.getPuerta() + "\n" +
                        "--------------------------------------------------\n" +
                        "Equipaje documentado: " + r.getEquipajeResumen() + "\n" +
                        "Etiqueta de rastreo: " + r.getCodigoEtiqueta() + "\n" +
                        "Estado en banda: " + r.getEstadoRastreo() + "\n" +
                        "Cargo extra liquidado: " + r.getCargoFormateado()
        );
        pase.showAndWait();
    }

    @FXML
    private void avanzarEstadoRastreo() {
        if (registroSeleccionado == null) return;
        EquipajeRegistro r = registroSeleccionado;
        if (r.getPiezas() == 0 || "Pendiente".equalsIgnoreCase(r.getEstadoRastreo())) {
            Alert warn = new Alert(Alert.AlertType.WARNING);
            warn.setTitle("Sin maleta documentada");
            warn.setHeaderText("Completa primero el check-in con equipaje");
            warn.setContentText("El pasajero debe tener al menos 1 pieza documentada para rastrearla en banda.");
            warn.showAndWait();
            return;
        }

        List<String> flujo = List.of(
                "Documentada en mostrador",
                "En banda de seguridad",
                "Cargada en bodega",
                "Entregada en destino"
        );
        int idx = flujo.indexOf(r.getEstadoRastreo());
        String siguiente = (idx >= 0 && idx < flujo.size() - 1) ? flujo.get(idx + 1) : flujo.get(0);
        r.setEstadoRastreo(siguiente);

        new Thread(() -> {
            try {
                EquipajeRepository.actualizarEstadoRastreo(r);
                Platform.runLater(() -> tablaEquipaje.refresh());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void actualizarKpis() {
        long listos = listaFiltrada.stream().filter(r -> "Check-in listo".equalsIgnoreCase(r.getEstadoCheckIn())).count();
        int totalPiezas = listaFiltrada.stream().mapToInt(EquipajeRegistro::getPiezas).sum();
        double totalPeso = listaFiltrada.stream().mapToDouble(EquipajeRegistro::getPesoKg).sum();
        double totalCargos = listaFiltrada.stream().mapToDouble(EquipajeRegistro::getCargoExtra).sum();

        lblKpiCheckIn.setText(listos + " / " + listaFiltrada.size());
        lblKpiPiezas.setText(totalPiezas + (totalPiezas == 1 ? " pieza" : " piezas"));
        lblKpiPesoTotal.setText(String.format("%.1f kg", totalPeso));
        lblKpiCargos.setText(String.format("$%,.0f MXN", totalCargos));
    }
}