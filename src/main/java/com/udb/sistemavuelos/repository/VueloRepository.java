package com.udb.sistemavuelos.repository;

import com.udb.sistemavuelos.model.Vuelo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VueloRepository extends JpaRepository<Vuelo, Long> {

    // ✅ CORREGIDO: Usa fechaHoraSalida en lugar de fechaSalida
    List<Vuelo> findByCiudadOrigenAndCiudadDestinoAndFechaHoraSalidaBetween(
            String origen,
            String destino,
            LocalDateTime fechaInicio,
            LocalDateTime fechaFin
    );
}