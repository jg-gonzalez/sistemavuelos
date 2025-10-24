package com.udb.sistemavuelos.service;

import com.udb.sistemavuelos.model.Avion;
import com.udb.sistemavuelos.repository.AvionRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class AvionService {
    private final AvionRepository avionRepository;

    public AvionService(AvionRepository avionRepository) {
        this.avionRepository = avionRepository;
    }

    public List<Avion> findAll() {
        return avionRepository.findAll();
    }

    public Optional<Avion> findById(Long id) {
        return avionRepository.findById(id);
    }

    public List<Avion> findByAerolinea(Long aerolineaId) {
        return avionRepository.findByAerolineaId(aerolineaId);
    }

    public List<Avion> findByEstado(String estado) {
        return avionRepository.findByEstado(estado);
    }

    public Avion save(Avion avion) {
        return avionRepository.save(avion);
    }

    public void deleteById(Long id) {
        avionRepository.deleteById(id);
    }

    public Long countTotalAviones() {
        return avionRepository.countTotalAviones();
    }
}