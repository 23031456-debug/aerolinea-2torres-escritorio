package com.aerolinea.dostorres.aerolineadostorres.controller;

import com.aerolinea.dostorres.aerolineadostorres.model.Reservacion;
import com.aerolinea.dostorres.aerolineadostorres.model.UsuarioSesion;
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
    private FilteredList<Reservacion> listaFiltrada;
    private Reservacion reservaSeleccionada;

    private record VueloCatalogo(String numero, String aeronave, String origen, String destino,
                                 LocalDate fecha, String salida, String llegada, String duracion, double precioEconomica) {}

    private final List<VueloCatalogo> catalogoVuelos = List.of(
            new VueloCatalogo("AE 204", "Airbus A320", "MEX · Ciudad de México", "CUN · Cancún", LocalDate.of(2026, 11, 18), "10:30", "13:45", "135 min · Directo", 1850),
            new VueloCatalogo("AE 208", "Airbus A320neo", "MEX · Ciudad de México", "CUN · Cancún", LocalDate.of(2026, 11, 18), "13:45", "17:00", "135 min · Directo", 2150),
            new VueloCatalogo("AE 318", "Boeing 737 MAX 8", "MEX · Ciudad de México", "MTY · Monterrey", LocalDate.of(2026, 11, 18), "10:00", "11:40", "100 min · Directo", 1690),
            new VueloCatalogo("AE 410", "Airbus A320", "MEX · Ciudad de México", "MID · Mérida", LocalDate.of(2026, 11, 18), "08:50", "10:45", "115 min · Directo", 1790),
            new VueloCatalogo("AE 101", "Airbus A320neo", "GDL · Guadalajara", "MEX · Ciudad de México", LocalDate.of(2026, 11, 18), "07:20", "08:40", "80 min · Directo", 1450),
            new VueloCatalogo("AE 512", "Boeing 737 MAX 8", "GDL · Guadalajara", "TIJ · Tijuana", LocalDate.of(2026, 11, 18), "15:10", "18:05", "175 min · Directo", 2100)
    );

    @FXML
    public void initialize() {
        colLocalizador.setCellValueFactory(new PropertyValueFactory<>("localizador"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("clienteNombre"));
        colVuelo.setCellValueFactory(new PropertyValueFactory<>("vueloResumen"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalFormateado"));
        colEstadoPago.setCellValueFactory(new PropertyValueFactory<>("estadoPago"));
        tablaReservas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        cargarReservasIniciales();

        UsuarioSesion sesion = UsuarioSesion.getActual();
        listaFiltrada = new FilteredList<>(listaReservas, r -> {
            if (sesion != null && "CLIENTE".equals(sesion.getRol())) {
                return r.getClienteNombre().equalsIgnoreCase(sesion.getNombre());
            }
            return true;
        });
        tablaReservas.setItems(listaFiltrada);

        txtBuscarReserva.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = newVal == null ? "" : newVal.trim().toLowerCase();
            listaFiltrada.setPredicate(r -> {
                boolean permitidoPorRol = sesion == null || !"CLIENTE".equals(sesion.getRol())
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

        tablaReservas.getSelectionModel().selectFirst();
        actualizarConteo();
    }

    private void cargarReservasIniciales() {
        listaReservas.setAll(
                new Reservacion("A7K9Q2", "Valeria Morales", "valeria.morales@email.com",
                        "AE 204", "MEX → CUN", "18 nov 2026", "10:30 → 13:45",
                        "5A", 1, "1 Adulto", "Económica", 2150, 700,
                        "Tarjeta ···· 4242", "Pagado", "Confirmada", "240-0000184726"),

                new Reservacion("H2L8M4", "Andrés Luna", "andres.luna@email.com",
                        "AE 204", "MEX → CUN", "18 nov 2026", "10:30 → 13:45",
                        "4C, 4D", 2, "2 Adultos", "Económica Premium", 5200, 1400,
                        "PayPal", "Pagado", "Confirmada", "240-0000184727"),

                new Reservacion("J9T3P6", "Sofía Castro", "sofia.castro@email.com",
                        "AE 204", "MEX → CUN", "18 nov 2026", "10:30 → 13:45",
                        "3B", 1, "1 Adulto", "Ejecutiva", 3950, 750,
                        "Transferencia", "Pagado", "Confirmada", "240-0000184728"),

                new Reservacion("B4R8N6", "Valeria Morales", "valeria.morales@email.com",
                        "AE 116", "MEX → GDL", "22 nov 2026", "10:00 → 11:20",
                        "6A", 1, "1 Adulto", "Económica", 2500, 700,
                        "Tarjeta ···· 4242", "Reembolso", "Cancelada", "240-0000184710")
        );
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
                + ". Cada reserva genera un correo automático con su localizador y datos del viaje.");

        boolean cancelada = "Cancelada".equalsIgnoreCase(r.getEstadoReserva());
        lblBadgeReserva.setText(r.getEstadoReserva());
        lblBadgeReserva.getStyleClass().setAll(cancelada ? "badge-red" : "badge-green");

        btnCancelarReserva.setDisable(cancelada);
        btnVerTicket.setDisable(cancelada);
        btnCambiarAsiento.setDisable(cancelada);
    }

    private void actualizarConteo() {
        lblConteoReservas.setText(listaFiltrada.size() + " reservaciones mostradas");
    }

    // Solo bloquea asientos realmente vendidos en reservas confirmadas de ese vuelo + 2 de muestra
    private Set<String> obtenerAsientosOcupados(String vueloNumero, String localizadorExcluir) {
        Set<String> ocupados = new HashSet<>(Set.of("1A", "3C"));
        for (Reservacion r : listaReservas) {
            if ("Confirmada".equalsIgnoreCase(r.getEstadoReserva())
                    && r.getVueloNumero().equalsIgnoreCase(vueloNumero)
                    && (localizadorExcluir == null || !r.getLocalizador().equalsIgnoreCase(localizadorExcluir))) {
                for (String seat : r.getAsiento().split(",")) {
                    ocupados.add(seat.trim());
                }
            }
        }
        return ocupados;
    }

    /**
     * Mapa de cabina interactivo (estilo captura 4) con:
     * - Divisiones por cabina (Primera, Ejecutiva, Económica Premium, Económica)
     * - Selección libre y deselección con clic directo o desde chips con [X]
     * - Permite volver a elegir cualquier asiento previamente desmarcado sin bloquearlo
     */
    private VBox construirMapaCabinaInteractivo(Set<String> ocupados, Set<String> elegidos, int maxAsientos, FlowPane chipsContainer, Label lblContador) {
        VBox wrapper = new VBox(12);
        wrapper.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D6E2DC; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 16;");

        // Leyenda superior (Disponible / Seleccionado / Ocupado)
        HBox leyenda = new HBox(18);
        leyenda.setAlignment(Pos.CENTER);
        leyenda.getChildren().addAll(
                crearItemLeyenda("#FFFFFF", "#143D2B", "Disponible"),
                crearItemLeyenda("#143D2B", "#143D2B", "Seleccionado"),
                crearItemLeyenda("#E5E9E7", "#BCC6C1", "Ocupado (otro pasajero)")
        );

        Map<String, Button> mapaBotones = new LinkedHashMap<>();
        VBox filasBox = new VBox(8);
        filasBox.setAlignment(Pos.CENTER);

        Runnable sincronizarUI = () -> {
            List<String> ordenados = new ArrayList<>(elegidos);
            Collections.sort(ordenados);
            lblContador.setText("Asientos seleccionados (" + ordenados.size() + " de " + maxAsientos + "):");

            // Actualizar chips removibles tipo [ 4C ✕ ]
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
                        // Repintar todo
                        for (Map.Entry<String, Button> entry : mapaBotones.entrySet()) {
                            aplicarEstiloAsiento(entry.getValue(), entry.getKey(), elegidos.contains(entry.getKey()));
                        }
                        // Llamar recursivamente vía actualización visual
                        chipsContainer.getChildren().remove(chip);
                        lblContador.setText("Asientos seleccionados (" + elegidos.size() + " de " + maxAsientos + "):");
                    });
                    chipsContainer.getChildren().add(chip);
                }
            }

            // Actualizar colores de todos los botones del mapa
            for (Map.Entry<String, Button> entry : mapaBotones.entrySet()) {
                aplicarEstiloAsiento(entry.getValue(), entry.getKey(), elegidos.contains(entry.getKey()));
            }
        };

        String[] cols = {"A", "B", "C", "D"};
        for (int fila = 1; fila <= 6; fila++) {
            // Etiqueta separadora de cabina igual que en captura 4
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
                            // Deseleccionar libremente: vuelve a disponible y se puede volver a elegir después
                            elegidos.remove(codigo);
                        } else {
                            // Si ya eligió el máximo, libera el más antiguo automáticamente para no trabar al usuario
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
        dialog.setTitle("Cambiar asiento(s) · Cabina");
        dialog.setHeaderText("Reservación " + r.getLocalizador() + " · " + r.getClienteNombre() + " (" + r.getTotalPasajeros() + " pasajero(s))");

        ButtonType btnGuardarAsiento = new ButtonType("Confirmar nuevos asientos", ButtonBar.ButtonData.OK_DONE);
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

        Set<String> ocupados = obtenerAsientosOcupados(r.getVueloNumero(), r.getLocalizador());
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
            r.setAsiento(asientosFinales);
            tablaReservas.refresh();
            mostrarDetalleReserva(r);
        });
    }

    @FXML
    private void abrirAsistenteNuevaReserva() {
        Dialog<Reservacion> dialog = new Dialog<>();
        dialog.setTitle("Nueva reservación · Buscador de vuelos y cabina");
        dialog.setHeaderText("Busca ruta, define pasajeros y cabina, selecciona asientos y confirma el pago");

        ButtonType btnConfirmarPago = new ButtonType("Confirmar y emitir ticket", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnConfirmarPago, ButtonType.CANCEL);

        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setPrefSize(920, 660);
        scroll.setStyle("-fx-background-color: transparent;");

        VBox root = new VBox(16);
        root.setPadding(new Insets(16));
        scroll.setContent(root);

        // ===== 1. BARRA DE BÚSQUEDA DE VUELOS =====
        VBox searchCard = new VBox(12);
        searchCard.setStyle("-fx-background-color: #143D2B; -fx-background-radius: 14; -fx-padding: 16;");

        Label lblSearchTitle = new Label("Reserva vuelos con Aerolíneas 2Torres");
        lblSearchTitle.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 16px; -fx-font-weight: bold;");

        HBox filtersRow = new HBox(10);
        filtersRow.setAlignment(Pos.CENTER_LEFT);

        ComboBox<String> cmbOrigen = new ComboBox<>(FXCollections.observableArrayList(
                "Todos los orígenes", "MEX · Ciudad de México", "GDL · Guadalajara"
        ));
        cmbOrigen.setValue("MEX · Ciudad de México");
        cmbOrigen.setPrefWidth(205);

        Button btnSwap = new Button("⇄");
        btnSwap.getStyleClass().add("btn-mini-green");

        ComboBox<String> cmbDestino = new ComboBox<>(FXCollections.observableArrayList(
                "Todos los destinos", "CUN · Cancún", "MTY · Monterrey", "MID · Mérida", "MEX · Ciudad de México", "TIJ · Tijuana"
        ));
        cmbDestino.setValue("CUN · Cancún");
        cmbDestino.setPrefWidth(195);

        DatePicker dpFecha = new DatePicker(LocalDate.of(2026, 11, 18));
        dpFecha.setPrefWidth(145);

        ComboBox<String> cmbCabina = new ComboBox<>(FXCollections.observableArrayList(
                "Económica", "Económica Premium", "Ejecutiva", "Primera"
        ));
        cmbCabina.setValue("Económica");
        cmbCabina.setPrefWidth(185);

        filtersRow.getChildren().addAll(cmbOrigen, btnSwap, cmbDestino, dpFecha, cmbCabina);

        // ===== 2. SELECTOR DE PASAJEROS =====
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

        // ===== 3. LISTA DE VUELOS FILTRADOS =====
        Label lblResultadosHeader = new Label("Vuelos disponibles");
        lblResultadosHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #143D2B;");

        VBox listaVuelosBox = new VBox(10);
        final VueloCatalogo[] vueloElegido = {catalogoVuelos.get(0)};

        // ===== 4. MAPA DE ASIENTOS Y RESUMEN DE SELECCIÓN (LADO A LADO COMO CAPTURA 4) =====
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
            Set<String> ocupados = obtenerAsientosOcupados(vueloElegido[0].numero(), null);
            VBox mapa = construirMapaCabinaInteractivo(ocupados, asientosElegidos, totalConAsiento, chipsAsientosPane, lblContadorAsientos);
            mapaWrapper.getChildren().add(mapa);
        };

        // Usamos un arreglo de 1 elemento para permitir referencia mutua limpia dentro de la lambda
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

            List<VueloCatalogo> filtrados = catalogoVuelos.stream()
                    .filter(v -> cmbOrigen.getValue().startsWith("Todos") || v.origen().equals(cmbOrigen.getValue()))
                    .filter(v -> cmbDestino.getValue().startsWith("Todos") || v.destino().equals(cmbDestino.getValue()))
                    .filter(v -> dpFecha.getValue() == null || v.fecha().equals(dpFecha.getValue()))
                    .toList();

            lblResultadosHeader.setText("Vuelos disponibles (" + filtrados.size() + ") · Total para " + paxConAsiento + " asiento(s) · Cabina " + cabina);

            if (filtrados.isEmpty()) {
                Label vacio = new Label("No hay vuelos para esa ruta o fecha. Prueba cambiando origen/destino o selecciona 'Todos'.");
                vacio.getStyleClass().add("muted-text");
                listaVuelosBox.getChildren().add(vacio);
                return;
            }

            if (!filtrados.contains(vueloElegido[0])) {
                vueloElegido[0] = filtrados.get(0);
            }

            for (VueloCatalogo v : filtrados) {
                boolean esSeleccionado = v.numero().equals(vueloElegido[0].numero());
                HBox card = new HBox(16);
                card.setAlignment(Pos.CENTER_LEFT);
                card.setStyle(esSeleccionado
                        ? "-fx-background-color: #E7F3EC; -fx-border-color: #143D2B; -fx-border-width: 2; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 14;"
                        : "-fx-background-color: #FFFFFF; -fx-border-color: #D6E2DC; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 14;");

                VBox colIzq = new VBox(4);
                Label lblTop = new Label("Vuelo " + v.numero() + " · " + v.aeronave() + "   |   " + v.duracion());
                lblTop.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #1E563B;");
                Label lblRutaHora = new Label(v.origen().substring(0, 3) + "  " + v.salida() + "  ────✈────  " + v.llegada() + "  " + v.destino().substring(0, 3));
                lblRutaHora.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #143D2B;");
                Label lblCiudades = new Label(v.origen() + "  →  " + v.destino());
                lblCiudades.getStyleClass().add("muted-text");
                colIzq.getChildren().addAll(lblTop, lblRutaHora, lblCiudades);

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                double precioTotalGrupo = Math.round(v.precioEconomica() * factorCabina * paxConAsiento);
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
                    refrescarTodo[0].run(); // Ahora sí redibuja las tarjetas Y el mapa de asientos
                });
                colDer.getChildren().addAll(lblCabinaTag, lblPrecio, btnElegir);

                card.getChildren().addAll(colIzq, spacer, colDer);
                listaVuelosBox.getChildren().add(card);
            }

            // Actualizar datos del resumen lateral
            VueloCatalogo vSel = vueloElegido[0];
            double totalEst = Math.round(vSel.precioEconomica() * factorCabina * paxConAsiento);
            lblResVuelo.setText(vSel.numero() + " · " + vSel.origen().substring(0, 3) + " → " + vSel.destino().substring(0, 3) + " (" + vSel.salida() + ")");
            lblResCabina.setText("Cabina " + cabina + " · " + totalPax + " pasajero(s)");
            lblTotalEstimado.setText("Total: " + String.format("$%,.0f MXN", totalEst));

            reconstruirMapa.run();
        };

        cmbOrigen.setOnAction(e -> refrescarTodo[0].run());
        cmbDestino.setOnAction(e -> refrescarTodo[0].run());
        dpFecha.setOnAction(e -> refrescarTodo[0].run());
        cmbCabina.setOnAction(e -> refrescarTodo[0].run());
        btnSwap.setOnAction(e -> {
            String temp = cmbOrigen.getValue();
            if (!temp.startsWith("Todos") && !cmbDestino.getValue().startsWith("Todos")) {
                cmbOrigen.setValue(cmbDestino.getValue());
                cmbDestino.setValue(temp);
                refrescarTodo[0].run();
            }
        });

        for (javafx.scene.Node n : paxBar.getChildren()) {
            if (n instanceof VBox vb) {
                for (javafx.scene.Node sub : vb.getChildren()) {
                    if (sub instanceof HBox hb) {
                        for (javafx.scene.Node btnNode : hb.getChildren()) {
                            if (btnNode instanceof Button b) {
                                b.addEventHandler(javafx.event.ActionEvent.ACTION, e -> refrescarTodo[0].run());
                            }
                        }
                    }
                }
            }
        }

        // ===== 5. TITULAR DE LA RESERVA Y PAGO =====
        GridPane formTitular = new GridPane();
        formTitular.setHgap(12);
        formTitular.setVgap(10);

        ComboBox<String> cmbPasajero = new ComboBox<>(FXCollections.observableArrayList(
                "Valeria Morales (valeria.morales@email.com)",
                "Andrés Luna (andres.luna@email.com)",
                "Sofía Castro (sofia.castro@email.com)",
                "Luis Ortega (luis.ortega@email.com)"
        ));
        cmbPasajero.getSelectionModel().selectFirst();
        cmbPasajero.setMaxWidth(Double.MAX_VALUE);

        UsuarioSesion sesion = UsuarioSesion.getActual();
        if (sesion != null && "CLIENTE".equals(sesion.getRol())) {
            cmbPasajero.setValue(sesion.getNombre() + " (" + sesion.getCorreo() + ")");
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

                VueloCatalogo v = vueloElegido[0];
                String pSel = cmbPasajero.getValue();
                String nombrePasajero = pSel.substring(0, pSel.indexOf(" ("));
                String correoPasajero = pSel.substring(pSel.indexOf("(") + 1, pSel.indexOf(")"));

                String cabina = cmbCabina.getValue();
                double factorCabina = switch (cabina) {
                    case "Económica Premium" -> 1.35;
                    case "Ejecutiva" -> 1.85;
                    case "Primera" -> 2.40;
                    default -> 1.0;
                };

                double totalCalculado = Math.round(v.precioEconomica() * factorCabina * paxConAsiento);
                double impuestos = 700 * paxConAsiento;
                double base = Math.max(500, totalCalculado - impuestos);

                List<String> ordAsientos = new ArrayList<>(asientosElegidos);
                Collections.sort(ordAsientos);

                StringBuilder detPax = new StringBuilder(adultos[0] + (adultos[0] == 1 ? " Adulto" : " Adultos"));
                if (ninos[0] > 0) detPax.append(", ").append(ninos[0]).append(ninos[0] == 1 ? " Niño" : " Niños");
                if (bebes[0] > 0) detPax.append(", ").append(bebes[0]).append(bebes[0] == 1 ? " Bebé" : " Bebés");

                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("es-MX"));

                return new Reservacion(
                        generarLocalizador(),
                        nombrePasajero,
                        correoPasajero,
                        v.numero(),
                        v.origen().substring(0, 3) + " → " + v.destino().substring(0, 3),
                        v.fecha().format(fmt),
                        v.salida() + " → " + v.llegada(),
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
            }
            return null;
        });

        dialog.showAndWait().ifPresent(nueva -> {
            listaReservas.add(0, nueva);
            actualizarConteo();
            tablaReservas.getSelectionModel().select(nueva);

            Alert ticketOk = new Alert(Alert.AlertType.INFORMATION);
            ticketOk.setTitle("Pago aprobado · Ticket emitido");
            ticketOk.setHeaderText("Reservación confirmada: " + nueva.getLocalizador());
            ticketOk.setContentText("Ticket electrónico: " + nueva.getNumeroTicket()
                    + "\nTitular: " + nueva.getClienteNombre() + " (" + nueva.getDetallePasajeros() + ")"
                    + "\nCabina " + nueva.getTarifaTipo() + " · Asiento(s): " + nueva.getAsiento()
                    + "\nTotal pagado: " + nueva.getTotalFormateado());
            ticketOk.showAndWait();
        });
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
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Envío de itinerario");
        alert.setHeaderText("Correo enviado correctamente");
        alert.setContentText("Se reenvió el ticket electrónico " + reservaSeleccionada.getLocalizador()
                + " a " + reservaSeleccionada.getClienteCorreo() + ".");
        alert.showAndWait();
    }

    @FXML
    private void gestionarCancelacion() {
        if (reservaSeleccionada == null || "Cancelada".equalsIgnoreCase(reservaSeleccionada.getEstadoReserva())) return;
        Reservacion r = reservaSeleccionada;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Cancelación y reembolso · Política Flex");
        confirm.setHeaderText("¿Confirmar cancelación de " + r.getLocalizador() + " · " + r.getClienteNombre() + "?");
        confirm.setContentText(
                "Vuelo: " + r.getVueloNumero() + " (" + r.getRuta() + ")\n" +
                        "Pasajeros: " + r.getDetallePasajeros() + " · Asiento(s): " + r.getAsiento() + "\n" +
                        "Importe pagado: " + r.getTotalFormateado() + "\n" +
                        "Total a reembolsar: " + r.getTotalFormateado()
        );

        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                r.setEstadoReserva("Cancelada");
                r.setEstadoPago("Reembolso");
                tablaReservas.refresh();
                mostrarDetalleReserva(r);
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