package com.udb.sistemavuelos.service;

import com.udb.sistemavuelos.model.Aerolinea;
import com.udb.sistemavuelos.repository.AerolineaRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class AerolineaService {
    private final AerolineaRepository aerolineaRepository;

    public AerolineaService(AerolineaRepository aerolineaRepository) {
        this.aerolineaRepository = aerolineaRepository;
    }

    public List<Aerolinea> findAll() {
        return aerolineaRepository.findAll();
    }

    public Optional<Aerolinea> findById(Long id) {
        return aerolineaRepository.findById(id);
    }

    public Optional<Aerolinea> findByNombre(String nombre) {
        return aerolineaRepository.findByNombre(nombre);
    }

    public Aerolinea save(Aerolinea aerolinea) {
        return aerolineaRepository.save(aerolinea);
    }

    public void deleteById(Long id) {
        aerolineaRepository.deleteById(id);
    }
}
