package com.aerolinea.dostorres.aerolineadostorres.controller;

import com.aerolinea.dostorres.aerolineadostorres.model.Reservacion;
import com.aerolinea.dostorres.aerolineadostorres.model.UsuarioCuenta;
import com.aerolinea.dostorres.aerolineadostorres.model.UsuarioSesion;
import com.aerolinea.dostorres.aerolineadostorres.model.Vuelo;
import com.aerolinea.dostorres.aerolineadostorres.service.EmailService;
import com.aerolinea.dostorres.aerolineadostorres.service.ReservacionRepository;
import com.aerolinea.dostorres.aerolineadostorres.service.UsuarioRepository;
import com.aerolinea.dostorres.aerolineadostorres.service.VueloRepository;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ReservacionesController {

    @FXML private TextField txtBuscarReserva;
    @FXML private TableView<Reservacion> tablaReservas;
    @FXML private TableColumn<Reservacion, String> colLocalizador, colCliente, colVuelo, colTotal, colEstadoPago;
    @FXML private Label lblConteoReservas;

    // Panel derecho
    @FXML private Label lblDetalleLocalizador, lblBadgeReserva, lblDetalleRuta;
    @FXML private Label lblDetalleFechaVuelo, lblDetalleHorario, lblDetallePasajeroAsiento, lblDetalleTarifaTotal, lblBannerCorreo;
    @FXML private Button btnVerTicket, btnCambiarAsiento, btnReenviarCorreo, btnCancelarReserva;

    private final ObservableList<Reservacion> listaReservas = FXCollections.observableArrayList();
    private final List<Vuelo> vuelosFirestore = new ArrayList<>();
    private final List<UsuarioCuenta> usuariosFirestore = new ArrayList<>();
    private FilteredList<Reservacion> listaFiltrada;
    private Reservacion reservaSeleccionada;

    @FXML
    public void initialize() {
        colLocalizador.setCellValueFactory(new PropertyValueFactory<>("localizador"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("clienteNombre"));
        colVuelo.setCellValueFactory(new PropertyValueFactory<>("vueloResumen"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalFormateado"));
        colEstadoPago.setCellValueFactory(new PropertyValueFactory<>("estadoPago"));
        tablaReservas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        UsuarioSesion sesion = UsuarioSesion.getActual();
        listaFiltrada = new FilteredList<>(listaReservas, r -> {
            if (sesion != null && "CLIENTE".equals(sesion.getRol())) {
                return r.getClienteCorreo().equalsIgnoreCase(sesion.getCorreo())
                        || r.getClienteNombre().equalsIgnoreCase(sesion.getNombre());
            }
            return true;
        });
        tablaReservas.setItems(listaFiltrada);

        txtBuscarReserva.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = newVal == null ? "" : newVal.trim().toLowerCase();
            listaFiltrada.setPredicate(r -> {
                boolean permitidoPorRol = sesion == null || !"CLIENTE".equals(sesion.getRol())
                        || r.getClienteCorreo().equalsIgnoreCase(sesion.getCorreo())
                        || r.getClienteNombre().equalsIgnoreCase(sesion.getNombre());
                if (!permitidoPorRol) return false;

                return filtro.isEmpty()
                        || r.getLocalizador().toLowerCase().contains(filtro)
                        || r.getClienteNombre().toLowerCase().contains(filtro)
                        || r.getVueloNumero().toLowerCase().contains(filtro)
                        || r.getRuta().toLowerCase().contains(filtro);
            });
            actualizarConteo();
        });

        tablaReservas.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                mostrarDetalleReserva(newSel);
            }
        });

        cargarDatosDesdeFirestore();
    }

    private void cargarDatosDesdeFirestore() {
        lblConteoReservas.setText("Sincronizando con Firestore...");
        new Thread(() -> {
            try {
                List<Reservacion> remReservas = ReservacionRepository.obtenerTodas();
                List<Vuelo> remVuelos = VueloRepository.obtenerTodos();
                List<UsuarioCuenta> remUsuarios = UsuarioRepository.obtenerTodos();

                Platform.runLater(() -> {
                    vuelosFirestore.clear();
                    vuelosFirestore.addAll(remVuelos);

                    usuariosFirestore.clear();
                    usuariosFirestore.addAll(remUsuarios);

                    listaReservas.setAll(remReservas);
                    if (!listaFiltrada.isEmpty()) {
                        tablaReservas.getSelectionModel().selectFirst();
                    }
                    actualizarConteo();
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> lblConteoReservas.setText("Error al cargar Firestore"));
            }
        }).start();
    }

    private void mostrarDetalleReserva(Reservacion r) {
        this.reservaSeleccionada = r;
        lblDetalleLocalizador.setText(r.getLocalizador() + " · " + r.getEstadoReserva());
        lblDetalleRuta.setText(r.getRuta());
        lblDetalleFechaVuelo.setText(r.getFechaVuelo() + " · " + r.getVueloNumero());
        lblDetalleHorario.setText(r.getHorario() + " · Horas locales");
        lblDetallePasajeroAsiento.setText(r.getClienteNombre() + " (" + r.getDetallePasajeros() + ") · Asiento(s) " + r.getAsiento());
        lblDetalleTarifaTotal.setText("Cabina " + r.getTarifaTipo() + " · " + r.getTotalFormateado() + " (" + r.getMetodoPago() + ")");
        lblBannerCorreo.setText("Itinerario enviado a " + r.getClienteCorreo()
                + ". Sincronizado en tiempo real con Firebase Firestore.");

        boolean cancelada = "Cancelada".equalsIgnoreCase(r.getEstadoReserva());
        lblBadgeReserva.setText(r.getEstadoReserva());
        lblBadgeReserva.getStyleClass().setAll(cancelada ? "badge-red" : "badge-green");

        btnCancelarReserva.setDisable(cancelada);
        btnVerTicket.setDisable(cancelada);
        btnCambiarAsiento.setDisable(cancelada);
    }

    private void actualizarConteo() {
        lblConteoReservas.setText(listaFiltrada.size() + " reservaciones (Firestore)");
    }

    private Set<String> obtenerAsientosOcupados(Vuelo vuelo, String localizadorExcluir) {
        Set<String> ocupados = new HashSet<>();
        if (vuelo != null && vuelo.getAsientosOcupados() != null) {
            ocupados.addAll(vuelo.getAsientosOcupados());
        }
        String numVuelo = vuelo != null ? vuelo.getNumeroVuelo() : "";
        for (Reservacion r : listaReservas) {
            if ("Confirmada".equalsIgnoreCase(r.getEstadoReserva())
                    && r.getVueloNumero().equalsIgnoreCase(numVuelo)
                    && (localizadorExcluir == null || !r.getLocalizador().equalsIgnoreCase(localizadorExcluir))) {
                for (String seat : r.getAsiento().split(",")) {
                    if (!seat.isBlank()) ocupados.add(seat.trim());
                }
            }
        }
        if (localizadorExcluir != null) {
            for (Reservacion r : listaReservas) {
                if (r.getLocalizador().equalsIgnoreCase(localizadorExcluir)) {
                    for (String seat : r.getAsiento().split(",")) {
                        ocupados.remove(seat.trim());
                    }
                }
            }
        }
        return ocupados;
    }

    private VBox construirMapaCabinaInteractivo(Set<String> ocupados, Set<String> elegidos, int maxAsientos, FlowPane chipsContainer, Label lblContador) {
        VBox wrapper = new VBox(12);
        wrapper.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D6E2DC; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 16;");

        HBox leyenda = new HBox(18);
        leyenda.setAlignment(Pos.CENTER);
        leyenda.getChildren().addAll(
                crearItemLeyenda("#FFFFFF", "#143D2B", "Disponible"),
                crearItemLeyenda("#143D2B", "#143D2B", "Seleccionado"),
                crearItemLeyenda("#E5E9E7", "#BCC6C1", "Ocupado (Firestore)")
        );

        Map<String, Button> mapaBotones = new LinkedHashMap<>();
        VBox filasBox = new VBox(8);
        filasBox.setAlignment(Pos.CENTER);

        Runnable sincronizarUI = () -> {
            List<String> ordenados = new ArrayList<>(elegidos);
            Collections.sort(ordenados);
            lblContador.setText("Asientos seleccionados (" + ordenados.size() + " de " + maxAsientos + "):");

            chipsContainer.getChildren().clear();
            if (ordenados.isEmpty()) {
                Label vacio = new Label("Haz clic en cualquier asiento disponible para elegirlo");
                vacio.getStyleClass().add("muted-text");
                chipsContainer.getChildren().add(vacio);
            } else {
                for (String seat : ordenados) {
                    Button chip = new Button("💺 " + seat + "  ✕");
                    chip.setStyle("-fx-background-color: #143D2B; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 6 12 6 12; -fx-background-radius: 16; -fx-cursor: hand;");
                    chip.setOnAction(ev -> {
                        elegidos.remove(seat);
                        for (Map.Entry<String, Button> entry : mapaBotones.entrySet()) {
                            aplicarEstiloAsiento(entry.getValue(), entry.getKey(), elegidos.contains(entry.getKey()));
                        }
                        chipsContainer.getChildren().remove(chip);
                        lblContador.setText("Asientos seleccionados (" + elegidos.size() + " de " + maxAsientos + "):");
                    });
                    chipsContainer.getChildren().add(chip);
                }
            }

            for (Map.Entry<String, Button> entry : mapaBotones.entrySet()) {
                aplicarEstiloAsiento(entry.getValue(), entry.getKey(), elegidos.contains(entry.getKey()));
            }
        };

        String[] cols = {"A", "B", "C", "D"};
        for (int fila = 1; fila <= 6; fila++) {
            if (fila == 1) filasBox.getChildren().add(crearBadgeCabina("Cabina Primera", "#EDE6FA", "#5B2C91"));
            if (fila == 3) filasBox.getChildren().add(crearBadgeCabina("Cabina Ejecutiva", "#E3EEF9", "#1A528A"));
            if (fila == 4) filasBox.getChildren().add(crearBadgeCabina("Cabina Económica Premium", "#E3F3EA", "#1E563B"));
            if (fila == 5) filasBox.getChildren().add(crearBadgeCabina("Cabina Económica", "#F0F4F2", "#475E54"));

            HBox rowBox = new HBox(10);
            rowBox.setAlignment(Pos.CENTER);

            for (int c = 0; c < cols.length; c++) {
                if (c == 2) {
                    Label numFila = new Label(String.valueOf(fila));
                    numFila.setPrefWidth(26);
                    numFila.setAlignment(Pos.CENTER);
                    numFila.setStyle("-fx-font-weight: bold; -fx-text-fill: #7B8F86;");
                    rowBox.getChildren().add(numFila);
                }

                String codigo = fila + cols[c];
                Button btnSeat = new Button();
                btnSeat.setPrefSize(68, 38);

                if (ocupados.contains(codigo)) {
                    btnSeat.setText("✕\n" + codigo);
                    btnSeat.setDisable(true);
                    btnSeat.setStyle("-fx-background-color: #E5E9E7; -fx-border-color: #CFD7D3; -fx-border-radius: 8; -fx-background-radius: 8; -fx-text-fill: #8E9E98; -fx-font-size: 11px;");
                } else {
                    mapaBotones.put(codigo, btnSeat);
                    aplicarEstiloAsiento(btnSeat, codigo, elegidos.contains(codigo));

                    btnSeat.setOnAction(ev -> {
                        if (elegidos.contains(codigo)) {
                            elegidos.remove(codigo);
                        } else {
                            if (elegidos.size() >= maxAsientos) {
                                String primero = elegidos.iterator().next();
                                elegidos.remove(primero);
                            }
                            elegidos.add(codigo);
                        }
                        sincronizarUI.run();
                    });
                }
                rowBox.getChildren().add(btnSeat);
            }
            filasBox.getChildren().add(rowBox);
        }

        sincronizarUI.run();
        wrapper.getChildren().addAll(leyenda, new Separator(), filasBox);
        return wrapper;
    }

    private void aplicarEstiloAsiento(Button btn, String codigo, boolean seleccionado) {
        if (seleccionado) {
            btn.setText("✓ " + codigo + "\nElegido");
            btn.setStyle("-fx-background-color: #143D2B; -fx-border-color: #143D2B; -fx-border-width: 2; -fx-border-radius: 8; -fx-background-radius: 8; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 11px; -fx-cursor: hand;");
        } else {
            btn.setText(codigo + "\nLibre");
            btn.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #8BB5A2; -fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8; -fx-text-fill: #143D2B; -fx-font-weight: bold; -fx-font-size: 11px; -fx-cursor: hand;");
        }
    }

    private HBox crearItemLeyenda(String bg, String border, String texto) {
        HBox item = new HBox(6);
        item.setAlignment(Pos.CENTER_LEFT);
        Region cuadro = new Region();
        cuadro.setPrefSize(14, 14);
        cuadro.setStyle("-fx-background-color: " + bg + "; -fx-border-color: " + border + "; -fx-border-radius: 4; -fx-background-radius: 4;");
        Label lbl = new Label(texto);
        lbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #5C7368;");
        item.getChildren().addAll(cuadro, lbl);
        return item;
    }

    private Label crearBadgeCabina(String titulo, String bg, String fg) {
        Label lbl = new Label(titulo);
        lbl.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: " + fg + "; -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 3 12 3 12; -fx-background-radius: 10;");
        return lbl;
    }

    @FXML
    private void cambiarAsientoReserva() {
        if (reservaSeleccionada == null || "Cancelada".equalsIgnoreCase(reservaSeleccionada.getEstadoReserva())) return;
        Reservacion r = reservaSeleccionada;

        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Cambiar asiento(s) · Firestore");
        dialog.setHeaderText("Reservación " + r.getLocalizador() + " · " + r.getClienteNombre() + " (" + r.getTotalPasajeros() + " pasajero(s))");

        ButtonType btnGuardarAsiento = new ButtonType("Guardar en Firestore", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardarAsiento, ButtonType.CANCEL);

        VBox box = new VBox(14);
        box.setPadding(new Insets(16));
        box.setPrefWidth(560);

        Set<String> elegidos = new LinkedHashSet<>();
        for (String s : r.getAsiento().split(",")) {
            if (!s.isBlank()) elegidos.add(s.trim());
        }

        Label lblContador = new Label();
        lblContador.setStyle("-fx-font-weight: bold; -fx-text-fill: #143D2B;");
        FlowPane chipsPane = new FlowPane(8, 8);

        Vuelo vueloAsociado = vuelosFirestore.stream()
                .filter(v -> v.getNumeroVuelo().equalsIgnoreCase(r.getVueloNumero()))
                .findFirst().orElse(null);

        Set<String> ocupados = obtenerAsientosOcupados(vueloAsociado, r.getLocalizador());
        VBox mapa = construirMapaCabinaInteractivo(ocupados, elegidos, r.getTotalPasajeros(), chipsPane, lblContador);

        box.getChildren().addAll(lblContador, chipsPane, mapa);
        dialog.getDialogPane().setContent(box);

        dialog.setResultConverter(btn -> {
            if (btn == btnGuardarAsiento && elegidos.size() == r.getTotalPasajeros()) {
                List<String> ord = new ArrayList<>(elegidos);
                Collections.sort(ord);
                return String.join(", ", ord);
            }
            return null;
        });

        dialog.showAndWait().ifPresent(asientosFinales -> {
            String anteriores = r.getAsiento();
            new Thread(() -> {
                try {
                    ReservacionRepository.actualizarAsientos(r, anteriores, asientosFinales);
                    List<Vuelo> vuelosAct = VueloRepository.obtenerTodos();
                    Platform.runLater(() -> {
                        vuelosFirestore.clear();
                        vuelosFirestore.addAll(vuelosAct);
                        tablaReservas.refresh();
                        mostrarDetalleReserva(r);
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();
        });
    }

    @FXML
    private void abrirAsistenteNuevaReserva() {
        List<Vuelo> vuelosDisponibles = vuelosFirestore.stream()
                .filter(v -> !"Cancelado".equalsIgnoreCase(v.getEstado()))
                .toList();

        if (vuelosDisponibles.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Sin vuelos activos");
            alert.setHeaderText("No hay vuelos disponibles en Firestore");
            alert.setContentText("Crea primero un horario de vuelo activo en el módulo Vuelos.");
            alert.showAndWait();
            return;
        }

        Dialog<Reservacion> dialog = new Dialog<>();
        dialog.setTitle("Nueva reservación · Sincronizada con Firestore");
        dialog.setHeaderText("Selecciona vuelo real, pasajeros, cabina y asientos disponibles");

        ButtonType btnConfirmarPago = new ButtonType("Confirmar y guardar en Firestore", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnConfirmarPago, ButtonType.CANCEL);

        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setPrefSize(920, 660);
        scroll.setStyle("-fx-background-color: transparent;");

        VBox root = new VBox(16);
        root.setPadding(new Insets(16));
        scroll.setContent(root);

        VBox searchCard = new VBox(12);
        searchCard.setStyle("-fx-background-color: #143D2B; -fx-background-radius: 14; -fx-padding: 16;");

        Label lblSearchTitle = new Label("Reserva vuelos en tiempo real · Aerolíneas 2Torres");
        lblSearchTitle.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 16px; -fx-font-weight: bold;");

        HBox filtersRow = new HBox(10);
        filtersRow.setAlignment(Pos.CENTER_LEFT);

        Set<String> origenesUnicos = new LinkedHashSet<>();
        origenesUnicos.add("Todos los orígenes");
        Set<String> destinosUnicos = new LinkedHashSet<>();
        destinosUnicos.add("Todos los destinos");
        for (Vuelo v : vuelosDisponibles) {
            origenesUnicos.add(v.getOrigenCodigo() + " · " + v.getOrigenCiudad());
            destinosUnicos.add(v.getDestinoCodigo() + " · " + v.getDestinoCiudad());
        }

        ComboBox<String> cmbOrigen = new ComboBox<>(FXCollections.observableArrayList(origenesUnicos));
        cmbOrigen.setValue("Todos los orígenes");
        cmbOrigen.setPrefWidth(210);

        ComboBox<String> cmbDestino = new ComboBox<>(FXCollections.observableArrayList(destinosUnicos));
        cmbDestino.setValue("Todos los destinos");
        cmbDestino.setPrefWidth(210);

        ComboBox<String> cmbCabina = new ComboBox<>(FXCollections.observableArrayList(
                "Económica", "Económica Premium", "Ejecutiva", "Primera"
        ));
        cmbCabina.setValue("Económica");
        cmbCabina.setPrefWidth(195);

        filtersRow.getChildren().addAll(cmbOrigen, cmbDestino, cmbCabina);

        HBox paxBar = new HBox(20);
        paxBar.setAlignment(Pos.CENTER_LEFT);
        paxBar.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 10; -fx-padding: 10 14 10 14;");

        final int[] adultos = {1};
        final int[] ninos = {0};
        final int[] bebes = {0};
        final Runnable[] refrescarTodo = new Runnable[1];

        Label lblAdultosVal = new Label("1");
        Label lblNinosVal = new Label("0");
        Label lblBebesVal = new Label("0");
        Label lblResumenGrupo = new Label("1 Pasajero · Cabina Económica");
        lblResumenGrupo.setStyle("-fx-font-weight: bold; -fx-text-fill: #143D2B;");

        paxBar.getChildren().addAll(
                crearContadorPax("Adultos (12+)", adultos, 1, 8, lblAdultosVal, () -> refrescarTodo[0].run()),
                new Separator(javafx.geometry.Orientation.VERTICAL),
                crearContadorPax("Niños (2-11)", ninos, 0, 6, lblNinosVal, () -> refrescarTodo[0].run()),
                new Separator(javafx.geometry.Orientation.VERTICAL),
                crearContadorPax("Bebés (<2)", bebes, 0, 4, lblBebesVal, () -> refrescarTodo[0].run()),
                new Region(),
                lblResumenGrupo
        );
        HBox.setHgrow(paxBar.getChildren().get(5), Priority.ALWAYS);

        searchCard.getChildren().addAll(lblSearchTitle, filtersRow, paxBar);

        Label lblResultadosHeader = new Label("Vuelos disponibles en Firestore");
        lblResultadosHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #143D2B;");

        VBox listaVuelosBox = new VBox(10);
        final Vuelo[] vueloElegido = {vuelosDisponibles.get(0)};

        HBox seccionAsientosYResumen = new HBox(18);
        seccionAsientosYResumen.setAlignment(Pos.TOP_LEFT);

        VBox mapaWrapper = new VBox();
        HBox.setHgrow(mapaWrapper, Priority.ALWAYS);

        VBox panelResumenLateral = new VBox(12);
        panelResumenLateral.setPrefWidth(310);
        panelResumenLateral.setMinWidth(300);
        panelResumenLateral.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D6E2DC; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 16;");

        Label lblResTitulo = new Label("Resumen de tu selección");
        lblResTitulo.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #143D2B;");
        Label lblResVuelo = new Label();
        lblResVuelo.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E563B;");
        Label lblResCabina = new Label();
        lblResCabina.getStyleClass().add("muted-text");
        Label lblContadorAsientos = new Label();
        lblContadorAsientos.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #143D2B;");
        FlowPane chipsAsientosPane = new FlowPane(6, 6);
        Label lblTotalEstimado = new Label();
        lblTotalEstimado.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #143D2B;");

        panelResumenLateral.getChildren().addAll(
                lblResTitulo, new Separator(), lblResVuelo, lblResCabina,
                lblContadorAsientos, chipsAsientosPane, new Separator(), lblTotalEstimado
        );
        seccionAsientosYResumen.getChildren().addAll(mapaWrapper, panelResumenLateral);

        Set<String> asientosElegidos = new LinkedHashSet<>();

        Runnable reconstruirMapa = () -> {
            mapaWrapper.getChildren().clear();
            int totalConAsiento = Math.max(1, adultos[0] + ninos[0]);
            while (asientosElegidos.size() > totalConAsiento) {
                String ultimo = null;
                for (String s : asientosElegidos) ultimo = s;
                asientosElegidos.remove(ultimo);
            }
            Set<String> ocupados = obtenerAsientosOcupados(vueloElegido[0], null);
            VBox mapa = construirMapaCabinaInteractivo(ocupados, asientosElegidos, totalConAsiento, chipsAsientosPane, lblContadorAsientos);
            mapaWrapper.getChildren().add(mapa);
        };

        refrescarTodo[0] = () -> {
            listaVuelosBox.getChildren().clear();
            int totalPax = adultos[0] + ninos[0] + bebes[0];
            int paxConAsiento = Math.max(1, adultos[0] + ninos[0]);
            String cabina = cmbCabina.getValue();
            double factorCabina = switch (cabina) {
                case "Económica Premium" -> 1.35;
                case "Ejecutiva" -> 1.85;
                case "Primera" -> 2.40;
                default -> 1.0;
            };

            lblResumenGrupo.setText(totalPax + (totalPax == 1 ? " Pasajero" : " Pasajeros") + " · Cabina " + cabina);

            List<Vuelo> filtrados = vuelosDisponibles.stream()
                    .filter(v -> cmbOrigen.getValue().startsWith("Todos")
                            || (v.getOrigenCodigo() + " · " + v.getOrigenCiudad()).equals(cmbOrigen.getValue()))
                    .filter(v -> cmbDestino.getValue().startsWith("Todos")
                            || (v.getDestinoCodigo() + " · " + v.getDestinoCiudad()).equals(cmbDestino.getValue()))
                    .toList();

            lblResultadosHeader.setText("Vuelos disponibles (" + filtrados.size() + ") · Cabina " + cabina);

            if (filtrados.isEmpty()) {
                Label vacio = new Label("No hay vuelos para esa combinación de origen y destino.");
                vacio.getStyleClass().add("muted-text");
                listaVuelosBox.getChildren().add(vacio);
                return;
            }

            if (!filtrados.contains(vueloElegido[0])) {
                vueloElegido[0] = filtrados.get(0);
            }

            for (Vuelo v : filtrados) {
                boolean esSeleccionado = Objects.equals(v.getIdVuelo(), vueloElegido[0].getIdVuelo());
                HBox card = new HBox(16);
                card.setAlignment(Pos.CENTER_LEFT);
                card.setStyle(esSeleccionado
                        ? "-fx-background-color: #E7F3EC; -fx-border-color: #143D2B; -fx-border-width: 2; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 14;"
                        : "-fx-background-color: #FFFFFF; -fx-border-color: #D6E2DC; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 14;");

                double precioBaseVuelo = 1650.0;
                if (v.getTarifas() != null && v.getTarifas().get("basica") instanceof Number num) {
                    precioBaseVuelo = num.doubleValue();
                }

                VBox colIzq = new VBox(4);
                String aeroTxt = v.getAeronave() != null ? v.getAeronave() : "Aeronave por asignar";
                Label lblTop = new Label("Vuelo " + v.getNumeroVuelo() + " · " + aeroTxt + "   |   Fecha: " + v.getFecha());
                lblTop.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #1E563B;");
                Label lblRutaHora = new Label(v.getOrigenCodigo() + "  " + v.getHoraSalida() + "  ────✈────  " + v.getHoraLlegada() + "  " + v.getDestinoCodigo());
                lblRutaHora.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #143D2B;");
                Label lblCiudades = new Label(v.getOrigenCiudad() + "  →  " + v.getDestinoCiudad());
                lblCiudades.getStyleClass().add("muted-text");
                colIzq.getChildren().addAll(lblTop, lblRutaHora, lblCiudades);

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                double precioTotalGrupo = Math.round(precioBaseVuelo * factorCabina * paxConAsiento);
                VBox colDer = new VBox(6);
                colDer.setAlignment(Pos.CENTER_RIGHT);
                Label lblCabinaTag = new Label("Cabina " + cabina);
                lblCabinaTag.getStyleClass().add("badge-amber");
                Label lblPrecio = new Label(String.format("$%,.0f MXN", precioTotalGrupo));
                lblPrecio.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #143D2B;");

                Button btnElegir = new Button(esSeleccionado ? "✓ Vuelo elegido" : "Elegir vuelo");
                btnElegir.getStyleClass().add(esSeleccionado ? "btn-primary" : "btn-secondary");
                btnElegir.setOnAction(ev -> {
                    vueloElegido[0] = v;
                    asientosElegidos.clear();
                    refrescarTodo[0].run();
                });
                colDer.getChildren().addAll(lblCabinaTag, lblPrecio, btnElegir);

                card.getChildren().addAll(colIzq, spacer, colDer);
                listaVuelosBox.getChildren().add(card);
            }

            Vuelo vSel = vueloElegido[0];
            double precioBaseSel = 1650.0;
            if (vSel.getTarifas() != null && vSel.getTarifas().get("basica") instanceof Number num) {
                precioBaseSel = num.doubleValue();
            }
            double totalEst = Math.round(precioBaseSel * factorCabina * paxConAsiento);
            lblResVuelo.setText(vSel.getNumeroVuelo() + " · " + vSel.getOrigenCodigo() + " → " + vSel.getDestinoCodigo() + " (" + vSel.getHoraSalida() + ")");
            lblResCabina.setText("Cabina " + cabina + " · " + totalPax + " pasajero(s)");
            lblTotalEstimado.setText("Total: " + String.format("$%,.0f MXN", totalEst));

            reconstruirMapa.run();
        };

        cmbOrigen.setOnAction(e -> refrescarTodo[0].run());
        cmbDestino.setOnAction(e -> refrescarTodo[0].run());
        cmbCabina.setOnAction(e -> refrescarTodo[0].run());

        GridPane formTitular = new GridPane();
        formTitular.setHgap(12);
        formTitular.setVgap(10);

        ObservableList<String> opcionesPasajeros = FXCollections.observableArrayList();
        for (UsuarioCuenta u : usuariosFirestore) {
            opcionesPasajeros.add(u.getNombre() + " (" + u.getCorreo() + ") [" + u.getIdUsuario() + "]");
        }
        if (opcionesPasajeros.isEmpty()) {
            opcionesPasajeros.add("Valeria Morales (valeria.morales@email.com) [USR-03]");
        }

        ComboBox<String> cmbPasajero = new ComboBox<>(opcionesPasajeros);
        cmbPasajero.getSelectionModel().selectFirst();
        cmbPasajero.setMaxWidth(Double.MAX_VALUE);

        UsuarioSesion sesion = UsuarioSesion.getActual();
        if (sesion != null && "CLIENTE".equals(sesion.getRol())) {
            String actualStr = sesion.getNombre() + " (" + sesion.getCorreo() + ") [" + sesion.getReferenciaId() + "]";
            cmbPasajero.setValue(actualStr);
            cmbPasajero.setDisable(true);
        }

        ComboBox<String> cmbMetodoPago = new ComboBox<>(FXCollections.observableArrayList(
                "Tarjeta de crédito / débito (···· 4242)",
                "PayPal · Autorización simulada",
                "Efectivo · Referencia DEMO-204",
                "Transferencia bancaria SPEI"
        ));
        cmbMetodoPago.getSelectionModel().selectFirst();
        cmbMetodoPago.setMaxWidth(Double.MAX_VALUE);

        formTitular.addRow(0, new Label("Titular de la reserva:"), cmbPasajero);
        formTitular.addRow(1, new Label("Método de pago:"), cmbMetodoPago);

        refrescarTodo[0].run();

        root.getChildren().addAll(searchCard, lblResultadosHeader, listaVuelosBox, seccionAsientosYResumen, formTitular);
        dialog.getDialogPane().setContent(scroll);

        dialog.setResultConverter(btn -> {
            if (btn == btnConfirmarPago) {
                int paxConAsiento = Math.max(1, adultos[0] + ninos[0]);
                if (asientosElegidos.size() < paxConAsiento) {
                    Alert warn = new Alert(Alert.AlertType.WARNING);
                    warn.setTitle("Faltan asientos por elegir");
                    warn.setHeaderText("Selecciona " + paxConAsiento + " asiento(s) en el mapa");
                    warn.setContentText("Has seleccionado " + asientosElegidos.size() + " de " + paxConAsiento + " asientos requeridos.");
                    warn.showAndWait();
                    return null;
                }

                Vuelo v = vueloElegido[0];
                String pSel = cmbPasajero.getValue();
                String nombrePasajero = pSel.substring(0, pSel.indexOf(" ("));
                String correoPasajero = pSel.substring(pSel.indexOf("(") + 1, pSel.indexOf(")"));
                String idUsuario = pSel.contains("[")
                        ? pSel.substring(pSel.indexOf("[") + 1, pSel.indexOf("]"))
                        : "USR-GUEST";

                String cabina = cmbCabina.getValue();
                double factorCabina = switch (cabina) {
                    case "Económica Premium" -> 1.35;
                    case "Ejecutiva" -> 1.85;
                    case "Primera" -> 2.40;
                    default -> 1.0;
                };

                double precioBaseSel = 1650.0;
                if (v.getTarifas() != null && v.getTarifas().get("basica") instanceof Number num) {
                    precioBaseSel = num.doubleValue();
                }

                double totalCalculado = Math.round(precioBaseSel * factorCabina * paxConAsiento);
                double impuestos = 700 * paxConAsiento;
                double base = Math.max(500, totalCalculado - impuestos);

                List<String> ordAsientos = new ArrayList<>(asientosElegidos);
                Collections.sort(ordAsientos);

                StringBuilder detPax = new StringBuilder(adultos[0] + (adultos[0] == 1 ? " Adulto" : " Adultos"));
                if (ninos[0] > 0) detPax.append(", ").append(ninos[0]).append(ninos[0] == 1 ? " Niño" : " Niños");
                if (bebes[0] > 0) detPax.append(", ").append(bebes[0]).append(bebes[0] == 1 ? " Bebé" : " Bebés");

                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("es-MX"));
                String fechaFormateada = LocalDate.parse(v.getFecha()).format(fmt);

                Reservacion nueva = new Reservacion(
                        generarLocalizador(),
                        nombrePasajero,
                        correoPasajero,
                        v.getNumeroVuelo(),
                        v.getOrigenCodigo() + " → " + v.getDestinoCodigo(),
                        fechaFormateada,
                        v.getHoraSalida() + " → " + v.getHoraLlegada(),
                        String.join(", ", ordAsientos),
                        adultos[0] + ninos[0] + bebes[0],
                        detPax.toString(),
                        cabina,
                        base,
                        impuestos,
                        cmbMetodoPago.getValue().split(" \\(")[0],
                        "Pagado",
                        "Confirmada",
                        "240-0000" + (184730 + listaReservas.size())
                );
                nueva.setIdUsuario(idUsuario);
                nueva.setIdVuelo(v.getIdVuelo());
                return nueva;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(nueva -> new Thread(() -> {
            try {
                ReservacionRepository.crearReservacionConPago(nueva);
                // Envía automáticamente el correo electrónico con los datos de la reservación
                EmailService.enviarConfirmacionReservacionAsync(nueva);

                List<Vuelo> vuelosAct = VueloRepository.obtenerTodos();
                Platform.runLater(() -> {
                    vuelosFirestore.clear();
                    vuelosFirestore.addAll(vuelosAct);
                    listaReservas.add(0, nueva);
                    actualizarConteo();
                    tablaReservas.getSelectionModel().select(nueva);

                    Alert ticketOk = new Alert(Alert.AlertType.INFORMATION);
                    ticketOk.setTitle("Reservación guardada en Firestore");
                    ticketOk.setHeaderText("Localizador confirmado: " + nueva.getLocalizador());
                    ticketOk.setContentText("Ticket electrónico: " + nueva.getNumeroTicket()
                            + "\nTitular: " + nueva.getClienteNombre() + " (" + nueva.getDetallePasajeros() + ")"
                            + "\nAsiento(s) bloqueados en VUELOS: " + nueva.getAsiento()
                            + "\nTotal pagado: " + nueva.getTotalFormateado()
                            + "\nConfirmación enviada por correo a: " + nueva.getClienteCorreo());
                    ticketOk.showAndWait();
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start());
    }

    private VBox crearContadorPax(String etiqueta, int[] valorRef, int min, int max, Label lblValor, Runnable alCambiar) {
        VBox box = new VBox(4);
        box.setAlignment(Pos.CENTER);
        Label lblTitulo = new Label(etiqueta);
        lblTitulo.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #5C7368;");

        HBox controles = new HBox(8);
        controles.setAlignment(Pos.CENTER);
        Button btnMenos = new Button("−");
        btnMenos.getStyleClass().add("btn-mini-outline");
        lblValor.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #143D2B;");
        Button btnMas = new Button("+");
        btnMas.getStyleClass().add("btn-mini-green");

        btnMenos.setOnAction(e -> {
            if (valorRef[0] > min) {
                valorRef[0]--;
                lblValor.setText(String.valueOf(valorRef[0]));
                alCambiar.run();
            }
        });
        btnMas.setOnAction(e -> {
            if (valorRef[0] < max) {
                valorRef[0]++;
                lblValor.setText(String.valueOf(valorRef[0]));
                alCambiar.run();
            }
        });

        controles.getChildren().addAll(btnMenos, lblValor, btnMas);
        box.getChildren().addAll(lblTitulo, controles);
        return box;
    }

    @FXML
    private void verTicketYRecibo() {
        if (reservaSeleccionada == null) return;
        Reservacion r = reservaSeleccionada;

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Ticket y recibo electrónico · Aerolíneas 2Torres");
        alert.setHeaderText("RESERVA CONFIRMADA Y PAGADA · " + r.getLocalizador());
        alert.setContentText(
                "Ruta: " + r.getRuta() + " (" + r.getVueloNumero() + ")\n" +
                        "Fecha y horario: " + r.getFechaVuelo() + " · " + r.getHorario() + "\n" +
                        "Titular: " + r.getClienteNombre() + " (" + r.getDetallePasajeros() + ")\n" +
                        "Cabina: " + r.getTarifaTipo() + " · Asiento(s): " + r.getAsiento() + "\n" +
                        "Número de ticket: " + r.getNumeroTicket() + "\n" +
                        "--------------------------------------------------\n" +
                        "Recibo de pago:\n" +
                        "Tarifa base: " + String.format("$%,.0f MXN", r.getTarifaBase()) + "\n" +
                        "TUA e impuestos: " + String.format("$%,.0f MXN", r.getImpuestos()) + "\n" +
                        "Total pagado: " + r.getTotalFormateado() + " (" + r.getMetodoPago() + ")"
        );
        alert.showAndWait();
    }

    @FXML
    private void reenviarItinerarioCorreo() {
        if (reservaSeleccionada == null) return;
        Reservacion r = reservaSeleccionada;
        btnReenviarCorreo.setDisable(true);

        new Thread(() -> {
            try {
                EmailService.enviarConfirmacionReservacion(r);
                Platform.runLater(() -> {
                    btnReenviarCorreo.setDisable(false);
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Envío de itinerario");
                    alert.setHeaderText("Correo enviado correctamente");
                    alert.setContentText("Se reenvió el ticket electrónico " + r.getLocalizador()
                            + " a " + r.getClienteCorreo() + ".");
                    alert.showAndWait();
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    btnReenviarCorreo.setDisable(false);
                    Alert err = new Alert(Alert.AlertType.ERROR);
                    err.setTitle("Error al enviar correo");
                    err.setHeaderText("No se pudo enviar el itinerario");
                    err.setContentText("Verifica la configuración de correo: " + e.getMessage());
                    err.showAndWait();
                });
            }
        }).start();
    }

    @FXML
    private void gestionarCancelacion() {
        if (reservaSeleccionada == null || "Cancelada".equalsIgnoreCase(reservaSeleccionada.getEstadoReserva())) return;
        Reservacion r = reservaSeleccionada;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Cancelación y reembolso · Firestore");
        confirm.setHeaderText("¿Confirmar cancelación de " + r.getLocalizador() + " · " + r.getClienteNombre() + "?");
        confirm.setContentText(
                "Vuelo: " + r.getVueloNumero() + " (" + r.getRuta() + ")\n" +
                        "Se liberarán los asientos (" + r.getAsiento() + ") en Firestore y se reembolsará " + r.getTotalFormateado() + "."
        );

        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                new Thread(() -> {
                    try {
                        ReservacionRepository.cancelarReservacion(r);
                        List<Vuelo> vuelosAct = VueloRepository.obtenerTodos();
                        Platform.runLater(() -> {
                            vuelosFirestore.clear();
                            vuelosFirestore.addAll(vuelosAct);
                            tablaReservas.refresh();
                            mostrarDetalleReserva(r);
                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }).start();
            }
        });
    }

    private String generarLocalizador() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        Random rnd = new Random();
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) sb.append(chars.charAt(rnd.nextInt(chars.length())));
        return sb.toString();
    }
}