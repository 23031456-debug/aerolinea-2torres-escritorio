package com.aerolinea.dostorres.aerolineadostorres.model;

public class Reservacion {
    private String idReservacion;
    private String idUsuario;
    private String idVuelo;
    private String localizador;      // codigo_reserva
    private String clienteNombre;    // pasajero_nombre
    private String clienteCorreo;
    private String vueloNumero;
    private String ruta;
    private String fechaVuelo;
    private String horario;
    private String asiento;          // Ej. "12A" o "10A, 10C"
    private int totalPasajeros;
    private String detallePasajeros;
    private String tarifaTipo;       // tarifa_seleccionada
    private double tarifaBase;
    private double impuestos;
    private String metodoPago;
    private String estadoPago;       // "Pagado", "Pendiente", "Reembolso"
    private String estadoReserva;    // "Confirmada", "Cancelada"
    private String numeroTicket;

    public Reservacion() {}

    public Reservacion(String localizador, String clienteNombre, String clienteCorreo,
                       String vueloNumero, String ruta, String fechaVuelo, String horario,
                       String asiento, int totalPasajeros, String detallePasajeros,
                       String tarifaTipo, double tarifaBase, double impuestos,
                       String metodoPago, String estadoPago, String estadoReserva, String numeroTicket) {
        this.localizador = localizador;
        this.clienteNombre = clienteNombre;
        this.clienteCorreo = clienteCorreo;
        this.vueloNumero = vueloNumero;
        this.ruta = ruta;
        this.fechaVuelo = fechaVuelo;
        this.horario = horario;
        this.asiento = asiento;
        this.totalPasajeros = totalPasajeros;
        this.detallePasajeros = detallePasajeros;
        this.tarifaTipo = tarifaTipo;
        this.tarifaBase = tarifaBase;
        this.impuestos = impuestos;
        this.metodoPago = metodoPago;
        this.estadoPago = estadoPago;
        this.estadoReserva = estadoReserva;
        this.numeroTicket = numeroTicket;
    }

    public double getTotal() {
        return tarifaBase + impuestos;
    }

    public String getTotalFormateado() {
        return String.format("$%,.0f MXN", getTotal());
    }

    public String getVueloResumen() {
        return vueloNumero + " · " + ruta + " (" + totalPasajeros + " pax · " + asiento + ")";
    }

    public String getIdReservacion() { return idReservacion; }
    public void setIdReservacion(String idReservacion) { this.idReservacion = idReservacion; }

    public String getIdUsuario() { return idUsuario; }
    public void setIdUsuario(String idUsuario) { this.idUsuario = idUsuario; }

    public String getIdVuelo() { return idVuelo; }
    public void setIdVuelo(String idVuelo) { this.idVuelo = idVuelo; }

    public String getLocalizador() { return localizador; }
    public void setLocalizador(String localizador) { this.localizador = localizador; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public String getClienteCorreo() { return clienteCorreo; }
    public void setClienteCorreo(String clienteCorreo) { this.clienteCorreo = clienteCorreo; }

    public String getVueloNumero() { return vueloNumero; }
    public void setVueloNumero(String vueloNumero) { this.vueloNumero = vueloNumero; }

    public String getRuta() { return ruta; }
    public void setRuta(String ruta) { this.ruta = ruta; }

    public String getFechaVuelo() { return fechaVuelo; }
    public void setFechaVuelo(String fechaVuelo) { this.fechaVuelo = fechaVuelo; }

    public String getHorario() { return horario; }
    public void setHorario(String horario) { this.horario = horario; }

    public String getAsiento() { return asiento; }
    public void setAsiento(String asiento) { this.asiento = asiento; }

    public int getTotalPasajeros() { return totalPasajeros; }
    public void setTotalPasajeros(int totalPasajeros) { this.totalPasajeros = totalPasajeros; }

    public String getDetallePasajeros() { return detallePasajeros; }
    public void setDetallePasajeros(String detallePasajeros) { this.detallePasajeros = detallePasajeros; }

    public String getTarifaTipo() { return tarifaTipo; }
    public void setTarifaTipo(String tarifaTipo) { this.tarifaTipo = tarifaTipo; }

    public double getTarifaBase() { return tarifaBase; }
    public void setTarifaBase(double tarifaBase) { this.tarifaBase = tarifaBase; }

    public double getImpuestos() { return impuestos; }
    public void setImpuestos(double impuestos) { this.impuestos = impuestos; }

    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }

    public String getEstadoPago() { return estadoPago; }
    public void setEstadoPago(String estadoPago) { this.estadoPago = estadoPago; }

    public String getEstadoReserva() { return estadoReserva; }
    public void setEstadoReserva(String estadoReserva) { this.estadoReserva = estadoReserva; }

    public String getNumeroTicket() { return numeroTicket; }
    public void setNumeroTicket(String numeroTicket) { this.numeroTicket = numeroTicket; }
}