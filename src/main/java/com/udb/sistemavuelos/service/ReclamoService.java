package com.udb.sistemavuelos.service;

import com.udb.sistemavuelos.model.Reclamo;
import com.udb.sistemavuelos.model.Reserva;
import com.udb.sistemavuelos.model.Usuario;
import com.udb.sistemavuelos.repository.ReclamoRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ReclamoService {
    private final ReclamoRepository reclamoRepository;

    public ReclamoService(ReclamoRepository reclamoRepository) {
        this.reclamoRepository = reclamoRepository;
    }

    public List<Reclamo> findAll() {
        return reclamoRepository.findAll();
    }

    public Optional<Reclamo> findById(Long id) {
        return reclamoRepository.findById(id);
    }

    public List<Reclamo> findByEstado(String estado) {
        return reclamoRepository.findByEstado(estado);
    }

    public List<Reclamo> findByUsuario(Long usuarioId) {
        return reclamoRepository.findByUsuarioId(usuarioId);
    }

    public Reclamo createReclamo(String tipo, String descripcion, Reserva reserva, Usuario usuario) {
        Reclamo reclamo = new Reclamo(tipo, descripcion, reserva, usuario);
        return reclamoRepository.save(reclamo);
    }

    public Reclamo actualizarEstado(Long reclamoId, String estado, String solucion) {
        Optional<Reclamo> reclamoOpt = reclamoRepository.findById(reclamoId);
        if (reclamoOpt.isPresent()) {
            Reclamo reclamo = reclamoOpt.get();
            reclamo.setEstado(estado);
            reclamo.setSolucion(solucion);
            if ("RESUELTO".equals(estado)) {
                reclamo.setFechaResolucion(LocalDateTime.now());
            }
            return reclamoRepository.save(reclamo);
        }
        return null;
    }

    public Long getReclamosPendientes() {
        return reclamoRepository.countReclamosPendientes();
    }

    public Long getReclamosResueltos() {
        return reclamoRepository.countByEstadoResuelto();
    }

    public List<Object[]> getReclamosPorTipo() {
        return reclamoRepository.countReclamosByTipo();
    }
}