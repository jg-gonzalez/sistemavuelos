package com.udb.sistemavuelos.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "vuelos")
public class Vuelo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numeroVuelo;
    private String ciudadOrigen;
    private String ciudadDestino;
    private LocalDateTime fechaHoraSalida;
    private LocalDateTime fechaHoraLlegada;
    private Integer duracionMinutos;
    private String tipoAvion;
    private Integer capacidadTotal;
    private Integer asientosDisponibles;
    private Double tarifaEconomica;
    private Double tarifaEjecutiva;
    private Double tarifaPrimeraClase;
    private String estado;

    @ManyToOne
    @JoinColumn(name = "aerolinea_id")
    private Aerolinea aerolinea;

    @ManyToOne
    @JoinColumn(name = "avion_id")
    private Avion avion;

    @OneToMany(mappedBy = "vuelo")
    private Set<Reserva> reservas = new HashSet<>();

    public Vuelo() {
        this.estado = "PROGRAMADO";
        this.asientosDisponibles = 0;
    }

    public Vuelo(String numeroVuelo, String ciudadOrigen, String ciudadDestino,
                 LocalDateTime fechaHoraSalida, Integer duracionMinutos,
                 String tipoAvion, Integer capacidadTotal, Aerolinea aerolinea) {

        this.numeroVuelo = numeroVuelo;
        this.ciudadOrigen = ciudadOrigen;
        this.ciudadDestino = ciudadDestino;
        this.fechaHoraSalida = fechaHoraSalida;
        this.duracionMinutos = duracionMinutos;
        this.fechaHoraLlegada = fechaHoraSalida.plusMinutes(duracionMinutos);
        this.tipoAvion = tipoAvion;
        this.capacidadTotal = capacidadTotal;
        this.asientosDisponibles = capacidadTotal;
        this.estado = "PROGRAMADO";
        this.aerolinea = aerolinea;
    }

    // --- GETTERS Y SETTERS ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumeroVuelo() { return numeroVuelo; }
    public void setNumeroVuelo(String numeroVuelo) { this.numeroVuelo = numeroVuelo; }

    public String getCiudadOrigen() { return ciudadOrigen; }
    public void setCiudadOrigen(String ciudadOrigen) { this.ciudadOrigen = ciudadOrigen; }

    public String getCiudadDestino() { return ciudadDestino; }
    public void setCiudadDestino(String ciudadDestino) { this.ciudadDestino = ciudadDestino; }

    public LocalDateTime getFechaHoraSalida() { return fechaHoraSalida; }
    public void setFechaHoraSalida(LocalDateTime fechaHoraSalida) {
        this.fechaHoraSalida = fechaHoraSalida;
        if (duracionMinutos != null) {
            this.fechaHoraLlegada = fechaHoraSalida.plusMinutes(duracionMinutos);
        }
    }

    public LocalDateTime getFechaHoraLlegada() { return fechaHoraLlegada; }
    public void setFechaHoraLlegada(LocalDateTime fechaHoraLlegada) { this.fechaHoraLlegada = fechaHoraLlegada; }

    public Integer getDuracionMinutos() { return duracionMinutos; }
    public void setDuracionMinutos(Integer duracionMinutos) {
        this.duracionMinutos = duracionMinutos;
        if (fechaHoraSalida != null) {
            this.fechaHoraLlegada = fechaHoraSalida.plusMinutes(duracionMinutos);
        }
    }

    public String getTipoAvion() { return tipoAvion; }
    public void setTipoAvion(String tipoAvion) { this.tipoAvion = tipoAvion; }

    public Integer getCapacidadTotal() { return capacidadTotal; }
    public void setCapacidadTotal(Integer capacidadTotal) {
        this.capacidadTotal = capacidadTotal;
        if (this.asientosDisponibles == null) {
            this.asientosDisponibles = capacidadTotal;
        }
    }

    public Integer getAsientosDisponibles() { return asientosDisponibles != null ? asientosDisponibles : 0; }
    public void setAsientosDisponibles(Integer asientosDisponibles) {
        this.asientosDisponibles = asientosDisponibles != null ? asientosDisponibles : 0;
    }

    public Double getTarifaEconomica() { return tarifaEconomica; }
    public void setTarifaEconomica(Double tarifaEconomica) { this.tarifaEconomica = tarifaEconomica; }

    public Double getTarifaEjecutiva() { return tarifaEjecutiva; }
    public void setTarifaEjecutiva(Double tarifaEjecutiva) { this.tarifaEjecutiva = tarifaEjecutiva; }

    public Double getTarifaPrimeraClase() { return tarifaPrimeraClase; }
    public void setTarifaPrimeraClase(Double tarifaPrimeraClase) { this.tarifaPrimeraClase = tarifaPrimeraClase; }

    public String getEstado() { return estado != null ? estado : "PROGRAMADO"; }
    public void setEstado(String estado) { this.estado = estado != null ? estado : "PROGRAMADO"; }

    public Aerolinea getAerolinea() { return aerolinea; }
    public void setAerolinea(Aerolinea aerolinea) { this.aerolinea = aerolinea; }

    public Avion getAvion() { return avion; }
    public void setAvion(Avion avion) { this.avion = avion; }

    public Set<Reserva> getReservas() { return reservas; }
    public void setReservas(Set<Reserva> reservas) { this.reservas = reservas; }
}
