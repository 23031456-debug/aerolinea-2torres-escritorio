package com.aerolinea.dostorres.aerolineadostorres.model;

public class Empleado {
    private String idEmpleado;
    private String nombre;
    private String correo;
    private String telefono;
    private String departamento; // "Tripulación de Vuelo", "Sobrecargos", "Operaciones en Tierra", "Mantenimiento"
    private String puesto;
    private String baseOperativa; // "MEX", "GDL", "CUN", "MTY"
    private String licenciaNumero;
    private String licenciaVigencia;
    private String estadoOperativo; // "Activo", "En vuelo", "Descanso", "Incapacidad", "Baja"
    private double salarioBaseQuincenal;

    public Empleado() {}

    public Empleado(String idEmpleado, String nombre, String correo, String telefono,
                    String departamento, String puesto, String baseOperativa,
                    String licenciaNumero, String licenciaVigencia,
                    String estadoOperativo, double salarioBaseQuincenal) {
        this.idEmpleado = idEmpleado;
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
        this.departamento = departamento;
        this.puesto = puesto;
        this.baseOperativa = baseOperativa;
        this.licenciaNumero = licenciaNumero;
        this.licenciaVigencia = licenciaVigencia;
        this.estadoOperativo = estadoOperativo;
        this.salarioBaseQuincenal = salarioBaseQuincenal;
    }

    public String getRolBaseResumen() {
        return puesto + " · Base " + baseOperativa;
    }

    public String getLicenciaResumen() {
        return licenciaNumero + " (Vence: " + licenciaVigencia + ")";
    }

    public String getIdEmpleado() { return idEmpleado; }
    public void setIdEmpleado(String idEmpleado) { this.idEmpleado = idEmpleado; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }

    public String getPuesto() { return puesto; }
    public void setPuesto(String puesto) { this.puesto = puesto; }

    public String getBaseOperativa() { return baseOperativa; }
    public void setBaseOperativa(String baseOperativa) { this.baseOperativa = baseOperativa; }

    public String getLicenciaNumero() { return licenciaNumero; }
    public void setLicenciaNumero(String licenciaNumero) { this.licenciaNumero = licenciaNumero; }

    public String getLicenciaVigencia() { return licenciaVigencia; }
    public void setLicenciaVigencia(String licenciaVigencia) { this.licenciaVigencia = licenciaVigencia; }

    public String getEstadoOperativo() { return estadoOperativo; }
    public void setEstadoOperativo(String estadoOperativo) { this.estadoOperativo = estadoOperativo; }

    public double getSalarioBaseQuincenal() { return salarioBaseQuincenal; }
    public void setSalarioBaseQuincenal(double salarioBaseQuincenal) { this.salarioBaseQuincenal = salarioBaseQuincenal; }
}