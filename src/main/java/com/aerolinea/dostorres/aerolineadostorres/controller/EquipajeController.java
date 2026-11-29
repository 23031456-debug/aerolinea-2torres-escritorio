package com.aerolinea.dostorres.aerolineadostorres.controller;

import com.aerolinea.dostorres.aerolineadostorres.model.EquipajeRegistro;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Random;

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

        cmbFiltroVuelo.setItems(FXCollections.observableArrayList(
                "Todos los vuelos", "AE 204 · MEX → CUN", "AE 208 · MEX → CUN", "AE 410 · MEX → MID"
        ));
        cmbFiltroVuelo.setValue("Todos los vuelos");

        cargarDatosIniciales();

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

        tablaEquipaje.getSelectionModel().selectFirst();
        actualizarKpis();
    }

    private void cargarDatosIniciales() {
        listaRegistros.setAll(
                new EquipajeRegistro("A7K9Q2", "Valeria Morales", "AE 204", "MEX → CUN",
                        "5A", "Puerta 12", "Check-in listo", "BAG-84920",
                        1, 18.5, 0, "Cargada en bodega"),

                new EquipajeRegistro("H2L8M4", "Andrés Luna", "AE 204", "MEX → CUN",
                        "4C, 4D", "Puerta 12", "Check-in listo", "BAG-84921",
                        2, 40.0, 1100, "En banda de seguridad"),

                new EquipajeRegistro("J9T3P6", "Sofía Castro", "AE 204", "MEX → CUN",
                        "3B", "Puerta 12", "Pendiente", "Sin maleta",
                        0, 0.0, 0, "Pendiente"),

                new EquipajeRegistro("WXNX6U", "Valeria Morales (Grupo 6)", "AE 204", "MEX → CUN",
                        "1C–4B", "Puerta 12", "Pendiente", "Sin maleta",
                        3, 54.0, 0, "Pendiente"),

                new EquipajeRegistro("M8P2K1", "Luis Ortega", "AE 410", "MEX → MID",
                        "2A", "Puerta 06", "Check-in listo", "BAG-84915",
                        1, 21.0, 0, "Cargada en bodega")
        );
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
            return new double[]{peso, -999}; // Excede límite de seguridad de 32 kg por maleta
        }

        double cargo = 0;
        if (piezas > 1) {
            cargo += (piezas - 1) * 1100.0; // $1,100 MXN por pieza adicional
        }
        if (peso > piezas * limitePorPieza) {
            cargo += 850.0; // $850 MXN por sobrepeso (23.1 a 32 kg)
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
            if ("Sin maleta".equals(registroSeleccionado.getCodigoEtiqueta())) {
                registroSeleccionado.setCodigoEtiqueta("BAG-" + (84930 + new Random().nextInt(900)));
            }
            registroSeleccionado.setEstadoRastreo("Documentada en mostrador");
        } else {
            registroSeleccionado.setCodigoEtiqueta("Solo cabina");
            registroSeleccionado.setEstadoRastreo("Sin equipaje documentado");
        }

        tablaEquipaje.refresh();
        cargarEnMostrador(registroSeleccionado);
        actualizarKpis();
        mostrarPaseAbordar();
    }

    @FXML
    private void mostrarPaseAbordar() {
        if (registroSeleccionado == null) return;
        EquipajeRegistro r = registroSeleccionado;

        Alert pase = new Alert(Alert.AlertType.INFORMATION);
        pase.setTitle("Pase de Abordar Digital · Aerolíneas 2Torres");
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

        tablaEquipaje.refresh();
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