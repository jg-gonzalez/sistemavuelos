package com.udb.sistemavuelos.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "aerolineas")
public class Aerolinea {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(unique = true)
    private String nombre;

    private String codigo;
    private String pais;
    private String telefono;
    private String email;

    @OneToMany(mappedBy = "aerolinea")
    private Set<Vuelo> vuelos = new HashSet<>();

    // Constructores, getters y setters...
    public Aerolinea() {}

    public Aerolinea(String nombre, String codigo, String pais, String telefono, String email) {
        this.nombre = nombre;
        this.codigo = codigo;
        this.pais = pais;
        this.telefono = telefono;
        this.email = email;
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getPais() { return pais; }
    public void setPais(String pais) { this.pais = pais; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Set<Vuelo> getVuelos() { return vuelos; }
    public void setVuelos(Set<Vuelo> vuelos) { this.vuelos = vuelos; }
}