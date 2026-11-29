package com.aerolinea.dostorres.aerolineadostorres.model;

public class UsuarioCuenta {
    private String idUsuario;
    private String nombre;
    private String correo;
    private String rol; // "ADMIN", "EMPLEADO", "CLIENTE"
    private String departamentoPerfil;
    private String estadoCuenta; // "Activo", "Bloqueado"
    private String ultimoAcceso;
    private boolean requiereCambioPassword;

    public UsuarioCuenta(String idUsuario, String nombre, String correo, String rol,
                         String departamentoPerfil, String estadoCuenta,
                         String ultimoAcceso, boolean requiereCambioPassword) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.correo = correo;
        this.rol = rol;
        this.departamentoPerfil = departamentoPerfil;
        this.estadoCuenta = estadoCuenta;
        this.ultimoAcceso = ultimoAcceso;
        this.requiereCambioPassword = requiereCambioPassword;
    }

    public String getRolResumen() {
        return rol + " · " + departamentoPerfil;
    }

    public String getIdUsuario() { return idUsuario; }
    public void setIdUsuario(String idUsuario) { this.idUsuario = idUsuario; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public String getDepartamentoPerfil() { return departamentoPerfil; }
    public void setDepartamentoPerfil(String departamentoPerfil) { this.departamentoPerfil = departamentoPerfil; }

    public String getEstadoCuenta() { return estadoCuenta; }
    public void setEstadoCuenta(String estadoCuenta) { this.estadoCuenta = estadoCuenta; }

    public String getUltimoAcceso() { return ultimoAcceso; }
    public void setUltimoAcceso(String ultimoAcceso) { this.ultimoAcceso = ultimoAcceso; }

    public boolean isRequiereCambioPassword() { return requiereCambioPassword; }
    public void setRequiereCambioPassword(boolean requiereCambioPassword) { this.requiereCambioPassword = requiereCambioPassword; }
}