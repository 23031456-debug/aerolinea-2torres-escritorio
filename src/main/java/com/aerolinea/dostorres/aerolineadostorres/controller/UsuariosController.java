package com.aerolinea.dostorres.aerolineadostorres.controller;

import com.aerolinea.dostorres.aerolineadostorres.model.UsuarioCuenta;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.util.Random;

public class UsuariosController {

    @FXML private Label lblKpiTotal, lblKpiActivas, lblKpiAdmins, lblKpiBloqueadas, lblConteoUsuarios;
    @FXML private TextField txtBuscarUsuario;
    @FXML private ComboBox<String> cmbFiltroRol;
    @FXML private TableView<UsuarioCuenta> tablaUsuarios;
    @FXML private TableColumn<UsuarioCuenta, String> colId, colNombre, colCorreo, colRol, colEstado;

    // Panel derecho
    @FXML private Label lblDetalleId, lblBadgeEstado, lblUltimoAcceso, lblResumenPermisos;
    @FXML private TextField txtNombre, txtCorreo, txtPerfil;
    @FXML private ComboBox<String> cmbRol;
    @FXML private CheckBox chkForzarCambio;
    @FXML private Button btnBloquearCuenta;

    private final ObservableList<UsuarioCuenta> listaUsuarios = FXCollections.observableArrayList();
    private FilteredList<UsuarioCuenta> listaFiltrada;
    private UsuarioCuenta usuarioSeleccionado;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idUsuario"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        colRol.setCellValueFactory(new PropertyValueFactory<>("rolResumen"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estadoCuenta"));
        tablaUsuarios.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        cmbFiltroRol.setItems(FXCollections.observableArrayList("Todos los roles", "ADMIN", "EMPLEADO", "CLIENTE"));
        cmbFiltroRol.setValue("Todos los roles");

        cmbRol.setItems(FXCollections.observableArrayList("ADMIN", "EMPLEADO", "CLIENTE"));

        cargarUsuariosIniciales();

        listaFiltrada = new FilteredList<>(listaUsuarios, u -> true);
        tablaUsuarios.setItems(listaFiltrada);

        txtBuscarUsuario.textProperty().addListener((obs, o, n) -> aplicarFiltros());
        cmbFiltroRol.setOnAction(e -> aplicarFiltros());

        cmbRol.setOnAction(e -> actualizarDescripcionPermisos(cmbRol.getValue()));

        tablaUsuarios.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                mostrarCuenta(newSel);
            }
        });

        tablaUsuarios.getSelectionModel().selectFirst();
        actualizarKpis();
    }

    private void cargarUsuariosIniciales() {
        listaUsuarios.setAll(
                new UsuarioCuenta("USR-01", "Administrador General", "admin@2torres.mx", "ADMIN",
                        "Dirección de Operaciones", "Activo", "Hoy · 00:05 hrs (Base MEX)", false),

                new UsuarioCuenta("USR-02", "Fernanda Soto", "fernanda.soto@2torres.mx", "EMPLEADO",
                        "Mostrador y Abordaje", "Activo", "Ayer · 19:40 hrs (Base MEX)", false),

                new UsuarioCuenta("USR-03", "Cap. Alejandro Ríos", "alejandro.rios@2torres.mx", "EMPLEADO",
                        "Tripulación de Vuelo", "Activo", "27 nov 2026 · 14:15 hrs", false),

                new UsuarioCuenta("USR-04", "Valeria Morales", "valeria.morales@email.com", "CLIENTE",
                        "Aera Club Plata", "Activo", "28 nov 2026 · 21:10 hrs", false),

                new UsuarioCuenta("USR-05", "Andrés Luna", "andres.luna@email.com", "CLIENTE",
                        "Aera Club Esencial", "Activo", "25 nov 2026 · 11:30 hrs", false),

                new UsuarioCuenta("USR-06", "Roberto Méndez (Externo)", "roberto.ext@2torres.mx", "EMPLEADO",
                        "Auditoría Temporal", "Bloqueado", "10 oct 2026 · 09:00 hrs", true)
        );
    }

    private void aplicarFiltros() {
        String filtro = txtBuscarUsuario.getText() == null ? "" : txtBuscarUsuario.getText().trim().toLowerCase();
        String rolSel = cmbFiltroRol.getValue();

        listaFiltrada.setPredicate(u -> {
            boolean coincideRol = rolSel == null || rolSel.startsWith("Todos") || u.getRol().equals(rolSel);
            boolean coincideTexto = filtro.isEmpty()
                    || u.getIdUsuario().toLowerCase().contains(filtro)
                    || u.getNombre().toLowerCase().contains(filtro)
                    || u.getCorreo().toLowerCase().contains(filtro);
            return coincideRol && coincideTexto;
        });
        lblConteoUsuarios.setText(listaFiltrada.size() + " usuarios");
    }

    private void mostrarCuenta(UsuarioCuenta u) {
        this.usuarioSeleccionado = u;
        lblDetalleId.setText("Cuenta · " + u.getIdUsuario());
        txtNombre.setText(u.getNombre());
        txtCorreo.setText(u.getCorreo());
        cmbRol.setValue(u.getRol());
        txtPerfil.setText(u.getDepartamentoPerfil());
        chkForzarCambio.setSelected(u.isRequiereCambioPassword());
        lblUltimoAcceso.setText("Último acceso: " + u.getUltimoAcceso());

        actualizarDescripcionPermisos(u.getRol());
        actualizarEstadoVisual(u.getEstadoCuenta());
    }

    private void actualizarDescripcionPermisos(String rol) {
        if (rol == null) return;
        switch (rol) {
            case "ADMIN" -> lblResumenPermisos.setText("Acceso completo: vuelos, clientes, reservaciones, equipaje, personal, nómina y seguridad.");
            case "EMPLEADO" -> lblResumenPermisos.setText("Acceso operativo: consulta de vuelos, check-in y documentación de equipaje en mostrador.");
            case "CLIENTE" -> lblResumenPermisos.setText("Acceso portal pasajero: búsqueda de vuelos, compra de boletos y consulta de sus reservaciones.");
        }
    }

    private void actualizarEstadoVisual(String estado) {
        boolean bloqueado = "Bloqueado".equalsIgnoreCase(estado);
        lblBadgeEstado.setText(estado);
        lblBadgeEstado.getStyleClass().setAll(bloqueado ? "badge-red" : "badge-green");
        btnBloquearCuenta.setText(bloqueado ? "Reactivar acceso de esta cuenta" : "Bloquear acceso de esta cuenta");
    }

    @FXML
    private void guardarCambiosUsuario() {
        if (usuarioSeleccionado == null) return;
        usuarioSeleccionado.setNombre(txtNombre.getText().trim());
        usuarioSeleccionado.setCorreo(txtCorreo.getText().trim());
        usuarioSeleccionado.setRol(cmbRol.getValue());
        usuarioSeleccionado.setDepartamentoPerfil(txtPerfil.getText().trim());
        usuarioSeleccionado.setRequiereCambioPassword(chkForzarCambio.isSelected());

        tablaUsuarios.refresh();
        actualizarKpis();

        Alert ok = new Alert(Alert.AlertType.INFORMATION);
        ok.setTitle("Permisos actualizados");
        ok.setHeaderText("Cuenta " + usuarioSeleccionado.getIdUsuario() + " actualizada");
        ok.setContentText("Se guardaron los permisos para " + usuarioSeleccionado.getNombre()
                + " con rol " + usuarioSeleccionado.getRol() + ".");
        ok.showAndWait();
    }

    @FXML
    private void restablecerPassword() {
        if (usuarioSeleccionado == null) return;
        String claveTemp = "2Torres#" + (1000 + new Random().nextInt(9000));
        usuarioSeleccionado.setRequiereCambioPassword(true);
        chkForzarCambio.setSelected(true);

        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle("Contraseña temporal generada");
        info.setHeaderText("Restablecimiento para " + usuarioSeleccionado.getCorreo());
        info.setContentText("Clave temporal asignada: " + claveTemp
                + "\nEl sistema solicitará definir una contraseña nueva en el próximo inicio de sesión.");
        info.showAndWait();
    }

    @FXML
    private void toggleBloqueoCuenta() {
        if (usuarioSeleccionado == null) return;
        if ("USR-01".equals(usuarioSeleccionado.getIdUsuario())) {
            Alert warn = new Alert(Alert.AlertType.WARNING);
            warn.setTitle("Protección de administrador principal");
            warn.setHeaderText("No se puede bloquear la cuenta maestra USR-01");
            warn.setContentText("Debe existir al menos un administrador general activo en el sistema.");
            warn.showAndWait();
            return;
        }

        String nuevoEstado = "Bloqueado".equalsIgnoreCase(usuarioSeleccionado.getEstadoCuenta()) ? "Activo" : "Bloqueado";
        usuarioSeleccionado.setEstadoCuenta(nuevoEstado);
        tablaUsuarios.refresh();
        actualizarEstadoVisual(nuevoEstado);
        actualizarKpis();
    }

    @FXML
    private void abrirDialogoNuevoUsuario() {
        Dialog<UsuarioCuenta> dialog = new Dialog<>();
        dialog.setTitle("Nueva cuenta de acceso · Aerolíneas 2Torres");
        dialog.setHeaderText("Crear credencial de inicio de sesión");

        ButtonType btnCrear = new ButtonType("Crear cuenta", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnCrear, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        TextField fNombre = new TextField();
        fNombre.setPromptText("Ej. Laura Jiménez");
        TextField fCorreo = new TextField();
        fCorreo.setPromptText("laura.jimenez@2torres.mx");
        ComboBox<String> fRol = new ComboBox<>(FXCollections.observableArrayList("ADMIN", "EMPLEADO", "CLIENTE"));
        fRol.setValue("EMPLEADO");
        TextField fPerfil = new TextField("Mostrador Base GDL");

        grid.addRow(0, new Label("Nombre completo:"), fNombre);
        grid.addRow(1, new Label("Correo electrónico:"), fCorreo);
        grid.addRow(2, new Label("Rol de acceso:"), fRol);
        grid.addRow(3, new Label("Departamento / Perfil:"), fPerfil);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnCrear && !fNombre.getText().isBlank() && !fCorreo.getText().isBlank()) {
                String nuevoId = String.format("USR-%02d", listaUsuarios.size() + 1);
                return new UsuarioCuenta(nuevoId, fNombre.getText().trim(), fCorreo.getText().trim(),
                        fRol.getValue(), fPerfil.getText().trim(), "Activo", "Sin accesos previos", true);
            }
            return null;
        });

        dialog.showAndWait().ifPresent(nuevo -> {
            listaUsuarios.add(0, nuevo);
            tablaUsuarios.getSelectionModel().select(nuevo);
            actualizarKpis();
        });
    }

    private void actualizarKpis() {
        long total = listaUsuarios.size();
        long activas = listaUsuarios.stream().filter(u -> "Activo".equalsIgnoreCase(u.getEstadoCuenta())).count();
        long admins = listaUsuarios.stream().filter(u -> "ADMIN".equalsIgnoreCase(u.getRol())).count();
        long bloqueadas = listaUsuarios.stream().filter(u -> "Bloqueado".equalsIgnoreCase(u.getEstadoCuenta())).count();

        lblKpiTotal.setText(total + " cuentas");
        lblKpiActivas.setText(activas + " activas");
        lblKpiAdmins.setText(admins + " ADMIN");
        lblKpiBloqueadas.setText(bloqueadas + (bloqueadas == 1 ? " bloqueada" : " bloqueadas"));
        lblConteoUsuarios.setText(listaFiltrada.size() + " usuarios");
    }
}