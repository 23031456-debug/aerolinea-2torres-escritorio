package com.aerolinea.dostorres.aerolineadostorres.service;

import com.aerolinea.dostorres.aerolineadostorres.model.NominaRegistro;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.*;

import java.util.*;
import java.util.concurrent.ExecutionException;

public class NominaRepository {

    private static final String COLECCION = "NOMINA_TURNOS";

    public static List<NominaRegistro> obtenerPorPeriodo(String periodo) throws ExecutionException, InterruptedException {
        Firestore db = FirebaseService.getFirestore();

        if (db.collection(COLECCION).limit(1).get().get().isEmpty()) {
            sembrarNominaInicial();
        }

        List<QueryDocumentSnapshot> docs = db.collection(COLECCION)
                .whereEqualTo("periodo", periodo)
                .get().get().getDocuments();

        if (docs.isEmpty()) {
            sembrarPeriodo(periodo);
            docs = db.collection(COLECCION)
                    .whereEqualTo("periodo", periodo)
                    .get().get().getDocuments();
        }

        List<NominaRegistro> lista = new ArrayList<>();
        for (QueryDocumentSnapshot doc : docs) {
            lista.add(mapearDocumento(doc));
        }
        lista.sort(Comparator.comparing(NominaRegistro::getIdRecibo));
        return lista;
    }

    public static void guardarOActualizar(NominaRegistro r) throws ExecutionException, InterruptedException {
        Firestore db = FirebaseService.getFirestore();
        String docKey = (r.getDocId() != null && !r.getDocId().isBlank())
                ? r.getDocId()
                : r.getIdRecibo() + "_" + r.getIdEmpleado();

        r.setDocId(docKey);

        Map<String, Object> data = new HashMap<>();
        data.put("id_nomina", r.getIdRecibo());
        data.put("id_usuario", r.getIdEmpleado());
        data.put("empleado_nombre", r.getEmpleadoNombre());
        data.put("puesto", r.getPuesto());
        data.put("periodo", r.getPeriodo());
        data.put("salario_base", r.getSalarioBase());
        data.put("horas_trabajadas", 80 + r.getHorasExtra());
        data.put("horas_extra", r.getHorasExtra());
        data.put("tarifa_hora_extra", r.getTarifaHoraExtra());
        data.put("bonos", r.getBonoOperativo());
        data.put("deducciones", r.getTotalDeducciones());
        data.put("total_pagar", r.getNetoPagar());
        data.put("estado_pago", r.getEstadoPago());
        data.put("fecha_registro", Timestamp.now());

        db.collection(COLECCION).document(docKey).set(data, SetOptions.merge()).get();
    }

    public static void dispersarPendientes(List<NominaRegistro> registros) throws ExecutionException, InterruptedException {
        Firestore db = FirebaseService.getFirestore();
        WriteBatch batch = db.batch();
        boolean hayCambios = false;

        for (NominaRegistro r : registros) {
            if (!"Timbrado / Pagado".equalsIgnoreCase(r.getEstadoPago())) {
                r.setEstadoPago("Timbrado / Pagado");
                String docKey = (r.getDocId() != null && !r.getDocId().isBlank())
                        ? r.getDocId()
                        : r.getIdRecibo() + "_" + r.getIdEmpleado();
                r.setDocId(docKey);

                DocumentReference ref = db.collection(COLECCION).document(docKey);
                batch.update(ref,
                        "estado_pago", "Timbrado / Pagado",
                        "horas_extra", r.getHorasExtra(),
                        "bonos", r.getBonoOperativo(),
                        "deducciones", r.getTotalDeducciones(),
                        "total_pagar", r.getNetoPagar(),
                        "fecha_registro", Timestamp.now());
                hayCambios = true;
            }
        }

        if (hayCambios) {
            batch.commit().get();
        }
    }

    private static void sembrarNominaInicial() throws ExecutionException, InterruptedException {
        sembrarPeriodo("Quincena 22 · 16–30 Nov 2026");
    }

    private static void sembrarPeriodo(String periodo) throws ExecutionException, InterruptedException {
        String prefijo = periodo.contains("21") ? "NOM-210" : (periodo.contains("20") ? "NOM-200" : "NOM-220");
        List<NominaRegistro> plantilla = List.of(
                new NominaRegistro(prefijo + "1", "EMP-101", "Cap. Alejandro Ríos", "Comandante A320",
                        periodo, 38500, 6, 650, 2500, "Timbrado / Pagado"),
                new NominaRegistro(prefijo + "2", "EMP-102", "P.O. Mariana Vega", "Primer Oficial A320",
                        periodo, 26000, 4, 480, 1500, "Timbrado / Pagado"),
                new NominaRegistro(prefijo + "3", "EMP-103", "Camila Hernández", "Jefa de Cabina",
                        periodo, 14500, 5, 260, 1000, "Pendiente"),
                new NominaRegistro(prefijo + "4", "EMP-104", "Diego Navarro", "Sobrecargo Ejecutivo",
                        periodo, 12800, 2, 220, 800, "Pendiente"),
                new NominaRegistro(prefijo + "5", "USR-02", "Fernanda Soto", "Supervisora Check-in",
                        periodo, 11200, 3, 190, 900, "Pendiente"),
                new NominaRegistro(prefijo + "6", "EMP-106", "Ing. Carlos Méndez", "Técnico Aeronáutico",
                        periodo, 19400, 4, 340, 1200, "Timbrado / Pagado")
        );

        for (NominaRegistro r : plantilla) {
            guardarOActualizar(r);
        }
    }

    private static NominaRegistro mapearDocumento(DocumentSnapshot doc) {
        NominaRegistro r = new NominaRegistro();
        r.setDocId(doc.getId());
        r.setIdRecibo(doc.getString("id_nomina") != null ? doc.getString("id_nomina") : doc.getId());
        r.setIdEmpleado(doc.getString("id_usuario") != null ? doc.getString("id_usuario") : "EMP-000");
        r.setEmpleadoNombre(doc.getString("empleado_nombre") != null ? doc.getString("empleado_nombre") : "Colaborador");
        r.setPuesto(doc.getString("puesto") != null ? doc.getString("puesto") : "Operaciones Base MEX");
        r.setPeriodo(doc.getString("periodo") != null ? doc.getString("periodo") : "Quincena 22 · 16–30 Nov 2026");

        Double base = doc.getDouble("salario_base");
        r.setSalarioBase(base != null ? base : 12000.0);

        Long hExtra = doc.getLong("horas_extra");
        r.setHorasExtra(hExtra != null ? hExtra.intValue() : 0);

        Double tarifa = doc.getDouble("tarifa_hora_extra");
        r.setTarifaHoraExtra(tarifa != null ? tarifa : 250.0);

        Double bonos = doc.getDouble("bonos");
        r.setBonoOperativo(bonos != null ? bonos : 0.0);

        r.setEstadoPago(doc.getString("estado_pago") != null ? doc.getString("estado_pago") : "Pendiente");
        return r;
    }
}