package com.aerolinea.dostorres.aerolineadostorres.controller;

import com.aerolinea.dostorres.aerolineadostorres.model.NominaRegistro;
import com.aerolinea.dostorres.aerolineadostorres.service.NominaRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class NominaController {

    @FXML private ComboBox<String> cmbPeriodo;
    @FXML private Label lblKpiNeto, lblKpiPercepciones, lblKpiDeducciones, lblKpiTimbrados;
    @FXML private TextField txtBuscarNomina;
    @FXML private TableView<NominaRegistro> tablaNomina;
    @FXML private TableColumn<NominaRegistro, String> colRecibo, colEmpleado, colBase, colPercepciones, colDeducciones, colNeto, colEstado;

    // Panel derecho
    @FXML private Label lblDetalleFolio, lblBadgeNomina, lblDetalleEmpleado, lblDetallePuesto;
    @FXML private Spinner<Integer> spnHorasExtra;
    @FXML private TextField txtBono;
    @FXML private Label lblDesgloseBase, lblDesgloseHoras, lblDesgloseBono, lblDesgloseIsr, lblDesgloseImss, lblNetoFinal;

    private final ObservableList<NominaRegistro> listaNomina = FXCollections.observableArrayList();
    private FilteredList<NominaRegistro> listaFiltrada;
    private NominaRegistro registroSeleccionado;

    @FXML
    public void initialize() {
        colRecibo.setCellValueFactory(new PropertyValueFactory<>("idRecibo"));
        colEmpleado.setCellValueFactory(new PropertyValueFactory<>("empleadoNombre"));
        colBase.setCellValueFactory(new PropertyValueFactory<>("salarioBaseFormateado"));
        colPercepciones.setCellValueFactory(new PropertyValueFactory<>("percepcionesFormateado"));
        colDeducciones.setCellValueFactory(new PropertyValueFactory<>("deduccionesFormateado"));
        colNeto.setCellValueFactory(new PropertyValueFactory<>("netoFormateado"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estadoPago"));
        tablaNomina.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        cmbPeriodo.setItems(FXCollections.observableArrayList(
                "Quincena 22 · 16–30 Nov 2026",
                "Quincena 21 · 01–15 Nov 2026",
                "Quincena 20 · 16–31 Oct 2026"
        ));
        cmbPeriodo.getSelectionModel().selectFirst();

        spnHorasExtra.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 40, 0));

        listaFiltrada = new FilteredList<>(listaNomina, n -> true);
        tablaNomina.setItems(listaFiltrada);

        cmbPeriodo.setOnAction(e -> cargarNominaDesdeFirestore(cmbPeriodo.getValue()));

        txtBuscarNomina.textProperty().addListener((obs, o, n) -> {
            String f = n == null ? "" : n.trim().toLowerCase();
            listaFiltrada.setPredicate(reg -> f.isEmpty()
                    || reg.getIdRecibo().toLowerCase().contains(f)
                    || reg.getEmpleadoNombre().toLowerCase().contains(f)
                    || reg.getIdEmpleado().toLowerCase().contains(f));
            actualizarKpis();
        });

        tablaNomina.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                cargarDetalle(newSel);
            }
        });

        spnHorasExtra.valueProperty().addListener((obs, o, n) -> previsualizarCalculo());
        txtBono.textProperty().addListener((obs, o, n) -> previsualizarCalculo());

        cargarNominaDesdeFirestore(cmbPeriodo.getValue());
    }

    private void cargarNominaDesdeFirestore(String periodo) {
        lblDetalleFolio.setText("Sincronizando con Firestore...");
        new Thread(() -> {
            try {
                List<NominaRegistro> remotos = NominaRepository.obtenerPorPeriodo(periodo);
                Platform.runLater(() -> {
                    listaNomina.setAll(remotos);
                    if (!listaNomina.isEmpty()) {
                        tablaNomina.getSelectionModel().selectFirst();
                    }
                    actualizarKpis();
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> lblDetalleFolio.setText("Error al cargar Firestore"));
            }
        }).start();
    }

    private void cargarDetalle(NominaRegistro r) {
        this.registroSeleccionado = r;
        lblDetalleFolio.setText("Recibo · " + r.getIdRecibo());
        lblDetalleEmpleado.setText(r.getEmpleadoNombre());
        lblDetallePuesto.setText(r.getPuesto() + " · " + r.getIdEmpleado());

        boolean pagado = "Timbrado / Pagado".equalsIgnoreCase(r.getEstadoPago());
        lblBadgeNomina.setText(pagado ? "Pagado" : "Pendiente");
        lblBadgeNomina.getStyleClass().setAll(pagado ? "badge-green" : "badge-amber");

        spnHorasExtra.getValueFactory().setValue(r.getHorasExtra());
        txtBono.setText(String.format("%.0f", r.getBonoOperativo()));
        previsualizarCalculo();
    }

    private void previsualizarCalculo() {
        if (registroSeleccionado == null) return;
        int horas = spnHorasExtra.getValue() != null ? spnHorasExtra.getValue() : 0;
        double bono = 0;
        try {
            String raw = txtBono.getText().trim();
            if (!raw.isEmpty()) bono = Double.parseDouble(raw);
        } catch (NumberFormatException ignored) {}

        double base = registroSeleccionado.getSalarioBase();
        double montoHoras = horas * registroSeleccionado.getTarifaHoraExtra();
        double percepciones = base + montoHoras + bono;
        double isr = Math.round(percepciones * 0.14);
        double imss = Math.round(percepciones * 0.035);
        double neto = percepciones - isr - imss;

        lblDesgloseBase.setText(String.format("$%,.0f MXN", base));
        lblDesgloseHoras.setText(String.format("$%,.0f MXN (%d hrs)", montoHoras, horas));
        lblDesgloseBono.setText(String.format("$%,.0f MXN", bono));
        lblDesgloseIsr.setText(String.format("-$%,.0f MXN", isr));
        lblDesgloseImss.setText(String.format("-$%,.0f MXN", imss));
        lblNetoFinal.setText(String.format("$%,.0f MXN", neto));
    }

    @FXML
    private void timbrarPagoIndividual() {
        if (registroSeleccionado == null) return;
        int horas = spnHorasExtra.getValue() != null ? spnHorasExtra.getValue() : 0;
        double bono = registroSeleccionado.getBonoOperativo();
        try {
            bono = Double.parseDouble(txtBono.getText().trim());
        } catch (NumberFormatException ignored) {}

        registroSeleccionado.setHorasExtra(horas);
        registroSeleccionado.setBonoOperativo(bono);
        registroSeleccionado.setEstadoPago("Timbrado / Pagado");

        new Thread(() -> {
            try {
                NominaRepository.guardarOActualizar(registroSeleccionado);
                Platform.runLater(() -> {
                    tablaNomina.refresh();
                    cargarDetalle(registroSeleccionado);
                    actualizarKpis();

                    Alert ok = new Alert(Alert.AlertType.INFORMATION);
                    ok.setTitle("Nómina timbrada en Firestore");
                    ok.setHeaderText("Dispersión guardada · " + registroSeleccionado.getIdRecibo());
                    ok.setContentText("Se autorizó el depósito de " + registroSeleccionado.getNetoFormateado()
                            + " a " + registroSeleccionado.getEmpleadoNombre() + ".");
                    ok.showAndWait();
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    private void dispersarTodaLaNomina() {
        long pendientes = listaNomina.stream()
                .filter(r -> !"Timbrado / Pagado".equalsIgnoreCase(r.getEstadoPago()))
                .count();

        if (pendientes == 0) {
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Sin pendientes");
            info.setHeaderText("Todos los recibos ya están pagados");
            info.setContentText("No hay recibos pendientes en " + cmbPeriodo.getValue() + ".");
            info.showAndWait();
            return;
        }

        new Thread(() -> {
            try {
                NominaRepository.dispersarPendientes(listaNomina);
                Platform.runLater(() -> {
                    tablaNomina.refresh();
                    if (registroSeleccionado != null) cargarDetalle(registroSeleccionado);
                    actualizarKpis();

                    Alert ok = new Alert(Alert.AlertType.INFORMATION);
                    ok.setTitle("Dispersión masiva completada en Firestore");
                    ok.setHeaderText("Nómina quincenal liquidada");
                    ok.setContentText("Se timbraron y sincronizaron " + pendientes + " recibos pendientes en NOMINA_TURNOS.");
                    ok.showAndWait();
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    private void generarReciboPdf() {
        if (registroSeleccionado == null) return;
        NominaRegistro r = registroSeleccionado;

        try {
            File carpeta = new File("recibos_nomina");
            if (!carpeta.exists()) carpeta.mkdirs();

            File pdfFile = new File(carpeta, "Recibo_" + r.getIdRecibo() + "_" + r.getIdEmpleado() + ".pdf");

            Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(doc, new FileOutputStream(pdfFile));
            doc.open();

            Font fontTitulo = new Font(Font.HELVETICA, 18, Font.BOLD);
            Font fontSub = new Font(Font.HELVETICA, 11, Font.BOLD);
            Font fontNormal = new Font(Font.HELVETICA, 10, Font.NORMAL);

            Paragraph titulo = new Paragraph("AEROLÍNEAS 2TORRES S.A. DE C.V.", fontTitulo);
            titulo.setAlignment(Element.ALIGN_LEFT);
            doc.add(titulo);

            doc.add(new Paragraph("Comprobante Fiscal Digital de Nómina (CFDI 4.0)\n\n", fontSub));
            doc.add(new Paragraph("Folio de Recibo: " + r.getIdRecibo()
                    + "   |   Fecha de emisión: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), fontNormal));
            doc.add(new Paragraph("Periodo de Pago: " + cmbPeriodo.getValue(), fontNormal));
            doc.add(new Paragraph("Colaborador: " + r.getEmpleadoNombre() + " (" + r.getIdEmpleado() + ")", fontNormal));
            doc.add(new Paragraph("Puesto Operativo: " + r.getPuesto() + "\n\n", fontNormal));

            PdfPTable tabla = new PdfPTable(2);
            tabla.setWidthPercentage(100);
            agregarFilaPdf(tabla, "Concepto", "Importe", fontSub);
            agregarFilaPdf(tabla, "Sueldo Base Quincenal", r.getSalarioBaseFormateado(), fontNormal);
            agregarFilaPdf(tabla, "Horas Extra de Vuelo / Turno (" + r.getHorasExtra() + " hrs)", String.format("$%,.0f MXN", r.getMontoHorasExtra()), fontNormal);
            agregarFilaPdf(tabla, "Bono Operativo y Puntualidad", String.format("$%,.0f MXN", r.getBonoOperativo()), fontNormal);
            agregarFilaPdf(tabla, "Total Percepciones Brutas", r.getPercepcionesFormateado(), fontSub);
            agregarFilaPdf(tabla, "Retención ISR (14%)", String.format("-$%,.0f MXN", r.getDeduccionIsr()), fontNormal);
            agregarFilaPdf(tabla, "Cuota Obrera IMSS (3.5%)", String.format("-$%,.0f MXN", r.getDeduccionImss()), fontNormal);
            agregarFilaPdf(tabla, "NETO LÍQUIDO PAGADO", r.getNetoFormateado(), fontSub);

            doc.add(tabla);
            doc.add(new Paragraph("\nEstado del pago: " + r.getEstadoPago().toUpperCase(), fontSub));
            doc.close();

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(pdfFile);
            }

            Alert ok = new Alert(Alert.AlertType.INFORMATION);
            ok.setTitle("Recibo PDF generado");
            ok.setHeaderText("Comprobante exportado con éxito");
            ok.setContentText("Archivo guardado en:\n" + pdfFile.getAbsolutePath());
            ok.showAndWait();

        } catch (Exception ex) {
            Alert err = new Alert(Alert.AlertType.ERROR);
            err.setTitle("Error al generar PDF");
            err.setContentText(ex.getMessage());
            err.showAndWait();
        }
    }

    private void agregarFilaPdf(PdfPTable tabla, String col1, String col2, Font font) {
        PdfPCell c1 = new PdfPCell(new Phrase(col1, font));
        PdfPCell c2 = new PdfPCell(new Phrase(col2, font));
        c1.setPadding(8);
        c2.setPadding(8);
        c2.setHorizontalAlignment(Element.ALIGN_RIGHT);
        tabla.addCell(c1);
        tabla.addCell(c2);
    }

    private void actualizarKpis() {
        double totalNeto = listaFiltrada.stream().mapToDouble(NominaRegistro::getNetoPagar).sum();
        double totalPerc = listaFiltrada.stream().mapToDouble(NominaRegistro::getTotalPercepciones).sum();
        double totalDed = listaFiltrada.stream().mapToDouble(NominaRegistro::getTotalDeducciones).sum();
        long timbrados = listaFiltrada.stream().filter(r -> "Timbrado / Pagado".equalsIgnoreCase(r.getEstadoPago())).count();

        lblKpiNeto.setText(String.format("$%,.0f MXN", totalNeto));
        lblKpiPercepciones.setText(String.format("$%,.0f MXN", totalPerc));
        lblKpiDeducciones.setText(String.format("$%,.0f MXN", totalDed));
        lblKpiTimbrados.setText(timbrados + " / " + listaFiltrada.size());
    }
}