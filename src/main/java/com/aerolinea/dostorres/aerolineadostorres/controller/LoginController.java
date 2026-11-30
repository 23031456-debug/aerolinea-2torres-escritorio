package com.aerolinea.dostorres.aerolineadostorres.controller;

import com.aerolinea.dostorres.aerolineadostorres.HelloApplication;
import com.aerolinea.dostorres.aerolineadostorres.model.UsuarioCuenta;
import com.aerolinea.dostorres.aerolineadostorres.model.UsuarioSesion;
import com.aerolinea.dostorres.aerolineadostorres.service.UsuarioRepository;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class LoginController {

    @FXML private Label lblBadgePortal, lblHeroTitulo, lblHeroSubtitulo;
    @FXML private Label lblFormTitulo, lblFormSubtitulo, lblCorreo, lblAvisoAdmin, lblError, lblPieAyuda;
    @FXML private Button btnTabPersonal, btnTabAdmin, btnTabCliente;
    @FXML private Button btnMostrarPass, btnIniciarSesion, btnAccionPie;
    @FXML private TextField txtCorreo, txtPasswordVisible;
    @FXML private PasswordField txtPassword;

    private String modoRol = "EMPLEADO";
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
        lblCorreo.setText("Correo corporativo o usuario");
        txtCorreo.setPromptText("fernanda.soto@2torres.mx");
        lblAvisoAdmin.setVisible(false);
        lblAvisoAdmin.setManaged(false);
        btnIniciarSesion.setText("Iniciar sesión");

        if (lblPieAyuda != null) lblPieAyuda.setText("¿Requieres acceso interno?");
        if (btnAccionPie != null) btnAccionPie.setText("Solicitar alta con Administración");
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
        lblCorreo.setText("Correo corporativo o usuario");
        txtCorreo.setPromptText("admin@2torres.mx");
        lblAvisoAdmin.setVisible(true);
        lblAvisoAdmin.setManaged(true);
        btnIniciarSesion.setText("Ingresar a administración");

        if (lblPieAyuda != null) lblPieAyuda.setText("¿Requieres acceso administrativo?");
        if (btnAccionPie != null) btnAccionPie.setText("Solicitar alta con Administración");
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
        lblCorreo.setText("Correo electrónico o usuario");
        txtCorreo.setPromptText("valeria.morales@email.com");
        lblAvisoAdmin.setVisible(false);
        lblAvisoAdmin.setManaged(false);
        btnIniciarSesion.setText("Ingresar a Mis viajes");

        if (lblPieAyuda != null) lblPieAyuda.setText("¿Aún no tienes cuenta?");
        if (btnAccionPie != null) btnAccionPie.setText("Regístrate gratis");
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

        ocultarError();
        btnIniciarSesion.setDisable(true);
        String textoOriginal = btnIniciarSesion.getText();
        btnIniciarSesion.setText("Verificando en Firestore...");

        new Thread(() -> {
            try {
                UsuarioCuenta cuenta = UsuarioRepository.autenticar(correo, pass);
                Platform.runLater(() -> {
                    btnIniciarSesion.setDisable(false);
                    btnIniciarSesion.setText(textoOriginal);

                    if (cuenta == null) {
                        mostrarError("Credenciales incorrectas. Verifica tu correo/usuario y contraseña.");
                        return;
                    }

                    if (!cuenta.getRol().equalsIgnoreCase(modoRol)) {
                        mostrarError("Esta cuenta pertenece al perfil " + cuenta.getRol()
                                + ". Selecciona la pestaña correspondiente arriba.");
                        return;
                    }

                    UsuarioSesion.iniciarSesion(new UsuarioSesion(
                            cuenta.getNombre(),
                            cuenta.getCorreo(),
                            cuenta.getRol(),
                            cuenta.getIdUsuario()
                    ));
                    HelloApplication.cargarVista("MainLayout.fxml");
                });
            } catch (IllegalStateException ex) {
                Platform.runLater(() -> {
                    btnIniciarSesion.setDisable(false);
                    btnIniciarSesion.setText(textoOriginal);
                    mostrarError(ex.getMessage());
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    btnIniciarSesion.setDisable(false);
                    btnIniciarSesion.setText(textoOriginal);
                    mostrarError("Error de conexión con Firebase: " + e.getMessage());
                });
            }
        }).start();
    }

    @FXML
    private void abrirRegistro() {
        if (!"CLIENTE".equals(modoRol)) {
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Acceso interno restringido");
            info.setHeaderText("Cuentas de Personal y Administración");
            info.setContentText("Por seguridad operativa, las cuentas de empleados y administradores solo pueden ser dadas de alta por un Administrador General desde el módulo Usuarios.");
            info.showAndWait();
            return;
        }
        abrirDialogoRegistroCliente();
    }

    private void abrirDialogoRegistroCliente() {
        Dialog<UsuarioCuenta> dialog = new Dialog<>();
        dialog.setTitle("Registro de Pasajero · Aera Club");
        dialog.setHeaderText("Crea tu cuenta de cliente en Aerolíneas 2Torres");

        ButtonType btnRegistrar = new ButtonType("Crear cuenta", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnRegistrar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        TextField fNombre = new TextField();
        fNombre.setPromptText("Nombre completo");
        TextField fCorreo = new TextField();
        fCorreo.setPromptText("correo@ejemplo.com");
        TextField fTelefono = new TextField();
        fTelefono.setPromptText("10 dígitos");
        PasswordField fPass = new PasswordField();
        fPass.setPromptText("Mínimo 6 caracteres");

        grid.addRow(0, new Label("Nombre completo:"), fNombre);
        grid.addRow(1, new Label("Correo electrónico:"), fCorreo);
        grid.addRow(2, new Label("Teléfono:"), fTelefono);
        grid.addRow(3, new Label("Contraseña:"), fPass);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnRegistrar) {
                if (fNombre.getText().isBlank() || fCorreo.getText().isBlank() || fPass.getText().length() < 6) {
                    mostrarError("Completa todos los campos y usa una contraseña de al menos 6 caracteres.");
                    return null;
                }
                UsuarioCuenta nueva = new UsuarioCuenta(
                        null,
                        fNombre.getText().trim(),
                        fCorreo.getText().trim(),
                        "CLIENTE",
                        "Aera Club Esencial",
                        "Activo",
                        "Registro inicial",
                        false
                );
                nueva.setTelefono(fTelefono.getText().trim().isEmpty() ? "5500000000" : fTelefono.getText().trim());
                nueva.setPassword(fPass.getText());
                return nueva;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(nueva -> {
            ocultarError();
            btnIniciarSesion.setDisable(true);
            String textoOriginal = btnIniciarSesion.getText();
            btnIniciarSesion.setText("Creando cuenta en Firestore...");

            new Thread(() -> {
                try {
                    UsuarioRepository.guardarOActualizar(nueva);
                    Platform.runLater(() -> {
                        btnIniciarSesion.setDisable(false);
                        btnIniciarSesion.setText(textoOriginal);
                        UsuarioSesion.iniciarSesion(new UsuarioSesion(
                                nueva.getNombre(),
                                nueva.getCorreo(),
                                "CLIENTE",
                                nueva.getIdUsuario()
                        ));
                        HelloApplication.cargarVista("MainLayout.fxml");
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    Platform.runLater(() -> {
                        btnIniciarSesion.setDisable(false);
                        btnIniciarSesion.setText(textoOriginal);
                        mostrarError("No se pudo registrar la cuenta en Firestore: " + e.getMessage());
                    });
                }
            }).start();
        });
    }

    @FXML
    private void recuperarPassword() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Recuperación de acceso");
        alert.setHeaderText("Restablecer contraseña");
        alert.setContentText("Contacta al administrador en el módulo Usuarios para generar una clave temporal en Firestore.");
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