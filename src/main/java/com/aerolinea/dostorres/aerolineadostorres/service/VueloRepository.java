package com.aerolinea.dostorres.aerolineadostorres.service;

import com.aerolinea.dostorres.aerolineadostorres.model.Vuelo;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.*;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ExecutionException;

public class VueloRepository {

    private static final String COLECCION = "VUELOS";
    private static final ZoneId ZONA_MEX = ZoneId.of("America/Mexico_City");
    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter FMT_HORA = DateTimeFormatter.ofPattern("HH:mm");

    public static List<Vuelo> obtenerTodos() throws ExecutionException, InterruptedException {
        Firestore db = FirebaseService.getFirestore();
        List<QueryDocumentSnapshot> docs = db.collection(COLECCION).get().get().getDocuments();
        List<Vuelo> lista = new ArrayList<>();

        for (QueryDocumentSnapshot doc : docs) {
            Vuelo v = mapearDocumentoAVuelo(doc);
            if (v != null) {
                lista.add(v);
            }
        }
        return lista;
    }

    public static void guardarOActualizar(Vuelo v) throws ExecutionException, InterruptedException {
        Firestore db = FirebaseService.getFirestore();
        DocumentReference docRef = (v.getIdVuelo() != null && !v.getIdVuelo().isBlank())
                ? db.collection(COLECCION).document(v.getIdVuelo())
                : db.collection(COLECCION).document();

        v.setIdVuelo(docRef.getId());

        Map<String, Object> data = new HashMap<>();
        data.put("id_vuelo", v.getIdVuelo());
        data.put("numero_vuelo", v.getNumeroVuelo());
        data.put("id_aeronave", v.getAeronave() != null ? v.getAeronave() : "");

        Map<String, Object> origenMap = new HashMap<>();
        origenMap.put("codigo", v.getOrigenCodigo());
        origenMap.put("aeropuerto", v.getOrigenAeropuerto() != null ? v.getOrigenAeropuerto() : "Aeropuerto " + v.getOrigenCiudad());
        origenMap.put("ciudad", v.getOrigenCiudad());
        origenMap.put("pais", v.getOrigenPais() != null ? v.getOrigenPais() : "México");
        data.put("origen", origenMap);

        Map<String, Object> destinoMap = new HashMap<>();
        destinoMap.put("codigo", v.getDestinoCodigo());
        destinoMap.put("aeropuerto", v.getDestinoAeropuerto() != null ? v.getDestinoAeropuerto() : "Aeropuerto " + v.getDestinoCiudad());
        destinoMap.put("ciudad", v.getDestinoCiudad());
        destinoMap.put("pais", v.getDestinoPais() != null ? v.getDestinoPais() : "México");
        data.put("destino", destinoMap);

        Timestamp tsSalida = construirTimestamp(v.getFecha(), v.getHoraSalida());
        Timestamp tsLlegada = construirTimestamp(v.getFecha(), v.getHoraLlegada());
        data.put("fecha_salida", tsSalida);
        data.put("fecha_llegada", tsLlegada);

        int duracion = (int) Duration.between(
                tsSalida.toDate().toInstant(),
                tsLlegada.toDate().toInstant()
        ).toMinutes();
        if (duracion <= 0) duracion = 90;

        data.put("duracion_min", duracion);
        data.put("distancia_km", v.getDistanciaKm() > 0 ? v.getDistanciaKm() : 650.0);
        data.put("puerta", v.getPuerta() != null ? v.getPuerta() : "Puerta 12");
        data.put("hora_abordaje", v.getHoraAbordaje() != null ? v.getHoraAbordaje() : calcularAbordaje(v.getHoraSalida()));
        data.put("cierre_puerta", v.getCierrePuerta() != null ? v.getCierrePuerta() : calcularCierre(v.getHoraSalida()));
        data.put("estado", v.getEstado());

        Map<String, Object> tarifas = (v.getTarifas() != null && !v.getTarifas().isEmpty())
                ? v.getTarifas()
                : Map.of("basica", 1450.0, "clasica", 2150.0, "premier", 3400.0);
        data.put("tarifas", tarifas);

        data.put("tripulacion_ids", v.getTripulacionIds() != null ? v.getTripulacionIds() : new ArrayList<>());
        data.put("asientos_ocupados", v.getAsientosOcupados() != null ? v.getAsientosOcupados() : new ArrayList<>());

        docRef.set(data, SetOptions.merge()).get();
    }

    public static void eliminar(String idVuelo) throws ExecutionException, InterruptedException {
        if (idVuelo == null || idVuelo.isBlank()) return;
        Firestore db = FirebaseService.getFirestore();
        db.collection(COLECCION).document(idVuelo).delete().get();
    }

