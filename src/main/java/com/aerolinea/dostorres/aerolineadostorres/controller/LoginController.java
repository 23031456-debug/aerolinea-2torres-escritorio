package com.aerolinea.dostorres.aerolineadostorres.controller;

import com.aerolinea.dostorres.aerolineadostorres.HelloApplication;
import com.aerolinea.dostorres.aerolineadostorres.model.UsuarioSesion;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class LoginController {

    @FXML private Label lblBadgePortal, lblHeroTitulo, lblHeroSubtitulo;
    @FXML private Label lblFormTitulo, lblFormSubtitulo, lblCorreo, lblAvisoAdmin, lblError, lblPieAyuda;
    @FXML private Button btnTabPersonal, btnTabAdmin, btnTabCliente;
    @FXML private Button btnMostrarPass, btnIniciarSesion, btnAccionPie;
    @FXML private TextField txtCorreo, txtPasswordVisible;
    @FXML private PasswordField txtPassword;

    private String modoRol = "EMPLEADO"; // "EMPLEADO", "ADMIN", "CLIENTE"
    private boolean passwordMostrada = false;

    @FXML
    public void initialize() {
        seleccionarPersonal();
    }

    @FXML
    private void seleccionarPersonal() {
        modoRol = "EMPLEADO";
        actualizarTabs(btnTabPersonal);
        lblBadgePortal.setText("PORTAL DEL PERSONAL");
        lblHeroTitulo.setText("Todo listo para\ntu próxima jornada.");
        lblHeroSubtitulo.setText("Consulta tus vuelos, revisa tus horarios y mantente en sintonía con tu equipo.");
        lblFormTitulo.setText("Bienvenido de nuevo");
        lblFormSubtitulo.setText("Ingresa con tu cuenta de personal de Aerolíneas 2Torres.");
        lblCorreo.setText("Correo corporativo");
        txtCorreo.setPromptText("nombre@2torres.com");
        lblAvisoAdmin.setVisible(false);
        lblAvisoAdmin.setManaged(false);
        btnIniciarSesion.setText("Iniciar sesión");
    }

    @FXML
    private void seleccionarAdmin() {
        modoRol = "ADMIN";
        actualizarTabs(btnTabAdmin);
        lblBadgePortal.setText("PORTAL ADMINISTRATIVO");
        lblHeroTitulo.setText("La operación,\nbajo tu control.");
        lblHeroSubtitulo.setText("Coordina vuelos, recursos y equipos desde un solo lugar.");
        lblFormTitulo.setText("Acceso de administración");
        lblFormSubtitulo.setText("Ingresa con tu cuenta administrativa de Aerolíneas 2Torres.");
        lblCorreo.setText("Correo corporativo");
        txtCorreo.setPromptText("administrador@2torres.com");
        lblAvisoAdmin.setVisible(true);
        lblAvisoAdmin.setManaged(true);
        btnIniciarSesion.setText("Ingresar a administración");
    }

    @FXML
    private void seleccionarCliente() {
        modoRol = "CLIENTE";
        actualizarTabs(btnTabCliente);
        lblBadgePortal.setText("PORTAL DE PASAJEROS · AERA CLUB");
        lblHeroTitulo.setText("Tu próximo viaje\nempieza aquí.");
        lblHeroSubtitulo.setText("Reserva vuelos, elige tu asiento y descarga tus pases de abordar al instante.");
        lblFormTitulo.setText("Acceso de pasajeros");
        lblFormSubtitulo.setText("Consulta tus reservaciones y puntos Aera Club.");
        lblCorreo.setText("Correo electrónico");
        txtCorreo.setPromptText("pasajero@email.com");
        lblAvisoAdmin.setVisible(false);
        lblAvisoAdmin.setManaged(false);
        btnIniciarSesion.setText("Ingresar a Mis viajes");
    }

    private void actualizarTabs(Button activo) {
        btnTabPersonal.getStyleClass().remove("segment-btn-active");
        btnTabAdmin.getStyleClass().remove("segment-btn-active");
        btnTabCliente.getStyleClass().remove("segment-btn-active");
        activo.getStyleClass().add("segment-btn-active");
        ocultarError();
    }

    @FXML
    private void toggleMostrarPassword() {
        passwordMostrada = !passwordMostrada;
        if (passwordMostrada) {
            txtPasswordVisible.setText(txtPassword.getText());
            txtPasswordVisible.setVisible(true);
            txtPasswordVisible.setManaged(true);
            txtPassword.setVisible(false);
            txtPassword.setManaged(false);
            btnMostrarPass.setText("Ocultar");
        } else {
            txtPassword.setText(txtPasswordVisible.getText());
            txtPassword.setVisible(true);
            txtPassword.setManaged(true);
            txtPasswordVisible.setVisible(false);
            txtPasswordVisible.setManaged(false);
            btnMostrarPass.setText("Mostrar");
        }
    }

    @FXML
    private void handleLogin() {
        String correo = txtCorreo.getText().trim();
        String pass = passwordMostrada ? txtPasswordVisible.getText() : txtPassword.getText();

        if (correo.isEmpty() || pass.isEmpty()) {
            mostrarError("Por favor ingresa tu correo y contraseña.");
            return;
        }

        // Sesión temporal por rol mientras conectamos Firestore Auth
        switch (modoRol) {
            case "ADMIN" -> UsuarioSesion.iniciarSesion(
                    new UsuarioSesion("Administrador General", correo, "ADMIN", "ADM-001"));
            case "EMPLEADO" -> UsuarioSesion.iniciarSesion(
                    new UsuarioSesion("Lucía Hernández", correo, "EMPLEADO", "EMP-001"));
            case "CLIENTE" -> UsuarioSesion.iniciarSesion(
                    new UsuarioSesion("Valeria Morales", correo, "CLIENTE", "CL-001"));
        }

        HelloApplication.cargarVista("MainLayout.fxml");
    }

    @FXML
    private void abrirRegistro() {
        HelloApplication.cargarVista("Registro.fxml");
    }

    @FXML
    private void recuperarPassword() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Recuperación de acceso");
        alert.setHeaderText("Restablecer contraseña");
        alert.setContentText("Se enviará un enlace de recuperación al correo registrado en Firebase Auth.");
        alert.showAndWait();
    }

    private void mostrarError(String mensaje) {
        lblError.setText(mensaje);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    private void ocultarError() {
        lblError.setVisible(false);
        lblError.setManaged(false);
    }
}