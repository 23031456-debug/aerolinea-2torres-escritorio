package com.aerolinea.dostorres.aerolineadostorres.service;

import com.aerolinea.dostorres.aerolineadostorres.model.Reservacion;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.*;

import java.util.*;
import java.util.concurrent.ExecutionException;

public class ReservacionRepository {

    private static final String COL_RESERVAS = "RESERVACIONES";
    private static final String COL_VUELOS = "VUELOS";
    private static final String COL_PAGOS = "PAGOS";

    public static List<Reservacion> obtenerTodas() throws ExecutionException, InterruptedException {
        Firestore db = FirebaseService.getFirestore();
        List<QueryDocumentSnapshot> docs = db.collection(COL_RESERVAS).get().get().getDocuments();
        List<Reservacion> lista = new ArrayList<>();

        for (QueryDocumentSnapshot doc : docs) {
            lista.add(mapearDocumento(doc));
        }
        return lista;
    }

    public static void crearReservacionConPago(Reservacion r) throws ExecutionException, InterruptedException {
        Firestore db = FirebaseService.getFirestore();
        DocumentReference docRef = db.collection(COL_RESERVAS).document();
        r.setIdReservacion(docRef.getId());

        Map<String, Object> data = construirMapaFirestore(r);
        data.put("fecha_reserva", Timestamp.now());
        data.put("correo_enviado", true);
        data.put("cancelacion", new HashMap<>());

        docRef.set(data).get();

        // Bloquear asientos en el documento del vuelo (VUELOS.asientos_ocupados)
        actualizarAsientosEnVuelo(r.getIdVuelo(), r.getVueloNumero(), new ArrayList<>(), parsearAsientos(r.getAsiento()));

        // Registrar también el pago en la colección PAGOS
        DocumentReference pagoRef = db.collection(COL_PAGOS).document();
        Map<String, Object> pagoData = new HashMap<>();
        pagoData.put("id_pago", pagoRef.getId());
        pagoData.put("id_reservacion", r.getIdReservacion());
        pagoData.put("id_usuario", r.getIdUsuario() != null ? r.getIdUsuario() : "USR-GUEST");
        pagoData.put("metodo", r.getMetodoPago());
        pagoData.put("ultimos_digitos", r.getMetodoPago().contains("4242") ? "4242" : "0000");
        pagoData.put("monto", r.getTotal());
        pagoData.put("moneda", "MXN");
        pagoData.put("estado", r.getEstadoPago());
        pagoData.put("fecha_pago", Timestamp.now());
        pagoData.put("penalizacion", 0);
        pagoData.put("reembolso", 0);
        pagoRef.set(pagoData).get();
    }

    public static void actualizarAsientos(Reservacion r, String asientosAnteriores, String asientosNuevos) throws ExecutionException, InterruptedException {
        Firestore db = FirebaseService.getFirestore();
        r.setAsiento(asientosNuevos);

        if (r.getIdReservacion() != null && !r.getIdReservacion().isBlank()) {
            db.collection(COL_RESERVAS).document(r.getIdReservacion())
                    .update("asiento", asientosNuevos, "zona_asiento", determinarZona(r.getTarifaTipo()))
                    .get();
        }

        actualizarAsientosEnVuelo(
                r.getIdVuelo(),
                r.getVueloNumero(),
                parsearAsientos(asientosAnteriores),
                parsearAsientos(asientosNuevos)
        );
    }

    public static void cancelarReservacion(Reservacion r) throws ExecutionException, InterruptedException {
        Firestore db = FirebaseService.getFirestore();
        r.setEstadoReserva("Cancelada");
        r.setEstadoPago("Reembolso");

        Map<String, Object> cancelMap = new HashMap<>();
        cancelMap.put("fecha_cancelacion", Timestamp.now());
        cancelMap.put("monto_reembolsado", r.getTotal());
        cancelMap.put("motivo", "Cancelación solicitada en sistema · Política Flex");

        if (r.getIdReservacion() != null && !r.getIdReservacion().isBlank()) {
            db.collection(COL_RESERVAS).document(r.getIdReservacion())
                    .update("estado", "Cancelada", "estado_pago", "Reembolso", "cancelacion", cancelMap)
                    .get();
        }

        // Liberar los asientos en el vuelo correspondiente
        actualizarAsientosEnVuelo(r.getIdVuelo(), r.getVueloNumero(), parsearAsientos(r.getAsiento()), new ArrayList<>());
    }

    private static void actualizarAsientosEnVuelo(String idVuelo, String numeroVuelo, List<String> liberar, List<String> ocupar) throws ExecutionException, InterruptedException {
        Firestore db = FirebaseService.getFirestore();
        DocumentReference vueloRef = null;

        if (idVuelo != null && !idVuelo.isBlank()) {
            vueloRef = db.collection(COL_VUELOS).document(idVuelo);
        } else if (numeroVuelo != null && !numeroVuelo.isBlank()) {
            List<QueryDocumentSnapshot> docs = db.collection(COL_VUELOS)
                    .whereEqualTo("numero_vuelo", numeroVuelo).limit(1).get().get().getDocuments();
            if (!docs.isEmpty()) {
                vueloRef = docs.get(0).getReference();
            }
        }

        if (vueloRef != null) {
            if (!liberar.isEmpty()) {
                vueloRef.update("asientos_ocupados", FieldValue.arrayRemove(liberar.toArray())).get();
            }
            if (!ocupar.isEmpty()) {
                vueloRef.update("asientos_ocupados", FieldValue.arrayUnion(ocupar.toArray())).get();
            }
        }
    }

