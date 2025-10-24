package com.udb.sistemavuelos.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "reservas")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String codigoReserva;

    @ManyToOne
    @JoinColumn(name = "vuelo_id")
    private Vuelo vuelo;

    @ManyToOne
    @JoinColumn(name = "pasajero_id")
    private Pasajero pasajero;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    private String tipoClase;

    private String estado;

    private Double precioTotal;

    private String metodoPago;

    private String observaciones;

    private LocalDateTime fechaReserva;

    private LocalDateTime fechaPago;

    // Constructor vacío (necesario para JPA)
    public Reserva() {
    }

    // Constructor para cuando solo se tiene lo mínimo (4 parámetros)
    public Reserva(Vuelo vuelo, Pasajero pasajero, Usuario usuario, String tipoClase) {
        this.vuelo = vuelo;
        this.pasajero = pasajero;
        this.usuario = usuario;
        this.tipoClase = tipoClase;
        this.fechaReserva = LocalDateTime.now();
        this.estado = "PENDIENTE";
        this.codigoReserva = generarCodigoReserva();
    }

    // Constructor completo con observaciones y precio
    public Reserva(Vuelo vuelo, Pasajero pasajero, Usuario usuario, String tipoClase, String observaciones, Double precioTotal) {
        this.vuelo = vuelo;
        this.pasajero = pasajero;
        this.usuario = usuario;
        this.tipoClase = tipoClase;
        this.observaciones = observaciones;
        this.precioTotal = precioTotal;
        this.fechaReserva = LocalDateTime.now();
        this.estado = "PENDIENTE";
        this.codigoReserva = generarCodigoReserva();
    }

    // Generador de código aleatorio
    private String generarCodigoReserva() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    // Getters y Setters
    public Long getId() { return id; }

    public String getCodigoReserva() { return codigoReserva; }

    public Vuelo getVuelo() { return vuelo; }
    public void setVuelo(Vuelo vuelo) { this.vuelo = vuelo; }

    public Pasajero getPasajero() { return pasajero; }
    public void setPasajero(Pasajero pasajero) { this.pasajero = pasajero; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public String getTipoClase() { return tipoClase; }
    public void setTipoClase(String tipoClase) { this.tipoClase = tipoClase; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Double getPrecioTotal() { return precioTotal; }
    public void setPrecioTotal(Double precioTotal) { this.precioTotal = precioTotal; }

    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public LocalDateTime getFechaReserva() { return fechaReserva; }
    public void setFechaReserva(LocalDateTime fechaReserva) { this.fechaReserva = fechaReserva; }

    public LocalDateTime getFechaPago() { return fechaPago; }
    public void setFechaPago(LocalDateTime fechaPago) { this.fechaPago = fechaPago; }
}
