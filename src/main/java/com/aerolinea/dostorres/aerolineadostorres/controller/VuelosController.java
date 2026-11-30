package com.aerolinea.dostorres.aerolineadostorres.controller;

import com.aerolinea.dostorres.aerolineadostorres.model.UsuarioSesion;
import com.aerolinea.dostorres.aerolineadostorres.model.Vuelo;
import com.aerolinea.dostorres.aerolineadostorres.service.VueloRepository;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class VuelosController {

    @FXML private DatePicker datePickerVuelos;
    @FXML private ComboBox<String> cmbFiltroEstado;
    @FXML private FlowPane contenedorTarjetas;
    @FXML private Label lblTotalVuelos;
    @FXML private Label lblCountProgramados, lblCountRetrasados, lblCountCancelados, lblCountSalidos, lblCountLlegados;
    @FXML private Button btnCrearHorario;

    private final ObservableList<Vuelo> listaVuelos = FXCollections.observableArrayList();
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("es-MX"));
    private boolean esAdmin = true;

    @FXML
    public void initialize() {
        UsuarioSesion sesion = UsuarioSesion.getActual();
        esAdmin = sesion != null && "ADMIN".equals(sesion.getRol());
        btnCrearHorario.setVisible(esAdmin);
        btnCrearHorario.setManaged(esAdmin);

        datePickerVuelos.setValue(LocalDate.now());
        datePickerVuelos.setOnAction(e -> renderizarTarjetas());

        cmbFiltroEstado.setItems(FXCollections.observableArrayList(
                "Todos los estados", "Programado", "Retrasado", "Cancelado", "Salido", "Llegado"
        ));
        cmbFiltroEstado.setValue("Todos los estados");
        cmbFiltroEstado.setOnAction(e -> renderizarTarjetas());

        cargarVuelosDesdeFirestore();
    }

    private void cargarVuelosDesdeFirestore() {
        lblTotalVuelos.setText("Sincronizando vuelos con Firebase Firestore...");

        new Thread(() -> {
            try {
                List<Vuelo> remotos = VueloRepository.obtenerTodos();

                if (remotos.isEmpty()) {
                    sembrarVuelosInicialesEnFirestore();
                    remotos = VueloRepository.obtenerTodos();
                }

                List<Vuelo> finalRemotos = remotos;
                Platform.runLater(() -> {
                    listaVuelos.setAll(finalRemotos);
                    if (!listaVuelos.isEmpty() && vuelosDelDiaSeleccionado().isEmpty()) {
                        datePickerVuelos.setValue(LocalDate.parse(listaVuelos.get(0).getFecha()));
                    }
                    renderizarTarjetas();
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    lblTotalVuelos.setText("Error al conectar con Firestore");
                    mostrarError("Error de sincronización", "No se pudieron cargar los vuelos desde Firebase:\n" + e.getMessage());
                });
            }
        }).start();
    }

    private void sembrarVuelosInicialesEnFirestore() throws Exception {
        String hoy = LocalDate.now().toString();
        List<Vuelo> semilla = List.of(
                new Vuelo("AE 204", "MEX", "Ciudad de México", "CUN", "Cancún",
                        hoy, "10:30", "13:45", "Programado",
                        "Salida y llegada previstas · Puerta 12",
                        "A320 · XA-AEM", "Equipo 04 · 2 pilotos + 4 TCP", 0),

                new Vuelo("AE 318", "MEX", "Ciudad de México", "MTY", "Monterrey",
                        hoy, "12:00", "13:40", "Retrasado",
                        "Demora operativa reportada · Puerta 08",
                        "A320 · XA-AEN", null, 0),

                new Vuelo("AE 410", "MEX", "Ciudad de México", "MID", "Mérida",
                        hoy, "15:50", "17:45", "Programado",
                        "Salida y llegada previstas · Puerta 14",
                        "A320neo · XA-AES", "Equipo 07 · 2 pilotos + 4 TCP", 0)
        );

        for (Vuelo v : semilla) {
            VueloRepository.guardarOActualizar(v);
        }
    }

    private void guardarEnNubeYRefrescar(Vuelo vuelo, boolean esNuevo) {
        new Thread(() -> {
            try {
                VueloRepository.guardarOActualizar(vuelo);
                Platform.runLater(() -> {
                    if (esNuevo) {
                        listaVuelos.add(vuelo);
                        datePickerVuelos.setValue(LocalDate.parse(vuelo.getFecha()));
                    }
                    renderizarTarjetas();
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> mostrarError("Error al guardar en Firestore", e.getMessage()));
            }
        }).start();
    }

    private List<Vuelo> vuelosDelDiaSeleccionado() {
        LocalDate fechaSel = datePickerVuelos.getValue();
        String fechaIso = (fechaSel != null) ? fechaSel.toString() : LocalDate.now().toString();
        return listaVuelos.stream()
                .filter(v -> fechaIso.equals(v.getFecha()))
                .toList();
    }

    private void actualizarContadores(List<Vuelo> delDia) {
        lblCountProgramados.setText(String.valueOf(delDia.stream().filter(v -> "Programado".equals(v.getEstado())).count()));
        lblCountRetrasados.setText(String.valueOf(delDia.stream().filter(v -> "Retrasado".equals(v.getEstado())).count()));
        lblCountCancelados.setText(String.valueOf(delDia.stream().filter(v -> "Cancelado".equals(v.getEstado())).count()));
        lblCountSalidos.setText(String.valueOf(delDia.stream().filter(v -> "Salido".equals(v.getEstado())).count()));
        lblCountLlegados.setText(String.valueOf(delDia.stream().filter(v -> "Llegado".equals(v.getEstado())).count()));
    }

    private void renderizarTarjetas() {
        List<Vuelo> delDia = vuelosDelDiaSeleccionado();
        actualizarContadores(delDia);
        contenedorTarjetas.getChildren().clear();

        String filtro = cmbFiltroEstado.getValue();
        List<Vuelo> filtrados = delDia.stream()
                .filter(v -> filtro == null || filtro.equals("Todos los estados") || filtro.equals(v.getEstado()))
                .toList();

        LocalDate fechaSel = datePickerVuelos.getValue() != null ? datePickerVuelos.getValue() : LocalDate.now();
        lblTotalVuelos.setText("Vuelos del " + fechaSel.format(fmt) + " · " + filtrados.size() + " (Firestore)");

        if (filtrados.isEmpty()) {
            Label vacio = new Label("No hay vuelos programados para esta fecha o filtro.");
            vacio.getStyleClass().add("muted-text");
            vacio.setStyle("-fx-font-size: 14px; -fx-padding: 20;");
            contenedorTarjetas.getChildren().add(vacio);
            return;
        }

        for (Vuelo vuelo : filtrados) {
            contenedorTarjetas.getChildren().add(crearTarjetaVuelo(vuelo));
        }
    }

    private VBox crearTarjetaVuelo(Vuelo v) {
        VBox card = new VBox(12);
        card.getStyleClass().add("flight-card");

        HBox topRow = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label lblNum = new Label(v.getNumeroVuelo());
        lblNum.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #143D2B;");
        Region spacerTop = new Region();
        HBox.setHgrow(spacerTop, Priority.ALWAYS);

        Label lblBadge = new Label(v.getEstado());
        lblBadge.getStyleClass().add(obtenerClaseBadge(v.getEstado()));
        topRow.getChildren().addAll(lblNum, spacerTop, lblBadge);

        HBox routeRow = new HBox();
        routeRow.setAlignment(Pos.CENTER_LEFT);
        Label lblRuta = new Label(v.getOrigenCodigo() + " → " + v.getDestinoCodigo());
        lblRuta.getStyleClass().add("flight-route-big");
        Region spacerRoute = new Region();
        HBox.setHgrow(spacerRoute, Priority.ALWAYS);
        Label lblHora = new Label(v.getHoraSalida() + " → " + v.getHoraLlegada());
        lblHora.getStyleClass().add("flight-time-big");
        routeRow.getChildren().addAll(lblRuta, spacerRoute, lblHora);

        VBox infoBox = new VBox(3);
        Label lblCiudades = new Label(v.getOrigenCiudad() + " · " + v.getDestinoCiudad());
        lblCiudades.getStyleClass().add("muted-text");
        Label lblSub = new Label(v.getSubtextoOperativo());
        lblSub.setWrapText(true);
        lblSub.setStyle("Retrasado".equals(v.getEstado()) ? "-fx-text-fill: #9A6700; -fx-font-size: 11px;" :
                "Cancelado".equals(v.getEstado()) ? "-fx-text-fill: #B4383F; -fx-font-size: 11px;" :
                        "-fx-text-fill: #5C7368; -fx-font-size: 11px;");
        infoBox.getChildren().addAll(lblCiudades, lblSub);

        Separator sep = new Separator();
        card.getChildren().addAll(topRow, routeRow, infoBox, sep);

        if ("Cancelado".equals(v.getEstado())) {
            Label lblLib = new Label("✈ Aeronave y tripulación liberadas");
            lblLib.getStyleClass().add("muted-text");
            card.getChildren().add(lblLib);
            return card;
        }

        boolean sinAeronave = v.getAeronave() == null || v.getAeronave().isBlank();
        HBox rowAeronave = new HBox(8);
        rowAeronave.setAlignment(Pos.CENTER_LEFT);
        Label lblAero = new Label(sinAeronave ? "✈ Aeronave pendiente" : "✈ " + v.getAeronave());
        lblAero.setStyle(sinAeronave ? "-fx-text-fill: #9A6700; -fx-font-weight: bold; -fx-font-size: 12px;"
                : "-fx-text-fill: #143D2B; -fx-font-size: 12px;");
        Region spAero = new Region();
        HBox.setHgrow(spAero, Priority.ALWAYS);
        rowAeronave.getChildren().addAll(lblAero, spAero);

        if (esAdmin && ("Programado".equals(v.getEstado()) || "Retrasado".equals(v.getEstado()))) {
            Button btnAero = new Button(sinAeronave ? "Asignar" : "Cambiar");
            btnAero.getStyleClass().add(sinAeronave ? "btn-mini-green" : "btn-mini-outline");
            btnAero.setOnAction(e -> asignarAeronave(v));
            rowAeronave.getChildren().add(btnAero);
        }

        boolean sinTrip = v.getTripulacion() == null || v.getTripulacion().isBlank();
        HBox rowTrip = new HBox(8);
        rowTrip.setAlignment(Pos.CENTER_LEFT);
        Label lblTrip = new Label(sinTrip ? "👥 Tripulación pendiente" : "👥 " + v.getTripulacion());
        lblTrip.setStyle(sinTrip ? "-fx-text-fill: #9A6700; -fx-font-weight: bold; -fx-font-size: 12px;"
                : "-fx-text-fill: #143D2B; -fx-font-size: 12px;");
        Region spTrip = new Region();
        HBox.setHgrow(spTrip, Priority.ALWAYS);
        rowTrip.getChildren().addAll(lblTrip, spTrip);

        if (esAdmin && ("Programado".equals(v.getEstado()) || "Retrasado".equals(v.getEstado()))) {
            Button btnTrip = new Button(sinTrip ? "Asignar" : "Cambiar");
            btnTrip.getStyleClass().add(sinTrip ? "btn-mini-green" : "btn-mini-outline");
            btnTrip.setOnAction(e -> asignarTripulacion(v));
            rowTrip.getChildren().add(btnTrip);
        }

        card.getChildren().addAll(rowAeronave, rowTrip);

        if (esAdmin && ("Programado".equals(v.getEstado()) || "Retrasado".equals(v.getEstado()))) {
            HBox actions = new HBox(10);
            actions.setPadding(new Insets(4, 0, 0, 0));

            Button btnEditar = new Button("✎ Modificar horario");
            btnEditar.getStyleClass().add("btn-secondary");
            btnEditar.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(btnEditar, Priority.ALWAYS);
            btnEditar.setOnAction(e -> modificarHorario(v));

            Button btnEliminar = new Button("🗑 Eliminar");
            btnEliminar.getStyleClass().add("btn-card-danger-outline");
            btnEliminar.setOnAction(e -> eliminarHorario(v));

            actions.getChildren().addAll(btnEditar, btnEliminar);
            card.getChildren().add(actions);
        }

        return card;
    }

    private String obtenerClaseBadge(String estado) {
        return switch (estado) {
            case "Programado" -> "badge-green";
            case "Retrasado" -> "badge-amber";
            case "Cancelado" -> "badge-red";
            case "Salido" -> "badge-blue";
            default -> "badge-purple";
        };
    }

    @FXML
    private void abrirDialogoCrearVuelo() {
        Dialog<Vuelo> dialog = new Dialog<>();
        dialog.setTitle("Crear nuevo horario de vuelo (Firestore)");
        dialog.setHeaderText("Publicar vuelo en colección VUELOS");

        ButtonType btnGuardar = new ButtonType("Guardar en Firestore", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        TextField txtNum = new TextField("AE 502");
        DatePicker dpFecha = new DatePicker(datePickerVuelos.getValue() != null ? datePickerVuelos.getValue() : LocalDate.now());
        TextField txtOrigen = new TextField("MEX");
        TextField txtOrigenCiudad = new TextField("Ciudad de México");
        TextField txtDestino = new TextField("OAX");
        TextField txtDestinoCiudad = new TextField("Oaxaca");
        TextField txtSalida = new TextField("16:00");
        TextField txtLlegada = new TextField("17:10");
        TextField txtPuerta = new TextField("Puerta 18");

        grid.addRow(0, new Label("Número de vuelo:"), txtNum);
        grid.addRow(1, new Label("Fecha de salida:"), dpFecha);
        grid.addRow(2, new Label("Código origen / ciudad:"), new HBox(8, txtOrigen, txtOrigenCiudad));
        grid.addRow(3, new Label("Código destino / ciudad:"), new HBox(8, txtDestino, txtDestinoCiudad));
        grid.addRow(4, new Label("Hora salida / llegada:"), new HBox(8, txtSalida, txtLlegada));
        grid.addRow(5, new Label("Terminal · Puerta:"), txtPuerta);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnGuardar && !txtNum.getText().isBlank()) {
                LocalDate fechaElegida = dpFecha.getValue() != null ? dpFecha.getValue() : LocalDate.now();
                Vuelo nuevo = new Vuelo(
                        txtNum.getText().trim(),
                        txtOrigen.getText().trim().toUpperCase(),
                        txtOrigenCiudad.getText().trim(),
                        txtDestino.getText().trim().toUpperCase(),
                        txtDestinoCiudad.getText().trim(),
                        fechaElegida.toString(),
                        txtSalida.getText().trim(),
                        txtLlegada.getText().trim(),
                        "Programado",
                        "Salida y llegada previstas · " + txtPuerta.getText().trim(),
                        null, null, 0
                );
                nuevo.setPuerta(txtPuerta.getText().trim());
                return nuevo;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(nuevo -> guardarEnNubeYRefrescar(nuevo, true));
    }

    private void asignarAeronave(Vuelo v) {
        List<String> flota = List.of(
                "A320 · XA-AER",
                "A320neo · XA-AES",
                "B737-800 · XA-AET"
        );
        ChoiceDialog<String> dialog = new ChoiceDialog<>(flota.get(0), flota);
        dialog.setTitle("Asignar aeronave");
        dialog.setHeaderText("Vuelo " + v.getNumeroVuelo() + " · " + v.getOrigenCodigo() + " → " + v.getDestinoCodigo());
        dialog.setContentText("Selecciona aeronave disponible:");

        dialog.showAndWait().ifPresent(seleccion -> {
            v.setAeronave(seleccion);
            guardarEnNubeYRefrescar(v, false);
        });
    }

    private void asignarTripulacion(Vuelo v) {
        List<String> equipos = List.of(
                "Equipo 01 · 2 pilotos + 4 TCP",
                "Equipo 04 · 2 pilotos + 4 TCP",
                "Equipo 06 · 2 pilotos + 4 TCP"
        );
        ChoiceDialog<String> dialog = new ChoiceDialog<>(equipos.get(0), equipos);
        dialog.setTitle("Asignar tripulación");
        dialog.setHeaderText("Vuelo " + v.getNumeroVuelo() + " · " + v.getOrigenCodigo() + " → " + v.getDestinoCodigo());
        dialog.setContentText("Selecciona equipo disponible:");

        dialog.showAndWait().ifPresent(seleccion -> {
            v.setTripulacion(seleccion);
            v.setTripulacionIds(List.of(seleccion.split(" · ")[0]));
            guardarEnNubeYRefrescar(v, false);
        });
    }

    private void modificarHorario(Vuelo v) {
        ChoiceDialog<String> dialog = new ChoiceDialog<>(v.getEstado(),
                List.of("Programado", "Retrasado", "Salido", "Llegado", "Cancelado"));
        dialog.setTitle("Actualizar estado / horario");
        dialog.setHeaderText("Modificar vuelo " + v.getNumeroVuelo());
        dialog.setContentText("Nuevo estado operativo:");

        dialog.showAndWait().ifPresent(nuevoEstado -> {
            v.setEstado(nuevoEstado);
            if ("Cancelado".equals(nuevoEstado)) {
                v.setSubtextoOperativo("Horario cancelado · Aeronave y tripulación liberadas");
                v.setAeronave(null);
                v.setTripulacion(null);
                v.getTripulacionIds().clear();
            } else if ("Retrasado".equals(nuevoEstado)) {
                v.setSubtextoOperativo("Demora operativa reportada · Nuevo horario en revisión");
            } else {
                v.setSubtextoOperativo("Estado actualizado a " + nuevoEstado + " · " + v.getPuerta());
            }
            guardarEnNubeYRefrescar(v, false);
        });
    }

    private void eliminarHorario(Vuelo v) {
        if (v.getPasajerosReservados() > 0) {
            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setTitle("Eliminación bloqueada");
            alerta.setHeaderText("Eliminar no es cancelar");
            alerta.setContentText("El vuelo " + v.getNumeroVuelo() + " tiene " + v.getPasajerosReservados()
                    + " pasajeros asociados.\nSi ya existen pasajeros, debes cambiar su estado a Cancelado.");
            alerta.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar horario de Firestore");
        confirm.setHeaderText("¿Eliminar el horario " + v.getNumeroVuelo() + "?");
        confirm.setContentText("Se eliminará permanentemente de la colección VUELOS en Firebase.");
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            new Thread(() -> {
                try {
                    VueloRepository.eliminar(v.getIdVuelo());
                    Platform.runLater(() -> {
                        listaVuelos.remove(v);
                        renderizarTarjetas();
                    });
                } catch (Exception e) {
                    Platform.runLater(() -> mostrarError("Error al eliminar", e.getMessage()));
                }
            }).start();
        }
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}