    private static Map<String, Object> construirMapaFirestore(Reservacion r) {
        Map<String, Object> data = new HashMap<>();
        data.put("id_reservacion", r.getIdReservacion());
        data.put("codigo_reserva", r.getLocalizador());
        data.put("id_usuario", r.getIdUsuario() != null ? r.getIdUsuario() : "USR-GUEST");
        data.put("id_vuelo", r.getIdVuelo() != null ? r.getIdVuelo() : "");
        data.put("pasajero_nombre", r.getClienteNombre());
        data.put("cliente_correo", r.getClienteCorreo());
        data.put("vuelo_numero", r.getVueloNumero());
        data.put("ruta", r.getRuta());
        data.put("fecha_vuelo", r.getFechaVuelo());
        data.put("horario", r.getHorario());
        data.put("asiento", r.getAsiento());
        data.put("zona_asiento", determinarZona(r.getTarifaTipo()));
        data.put("tarifa_seleccionada", r.getTarifaTipo());
        data.put("total_pasajeros", r.getTotalPasajeros());
        data.put("detalle_pasajeros", r.getDetallePasajeros());
        data.put("tarifa_base", r.getTarifaBase());
        data.put("impuestos", r.getImpuestos());
        data.put("total_pagado", r.getTotal());
        data.put("metodo_pago", r.getMetodoPago());
        data.put("estado_pago", r.getEstadoPago());
        data.put("estado", r.getEstadoReserva());
        data.put("numero_ticket", r.getNumeroTicket());
        return data;
    }

    private static Reservacion mapearDocumento(DocumentSnapshot doc) {
        Reservacion r = new Reservacion();
        r.setIdReservacion(doc.getString("id_reservacion") != null ? doc.getString("id_reservacion") : doc.getId());
        r.setIdUsuario(doc.getString("id_usuario"));
        r.setIdVuelo(doc.getString("id_vuelo"));
        r.setLocalizador(doc.getString("codigo_reserva") != null ? doc.getString("codigo_reserva") : "XXXXXX");
        r.setClienteNombre(doc.getString("pasajero_nombre") != null ? doc.getString("pasajero_nombre") : "Pasajero");
        r.setClienteCorreo(doc.getString("cliente_correo") != null ? doc.getString("cliente_correo") : "sin-correo@2torres.mx");
        r.setVueloNumero(doc.getString("vuelo_numero") != null ? doc.getString("vuelo_numero") : "AE 000");
        r.setRuta(doc.getString("ruta") != null ? doc.getString("ruta") : "MEX → CUN");
        r.setFechaVuelo(doc.getString("fecha_vuelo") != null ? doc.getString("fecha_vuelo") : "2026-11-29");
        r.setHorario(doc.getString("horario") != null ? doc.getString("horario") : "10:00 → 12:00");
        r.setAsiento(doc.getString("asiento") != null ? doc.getString("asiento") : "1A");

        Long pax = doc.getLong("total_pasajeros");
        r.setTotalPasajeros(pax != null ? pax.intValue() : 1);
        r.setDetallePasajeros(doc.getString("detalle_pasajeros") != null ? doc.getString("detalle_pasajeros") : r.getTotalPasajeros() + " Pasajero(s)");
        r.setTarifaTipo(doc.getString("tarifa_seleccionada") != null ? doc.getString("tarifa_seleccionada") : "Económica");

        Double base = doc.getDouble("tarifa_base");
        Double imp = doc.getDouble("impuestos");
        Double total = doc.getDouble("total_pagado");
        if (base != null && imp != null) {
            r.setTarifaBase(base);
            r.setImpuestos(imp);
        } else if (total != null) {
            r.setImpuestos(700.0);
            r.setTarifaBase(Math.max(500.0, total - 700.0));
        } else {
            r.setTarifaBase(1800.0);
            r.setImpuestos(700.0);
        }

        r.setMetodoPago(doc.getString("metodo_pago") != null ? doc.getString("metodo_pago") : "Tarjeta ···· 4242");
        r.setEstadoPago(doc.getString("estado_pago") != null ? doc.getString("estado_pago") : "Pagado");
        r.setEstadoReserva(doc.getString("estado") != null ? doc.getString("estado") : "Confirmada");
        r.setNumeroTicket(doc.getString("numero_ticket") != null ? doc.getString("numero_ticket") : "240-0000184999");
        return r;
    }

    private static List<String> parsearAsientos(String asientosStr) {
        List<String> lista = new ArrayList<>();
        if (asientosStr == null || asientosStr.isBlank()) return lista;
        for (String s : asientosStr.split(",")) {
            if (!s.isBlank()) lista.add(s.trim());
        }
        return lista;
    }

    private static String determinarZona(String tarifa) {
        if (tarifa == null) return "Económica";
        return switch (tarifa) {
            case "Primera" -> "Primera";
            case "Ejecutiva" -> "Ejecutiva";
            case "Económica Premium" -> "Económica Premium";
            default -> "Económica";
        };
    }
}