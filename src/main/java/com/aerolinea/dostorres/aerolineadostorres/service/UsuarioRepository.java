package com.aerolinea.dostorres.aerolineadostorres.service;

import com.aerolinea.dostorres.aerolineadostorres.model.UsuarioCuenta;
import com.google.cloud.firestore.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ExecutionException;

public class UsuarioRepository {

    private static final String COLECCION = "USUARIOS";
    private static final DateTimeFormatter FMT_ACCESO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static UsuarioCuenta autenticar(String identificador, String password) throws ExecutionException, InterruptedException {
        Firestore db = FirebaseService.getFirestore();

        if (db.collection(COLECCION).limit(1).get().get().isEmpty()) {
            sembrarUsuariosIniciales();
        }

        List<QueryDocumentSnapshot> docs = db.collection(COLECCION).get().get().getDocuments();
        for (QueryDocumentSnapshot doc : docs) {
            String correoDoc = doc.getString("correo");
            String userDoc = doc.getString("username");
            String passDoc = doc.getString("password");

            boolean coincideUsuario = (correoDoc != null && correoDoc.equalsIgnoreCase(identificador))
                    || (userDoc != null && userDoc.equalsIgnoreCase(identificador));

            if (coincideUsuario && Objects.equals(passDoc, password)) {
                UsuarioCuenta cuenta = mapearDocumento(doc);
                if ("Bloqueado".equalsIgnoreCase(cuenta.getEstadoCuenta())) {
                    throw new IllegalStateException("Esta cuenta se encuentra bloqueada. Contacta a un administrador.");
                }
                doc.getReference().update("ultimo_acceso", LocalDateTime.now().format(FMT_ACCESO));
                return cuenta;
            }
        }
        return null;
    }

    public static List<UsuarioCuenta> obtenerTodos() throws ExecutionException, InterruptedException {
        Firestore db = FirebaseService.getFirestore();
        List<QueryDocumentSnapshot> docs = db.collection(COLECCION).get().get().getDocuments();

        if (docs.isEmpty()) {
            sembrarUsuariosIniciales();
            docs = db.collection(COLECCION).get().get().getDocuments();
        }

        List<UsuarioCuenta> lista = new ArrayList<>();
        for (QueryDocumentSnapshot doc : docs) {
            lista.add(mapearDocumento(doc));
        }
        return lista;
    }

    public static void guardarOActualizar(UsuarioCuenta u) throws ExecutionException, InterruptedException {
        Firestore db = FirebaseService.getFirestore();
        DocumentReference docRef = (u.getIdUsuario() != null && !u.getIdUsuario().isBlank())
                ? db.collection(COLECCION).document(u.getIdUsuario())
                : db.collection(COLECCION).document();

        u.setIdUsuario(docRef.getId());

        Map<String, Object> data = new HashMap<>();
        data.put("uid", u.getIdUsuario());
        data.put("nombre_completo", u.getNombre());
        data.put("username", u.getUsername() != null && !u.getUsername().isBlank()
                ? u.getUsername()
                : (u.getCorreo().contains("@") ? u.getCorreo().split("@")[0] : u.getNombre()));
        data.put("password", u.getPassword() != null && !u.getPassword().isBlank() ? u.getPassword() : "123456");
        data.put("correo", u.getCorreo());
        data.put("telefono", u.getTelefono() != null ? u.getTelefono() : "5500000000");
        data.put("rol", u.getRol());
        data.put("activo", !"Bloqueado".equalsIgnoreCase(u.getEstadoCuenta()));
        data.put("requiere_cambio_password", u.isRequiereCambioPassword());
        data.put("ultimo_acceso", u.getUltimoAcceso() != null ? u.getUltimoAcceso() : "Sin accesos previos");

        if ("CLIENTE".equalsIgnoreCase(u.getRol())) {
            Map<String, Object> clienteMap = u.getDatosCliente() != null ? new HashMap<>(u.getDatosCliente()) : new HashMap<>();
            clienteMap.putIfAbsent("nivel_aera_club", u.getDepartamentoPerfil() != null ? u.getDepartamentoPerfil() : "Aera Club Esencial");
            clienteMap.putIfAbsent("puntos", 0);
            data.put("datos_cliente", clienteMap);
            data.put("datos_empleado", new HashMap<>());
        } else {
            Map<String, Object> empMap = u.getDatosEmpleado() != null ? new HashMap<>(u.getDatosEmpleado()) : new HashMap<>();
            empMap.put("departamento", u.getDepartamentoPerfil() != null ? u.getDepartamentoPerfil() : "Operaciones Base MEX");
            empMap.putIfAbsent("base_operativa", "MEX");
            data.put("datos_empleado", empMap);
            data.put("datos_cliente", new HashMap<>());
        }

        docRef.set(data, SetOptions.merge()).get();
    }

