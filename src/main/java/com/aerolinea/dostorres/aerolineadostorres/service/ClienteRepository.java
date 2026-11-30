package com.aerolinea.dostorres.aerolineadostorres.service;

import com.aerolinea.dostorres.aerolineadostorres.model.Cliente;
import com.aerolinea.dostorres.aerolineadostorres.model.Reservacion;
import com.google.cloud.firestore.*;

import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

public class ClienteRepository {

    private static final String COLECCION = "USUARIOS";

    public static List<Cliente> obtenerTodos() throws ExecutionException, InterruptedException {
        Firestore db = FirebaseService.getFirestore();
        List<QueryDocumentSnapshot> docs = db.collection(COLECCION)
                .whereEqualTo("rol", "CLIENTE")
                .get().get().getDocuments();

        List<Reservacion> todasReservas = ReservacionRepository.obtenerTodas();

        List<Cliente> lista = new ArrayList<>();
        int idx = 1;
        for (QueryDocumentSnapshot doc : docs) {
            Cliente c = mapearDocumento(doc, idx++);
            List<Reservacion> delCliente = todasReservas.stream()
                    .filter(r -> (r.getIdUsuario() != null && r.getIdUsuario().equals(c.getDocId()))
                            || (r.getClienteCorreo() != null && r.getClienteCorreo().equalsIgnoreCase(c.getCorreo())))
                    .toList();

            if (!delCliente.isEmpty()) {
                String resumen = delCliente.stream()
                        .map(r -> r.getLocalizador() + " · " + r.getRuta() + " (" + r.getEstadoReserva() + ")")
                        .collect(Collectors.joining("  |  "));
                c.setReservasResumen(resumen);
            } else {
                c.setReservasResumen("Sin reservaciones registradas aún");
            }
            lista.add(c);
        }

        lista.sort(Comparator.comparing(Cliente::getNombre));
        return lista;
    }

    public static void guardarOActualizar(Cliente c) throws ExecutionException, InterruptedException {
        Firestore db = FirebaseService.getFirestore();
        String docKey = (c.getDocId() != null && !c.getDocId().isBlank())
                ? c.getDocId()
                : (c.getId() != null && !c.getId().isBlank() ? c.getId() : db.collection(COLECCION).document().getId());

        c.setDocId(docKey);
        if (c.getId() == null || c.getId().isBlank()) {
            c.setId(docKey);
        }

        Map<String, Object> clienteMap = new HashMap<>();
        clienteMap.put("pasaporte", c.getPasaporte());
        clienteMap.put("pais_emisor", c.getPaisEmisor());
        clienteMap.put("vigencia_pasaporte", c.getVigenciaPasaporte());
        clienteMap.put("preferencia_asiento", c.getPreferenciaAsiento());
        clienteMap.put("preferencia_alimento", c.getPreferenciaAlimento());
        clienteMap.put("nivel_aera_club", c.getNivelAeraClub());
        clienteMap.put("numero_socio", c.getNumeroSocio());
        clienteMap.put("puntos_acumulados", c.getPuntos());

        Map<String, Object> data = new HashMap<>();
        data.put("uid", docKey);
        data.put("nombre_completo", c.getNombre());
        data.put("correo", c.getCorreo());
        data.put("telefono", c.getTelefono());
        data.put("rol", "CLIENTE");
        data.put("activo", true);
        data.put("datos_cliente", clienteMap);

        DocumentSnapshot existente = db.collection(COLECCION).document(docKey).get().get();
        if (!existente.exists()) {
            String userBase = c.getCorreo() != null && c.getCorreo().contains("@")
                    ? c.getCorreo().split("@")[0]
                    : docKey.toLowerCase();
            data.put("username", userBase);
            data.put("password", "cliente123");
            data.put("datos_empleado", new HashMap<>());
        }

        db.collection(COLECCION).document(docKey).set(data, SetOptions.merge()).get();
    }

    @SuppressWarnings("unchecked")
    private static Cliente mapearDocumento(DocumentSnapshot doc, int consecutivo) {
        Map<String, Object> cMap = (Map<String, Object>) doc.get("datos_cliente");
        if (cMap == null) cMap = new HashMap<>();

        String docId = doc.getId();
        String idVisual = doc.getString("uid") != null ? doc.getString("uid") : String.format("CL-%03d", consecutivo);
        if (idVisual.length() > 10) {
            idVisual = String.format("CL-%03d", consecutivo);
        }

        String nombre = doc.getString("nombre_completo") != null ? doc.getString("nombre_completo") : "Cliente";
        String correo = doc.getString("correo") != null ? doc.getString("correo") : "";
        String telefono = doc.getString("telefono") != null ? doc.getString("telefono") : "+52 55 0000 0000";

        String pasaporte = cMap.get("pasaporte") != null ? String.valueOf(cMap.get("pasaporte")) : "";
        String pais = cMap.get("pais_emisor") != null ? String.valueOf(cMap.get("pais_emisor")) : "México";
        String vigencia = cMap.get("vigencia_pasaporte") != null ? String.valueOf(cMap.get("vigencia_pasaporte")) : "15 nov 2031";
        String prefAsiento = cMap.get("preferencia_asiento") != null ? String.valueOf(cMap.get("preferencia_asiento")) : "Ventanilla";
        String prefAlimento = cMap.get("preferencia_alimento") != null ? String.valueOf(cMap.get("preferencia_alimento")) : "Estándar";

        String nivel = cMap.get("nivel_aera_club") != null ? String.valueOf(cMap.get("nivel_aera_club")) : "Esencial";
        String socio = cMap.get("numero_socio") != null
                ? String.valueOf(cMap.get("numero_socio"))
                : ("Sin inscripción".equalsIgnoreCase(nivel) ? "No inscrita" : String.format("AC-%06d", 1200 + consecutivo));

        int puntos = 500;
        if (cMap.get("puntos_acumulados") instanceof Number num) {
            puntos = num.intValue();
        }

        Cliente c = new Cliente(idVisual, nombre, correo, telefono, pasaporte, pais, vigencia,
                prefAsiento, prefAlimento, nivel, socio, puntos, "");
        c.setDocId(docId);
        return c;
    }
}