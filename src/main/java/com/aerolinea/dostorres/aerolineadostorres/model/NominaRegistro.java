package com.aerolinea.dostorres.aerolineadostorres.model;

public class NominaRegistro {
    private String docId;
    private String idRecibo;
    private String idEmpleado;
    private String empleadoNombre;
    private String puesto;
    private String periodo;
    private double salarioBase;
    private int horasExtra;
    private double tarifaHoraExtra;
    private double bonoOperativo;
    private String estadoPago; // "Pendiente", "Timbrado / Pagado"

    public NominaRegistro() {}

    public NominaRegistro(String idRecibo, String idEmpleado, String empleadoNombre, String puesto,
                          String periodo, double salarioBase, int horasExtra, double tarifaHoraExtra,
                          double bonoOperativo, String estadoPago) {
        this.idRecibo = idRecibo;
        this.idEmpleado = idEmpleado;
        this.empleadoNombre = empleadoNombre;
        this.puesto = puesto;
        this.periodo = periodo;
        this.salarioBase = salarioBase;
        this.horasExtra = horasExtra;
        this.tarifaHoraExtra = tarifaHoraExtra;
        this.bonoOperativo = bonoOperativo;
        this.estadoPago = estadoPago;
    }

    public double getMontoHorasExtra() {
        return horasExtra * tarifaHoraExtra;
    }

    public double getTotalPercepciones() {
        return salarioBase + getMontoHorasExtra() + bonoOperativo;
    }

    public double getDeduccionIsr() {
        return Math.round(getTotalPercepciones() * 0.14);
    }

    public double getDeduccionImss() {
        return Math.round(getTotalPercepciones() * 0.035);
    }

    public double getTotalDeducciones() {
        return getDeduccionIsr() + getDeduccionImss();
    }

    public double getNetoPagar() {
        return getTotalPercepciones() - getTotalDeducciones();
    }

    public String getSalarioBaseFormateado() { return String.format("$%,.0f MXN", salarioBase); }
    public String getPercepcionesFormateado() { return String.format("$%,.0f MXN", getTotalPercepciones()); }
    public String getDeduccionesFormateado() { return String.format("-$%,.0f MXN", getTotalDeducciones()); }
    public String getNetoFormateado() { return String.format("$%,.0f MXN", getNetoPagar()); }

    public String getDocId() { return docId; }
    public void setDocId(String docId) { this.docId = docId; }

    public String getIdRecibo() { return idRecibo; }
    public void setIdRecibo(String idRecibo) { this.idRecibo = idRecibo; }

    public String getIdEmpleado() { return idEmpleado; }
    public void setIdEmpleado(String idEmpleado) { this.idEmpleado = idEmpleado; }

    public String getEmpleadoNombre() { return empleadoNombre; }
    public void setEmpleadoNombre(String empleadoNombre) { this.empleadoNombre = empleadoNombre; }

    public String getPuesto() { return puesto; }
    public void setPuesto(String puesto) { this.puesto = puesto; }

    public String getPeriodo() { return periodo; }
    public void setPeriodo(String periodo) { this.periodo = periodo; }

    public double getSalarioBase() { return salarioBase; }
    public void setSalarioBase(double salarioBase) { this.salarioBase = salarioBase; }

    public int getHorasExtra() { return horasExtra; }
    public void setHorasExtra(int horasExtra) { this.horasExtra = horasExtra; }

    public double getTarifaHoraExtra() { return tarifaHoraExtra; }
    public void setTarifaHoraExtra(double tarifaHoraExtra) { this.tarifaHoraExtra = tarifaHoraExtra; }

    public double getBonoOperativo() { return bonoOperativo; }
    public void setBonoOperativo(double bonoOperativo) { this.bonoOperativo = bonoOperativo; }

    public String getEstadoPago() { return estadoPago; }
    public void setEstadoPago(String estadoPago) { this.estadoPago = estadoPago; }
}