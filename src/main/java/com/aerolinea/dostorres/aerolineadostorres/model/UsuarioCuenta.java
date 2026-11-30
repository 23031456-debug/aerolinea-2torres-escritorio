package com.aerolinea.dostorres.aerolineadostorres.model;

import java.util.HashMap;
import java.util.Map;

public class UsuarioCuenta {
    private String idUsuario; // Mapea con uid en Firestore
    private String nombre;    // nombre_completo
    private String username;
    private String password;
    private String correo;
    private String telefono;
    private String rol;       // "ADMIN", "EMPLEADO", "CLIENTE"
    private String departamentoPerfil;
    private String estadoCuenta; // "Activo" o "Bloqueado" (activo: true/false)
    private String ultimoAcceso;
    private boolean requiereCambioPassword;
    private Map<String, Object> datosCliente;
    private Map<String, Object> datosEmpleado;

    public UsuarioCuenta() {
        this.datosCliente = new HashMap<>();
        this.datosEmpleado = new HashMap<>();
    }

    public UsuarioCuenta(String idUsuario, String nombre, String correo, String rol,
                         String departamentoPerfil, String estadoCuenta,
                         String ultimoAcceso, boolean requiereCambioPassword) {
        this();
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.username = correo != null && correo.contains("@") ? correo.split("@")[0] : nombre;
        this.password = "123456";
        this.correo = correo;
        this.telefono = "5500000000";
        this.rol = rol;
        this.departamentoPerfil = departamentoPerfil;
        this.estadoCuenta = estadoCuenta;
        this.ultimoAcceso = ultimoAcceso;
        this.requiereCambioPassword = requiereCambioPassword;
    }

    public String getRolResumen() {
        return rol + " · " + (departamentoPerfil != null ? departamentoPerfil : "General");
    }

    public String getIdUsuario() { return idUsuario; }
    public void setIdUsuario(String idUsuario) { this.idUsuario = idUsuario; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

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

    public Map<String, Object> getDatosCliente() { return datosCliente; }
    public void setDatosCliente(Map<String, Object> datosCliente) { this.datosCliente = datosCliente; }

    public Map<String, Object> getDatosEmpleado() { return datosEmpleado; }
    public void setDatosEmpleado(Map<String, Object> datosEmpleado) { this.datosEmpleado = datosEmpleado; }
}