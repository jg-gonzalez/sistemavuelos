package com.udb.sistemavuelos.repository;

import com.udb.sistemavuelos.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    Optional<Reserva> findByCodigoReserva(String codigoReserva);

    // ✅ OPTIMIZADO: JOIN FETCH para evitar N+1
    @Query("SELECT DISTINCT r FROM Reserva r " +
            "LEFT JOIN FETCH r.vuelo v " +
            "LEFT JOIN FETCH v.aerolinea " +
            "LEFT JOIN FETCH r.pasajero " +
            "LEFT JOIN FETCH r.usuario")
    List<Reserva> findAllWithRelations();

    // ✅ NUEVO: Buscar por ID con relaciones
    @Query("SELECT r FROM Reserva r " +
            "LEFT JOIN FETCH r.vuelo v " +
            "LEFT JOIN FETCH v.aerolinea " +
            "LEFT JOIN FETCH r.pasajero " +
            "LEFT JOIN FETCH r.usuario " +
            "WHERE r.id = :id")
    Optional<Reserva> findByIdWithRelations(@Param("id") Long id);

    // ✅ ACTUALIZADO: Buscar por usuario con relaciones
    @Query("SELECT r FROM Reserva r " +
            "LEFT JOIN FETCH r.vuelo v " +
            "LEFT JOIN FETCH v.aerolinea " +
            "LEFT JOIN FETCH r.pasajero " +
            "WHERE r.usuario.id = :usuarioId " +
            "ORDER BY r.fechaReserva DESC")
    List<Reserva> findByUsuarioIdWithRelations(@Param("usuarioId") Long usuarioId);

    // ✅ MÉTODO EXISTENTE (mantener para compatibilidad)
    @Query("SELECT r FROM Reserva r LEFT JOIN FETCH r.vuelo LEFT JOIN FETCH r.pasajero WHERE r.usuario.id = :usuarioId")
    List<Reserva> findByUsuarioId(@Param("usuarioId") Long usuarioId);

    List<Reserva> findByEstado(String estado);

    // Consultas optimizadas para dashboard
    @Query("SELECT COUNT(r) FROM Reserva r WHERE r.estado = 'CONFIRMADA'")
    Long countReservasConfirmadas();

    @Query("SELECT COUNT(r) FROM Reserva r WHERE r.estado = 'CANCELADA'")
    Long countReservasCanceladas();

    @Query("SELECT COUNT(r) FROM Reserva r WHERE DATE(r.fechaReserva) = CURRENT_DATE")
    Long countReservasHoy();

    @Query("SELECT COALESCE(SUM(r.precioTotal), 0) FROM Reserva r WHERE DATE(r.fechaReserva) = CURRENT_DATE AND r.estado = 'CONFIRMADA'")
    Double sumIngresosHoy();

    @Query("SELECT COALESCE(SUM(r.precioTotal), 0) FROM Reserva r WHERE r.estado = 'CONFIRMADA'")
    Double sumIngresosTotales();

    @Query("SELECT r FROM Reserva r " +
            "LEFT JOIN FETCH r.vuelo " +
            "LEFT JOIN FETCH r.pasajero " +
            "ORDER BY r.fechaReserva DESC LIMIT :limit")
    List<Reserva> findUltimasReservas(@Param("limit") int limit);

    @Query("SELECT r FROM Reserva r WHERE r.vuelo.id = :vueloId")
    List<Reserva> findByVueloId(@Param("vueloId") Long vueloId);
}