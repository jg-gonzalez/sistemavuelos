package com.udb.sistemavuelos.service;

import com.udb.sistemavuelos.model.Tripulacion;
import com.udb.sistemavuelos.repository.TripulacionRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class TripulacionService {
    private final TripulacionRepository tripulacionRepository;

    public TripulacionService(TripulacionRepository tripulacionRepository) {
        this.tripulacionRepository = tripulacionRepository;
    }

    public List<Tripulacion> findAll() {
        return tripulacionRepository.findAll();
    }

    public Optional<Tripulacion> findById(Long id) {
        return tripulacionRepository.findById(id);
    }

    public List<Tripulacion> findByAerolinea(Long aerolineaId) {
        return tripulacionRepository.findByAerolineaId(aerolineaId);
    }

    public List<Tripulacion> findByCargo(String cargo) {
        return tripulacionRepository.findByCargo(cargo);
    }

    public Tripulacion save(Tripulacion tripulacion) {
        return tripulacionRepository.save(tripulacion);
    }

    public void deleteById(Long id) {
        tripulacionRepository.deleteById(id);
    }

    public Long countTotalTripulacion() {
        return tripulacionRepository.countTotalTripulacion();
    }
}