    @SuppressWarnings("unchecked")
    private static Vuelo mapearDocumentoAVuelo(DocumentSnapshot doc) {
        Vuelo v = new Vuelo();
        v.setIdVuelo(doc.getId());
        v.setNumeroVuelo(doc.getString("numero_vuelo") != null ? doc.getString("numero_vuelo") : "AE 000");

        String idAero = doc.getString("id_aeronave");
        v.setAeronave(idAero != null && !idAero.isBlank() ? idAero : null);

        Map<String, Object> origen = (Map<String, Object>) doc.get("origen");
        if (origen != null) {
            v.setOrigenCodigo(String.valueOf(origen.getOrDefault("codigo", "MEX")));
            v.setOrigenAeropuerto(String.valueOf(origen.getOrDefault("aeropuerto", "")));
            v.setOrigenCiudad(String.valueOf(origen.getOrDefault("ciudad", "Ciudad de México")));
            v.setOrigenPais(String.valueOf(origen.getOrDefault("pais", "México")));
        }

        Map<String, Object> destino = (Map<String, Object>) doc.get("destino");
        if (destino != null) {
            v.setDestinoCodigo(String.valueOf(destino.getOrDefault("codigo", "CUN")));
            v.setDestinoAeropuerto(String.valueOf(destino.getOrDefault("aeropuerto", "")));
            v.setDestinoCiudad(String.valueOf(destino.getOrDefault("ciudad", "Cancún")));
            v.setDestinoPais(String.valueOf(destino.getOrDefault("pais", "México")));
        }

        Timestamp tsSalida = doc.getTimestamp("fecha_salida");
        if (tsSalida != null) {
            ZonedDateTime zdtSalida = tsSalida.toDate().toInstant().atZone(ZONA_MEX);
            v.setFecha(zdtSalida.format(FMT_FECHA));
            v.setHoraSalida(zdtSalida.format(FMT_HORA));
        } else {
            v.setFecha(LocalDate.now().toString());
            v.setHoraSalida("10:00");
        }

        Timestamp tsLlegada = doc.getTimestamp("fecha_llegada");
        if (tsLlegada != null) {
            ZonedDateTime zdtLlegada = tsLlegada.toDate().toInstant().atZone(ZONA_MEX);
            v.setHoraLlegada(zdtLlegada.format(FMT_HORA));
        } else {
            v.setHoraLlegada("12:00");
        }

        Long dur = doc.getLong("duracion_min");
        v.setDuracionMin(dur != null ? dur.intValue() : 90);

        Double dist = doc.getDouble("distancia_km");
        v.setDistanciaKm(dist != null ? dist : 650.0);

        String puerta = doc.getString("puerta");
        v.setPuerta(puerta != null ? puerta : "Puerta 12");
        v.setHoraAbordaje(doc.getString("hora_abordaje"));
        v.setCierrePuerta(doc.getString("cierre_puerta"));

        String estado = doc.getString("estado");
        v.setEstado(estado != null && !estado.isBlank() ? estado : "Programado");

        List<String> tripIds = (List<String>) doc.get("tripulacion_ids");
        v.setTripulacionIds(tripIds != null ? tripIds : new ArrayList<>());
        if (!v.getTripulacionIds().isEmpty()) {
            v.setTripulacion(String.join(", ", v.getTripulacionIds()));
        }

        List<String> asientos = (List<String>) doc.get("asientos_ocupados");
        v.setAsientosOcupados(asientos != null ? asientos : new ArrayList<>());

        Map<String, Object> tarifas = (Map<String, Object>) doc.get("tarifas");
        if (tarifas != null) v.setTarifas(tarifas);

        v.setSubtextoOperativo(construirSubtexto(v));
        return v;
    }

    private static String construirSubtexto(Vuelo v) {
        return switch (v.getEstado()) {
            case "Cancelado" -> "Horario cancelado · Aeronave y tripulación liberadas";
            case "Retrasado" -> "Demora operativa reportada · " + v.getPuerta();
            case "Salido" -> "Vuelo en ruta · Abordaje cerrado (" + v.getPasajerosReservados() + " pax)";
            case "Llegado" -> "Vuelo completado en destino · " + v.getPasajerosReservados() + " pax";
            default -> "Salida y llegada previstas · " + v.getPuerta() + " · " + v.getPasajerosReservados() + " asientos ocupados";
        };
    }

    private static Timestamp construirTimestamp(String fechaIso, String horaHm) {
        LocalDate fecha = LocalDate.parse(fechaIso);
        LocalTime hora = LocalTime.parse(horaHm);
        ZonedDateTime zdt = ZonedDateTime.of(fecha, hora, ZONA_MEX);
        return Timestamp.of(Date.from(zdt.toInstant()));
    }

    private static String calcularAbordaje(String horaSalida) {
        try {
            return LocalTime.parse(horaSalida).minusMinutes(40).format(FMT_HORA);
        } catch (Exception e) {
            return horaSalida;
        }
    }

    private static String calcularCierre(String horaSalida) {
        try {
            return LocalTime.parse(horaSalida).minusMinutes(15).format(FMT_HORA);
        } catch (Exception e) {
            return horaSalida;
        }
    }
}