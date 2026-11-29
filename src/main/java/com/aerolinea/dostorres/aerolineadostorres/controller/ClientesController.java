package com.aerolinea.dostorres.aerolineadostorres.controller;

import com.aerolinea.dostorres.aerolineadostorres.model.Cliente;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.util.List;

public class ClientesController {

    @FXML private TextField txtBuscarCliente;
    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> colId, colNombre, colCorreo, colMembresia;
    @FXML private Label lblResumenConteo;

    // Ficha derecha
    @FXML private Label lblTituloFicha, lblTituloAeraClub, lblNumeroSocio, lblPuntosAeraClub, lblSiguienteNivel, lblHistorialReservas;
    @FXML private TextField txtNombreCliente, txtCorreoCliente, txtTelefonoCliente, txtPasaporte, txtPaisEmisor, txtVigencia;
    @FXML private ComboBox<String> cmbPrefAsiento, cmbPrefAlimento;
    @FXML private Button btnActivarOEditarClub;

    private final ObservableList<Cliente> listaClientes = FXCollections.observableArrayList();
    private FilteredList<Cliente> listaFiltrada;
    private Cliente clienteSeleccionado;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        colMembresia.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMembresiaTexto()));

        cmbPrefAsiento.setItems(FXCollections.observableArrayList("Ventanilla", "Pasillo", "Centro", "Salida de emergencia"));
        cmbPrefAlimento.setItems(FXCollections.observableArrayList("Estándar", "Vegetariana", "Vegana", "Sin gluten", "Kosher"));

        cargarClientesIniciales();

        listaFiltrada = new FilteredList<>(listaClientes, p -> true);
        tablaClientes.setItems(listaFiltrada);

        txtBuscarCliente.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = newVal == null ? "" : newVal.trim().toLowerCase();
            listaFiltrada.setPredicate(c -> filtro.isEmpty()
                    || c.getNombre().toLowerCase().contains(filtro)
                    || c.getId().toLowerCase().contains(filtro)
                    || c.getCorreo().toLowerCase().contains(filtro)
                    || c.getPasaporte().toLowerCase().contains(filtro));
        });

        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                mostrarFichaCliente(newSel);
            }
        });

        tablaClientes.getSelectionModel().selectFirst();
        actualizarResumenConteo();
    }

    private void cargarClientesIniciales() {
        listaClientes.setAll(
                new Cliente("CL-001", "Valeria Morales", "valeria.morales@email.com", "+52 55 1234 5678",
                        "G12345678", "México", "12 abr 2030", "Ventanilla", "Vegetariana",
                        "Plata", "AC-001204", 12480, "A7K9Q2 · Cancún (Pagada) · B4R8N6 · Guadalajara (Cancelada)"),

                new Cliente("CL-002", "Andrés Luna", "andres.luna@email.com", "+52 33 9876 5432",
                        "G87654321", "México", "19 sep 2029", "Pasillo", "Estándar",
                        "Esencial", "AC-001389", 2100, "H2L8M4 · Cancún (Pagada)"),

                new Cliente("CL-003", "Sofía Castro", "sofia.castro@email.com", "+52 81 4567 8901",
                        "N44556677", "México", "03 dic 2028", "Ventanilla", "Sin gluten",
                        "Sin inscripción", "No inscrita", 0, "J9T3P6 · Cancún (Pagada)"),

                new Cliente("CL-004", "Luis Ortega", "luis.ortega@email.com", "+52 461 234 9988",
                        "P99887766", "México", "25 ago 2031", "Salida de emergencia", "Estándar",
                        "Oro", "AC-000912", 22040, "D6N2R8 · Cancún (Pagada) · M1X4P9 · Monterrey (Completada)")
        );
    }

    private void mostrarFichaCliente(Cliente c) {
        this.clienteSeleccionado = c;
        lblTituloFicha.setText("Datos del cliente · " + c.getId());
        txtNombreCliente.setText(c.getNombre());
        txtCorreoCliente.setText(c.getCorreo());
        txtTelefonoCliente.setText(c.getTelefono());
        txtPasaporte.setText(c.getPasaporte());
        txtPaisEmisor.setText(c.getPaisEmisor());
        txtVigencia.setText(c.getVigenciaPasaporte());
        cmbPrefAsiento.setValue(c.getPreferenciaAsiento());
        cmbPrefAlimento.setValue(c.getPreferenciaAlimento());
        lblHistorialReservas.setText(c.getReservasResumen());

        actualizarPanelAeraClub(c);
    }

    private void actualizarPanelAeraClub(Cliente c) {
        if ("Sin inscripción".equalsIgnoreCase(c.getNivelAeraClub())) {
            lblTituloAeraClub.setText("Aera Club · Sin inscripción");
            lblNumeroSocio.setText("Cliente no inscrito");
            lblPuntosAeraClub.setText("0 puntos");
            lblSiguienteNivel.setText("Activa el programa para acumular puntos en cada vuelo.");
            btnActivarOEditarClub.setText("Activar programa Aera Club");
        } else {
            lblTituloAeraClub.setText("Aera Club · " + c.getNivelAeraClub());
            lblNumeroSocio.setText("Socio " + c.getNumeroSocio());
            lblPuntosAeraClub.setText(String.format("%,d puntos", c.getPuntos()));
            String sig = switch (c.getNivelAeraClub()) {
                case "Esencial" -> "Siguiente nivel: Plata · 10,000 puntos";
                case "Plata" -> "Siguiente nivel: Oro · 20,000 puntos";
                default -> "Nivel máximo alcanzado · Beneficios VIP activos";
            };
            lblSiguienteNivel.setText(sig);
            btnActivarOEditarClub.setText("Cambiar nivel Aera Club");
        }
    }

    private void actualizarResumenConteo() {
        long inscritos = listaClientes.stream()
                .filter(c -> !"Sin inscripción".equalsIgnoreCase(c.getNivelAeraClub()))
                .count();
        lblResumenConteo.setText(listaClientes.size() + " clientes · " + inscritos + " miembros Aera Club");
    }

    @FXML
    private void guardarDatosCliente() {
        if (clienteSeleccionado == null) return;

        clienteSeleccionado.setNombre(txtNombreCliente.getText().trim());
        clienteSeleccionado.setCorreo(txtCorreoCliente.getText().trim());
        clienteSeleccionado.setTelefono(txtTelefonoCliente.getText().trim());
        clienteSeleccionado.setPasaporte(txtPasaporte.getText().trim().toUpperCase());
        clienteSeleccionado.setPaisEmisor(txtPaisEmisor.getText().trim());
        clienteSeleccionado.setVigenciaPasaporte(txtVigencia.getText().trim());
        clienteSeleccionado.setPreferenciaAsiento(cmbPrefAsiento.getValue());
        clienteSeleccionado.setPreferenciaAlimento(cmbPrefAlimento.getValue());

        tablaClientes.refresh();

        Alert ok = new Alert(Alert.AlertType.INFORMATION);
        ok.setTitle("Ficha actualizada");
        ok.setHeaderText("Datos guardados · " + clienteSeleccionado.getId());
        ok.setContentText("Los datos de contacto, pasaporte y preferencias de " + clienteSeleccionado.getNombre() + " se actualizaron correctamente.");
        ok.showAndWait();
    }

    @FXML
    private void gestionarNivelAeraClub() {
        if (clienteSeleccionado == null) return;

        List<String> niveles = List.of("Sin inscripción", "Esencial", "Plata", "Oro");
        ChoiceDialog<String> dialog = new ChoiceDialog<>(clienteSeleccionado.getNivelAeraClub(), niveles);
        dialog.setTitle("Programa de viajero frecuente Aera Club");
        dialog.setHeaderText("Membresía de " + clienteSeleccionado.getNombre());
        dialog.setContentText("Selecciona el estado o nivel del programa:");

        dialog.showAndWait().ifPresent(nuevoNivel -> {
            clienteSeleccionado.setNivelAeraClub(nuevoNivel);
            if (!"Sin inscripción".equals(nuevoNivel) && "No inscrita".equals(clienteSeleccionado.getNumeroSocio())) {
                clienteSeleccionado.setNumeroSocio("AC-00" + (1400 + listaClientes.size()));
                if (clienteSeleccionado.getPuntos() == 0) {
                    clienteSeleccionado.setPuntos(500); // Bono de bienvenida
                }
            }
            actualizarPanelAeraClub(clienteSeleccionado);
            actualizarResumenConteo();
            tablaClientes.refresh();
        });
    }

    @FXML
    private void bonificarPuntos() {
        if (clienteSeleccionado == null) return;
        if ("Sin inscripción".equalsIgnoreCase(clienteSeleccionado.getNivelAeraClub())) {
            Alert warn = new Alert(Alert.AlertType.WARNING);
            warn.setTitle("Cliente no inscrito");
            warn.setHeaderText("Activa primero Aera Club");
            warn.setContentText("Inscribe al cliente en Aera Club antes de acreditar puntos de vuelo.");
            warn.showAndWait();
            return;
        }
        clienteSeleccionado.setPuntos(clienteSeleccionado.getPuntos() + 500);
        if (clienteSeleccionado.getPuntos() >= 20000) clienteSeleccionado.setNivelAeraClub("Oro");
        else if (clienteSeleccionado.getPuntos() >= 10000) clienteSeleccionado.setNivelAeraClub("Plata");

        actualizarPanelAeraClub(clienteSeleccionado);
        tablaClientes.refresh();
    }

    @FXML
    private void abrirDialogoNuevoCliente() {
        Dialog<Cliente> dialog = new Dialog<>();
        dialog.setTitle("Registrar nuevo cliente");
        dialog.setHeaderText("Alta de pasajero · Aerolíneas 2Torres");

        ButtonType btnCrear = new ButtonType("Registrar cliente", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnCrear, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        String nuevoId = String.format("CL-%03d", listaClientes.size() + 1);
        TextField txtNom = new TextField();
        txtNom.setPromptText("Nombre completo");
        TextField txtMail = new TextField();
        txtMail.setPromptText("correo@email.com");
        TextField txtTel = new TextField("+52 ");
        TextField txtPass = new TextField();
        txtPass.setPromptText("Ej. G55443322");
        CheckBox chkClub = new CheckBox("Inscribir en Aera Club (Nivel Esencial + 500 pts bienvenida)");
        chkClub.setSelected(true);

        grid.addRow(0, new Label("ID asignado:"), new Label(nuevoId));
        grid.addRow(1, new Label("Nombre completo:"), txtNom);
        grid.addRow(2, new Label("Correo:"), txtMail);
        grid.addRow(3, new Label("Teléfono:"), txtTel);
        grid.addRow(4, new Label("Pasaporte:"), txtPass);
        grid.add(chkClub, 0, 5, 2, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnCrear && !txtNom.getText().isBlank()) {
                boolean inscribir = chkClub.isSelected();
                return new Cliente(
                        nuevoId,
                        txtNom.getText().trim(),
                        txtMail.getText().trim(),
                        txtTel.getText().trim(),
                        txtPass.getText().trim().toUpperCase(),
                        "México",
                        "15 nov 2031",
                        "Ventanilla",
                        "Estándar",
                        inscribir ? "Esencial" : "Sin inscripción",
                        inscribir ? "AC-00" + (1500 + listaClientes.size()) : "No inscrita",
                        inscribir ? 500 : 0,
                        "Sin reservaciones registradas aún"
                );
            }
            return null;
        });

        dialog.showAndWait().ifPresent(nuevo -> {
            listaClientes.add(nuevo);
            actualizarResumenConteo();
            tablaClientes.getSelectionModel().select(nuevo);
        });
    }
}