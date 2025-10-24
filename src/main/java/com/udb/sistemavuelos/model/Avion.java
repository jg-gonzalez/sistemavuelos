package com.udb.sistemavuelos.model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "aviones")
public class Avion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String modelo;
    private String matricula;
    private Integer capacidadTotal;
    private Integer capacidadEjecutiva;
    private Integer capacidadPrimera;
    private String estado; // ACTIVO, MANTENIMIENTO, INACTIVO

    @ManyToOne
    @JoinColumn(name = "aerolinea_id")
    private Aerolinea aerolinea;

    @OneToMany(mappedBy = "avion")
    private Set<Vuelo> vuelos = new HashSet<>();

    public Avion() {}

    public Avion(String modelo, String matricula, Integer capacidadTotal, Aerolinea aerolinea) {
        this.modelo = modelo;
        this.matricula = matricula;
        this.capacidadTotal = capacidadTotal;
        this.aerolinea = aerolinea;
        this.estado = "ACTIVO";
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }
    public Integer getCapacidadTotal() { return capacidadTotal; }
    public void setCapacidadTotal(Integer capacidadTotal) { this.capacidadTotal = capacidadTotal; }
    public Integer getCapacidadEjecutiva() { return capacidadEjecutiva; }
    public void setCapacidadEjecutiva(Integer capacidadEjecutiva) { this.capacidadEjecutiva = capacidadEjecutiva; }
    public Integer getCapacidadPrimera() { return capacidadPrimera; }
    public void setCapacidadPrimera(Integer capacidadPrimera) { this.capacidadPrimera = capacidadPrimera; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Aerolinea getAerolinea() { return aerolinea; }
    public void setAerolinea(Aerolinea aerolinea) { this.aerolinea = aerolinea; }
    public Set<Vuelo> getVuelos() { return vuelos; }
    public void setVuelos(Set<Vuelo> vuelos) { this.vuelos = vuelos; }
}