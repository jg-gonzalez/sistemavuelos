package com.udb.sistemavuelos.service;

import com.udb.sistemavuelos.model.Reserva;
import com.udb.sistemavuelos.model.Vuelo;
import com.udb.sistemavuelos.model.Pasajero;
import com.udb.sistemavuelos.model.Usuario;
import com.udb.sistemavuelos.repository.ReservaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ReservaService {

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private VueloService vueloService;

    @Autowired
    private PasajeroService pasajeroService;

    // ==============================
    // Métodos de búsqueda
    // ==============================

    public List<Reserva> findAll() {
        try {
            return reservaRepository.findAllWithRelations();
        } catch (Exception e) {
            return reservaRepository.findAll();
        }
    }

    public Optional<Reserva> findById(Long id) {
        return reservaRepository.findById(id);
    }

    public Optional<Reserva> findByCodigoReserva(String codigo) {
        return reservaRepository.findByCodigoReserva(codigo);
    }

    public List<Reserva> findByUsuarioId(Long usuarioId) {
        return reservaRepository.findByUsuarioId(usuarioId);
    }

    // ✅ NUEVOS MÉTODOS CON RELACIONES CARGADAS
    public Optional<Reserva> findByIdWithRelations(Long id) {
        return reservaRepository.findByIdWithRelations(id);
    }

    public List<Reserva> findByUsuarioIdWithRelations(Long usuarioId) {
        return reservaRepository.findByUsuarioIdWithRelations(usuarioId);
    }

    // ==============================
    // Estadísticas
    // ==============================

    public Long getTotalReservasConfirmadas() {
        try { return reservaRepository.countReservasConfirmadas(); } catch (Exception e) { return 0L; }
    }

    public Long getTotalReservasCanceladas() {
        try { return reservaRepository.countReservasCanceladas(); } catch (Exception e) { return 0L; }
    }

    public Long getReservasHoy() {
        try { return reservaRepository.countReservasHoy(); } catch (Exception e) { return 0L; }
    }

    public Double getIngresosHoy() {
        try { return reservaRepository.sumIngresosHoy(); } catch (Exception e) { return 0.0; }
    }

    public Double getIngresosTotales() {
        try { return reservaRepository.sumIngresosTotales(); } catch (Exception e) { return 0.0; }
    }

    public List<Reserva> findUltimasReservas(int limit) {
        try { return reservaRepository.findUltimasReservas(limit); } catch (Exception e) { return reservaRepository.findAll(); }
    }

    // ==============================
    // Creación de reservas
    // ==============================

    // Crear reserva (sin observaciones)
    public Reserva crearReserva(Vuelo vuelo, Pasajero pasajero, Usuario usuario, String tipoClase) {
        Reserva reserva = new Reserva(vuelo, pasajero, usuario, tipoClase);
        Double precio = calcularPrecio(vuelo, tipoClase);
        reserva.setPrecioTotal(precio);
        reserva.setFechaReserva(LocalDateTime.now());
        return reservaRepository.save(reserva);
    }

    // Crear reserva (con observaciones)
    public Reserva crearReserva(Vuelo vuelo, Pasajero pasajero, Usuario usuario, String tipoClase, String observaciones) {
        Reserva reserva = new Reserva(vuelo, pasajero, usuario, tipoClase);
        reserva.setObservaciones(observaciones);
        Double precio = calcularPrecio(vuelo, tipoClase);
        reserva.setPrecioTotal(precio);
        reserva.setFechaReserva(LocalDateTime.now());
        return reservaRepository.save(reserva);
    }

    // ==============================
    // Confirmar o cancelar reservas
    // ==============================

    // Confirmar reserva: intenta decrementar asientos y marca confirmada
    public Reserva confirmarReserva(Long reservaId, String metodoPago) {
        Optional<Reserva> reservaOpt = reservaRepository.findById(reservaId);
        if (reservaOpt.isPresent()) {
            Reserva reserva = reservaOpt.get();
            Long vueloId = reserva.getVuelo().getId();
            if (vueloService.actualizarAsientosDisponibles(vueloId, 1)) {
                reserva.setEstado("CONFIRMADA");
                reserva.setMetodoPago(metodoPago);
                reserva.setFechaPago(LocalDateTime.now());
                return reservaRepository.save(reserva);
            }
        }
        return null;
    }

    public boolean cancelarReserva(Long reservaId) {
        Optional<Reserva> reservaOpt = reservaRepository.findById(reservaId);
        if (reservaOpt.isPresent()) {
            Reserva reserva = reservaOpt.get();
            reserva.setEstado("CANCELADA");
            // liberar asiento
            Vuelo vuelo = reserva.getVuelo();
            Integer asientos = vuelo.getAsientosDisponibles() != null ? vuelo.getAsientosDisponibles() : (vuelo.getCapacidadTotal() != null ? vuelo.getCapacidadTotal() : 0);
            vuelo.setAsientosDisponibles(asientos + 1);
            reservaRepository.save(reserva);
            return true;
        }
        return false;
    }

    // ==============================
    // Utilidades
    // ==============================

    private Double calcularPrecio(Vuelo vuelo, String tipoClase) {
        if (tipoClase == null) return vuelo.getTarifaEconomica();
        switch (tipoClase.toUpperCase()) {
            case "EJECUTIVA": return vuelo.getTarifaEjecutiva();
            case "PRIMERA": return vuelo.getTarifaPrimeraClase();
            default: return vuelo.getTarifaEconomica();
        }
    }
}
