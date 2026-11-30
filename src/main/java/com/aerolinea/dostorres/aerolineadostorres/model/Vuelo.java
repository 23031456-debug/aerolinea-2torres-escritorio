package com.aerolinea.dostorres.aerolineadostorres.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Vuelo {
    private String idVuelo;
    private String numeroVuelo;
    private String origenCodigo;
    private String origenAeropuerto;
    private String origenCiudad;
    private String origenPais;
    private String destinoCodigo;
    private String destinoAeropuerto;
    private String destinoCiudad;
    private String destinoPais;
    private String fecha;         // Formato YYYY-MM-DD para el DatePicker
    private String horaSalida;    // Formato HH:mm
    private String horaLlegada;   // Formato HH:mm
    private int duracionMin;
    private double distanciaKm;
    private String puerta;
    private String horaAbordaje;
    private String cierrePuerta;
    private String estado;        // "Programado", "Retrasado", "Cancelado", "Salido", "Llegado"
    private String subtextoOperativo;
    private String aeronave;      // Mapea con id_aeronave
    private String tripulacion;   // Resumen visual para tarjetas
    private List<String> tripulacionIds;
    private List<String> asientosOcupados;
    private Map<String, Object> tarifas;

    public Vuelo() {
        this.tripulacionIds = new ArrayList<>();
        this.asientosOcupados = new ArrayList<>();
        this.tarifas = new HashMap<>();
    }

    public Vuelo(String numeroVuelo, String origenCodigo, String origenCiudad,
                 String destinoCodigo, String destinoCiudad, String fecha,
                 String horaSalida, String horaLlegada, String estado,
                 String subtextoOperativo, String aeronave, String tripulacion, int pasajerosReservados) {
        this();
        this.numeroVuelo = numeroVuelo;
        this.origenCodigo = origenCodigo;
        this.origenAeropuerto = "Aeropuerto Internacional de " + origenCiudad;
        this.origenCiudad = origenCiudad;
        this.origenPais = "México";
        this.destinoCodigo = destinoCodigo;
        this.destinoAeropuerto = "Aeropuerto Internacional de " + destinoCiudad;
        this.destinoCiudad = destinoCiudad;
        this.destinoPais = "México";
        this.fecha = fecha;
        this.horaSalida = horaSalida;
        this.horaLlegada = horaLlegada;
        this.duracionMin = 90;
        this.distanciaKm = 650.0;
        this.puerta = "Puerta 12";
        this.horaAbordaje = horaSalida;
        this.cierrePuerta = horaSalida;
        this.estado = estado;
        this.subtextoOperativo = subtextoOperativo;
        this.aeronave = aeronave;
        this.tripulacion = tripulacion;
        this.tarifas.put("basica", 1450.0);
        this.tarifas.put("clasica", 2150.0);
        this.tarifas.put("premier", 3400.0);
    }

    public String getIdVuelo() { return idVuelo; }
    public void setIdVuelo(String idVuelo) { this.idVuelo = idVuelo; }

    public String getNumeroVuelo() { return numeroVuelo; }
    public void setNumeroVuelo(String numeroVuelo) { this.numeroVuelo = numeroVuelo; }

    public String getOrigenCodigo() { return origenCodigo; }
    public void setOrigenCodigo(String origenCodigo) { this.origenCodigo = origenCodigo; }

    public String getOrigenAeropuerto() { return origenAeropuerto; }
    public void setOrigenAeropuerto(String origenAeropuerto) { this.origenAeropuerto = origenAeropuerto; }

    public String getOrigenCiudad() { return origenCiudad; }
    public void setOrigenCiudad(String origenCiudad) { this.origenCiudad = origenCiudad; }

    public String getOrigenPais() { return origenPais; }
    public void setOrigenPais(String origenPais) { this.origenPais = origenPais; }

    public String getDestinoCodigo() { return destinoCodigo; }
    public void setDestinoCodigo(String destinoCodigo) { this.destinoCodigo = destinoCodigo; }

    public String getDestinoAeropuerto() { return destinoAeropuerto; }
    public void setDestinoAeropuerto(String destinoAeropuerto) { this.destinoAeropuerto = destinoAeropuerto; }

    public String getDestinoCiudad() { return destinoCiudad; }
    public void setDestinoCiudad(String destinoCiudad) { this.destinoCiudad = destinoCiudad; }

    public String getDestinoPais() { return destinoPais; }
    public void setDestinoPais(String destinoPais) { this.destinoPais = destinoPais; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getHoraSalida() { return horaSalida; }
    public void setHoraSalida(String horaSalida) { this.horaSalida = horaSalida; }

    public String getHoraLlegada() { return horaLlegada; }
    public void setHoraLlegada(String horaLlegada) { this.horaLlegada = horaLlegada; }

    public int getDuracionMin() { return duracionMin; }
    public void setDuracionMin(int duracionMin) { this.duracionMin = duracionMin; }

    public double getDistanciaKm() { return distanciaKm; }
    public void setDistanciaKm(double distanciaKm) { this.distanciaKm = distanciaKm; }

    public String getPuerta() { return puerta; }
    public void setPuerta(String puerta) { this.puerta = puerta; }

    public String getHoraAbordaje() { return horaAbordaje; }
    public void setHoraAbordaje(String horaAbordaje) { this.horaAbordaje = horaAbordaje; }

    public String getCierrePuerta() { return cierrePuerta; }
    public void setCierrePuerta(String cierrePuerta) { this.cierrePuerta = cierrePuerta; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getSubtextoOperativo() { return subtextoOperativo; }
    public void setSubtextoOperativo(String subtextoOperativo) { this.subtextoOperativo = subtextoOperativo; }

    public String getAeronave() { return aeronave; }
    public void setAeronave(String aeronave) { this.aeronave = aeronave; }

    public String getTripulacion() { return tripulacion; }
    public void setTripulacion(String tripulacion) { this.tripulacion = tripulacion; }

    public List<String> getTripulacionIds() { return tripulacionIds; }
    public void setTripulacionIds(List<String> tripulacionIds) { this.tripulacionIds = tripulacionIds; }

    public List<String> getAsientosOcupados() { return asientosOcupados; }
    public void setAsientosOcupados(List<String> asientosOcupados) { this.asientosOcupados = asientosOcupados; }

    public Map<String, Object> getTarifas() { return tarifas; }
    public void setTarifas(Map<String, Object> tarifas) { this.tarifas = tarifas; }

    public int getPasajerosReservados() {
        return asientosOcupados != null ? asientosOcupados.size() : 0;
    }
}