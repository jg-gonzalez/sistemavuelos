package com.udb.sistemavuelos.repository;

import com.udb.sistemavuelos.model.Avion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AvionRepository extends JpaRepository<Avion, Long> {
    List<Avion> findByAerolineaId(Long aerolineaId);
    List<Avion> findByEstado(String estado);
    List<Avion> findByModeloContainingIgnoreCase(String modelo);

    @Query("SELECT COUNT(a) FROM Avion a")
    Long countTotalAviones();
}