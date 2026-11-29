package com.aerolinea.dostorres.aerolineadostorres.model;

public class UsuarioSesion {
    private static UsuarioSesion instanciaActual;

    private final String nombre;
    private final String correo;
    private final String rol; // "ADMIN", "EMPLEADO", "CLIENTE"
    private final String referenciaId; // EMP-001, CL-001, etc.

    public UsuarioSesion(String nombre, String correo, String rol, String referenciaId) {
        this.nombre = nombre;
        this.correo = correo;
        this.rol = rol;
        this.referenciaId = referenciaId;
    }

    public static void iniciarSesion(UsuarioSesion usuario) {
        instanciaActual = usuario;
    }

    public static UsuarioSesion getActual() {
        return instanciaActual;
    }

    public static void cerrarSesion() {
        instanciaActual = null;
    }

    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public String getRol() { return rol; }
    public String getReferenciaId() { return referenciaId; }
}