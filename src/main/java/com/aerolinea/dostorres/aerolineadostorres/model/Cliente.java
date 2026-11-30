package com.aerolinea.dostorres.aerolineadostorres.model;

public class Cliente {
    private String docId;
    private String id;
    private String nombre;
    private String correo;
    private String telefono;
    private String pasaporte;
    private String paisEmisor;
    private String vigenciaPasaporte;
    private String preferenciaAsiento;
    private String preferenciaAlimento;
    private String nivelAeraClub; // "Sin inscripción", "Esencial", "Plata", "Oro"
    private String numeroSocio;
    private int puntos;
    private String reservasResumen;

    public Cliente() {}

    public Cliente(String id, String nombre, String correo, String telefono,
                   String pasaporte, String paisEmisor, String vigenciaPasaporte,
                   String preferenciaAsiento, String preferenciaAlimento,
                   String nivelAeraClub, String numeroSocio, int puntos, String reservasResumen) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
        this.pasaporte = pasaporte;
        this.paisEmisor = paisEmisor;
        this.vigenciaPasaporte = vigenciaPasaporte;
        this.preferenciaAsiento = preferenciaAsiento;
        this.preferenciaAlimento = preferenciaAlimento;
        this.nivelAeraClub = nivelAeraClub;
        this.numeroSocio = numeroSocio;
        this.puntos = puntos;
        this.reservasResumen = reservasResumen;
    }

    public String getDocId() { return docId; }
    public void setDocId(String docId) { this.docId = docId; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getPasaporte() { return pasaporte; }
    public void setPasaporte(String pasaporte) { this.pasaporte = pasaporte; }

    public String getPaisEmisor() { return paisEmisor; }
    public void setPaisEmisor(String paisEmisor) { this.paisEmisor = paisEmisor; }

    public String getVigenciaPasaporte() { return vigenciaPasaporte; }
    public void setVigenciaPasaporte(String vigenciaPasaporte) { this.vigenciaPasaporte = vigenciaPasaporte; }

    public String getPreferenciaAsiento() { return preferenciaAsiento; }
    public void setPreferenciaAsiento(String preferenciaAsiento) { this.preferenciaAsiento = preferenciaAsiento; }

    public String getPreferenciaAlimento() { return preferenciaAlimento; }
    public void setPreferenciaAlimento(String preferenciaAlimento) { this.preferenciaAlimento = preferenciaAlimento; }

    public String getNivelAeraClub() { return nivelAeraClub; }
    public void setNivelAeraClub(String nivelAeraClub) { this.nivelAeraClub = nivelAeraClub; }

    public String getNumeroSocio() { return numeroSocio; }
    public void setNumeroSocio(String numeroSocio) { this.numeroSocio = numeroSocio; }

    public int getPuntos() { return puntos; }
    public void setPuntos(int puntos) { this.puntos = puntos; }

    public String getReservasResumen() { return reservasResumen; }
    public void setReservasResumen(String reservasResumen) { this.reservasResumen = reservasResumen; }

    public String getMembresiaTexto() {
        if ("Sin inscripción".equalsIgnoreCase(nivelAeraClub)) {
            return "Sin inscripción";
        }
        return nivelAeraClub + " · " + String.format("%,d pt", puntos);
    }
}