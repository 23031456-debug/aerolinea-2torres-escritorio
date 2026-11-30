package com.aerolinea.dostorres.aerolineadostorres.model;

public class EquipajeRegistro {
    private String idEquipaje;
    private String idReservacion;
    private String localizador;
    private String pasajero;
    private String vueloNumero;
    private String ruta;
    private String asiento;
    private String puerta;
    private String estadoCheckIn;   // "Pendiente", "Check-in listo"
    private String codigoEtiqueta;  // Ej. "BAG-84920" o "Solo cabina"
    private int piezas;
    private double pesoKg;
    private double cargoExtra;
    private String estadoRastreo;   // "Pendiente", "Documentada en mostrador", "En banda de seguridad", "Cargada en bodega", "Entregada en destino"

    public EquipajeRegistro() {}

    public EquipajeRegistro(String localizador, String pasajero, String vueloNumero, String ruta,
                            String asiento, String puerta, String estadoCheckIn, String codigoEtiqueta,
                            int piezas, double pesoKg, double cargoExtra, String estadoRastreo) {
        this.localizador = localizador;
        this.pasajero = pasajero;
        this.vueloNumero = vueloNumero;
        this.ruta = ruta;
        this.asiento = asiento;
        this.puerta = puerta;
        this.estadoCheckIn = estadoCheckIn;
        this.codigoEtiqueta = codigoEtiqueta;
        this.piezas = piezas;
        this.pesoKg = pesoKg;
        this.cargoExtra = cargoExtra;
        this.estadoRastreo = estadoRastreo;
    }

    public String getEquipajeResumen() {
        if (piezas == 0) return "Solo cabina (10 kg)";
        return piezas + (piezas == 1 ? " pieza · " : " piezas · ") + String.format("%.1f kg", pesoKg);
    }

    public String getCargoFormateado() {
        return cargoExtra <= 0 ? "$0 MXN" : String.format("$%,.0f MXN", cargoExtra);
    }

    public String getIdEquipaje() { return idEquipaje; }
    public void setIdEquipaje(String idEquipaje) { this.idEquipaje = idEquipaje; }

    public String getIdReservacion() { return idReservacion; }
    public void setIdReservacion(String idReservacion) { this.idReservacion = idReservacion; }

    public String getLocalizador() { return localizador; }
    public void setLocalizador(String localizador) { this.localizador = localizador; }

    public String getPasajero() { return pasajero; }
    public void setPasajero(String pasajero) { this.pasajero = pasajero; }

    public String getVueloNumero() { return vueloNumero; }
    public void setVueloNumero(String vueloNumero) { this.vueloNumero = vueloNumero; }

    public String getRuta() { return ruta; }
    public void setRuta(String ruta) { this.ruta = ruta; }

    public String getAsiento() { return asiento; }
    public void setAsiento(String asiento) { this.asiento = asiento; }

    public String getPuerta() { return puerta; }
    public void setPuerta(String puerta) { this.puerta = puerta; }

    public String getEstadoCheckIn() { return estadoCheckIn; }
    public void setEstadoCheckIn(String estadoCheckIn) { this.estadoCheckIn = estadoCheckIn; }

    public String getCodigoEtiqueta() { return codigoEtiqueta; }
    public void setCodigoEtiqueta(String codigoEtiqueta) { this.codigoEtiqueta = codigoEtiqueta; }

    public int getPiezas() { return piezas; }
    public void setPiezas(int piezas) { this.piezas = piezas; }

    public double getPesoKg() { return pesoKg; }
    public void setPesoKg(double pesoKg) { this.pesoKg = pesoKg; }

    public double getCargoExtra() { return cargoExtra; }
    public void setCargoExtra(double cargoExtra) { this.cargoExtra = cargoExtra; }

    public String getEstadoRastreo() { return estadoRastreo; }
    public void setEstadoRastreo(String estadoRastreo) { this.estadoRastreo = estadoRastreo; }
}