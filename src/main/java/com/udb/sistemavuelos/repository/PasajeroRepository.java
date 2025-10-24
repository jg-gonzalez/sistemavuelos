package com.udb.sistemavuelos.repository;

import com.udb.sistemavuelos.model.Pasajero;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PasajeroRepository extends JpaRepository<Pasajero, Long> {
    Optional<Pasajero> findByNumeroPasaporte(String numeroPasaporte);

    @Query("SELECT COUNT(p) FROM Pasajero p")
    Long countTotalPasajeros();
}