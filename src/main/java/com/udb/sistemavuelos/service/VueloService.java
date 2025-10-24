package com.udb.sistemavuelos.service;

import com.udb.sistemavuelos.model.Vuelo;
import com.udb.sistemavuelos.repository.VueloRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class VueloService {

    private final VueloRepository vueloRepository;

    public VueloService(VueloRepository vueloRepository) {
        this.vueloRepository = vueloRepository;
    }

    public List<Vuelo> findAll() {
        return vueloRepository.findAll();
    }

    public Optional<Vuelo> findById(Long id) {
        return vueloRepository.findById(id);
    }

    public Vuelo save(Vuelo vuelo) {
        return vueloRepository.save(vuelo);
    }

    public void deleteById(Long id) {
        vueloRepository.deleteById(id);
    }

    public List<Vuelo> buscarVuelosDisponibles(String origen, String destino,
                                               LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        return vueloRepository.findByCiudadOrigenAndCiudadDestinoAndFechaHoraSalidaBetween(
                origen, destino, fechaInicio, fechaFin);
    }

    public boolean actualizarAsientosDisponibles(Long vueloId, int cantidad) {
        Optional<Vuelo> vueloOpt = vueloRepository.findById(vueloId);
        if (vueloOpt.isPresent()) {
            Vuelo vuelo = vueloOpt.get();
            int disponibles = vuelo.getAsientosDisponibles() != null ? vuelo.getAsientosDisponibles() : 0;

            if (disponibles < cantidad) {
                return false;
            }

            vuelo.setAsientosDisponibles(disponibles - cantidad);
            vueloRepository.save(vuelo);
            return true;
        }
        return false;
    }
}