package com.aerolinea.dostorres.aerolineadostorres.model;

public class VueloOperacion {
    private String numeroVuelo;
    private String trayecto;
    private String detalleRuta;
    private String tipo;
    private String horarioPrevisto;
    private String estadoActual;
    private String pasajeros;
    private String estadoBadge;

    public VueloOperacion(String numeroVuelo, String trayecto, String detalleRuta, String tipo,
                          String horarioPrevisto, String estadoActual, String pasajeros, String estadoBadge) {
        this.numeroVuelo = numeroVuelo;
        this.trayecto = trayecto;
        this.detalleRuta = detalleRuta;
        this.tipo = tipo;
        this.horarioPrevisto = horarioPrevisto;
        this.estadoActual = estadoActual;
        this.pasajeros = pasajeros;
        this.estadoBadge = estadoBadge;
    }

    public String getNumeroVuelo() { return numeroVuelo; }
    public String getTrayecto() { return trayecto; }
    public String getDetalleRuta() { return detalleRuta; }
    public String getTipo() { return tipo; }
    public String getHorarioPrevisto() { return horarioPrevisto; }
    public String getEstadoActual() { return estadoActual; }
    public String getPasajeros() { return pasajeros; }
    public String getEstadoBadge() { return estadoBadge; }
}