package com.aerolinea.dostorres.aerolineadostorres.controller;

import com.aerolinea.dostorres.aerolineadostorres.model.UsuarioCuenta;
import com.aerolinea.dostorres.aerolineadostorres.service.UsuarioRepository;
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
import java.util.Random;

public class UsuariosController {

    @FXML private Label lblKpiTotal, lblKpiActivas, lblKpiAdmins, lblKpiBloqueadas, lblConteoUsuarios;
    @FXML private TextField txtBuscarUsuario;
    @FXML private ComboBox<String> cmbFiltroRol;
    @FXML private TableView<UsuarioCuenta> tablaUsuarios;
    @FXML private TableColumn<UsuarioCuenta, String> colId, colNombre, colCorreo, colRol, colEstado;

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

        cargarUsuariosDesdeFirestore();
    }

    private void cargarUsuariosDesdeFirestore() {
        lblConteoUsuarios.setText("Cargando desde Firestore...");
        new Thread(() -> {
            try {
                List<UsuarioCuenta> remotos = UsuarioRepository.obtenerTodos();
                Platform.runLater(() -> {
                    listaUsuarios.setAll(remotos);
                    if (!listaUsuarios.isEmpty()) {
                        tablaUsuarios.getSelectionModel().selectFirst();
                    }
                    actualizarKpis();
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> lblConteoUsuarios.setText("Error al cargar Firestore"));
            }
        }).start();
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
        lblConteoUsuarios.setText(listaFiltrada.size() + " usuarios (Firestore)");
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

        new Thread(() -> {
            try {
                UsuarioRepository.guardarOActualizar(usuarioSeleccionado);
                Platform.runLater(() -> {
                    tablaUsuarios.refresh();
                    actualizarKpis();
                    Alert ok = new Alert(Alert.AlertType.INFORMATION);
                    ok.setTitle("Permisos actualizados en Firestore");
                    ok.setHeaderText("Cuenta " + usuarioSeleccionado.getIdUsuario() + " sincronizada");
                    ok.setContentText("Cambios guardados en la nube para " + usuarioSeleccionado.getNombre() + ".");
                    ok.showAndWait();
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    private void restablecerPassword() {
        if (usuarioSeleccionado == null) return;
        String claveTemp = "2Torres#" + (1000 + new Random().nextInt(9000));
        usuarioSeleccionado.setPassword(claveTemp);
        usuarioSeleccionado.setRequiereCambioPassword(true);
        chkForzarCambio.setSelected(true);

        new Thread(() -> {
            try {
                UsuarioRepository.guardarOActualizar(usuarioSeleccionado);
                Platform.runLater(() -> {
                    Alert info = new Alert(Alert.AlertType.INFORMATION);
                    info.setTitle("Contraseña actualizada en Firestore");
                    info.setHeaderText("Restablecimiento para " + usuarioSeleccionado.getCorreo());
                    info.setContentText("Nueva clave guardada en Firebase: " + claveTemp);
                    info.showAndWait();
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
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

        new Thread(() -> {
            try {
                UsuarioRepository.guardarOActualizar(usuarioSeleccionado);
                Platform.runLater(() -> {
                    tablaUsuarios.refresh();
                    actualizarEstadoVisual(nuevoEstado);
                    actualizarKpis();
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    private void abrirDialogoNuevoUsuario() {
        Dialog<UsuarioCuenta> dialog = new Dialog<>();
        dialog.setTitle("Nueva cuenta de acceso · Firestore");
        dialog.setHeaderText("Crear credencial en colección USUARIOS");

        ButtonType btnCrear = new ButtonType("Guardar en Firestore", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnCrear, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        TextField fNombre = new TextField();
        fNombre.setPromptText("Ej. Laura Jiménez");
        TextField fCorreo = new TextField();
        fCorreo.setPromptText("laura.jimenez@2torres.mx");
        PasswordField fPass = new PasswordField();
        fPass.setPromptText("Contraseña inicial");
        ComboBox<String> fRol = new ComboBox<>(FXCollections.observableArrayList("ADMIN", "EMPLEADO", "CLIENTE"));
        fRol.setValue("EMPLEADO");
        TextField fPerfil = new TextField("Mostrador Base GDL");

        grid.addRow(0, new Label("Nombre completo:"), fNombre);
        grid.addRow(1, new Label("Correo electrónico:"), fCorreo);
        grid.addRow(2, new Label("Contraseña:"), fPass);
        grid.addRow(3, new Label("Rol de acceso:"), fRol);
        grid.addRow(4, new Label("Departamento / Perfil:"), fPerfil);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnCrear && !fNombre.getText().isBlank() && !fCorreo.getText().isBlank()) {
                UsuarioCuenta nueva = new UsuarioCuenta(null, fNombre.getText().trim(), fCorreo.getText().trim(),
                        fRol.getValue(), fPerfil.getText().trim(), "Activo", "Sin accesos previos", false);
                nueva.setPassword(fPass.getText().isBlank() ? "123456" : fPass.getText());
                return nueva;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(nuevo -> new Thread(() -> {
            try {
                UsuarioRepository.guardarOActualizar(nuevo);
                Platform.runLater(() -> {
                    listaUsuarios.add(0, nuevo);
                    tablaUsuarios.getSelectionModel().select(nuevo);
                    actualizarKpis();
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start());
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
        lblConteoUsuarios.setText(listaFiltrada.size() + " usuarios (Firestore)");
    }
}