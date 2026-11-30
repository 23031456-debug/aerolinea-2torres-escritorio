package com.aerolinea.dostorres.aerolineadostorres.service;

import com.aerolinea.dostorres.aerolineadostorres.model.EquipajeRegistro;
import com.aerolinea.dostorres.aerolineadostorres.model.Reservacion;
import com.aerolinea.dostorres.aerolineadostorres.model.Vuelo;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.*;

import java.util.*;
import java.util.concurrent.ExecutionException;

public class EquipajeRepository {

    private static final String COL_EQUIPAJE = "EQUIPAJE";
    private static final String COL_PASES = "PASES_ABORDAR";

    public static List<EquipajeRegistro> obtenerRegistrosMostrador() throws ExecutionException, InterruptedException {
        Firestore db = FirebaseService.getFirestore();

        List<Reservacion> reservas = ReservacionRepository.obtenerTodas();
        List<Vuelo> vuelos = VueloRepository.obtenerTodos();
        Map<String, String> puertasPorVuelo = new HashMap<>();
        for (Vuelo v : vuelos) {
            puertasPorVuelo.put(v.getNumeroVuelo(), v.getPuerta() != null ? v.getPuerta() : "Puerta 12");
        }

        List<QueryDocumentSnapshot> docsEquipaje = db.collection(COL_EQUIPAJE).get().get().getDocuments();
        Map<String, QueryDocumentSnapshot> equipajePorReserva = new HashMap<>();
        for (QueryDocumentSnapshot doc : docsEquipaje) {
            String idRes = doc.getString("id_reservacion");
            if (idRes != null) {
                equipajePorReserva.put(idRes, doc);
            }
        }

        List<EquipajeRegistro> lista = new ArrayList<>();
        for (Reservacion r : reservas) {
            if (!"Confirmada".equalsIgnoreCase(r.getEstadoReserva())) continue;

            EquipajeRegistro reg = new EquipajeRegistro();
            reg.setIdReservacion(r.getIdReservacion());
            reg.setLocalizador(r.getLocalizador());
            reg.setPasajero(r.getClienteNombre());
            reg.setVueloNumero(r.getVueloNumero());
            reg.setRuta(r.getRuta());
            reg.setAsiento(r.getAsiento());
            reg.setPuerta(puertasPorVuelo.getOrDefault(r.getVueloNumero(), "Puerta 12"));

            QueryDocumentSnapshot eqDoc = equipajePorReserva.get(r.getIdReservacion());
            if (eqDoc != null) {
                reg.setIdEquipaje(eqDoc.getId());
                reg.setEstadoCheckIn("Check-in listo");
                reg.setCodigoEtiqueta(eqDoc.getString("codigo_etiqueta") != null ? eqDoc.getString("codigo_etiqueta") : "BAG-00000");

                Long piezas = eqDoc.getLong("piezas");
                reg.setPiezas(piezas != null ? piezas.intValue() : 1);

                Double peso = eqDoc.getDouble("peso_kg");
                reg.setPesoKg(peso != null ? peso : 0.0);

                Double cargoExc = eqDoc.getDouble("cargo_excedente");
                Double cargoAdi = eqDoc.getDouble("cargo_adicional");
                reg.setCargoExtra((cargoExc != null ? cargoExc : 0.0) + (cargoAdi != null ? cargoAdi : 0.0));

                reg.setEstadoRastreo(eqDoc.getString("estado_rastreo") != null ? eqDoc.getString("estado_rastreo") : "Documentada en mostrador");
            } else {
                reg.setEstadoCheckIn("Pendiente");
                reg.setCodigoEtiqueta("Sin maleta");
                reg.setPiezas(0);
                reg.setPesoKg(0.0);
                reg.setCargoExtra(0.0);
                reg.setEstadoRastreo("Pendiente");
            }

            lista.add(reg);
        }
        return lista;
    }

    public static void guardarCheckInYEquipaje(EquipajeRegistro r) throws ExecutionException, InterruptedException {
        Firestore db = FirebaseService.getFirestore();

        DocumentReference eqRef = (r.getIdEquipaje() != null && !r.getIdEquipaje().isBlank())
                ? db.collection(COL_EQUIPAJE).document(r.getIdEquipaje())
                : db.collection(COL_EQUIPAJE).document();

        r.setIdEquipaje(eqRef.getId());

        double franquiciaTotal = r.getPiezas() * 23.0;
        double pesoExcedente = Math.max(0.0, r.getPesoKg() - franquiciaTotal);
        double cargoAdicional = r.getPiezas() > 1 ? (r.getPiezas() - 1) * 1100.0 : 0.0;
        double cargoExcedente = Math.max(0.0, r.getCargoExtra() - cargoAdicional);

        Map<String, Object> eqData = new HashMap<>();
        eqData.put("id_equipaje", r.getIdEquipaje());
        eqData.put("id_reservacion", r.getIdReservacion() != null ? r.getIdReservacion() : r.getLocalizador());
        eqData.put("tipo", r.getPiezas() == 0 ? "Equipaje de mano" : "Documentado en bodega");
        eqData.put("piezas", r.getPiezas());
        eqData.put("peso_kg", r.getPesoKg());
        eqData.put("peso_excedente", pesoExcedente);
        eqData.put("cargo_excedente", cargoExcedente);
        eqData.put("cargo_adicional", cargoAdicional);
        eqData.put("codigo_etiqueta", r.getCodigoEtiqueta());
        eqData.put("estado_rastreo", r.getEstadoRastreo());

        eqRef.set(eqData, SetOptions.merge()).get();

        // Emitir o actualizar el pase de abordar en PASES_ABORDAR
        String docPaseId = "PASE-" + (r.getIdReservacion() != null ? r.getIdReservacion() : r.getLocalizador());
        Map<String, Object> paseData = new HashMap<>();
        paseData.put("id_pase", docPaseId);
        paseData.put("id_reservacion", r.getIdReservacion() != null ? r.getIdReservacion() : r.getLocalizador());
        paseData.put("grupo_abordaje", determinarGrupoAbordaje(r.getAsiento()));
        paseData.put("codigo_qr", "2TORRES-" + r.getLocalizador() + "-" + r.getVueloNumero().replace(" ", ""));
        paseData.put("estado_checkin", "Check-in listo");
        paseData.put("fecha_emision", Timestamp.now());

        db.collection(COL_PASES).document(docPaseId).set(paseData, SetOptions.merge()).get();
    }

    public static void actualizarEstadoRastreo(EquipajeRegistro r) throws ExecutionException, InterruptedException {
        if (r.getIdEquipaje() == null || r.getIdEquipaje().isBlank()) return;
        Firestore db = FirebaseService.getFirestore();
        db.collection(COL_EQUIPAJE).document(r.getIdEquipaje())
                .update("estado_rastreo", r.getEstadoRastreo())
                .get();
    }

    private static String determinarGrupoAbordaje(String asiento) {
        if (asiento == null || asiento.isBlank()) return "Grupo C";
        if (asiento.startsWith("1") || asiento.startsWith("2")) return "Grupo 1 · Premier";
        if (asiento.startsWith("3") || asiento.startsWith("4")) return "Grupo 2 · Prioritario";
        return "Grupo 3 · General";
    }
}