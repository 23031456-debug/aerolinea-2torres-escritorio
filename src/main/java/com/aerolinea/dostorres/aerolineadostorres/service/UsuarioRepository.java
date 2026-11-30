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

    public static UsuarioCuenta autenticar(String identificador, String password) throws Exception {
        Firestore db = FirebaseService.getFirestore();

        if (db.collection(COLECCION).limit(1).get().get().isEmpty()) {
            sembrarUsuariosIniciales();
        }

        String correoParaAuth = identificador.trim();

        // Si ingresó su username en lugar de correo, buscamos su correo asociado en Firestore
        if (!correoParaAuth.contains("@")) {
            QuerySnapshot qUser = db.collection(COLECCION)
                    .whereEqualTo("username", correoParaAuth)
                    .limit(1)
                    .get().get();
            if (!qUser.isEmpty() && qUser.getDocuments().get(0).getString("correo") != null) {
                correoParaAuth = qUser.getDocuments().get(0).getString("correo");
            }
        }

        // 1. Validación oficial contra Firebase Authentication (Seguridad -> Authentication)
        String uidAuth = FirebaseAuthService.iniciarSesionConCorreo(correoParaAuth, password);
        if (uidAuth != null) {
            DocumentSnapshot docPorUid = db.collection(COLECCION).document(uidAuth).get().get();
            if (docPorUid.exists()) {
                return validarYActualizarAcceso(docPorUid);
            }

            // Si el usuario se registró desde Flutter/otro cliente con otro ID de documento pero mismo correo
            QuerySnapshot qCorreo = db.collection(COLECCION)
                    .whereEqualTo("correo", correoParaAuth)
                    .limit(1)
                    .get().get();
            if (!qCorreo.isEmpty()) {
                return validarYActualizarAcceso(qCorreo.getDocuments().get(0));
            }

            // Si existe en Authentication pero aún no tiene perfil en Firestore, se crea su perfil básico
            UsuarioCuenta nuevoPerfil = new UsuarioCuenta(uidAuth, correoParaAuth.split("@")[0], correoParaAuth,
                    "CLIENTE", "Aera Club Esencial", "Activo", LocalDateTime.now().format(FMT_ACCESO), false);
            guardarOActualizar(nuevoPerfil);
            return nuevoPerfil;
        }

        // 2. Respaldo temporal para cuentas heredadas creadas antes de migrar a Firebase Authentication
        List<QueryDocumentSnapshot> docs = db.collection(COLECCION).get().get().getDocuments();
        for (QueryDocumentSnapshot doc : docs) {
            String correoDoc = doc.getString("correo");
            String userDoc = doc.getString("username");
            String passDoc = doc.getString("password");

            boolean coincideUsuario = (correoDoc != null && correoDoc.equalsIgnoreCase(identificador))
                    || (userDoc != null && userDoc.equalsIgnoreCase(identificador));

            if (coincideUsuario && passDoc != null && Objects.equals(passDoc, password)) {
                return validarYActualizarAcceso(doc);
            }
        }

        return null;
    }

    private static UsuarioCuenta validarYActualizarAcceso(DocumentSnapshot doc) {
        UsuarioCuenta cuenta = mapearDocumento(doc);
        if ("Bloqueado".equalsIgnoreCase(cuenta.getEstadoCuenta())) {
            throw new IllegalStateException("Esta cuenta se encuentra bloqueada. Contacta a un administrador.");
        }
        doc.getReference().update("ultimo_acceso", LocalDateTime.now().format(FMT_ACCESO));
        return cuenta;
    }

    public static List<UsuarioCuenta> obtenerTodos() throws Exception {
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

    public static void guardarOActualizar(UsuarioCuenta u) throws Exception {
        Firestore db = FirebaseService.getFirestore();

        String passParaAuth = (u.getPassword() != null && !u.getPassword().isBlank()) ? u.getPassword() : "123456";
        String uidFinal = u.getIdUsuario();

        // Si es cuenta nueva (sin UID) o trae contraseña nueva, la registramos/sincronizamos en Firebase Authentication
        if (uidFinal == null || uidFinal.isBlank() || uidFinal.startsWith("USR-")) {
            uidFinal = FirebaseAuthService.crearUsuarioEnAuth(u.getNombre(), u.getCorreo(), passParaAuth);
        }

        u.setIdUsuario(uidFinal);
        DocumentReference docRef = db.collection(COLECCION).document(uidFinal);

        Map<String, Object> data = new HashMap<>();
        data.put("uid", uidFinal);
        data.put("nombre_completo", u.getNombre());
        data.put("username", u.getUsername() != null && !u.getUsername().isBlank()
                ? u.getUsername()
                : (u.getCorreo().contains("@") ? u.getCorreo().split("@")[0] : u.getNombre()));
        // Eliminamos la contraseña en texto plano de Firestore porque ya vive cifrada en Authentication
        data.put("password", FieldValue.delete());
        data.put("correo", u.getCorreo().trim());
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

    public static void sembrarUsuariosIniciales() throws Exception {
        UsuarioCuenta admin = new UsuarioCuenta(null, "Administrador General", "admin@2torres.mx",
                "ADMIN", "Dirección de Operaciones", "Activo", "Hoy · Base MEX", false);
        admin.setUsername("admin");
        admin.setPassword("admin123");

        UsuarioCuenta emp = new UsuarioCuenta(null, "Fernanda Soto", "fernanda.soto@2torres.mx",
                "EMPLEADO", "Mostrador y Abordaje", "Activo", "Ayer · Base MEX", false);
        emp.setUsername("fsoto");
        emp.setPassword("emp123");

        UsuarioCuenta cli = new UsuarioCuenta(null, "Valeria Morales", "valeria.morales@email.com",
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