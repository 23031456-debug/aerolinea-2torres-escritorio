package com.aerolinea.dostorres.aerolineadostorres.service;

import com.aerolinea.dostorres.aerolineadostorres.model.Empleado;
import com.google.cloud.firestore.*;

import java.util.*;
import java.util.concurrent.ExecutionException;

public class EmpleadoRepository {

    private static final String COLECCION = "USUARIOS";

    public static List<Empleado> obtenerTodos() throws ExecutionException, InterruptedException {
        Firestore db = FirebaseService.getFirestore();
        List<QueryDocumentSnapshot> docs = db.collection(COLECCION).get().get().getDocuments();

        List<Empleado> lista = new ArrayList<>();
        for (QueryDocumentSnapshot doc : docs) {
            String rol = doc.getString("rol");
            if ("EMPLEADO".equalsIgnoreCase(rol) || "ADMIN".equalsIgnoreCase(rol)) {
                if (doc.get("datos_empleado") instanceof Map<?, ?> empMap && empMap.containsKey("puesto")) {
                    lista.add(mapearDocumento(doc));
                }
            }
        }

        if (lista.isEmpty()) {
            sembrarPersonalInicial();
            return obtenerTodos();
        }

        lista.sort(Comparator.comparing(Empleado::getIdEmpleado));
        return lista;
    }

    public static void guardarOActualizar(Empleado e) throws ExecutionException, InterruptedException {
        Firestore db = FirebaseService.getFirestore();
        String docKey = (e.getIdEmpleado() != null && !e.getIdEmpleado().isBlank())
                ? e.getIdEmpleado()
                : "EMP-" + (101 + new Random().nextInt(899));
        e.setIdEmpleado(docKey);

        Map<String, Object> empMap = new HashMap<>();
        empMap.put("departamento", e.getDepartamento());
        empMap.put("puesto", e.getPuesto());
        empMap.put("base_operativa", e.getBaseOperativa());
        empMap.put("licencia_numero", e.getLicenciaNumero());
        empMap.put("licencia_vigencia", e.getLicenciaVigencia());
        empMap.put("estado_operativo", e.getEstadoOperativo());
        empMap.put("salario_base_quincenal", e.getSalarioBaseQuincenal());

        Map<String, Object> data = new HashMap<>();
        data.put("uid", docKey);
        data.put("nombre_completo", e.getNombre());
        data.put("correo", e.getCorreo());
        data.put("telefono", e.getTelefono());
        data.put("rol", "EMPLEADO");
        data.put("activo", !"Baja".equalsIgnoreCase(e.getEstadoOperativo()));
        data.put("datos_empleado", empMap);

        // Solo asigna username/password por defecto si el documento aún no existe
        DocumentSnapshot actual = db.collection(COLECCION).document(docKey).get().get();
        if (!actual.exists()) {
            String userBase = e.getCorreo() != null && e.getCorreo().contains("@")
                    ? e.getCorreo().split("@")[0]
                    : docKey.toLowerCase();
            data.put("username", userBase);
            data.put("password", "emp123");
            data.put("datos_cliente", new HashMap<>());
        }

        db.collection(COLECCION).document(docKey).set(data, SetOptions.merge()).get();
    }

    public static void sembrarPersonalInicial() throws ExecutionException, InterruptedException {
        List<Empleado> plantilla = List.of(
                new Empleado("EMP-101", "Cap. Alejandro Ríos", "alejandro.rios@2torres.mx", "+52 55 4102 8810",
                        "Tripulación de Vuelo", "Comandante A320", "MEX",
                        "TLA-89412", "15 oct 2028", "En vuelo", 38500),
                new Empleado("EMP-102", "P.O. Mariana Vega", "mariana.vega@2torres.mx", "+52 55 4102 8811",
                        "Tripulación de Vuelo", "Primer Oficial A320", "MEX",
                        "PC-77319", "22 mar 2028", "En vuelo", 26000),
                new Empleado("EMP-103", "Camila Hernández", "camila.hernandez@2torres.mx", "+52 55 4102 8820",
                        "Sobrecargos", "Jefa de Cabina", "MEX",
                        "SC-55104", "10 ene 2028", "Activo", 14500),
                new Empleado("EMP-104", "Diego Navarro", "diego.navarro@2torres.mx", "+52 33 3890 1122",
                        "Sobrecargos", "Sobrecargo Ejecutivo", "GDL",
                        "SC-55982", "04 sep 2027", "Descanso", 12800),
                new Empleado("EMP-105", "Fernanda Soto", "fernanda.soto@2torres.mx", "+52 55 4102 8845",
                        "Operaciones en Tierra", "Supervisora Check-in y Abordaje", "MEX",
                        "TIA-30291", "30 nov 2027", "Activo", 11200),
                new Empleado("EMP-106", "Ing. Carlos Méndez", "carlos.mendez@2torres.mx", "+52 998 210 4490",
                        "Mantenimiento", "Técnico Aeronáutico A320", "CUN",
                        "TMA-11840", "18 jun 2028", "Activo", 19400)
        );

        for (Empleado e : plantilla) {
            guardarOActualizar(e);
        }
    }

    @SuppressWarnings("unchecked")
    private static Empleado mapearDocumento(DocumentSnapshot doc) {
        Map<String, Object> empMap = (Map<String, Object>) doc.get("datos_empleado");
        if (empMap == null) empMap = new HashMap<>();

        String id = doc.getString("uid") != null ? doc.getString("uid") : doc.getId();
        String nombre = doc.getString("nombre_completo") != null ? doc.getString("nombre_completo") : "Colaborador";
        String correo = doc.getString("correo") != null ? doc.getString("correo") : "";
        String telefono = doc.getString("telefono") != null ? doc.getString("telefono") : "";

        String dep = empMap.get("departamento") != null ? String.valueOf(empMap.get("departamento")) : "Operaciones en Tierra";
        String puesto = empMap.get("puesto") != null ? String.valueOf(empMap.get("puesto")) : "Operador";
        String base = empMap.get("base_operativa") != null ? String.valueOf(empMap.get("base_operativa")) : "MEX";
        String lic = empMap.get("licencia_numero") != null ? String.valueOf(empMap.get("licencia_numero")) : "N/A";
        String vig = empMap.get("licencia_vigencia") != null ? String.valueOf(empMap.get("licencia_vigencia")) : "Vigente";
        String estado = empMap.get("estado_operativo") != null ? String.valueOf(empMap.get("estado_operativo")) : "Activo";

        double salario = 15000.0;
        if (empMap.get("salario_base_quincenal") instanceof Number num) {
            salario = num.doubleValue();
        }

        return new Empleado(id, nombre, correo, telefono, dep, puesto, base, lic, vig, estado, salario);
    }
}