package com.aerolinea.dostorres.aerolineadostorres.controller;

import com.aerolinea.dostorres.aerolineadostorres.model.Empleado;
import com.aerolinea.dostorres.aerolineadostorres.service.EmpleadoRepository;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.util.List;

public class EmpleadosController {

    @FXML private Label lblKpiTotal, lblKpiTripulacion, lblKpiDisponibles, lblKpiEnRuta, lblConteoEmpleados;
    @FXML private TextField txtBuscarEmpleado;
    @FXML private ComboBox<String> cmbFiltroDepartamento;
    @FXML private TableView<Empleado> tablaEmpleados;
    @FXML private TableColumn<Empleado, String> colId, colNombre, colRolBase, colLicencia, colEstado;

    // Ficha derecha
    @FXML private Label lblFichaTitulo, lblBadgeEstado;
    @FXML private TextField txtNombre, txtCorreo, txtTelefono, txtPuesto, txtLicencia, txtVigencia, txtSalarioBase;
    @FXML private ComboBox<String> cmbDepartamento, cmbBase, cmbEstadoOperativo;

    private final ObservableList<Empleado> listaEmpleados = FXCollections.observableArrayList();
    private FilteredList<Empleado> listaFiltrada;
    private Empleado empleadoSeleccionado;

    private final List<String> departamentos = List.of(
            "Tripulación de Vuelo", "Sobrecargos", "Operaciones en Tierra", "Mantenimiento"
    );
    private final List<String> bases = List.of("MEX", "GDL", "CUN", "MTY");
    private final List<String> estados = List.of("Activo", "En vuelo", "Descanso", "Incapacidad", "Baja");

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idEmpleado"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colRolBase.setCellValueFactory(new PropertyValueFactory<>("rolBaseResumen"));
        colLicencia.setCellValueFactory(new PropertyValueFactory<>("licenciaResumen"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estadoOperativo"));
        tablaEmpleados.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        cmbFiltroDepartamento.setItems(FXCollections.observableArrayList(
                "Todos los departamentos", "Tripulación de Vuelo", "Sobrecargos", "Operaciones en Tierra", "Mantenimiento"
        ));
        cmbFiltroDepartamento.setValue("Todos los departamentos");

        cmbDepartamento.setItems(FXCollections.observableArrayList(departamentos));
        cmbBase.setItems(FXCollections.observableArrayList(bases));
        cmbEstadoOperativo.setItems(FXCollections.observableArrayList(estados));

        listaFiltrada = new FilteredList<>(listaEmpleados, e -> true);
        tablaEmpleados.setItems(listaFiltrada);

        txtBuscarEmpleado.textProperty().addListener((obs, o, n) -> aplicarFiltros());
        cmbFiltroDepartamento.setOnAction(e -> aplicarFiltros());

        tablaEmpleados.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                mostrarExpediente(newSel);
            }
        });

        cargarPersonalDesdeFirestore();
    }

    private void cargarPersonalDesdeFirestore() {
        lblConteoEmpleados.setText("Cargando desde Firestore...");
        new Thread(() -> {
            try {
                List<Empleado> remotos = EmpleadoRepository.obtenerTodos();
                Platform.runLater(() -> {
                    listaEmpleados.setAll(remotos);
                    if (!listaEmpleados.isEmpty()) {
                        tablaEmpleados.getSelectionModel().selectFirst();
                    }
                    actualizarKpis();
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> lblConteoEmpleados.setText("Error al cargar Firestore"));
            }
        }).start();
    }

    private void aplicarFiltros() {
        String filtro = txtBuscarEmpleado.getText() == null ? "" : txtBuscarEmpleado.getText().trim().toLowerCase();
        String dep = cmbFiltroDepartamento.getValue();

        listaFiltrada.setPredicate(e -> {
            boolean coincideDep = dep == null || dep.startsWith("Todos") || e.getDepartamento().equals(dep);
            boolean coincideTexto = filtro.isEmpty()
                    || e.getIdEmpleado().toLowerCase().contains(filtro)
                    || e.getNombre().toLowerCase().contains(filtro)
                    || e.getLicenciaNumero().toLowerCase().contains(filtro)
                    || e.getPuesto().toLowerCase().contains(filtro);
            return coincideDep && coincideTexto;
        });
        lblConteoEmpleados.setText(listaFiltrada.size() + " registros (Firestore)");
    }

    private void mostrarExpediente(Empleado e) {
        this.empleadoSeleccionado = e;
        lblFichaTitulo.setText("Expediente · " + e.getIdEmpleado());
        txtNombre.setText(e.getNombre());
        txtCorreo.setText(e.getCorreo());
        txtTelefono.setText(e.getTelefono());
        cmbDepartamento.setValue(e.getDepartamento());
        cmbBase.setValue(e.getBaseOperativa());
        txtPuesto.setText(e.getPuesto());
        txtLicencia.setText(e.getLicenciaNumero());
        txtVigencia.setText(e.getLicenciaVigencia());
        cmbEstadoOperativo.setValue(e.getEstadoOperativo());
        txtSalarioBase.setText(String.format("%.0f", e.getSalarioBaseQuincenal()));

        actualizarBadgeEstado(e.getEstadoOperativo());
    }

    private void actualizarBadgeEstado(String estado) {
        lblBadgeEstado.setText(estado);
        if ("Baja".equalsIgnoreCase(estado) || "Incapacidad".equalsIgnoreCase(estado)) {
            lblBadgeEstado.getStyleClass().setAll("badge-red");
        } else if ("Descanso".equalsIgnoreCase(estado)) {
            lblBadgeEstado.getStyleClass().setAll("badge-amber");
        } else {
            lblBadgeEstado.getStyleClass().setAll("badge-green");
        }
    }

    @FXML
    private void guardarCambiosEmpleado() {
        if (empleadoSeleccionado == null) return;
        double salario = empleadoSeleccionado.getSalarioBaseQuincenal();
        try {
            salario = Double.parseDouble(txtSalarioBase.getText().trim());
        } catch (NumberFormatException ignored) {}

        empleadoSeleccionado.setNombre(txtNombre.getText().trim());
        empleadoSeleccionado.setCorreo(txtCorreo.getText().trim());
        empleadoSeleccionado.setTelefono(txtTelefono.getText().trim());
        empleadoSeleccionado.setDepartamento(cmbDepartamento.getValue());
        empleadoSeleccionado.setBaseOperativa(cmbBase.getValue());
        empleadoSeleccionado.setPuesto(txtPuesto.getText().trim());
        empleadoSeleccionado.setLicenciaNumero(txtLicencia.getText().trim());
        empleadoSeleccionado.setLicenciaVigencia(txtVigencia.getText().trim());
        empleadoSeleccionado.setEstadoOperativo(cmbEstadoOperativo.getValue());
        empleadoSeleccionado.setSalarioBaseQuincenal(salario);

        new Thread(() -> {
            try {
                EmpleadoRepository.guardarOActualizar(empleadoSeleccionado);
                Platform.runLater(() -> {
                    tablaEmpleados.refresh();
                    actualizarBadgeEstado(empleadoSeleccionado.getEstadoOperativo());
                    actualizarKpis();

                    Alert ok = new Alert(Alert.AlertType.INFORMATION);
                    ok.setTitle("Expediente sincronizado en Firestore");
                    ok.setHeaderText("Cambios guardados para " + empleadoSeleccionado.getIdEmpleado());
                    ok.setContentText("Se actualizó la ficha operativa de " + empleadoSeleccionado.getNombre() + " en la nube.");
                    ok.showAndWait();
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    private void toggleBajaEmpleado() {
        if (empleadoSeleccionado == null) return;
        String nuevoEstado = "Baja".equalsIgnoreCase(empleadoSeleccionado.getEstadoOperativo()) ? "Activo" : "Baja";
        empleadoSeleccionado.setEstadoOperativo(nuevoEstado);
        cmbEstadoOperativo.setValue(nuevoEstado);

        new Thread(() -> {
            try {
                EmpleadoRepository.guardarOActualizar(empleadoSeleccionado);
                Platform.runLater(() -> {
                    tablaEmpleados.refresh();
                    actualizarBadgeEstado(nuevoEstado);
                    actualizarKpis();
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    private void abrirDialogoNuevoEmpleado() {
        Dialog<Empleado> dialog = new Dialog<>();
        dialog.setTitle("Alta de colaborador · Firestore");
        dialog.setHeaderText("Registrar nuevo integrante en plantilla y USUARIOS");

        ButtonType btnCrear = new ButtonType("Guardar en Firestore", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnCrear, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        TextField fNombre = new TextField();
        fNombre.setPromptText("Ej. P.O. Héctor Salas");
        TextField fCorreo = new TextField();
        fCorreo.setPromptText("hector.salas@2torres.mx");
        TextField fTel = new TextField("+52 55 4102 8899");
        ComboBox<String> fDep = new ComboBox<>(FXCollections.observableArrayList(departamentos));
        fDep.setValue("Tripulación de Vuelo");
        TextField fPuesto = new TextField("Primer Oficial A320");
        ComboBox<String> fBase = new ComboBox<>(FXCollections.observableArrayList(bases));
        fBase.setValue("MEX");
        TextField fLic = new TextField("PC-81204");
        TextField fVig = new TextField("12 dic 2028");
        TextField fSal = new TextField("25000");

        grid.addRow(0, new Label("Nombre completo:"), fNombre);
        grid.addRow(1, new Label("Correo:"), fCorreo);
        grid.addRow(2, new Label("Teléfono:"), fTel);
        grid.addRow(3, new Label("Departamento:"), fDep);
        grid.addRow(4, new Label("Puesto:"), fPuesto);
        grid.addRow(5, new Label("Base:"), fBase);
        grid.addRow(6, new Label("Licencia AFAC:"), fLic);
        grid.addRow(7, new Label("Vigencia:"), fVig);
        grid.addRow(8, new Label("Sueldo quincenal:"), fSal);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnCrear && !fNombre.getText().isBlank()) {
                double sal = 15000;
                try { sal = Double.parseDouble(fSal.getText().trim()); } catch (NumberFormatException ignored) {}
                String nuevoId = "EMP-" + (101 + listaEmpleados.size());
                return new Empleado(nuevoId, fNombre.getText().trim(), fCorreo.getText().trim(), fTel.getText().trim(),
                        fDep.getValue(), fPuesto.getText().trim(), fBase.getValue(),
                        fLic.getText().trim(), fVig.getText().trim(), "Activo", sal);
            }
            return null;
        });

        dialog.showAndWait().ifPresent(nuevo -> new Thread(() -> {
            try {
                EmpleadoRepository.guardarOActualizar(nuevo);
                Platform.runLater(() -> {
                    listaEmpleados.add(0, nuevo);
                    tablaEmpleados.getSelectionModel().select(nuevo);
                    actualizarKpis();
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start());
    }

    private void actualizarKpis() {
        long activosTotal = listaEmpleados.stream().filter(e -> !"Baja".equalsIgnoreCase(e.getEstadoOperativo())).count();
        long tripulacion = listaEmpleados.stream()
                .filter(e -> !"Baja".equalsIgnoreCase(e.getEstadoOperativo()))
                .filter(e -> e.getDepartamento().equals("Tripulación de Vuelo") || e.getDepartamento().equals("Sobrecargos"))
                .count();
        long disponibles = listaEmpleados.stream().filter(e -> "Activo".equalsIgnoreCase(e.getEstadoOperativo())).count();
        long enRuta = listaEmpleados.stream()
                .filter(e -> "En vuelo".equalsIgnoreCase(e.getEstadoOperativo()) || "Descanso".equalsIgnoreCase(e.getEstadoOperativo()))
                .count();

        lblKpiTotal.setText(activosTotal + " colaboradores");
        lblKpiTripulacion.setText(tripulacion + " asignados");
        lblKpiDisponibles.setText(disponibles + " activos");
        lblKpiEnRuta.setText(enRuta + " en rotación");
        lblConteoEmpleados.setText(listaFiltrada.size() + " registros (Firestore)");
    }
}