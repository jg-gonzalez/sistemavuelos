package com.udb.sistemavuelos.repository;

import com.udb.sistemavuelos.model.Tripulacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TripulacionRepository extends JpaRepository<Tripulacion, Long> {
    List<Tripulacion> findByAerolineaId(Long aerolineaId);
    List<Tripulacion> findByCargo(String cargo);
    List<Tripulacion> findByEstado(String estado);

    @Query("SELECT COUNT(t) FROM Tripulacion t")
    Long countTotalTripulacion();
}