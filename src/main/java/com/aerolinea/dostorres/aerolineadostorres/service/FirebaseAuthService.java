package com.aerolinea.dostorres.aerolineadostorres.service;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;
import com.google.firebase.auth.UserRecord.CreateRequest;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FirebaseAuthService {

    // Reemplaza este valor con tu "Clave de API web" de Firebase -> Configuración del proyecto
    private static final String WEB_API_KEY = "AIzaSyBN7HKH8sUJJtXCtZCqSoUnYLBdECL2uR8";

    private static final String SIGN_IN_URL =
            "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=" + WEB_API_KEY;

    /**
     * Crea o recupera un usuario en Firebase Authentication (Seguridad -> Authentication)
     * y devuelve su UID único.
     */
    public static String crearUsuarioEnAuth(String nombre, String correo, String password) throws Exception {
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Firebase Authentication exige contraseñas de al menos 6 caracteres.");
        }

        FirebaseAuth auth = FirebaseAuth.getInstance();

        try {
            // Si ya existe en Authentication (ej. creado desde la app móvil), reutilizamos su UID
            UserRecord existente = auth.getUserByEmail(correo.trim());
            return existente.getUid();
        } catch (FirebaseAuthException e) {
            // Si no existe, lo creamos nuevo en Authentication
            CreateRequest request = new CreateRequest()
                    .setEmail(correo.trim())
                    .setPassword(password)
                    .setDisplayName(nombre != null ? nombre.trim() : "Usuario 2Torres")
                    .setEmailVerified(false)
                    .setDisabled(false);

            UserRecord nuevo = auth.createUser(request);
            return nuevo.getUid();
        }
    }

    /**
     * Verifica correo y contraseña contra Firebase Authentication REST API.
     * Devuelve el UID (localId) si las credenciales son válidas, o null si son incorrectas.
     */
    public static String iniciarSesionConCorreo(String correo, String password) {
        try {
            String jsonBody = String.format(
                    "{\"email\":\"%s\",\"password\":\"%s\",\"returnSecureToken\":true}",
                    escaparJson(correo.trim()),
                    escaparJson(password)
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SIGN_IN_URL))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                Matcher matcher = Pattern.compile("\"localId\"\\s*:\\s*\"([^\"]+)\"").matcher(response.body());
                if (matcher.find()) {
                    return matcher.group(1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private static String escaparJson(String texto) {
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}