    public static void sembrarUsuariosIniciales() throws ExecutionException, InterruptedException {
        UsuarioCuenta admin = new UsuarioCuenta("USR-01", "Administrador General", "admin@2torres.mx",
                "ADMIN", "Dirección de Operaciones", "Activo", "Hoy · Base MEX", false);
        admin.setUsername("admin");
        admin.setPassword("admin123");

        UsuarioCuenta emp = new UsuarioCuenta("USR-02", "Fernanda Soto", "fernanda.soto@2torres.mx",
                "EMPLEADO", "Mostrador y Abordaje", "Activo", "Ayer · Base MEX", false);
        emp.setUsername("fsoto");
        emp.setPassword("emp123");

        UsuarioCuenta cli = new UsuarioCuenta("USR-03", "Valeria Morales", "valeria.morales@email.com",
                "CLIENTE", "Aera Club Plata", "Activo", "28 nov 2026", false);
        cli.setUsername("vmorales");
        cli.setPassword("cliente123");

        guardarOActualizar(admin);
        guardarOActualizar(emp);
        guardarOActualizar(cli);
    }

    @SuppressWarnings("unchecked")
    private static UsuarioCuenta mapearDocumento(DocumentSnapshot doc) {
        UsuarioCuenta u = new UsuarioCuenta();
        u.setIdUsuario(doc.getString("uid") != null ? doc.getString("uid") : doc.getId());
        u.setNombre(doc.getString("nombre_completo") != null ? doc.getString("nombre_completo") : "Usuario Sin Nombre");
        u.setUsername(doc.getString("username"));
        u.setPassword(doc.getString("password"));
        u.setCorreo(doc.getString("correo") != null ? doc.getString("correo") : "");
        u.setTelefono(doc.getString("telefono"));

        String rol = doc.getString("rol");
        u.setRol(rol != null ? rol.toUpperCase() : "CLIENTE");

        Boolean activo = doc.getBoolean("activo");
        u.setEstadoCuenta((activo == null || activo) ? "Activo" : "Bloqueado");

        Boolean reqCambio = doc.getBoolean("requiere_cambio_password");
        u.setRequiereCambioPassword(reqCambio != null && reqCambio);

        String acceso = doc.getString("ultimo_acceso");
        u.setUltimoAcceso(acceso != null ? acceso : "Registrado en Firestore");

        Map<String, Object> dCliente = (Map<String, Object>) doc.get("datos_cliente");
        Map<String, Object> dEmpleado = (Map<String, Object>) doc.get("datos_empleado");
        u.setDatosCliente(dCliente != null ? dCliente : new HashMap<>());
        u.setDatosEmpleado(dEmpleado != null ? dEmpleado : new HashMap<>());

        if ("CLIENTE".equals(u.getRol()) && dCliente != null && dCliente.containsKey("nivel_aera_club")) {
            u.setDepartamentoPerfil(String.valueOf(dCliente.get("nivel_aera_club")));
        } else if (dEmpleado != null && dEmpleado.containsKey("departamento")) {
            u.setDepartamentoPerfil(String.valueOf(dEmpleado.get("departamento")));
        } else {
            u.setDepartamentoPerfil("CLIENTE".equals(u.getRol()) ? "Aera Club Esencial" : "Operaciones MEX");
        }

        return u;
    }
}