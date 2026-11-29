package com.aerolinea.dostorres.aerolineadostorres.model;

public class Vuelo {
    private String numeroVuelo;
    private String origenCodigo;
    private String origenCiudad;
    private String destinoCodigo;
    private String destinoCiudad;
    private String fecha;
    private String horaSalida;
    private String horaLlegada;
    private String estado; // "Programado", "Retrasado", "Cancelado", "Salido", "Llegado"
    private String subtextoOperativo;
    private String aeronave; // null o vacío si está pendiente
    private String tripulacion; // null o vacío si está pendiente
    private int pasajerosReservados;

    public Vuelo(String numeroVuelo, String origenCodigo, String origenCiudad,
                 String destinoCodigo, String destinoCiudad, String fecha,
                 String horaSalida, String horaLlegada, String estado,
                 String subtextoOperativo, String aeronave, String tripulacion, int pasajerosReservados) {
        this.numeroVuelo = numeroVuelo;
        this.origenCodigo = origenCodigo;
        this.origenCiudad = origenCiudad;
        this.destinoCodigo = destinoCodigo;
        this.destinoCiudad = destinoCiudad;
        this.fecha = fecha;
        this.horaSalida = horaSalida;
        this.horaLlegada = horaLlegada;
        this.estado = estado;
        this.subtextoOperativo = subtextoOperativo;
        this.aeronave = aeronave;
        this.tripulacion = tripulacion;
        this.pasajerosReservados = pasajerosReservados;
    }

    public String getNumeroVuelo() { return numeroVuelo; }
    public void setNumeroVuelo(String numeroVuelo) { this.numeroVuelo = numeroVuelo; }

    public String getOrigenCodigo() { return origenCodigo; }
    public void setOrigenCodigo(String origenCodigo) { this.origenCodigo = origenCodigo; }

    public String getOrigenCiudad() { return origenCiudad; }
    public void setOrigenCiudad(String origenCiudad) { this.origenCiudad = origenCiudad; }

    public String getDestinoCodigo() { return destinoCodigo; }
    public void setDestinoCodigo(String destinoCodigo) { this.destinoCodigo = destinoCodigo; }

    public String getDestinoCiudad() { return destinoCiudad; }
    public void setDestinoCiudad(String destinoCiudad) { this.destinoCiudad = destinoCiudad; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getHoraSalida() { return horaSalida; }
    public void setHoraSalida(String horaSalida) { this.horaSalida = horaSalida; }

    public String getHoraLlegada() { return horaLlegada; }
    public void setHoraLlegada(String horaLlegada) { this.horaLlegada = horaLlegada; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getSubtextoOperativo() { return subtextoOperativo; }
    public void setSubtextoOperativo(String subtextoOperativo) { this.subtextoOperativo = subtextoOperativo; }

    public String getAeronave() { return aeronave; }
    public void setAeronave(String aeronave) { this.aeronave = aeronave; }

    public String getTripulacion() { return tripulacion; }
    public void setTripulacion(String tripulacion) { this.tripulacion = tripulacion; }

    public int getPasajerosReservados() { return pasajerosReservados; }
    public void setPasajerosReservados(int pasajerosReservados) { this.pasajerosReservados = pasajerosReservados; }
}