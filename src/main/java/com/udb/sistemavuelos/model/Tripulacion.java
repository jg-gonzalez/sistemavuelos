package com.udb.sistemavuelos.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "tripulacion")
public class Tripulacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombreCompleto;
    private String cargo; // PILOTO, COPILOTO, AZAFATA, INGENIERO
    private String licencia;
    private LocalDate fechaContratacion;
    private String estado; // ACTIVO, LICENCIA, INACTIVO

    @ManyToOne
    @JoinColumn(name = "aerolinea_id")
    private Aerolinea aerolinea;

    public Tripulacion() {}

    public Tripulacion(String nombreCompleto, String cargo, String licencia, Aerolinea aerolinea) {
        this.nombreCompleto = nombreCompleto;
        this.cargo = cargo;
        this.licencia = licencia;
        this.aerolinea = aerolinea;
        this.fechaContratacion = LocalDate.now();
        this.estado = "ACTIVO";
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }
    public String getLicencia() { return licencia; }
    public void setLicencia(String licencia) { this.licencia = licencia; }
    public LocalDate getFechaContratacion() { return fechaContratacion; }
    public void setFechaContratacion(LocalDate fechaContratacion) { this.fechaContratacion = fechaContratacion; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Aerolinea getAerolinea() { return aerolinea; }
    public void setAerolinea(Aerolinea aerolinea) { this.aerolinea = aerolinea; }
}