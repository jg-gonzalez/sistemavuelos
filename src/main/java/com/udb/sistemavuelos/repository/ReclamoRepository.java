package com.udb.sistemavuelos.repository;

import com.udb.sistemavuelos.model.Reclamo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReclamoRepository extends JpaRepository<Reclamo, Long> {
    List<Reclamo> findByEstado(String estado);
    List<Reclamo> findByUsuarioId(Long usuarioId);
    List<Reclamo> findByTipo(String tipo);

    @Query("SELECT COUNT(r) FROM Reclamo r WHERE r.estado = 'PENDIENTE'")
    Long countReclamosPendientes();

    @Query("SELECT COUNT(r) FROM Reclamo r WHERE r.estado = 'RESUELTO'")
    Long countByEstadoResuelto();

    @Query("SELECT r.tipo, COUNT(r) FROM Reclamo r GROUP BY r.tipo")
    List<Object[]> countReclamosByTipo();
}