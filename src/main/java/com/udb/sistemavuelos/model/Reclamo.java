package com.udb.sistemavuelos.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reclamos")
public class Reclamo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String codigoReclamo;
    private String tipo; // CANCELACION, RETRASO, EQUIPAJE, SERVICIO
    private String descripcion;
    private String estado; // PENDIENTE, EN_REVISION, RESUELTO, RECHAZADO
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaResolucion;
    private String solucion;

    @ManyToOne
    @JoinColumn(name = "reserva_id")
    private Reserva reserva;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    public Reclamo() {}

    public Reclamo(String tipo, String descripcion, Reserva reserva, Usuario usuario) {
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.reserva = reserva;
        this.usuario = usuario;
        this.estado = "PENDIENTE";
        this.fechaCreacion = LocalDateTime.now();
        this.codigoReclamo = "REC" + System.currentTimeMillis();
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigoReclamo() { return codigoReclamo; }
    public void setCodigoReclamo(String codigoReclamo) { this.codigoReclamo = codigoReclamo; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public LocalDateTime getFechaResolucion() { return fechaResolucion; }
    public void setFechaResolucion(LocalDateTime fechaResolucion) { this.fechaResolucion = fechaResolucion; }
    public String getSolucion() { return solucion; }
    public void setSolucion(String solucion) { this.solucion = solucion; }
    public Reserva getReserva() { return reserva; }
    public void setReserva(Reserva reserva) { this.reserva = reserva; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
}