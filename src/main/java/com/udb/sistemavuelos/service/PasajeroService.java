package com.udb.sistemavuelos.service;

import com.udb.sistemavuelos.model.Pasajero;
import com.udb.sistemavuelos.repository.PasajeroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class PasajeroService {
    @Autowired
    private PasajeroRepository pasajeroRepository;

    public List<Pasajero> findAll() {
        return pasajeroRepository.findAll();
    }

    public Optional<Pasajero> findById(Long id) {
        return pasajeroRepository.findById(id);
    }

    public Optional<Pasajero> findByPasaporte(String numeroPasaporte) {
        return pasajeroRepository.findByNumeroPasaporte(numeroPasaporte);
    }

    public Pasajero save(Pasajero pasajero) {
        return pasajeroRepository.save(pasajero);
    }

    public void deleteById(Long id) {
        pasajeroRepository.deleteById(id);
    }

    public Long countTotalPasajeros() {
        return pasajeroRepository.countTotalPasajeros();
    }
}