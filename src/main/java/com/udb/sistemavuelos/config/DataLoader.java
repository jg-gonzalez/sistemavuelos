package com.udb.sistemavuelos.config;

import com.udb.sistemavuelos.model.Aerolinea;
import com.udb.sistemavuelos.model.Usuario;
import com.udb.sistemavuelos.model.Vuelo;
import com.udb.sistemavuelos.service.AerolineaService;
import com.udb.sistemavuelos.service.UsuarioService;
import com.udb.sistemavuelos.service.VueloService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataLoader.class);

    private final UsuarioService usuarioService;
    private final AerolineaService aerolineaService;
    private final VueloService vueloService;

    public DataLoader(UsuarioService usuarioService, AerolineaService aerolineaService, VueloService vueloService) {
        this.usuarioService = usuarioService;
        this.aerolineaService = aerolineaService;
        this.vueloService = vueloService;
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("Cargando datos iniciales...");
        try {
            if (!usuarioService.existsByUsername("admin")) {
                Usuario admin = new Usuario("admin", "admin123", "admin@sistema.com", "ADMIN");
                usuarioService.save(admin);
            }
            if (!usuarioService.existsByUsername("cliente1")) {
                Usuario cliente = new Usuario("cliente1", "cliente123", "cliente@test.com", "CLIENTE");
                usuarioService.save(cliente);
            }

            if (aerolineaService.findAll().isEmpty()) {
                Aerolinea a1 = new Aerolinea("Avianca", "AV", "Colombia", "123456789", "contacto@avianca.com");
                Aerolinea a2 = new Aerolinea("Copa Airlines", "CM", "Panama", "987654321", "info@copa.com");
                Aerolinea a3 = new Aerolinea("American Airlines", "AA", "USA", "555123456", "info@aa.com");
                aerolineaService.save(a1);
                aerolineaService.save(a2);
                aerolineaService.save(a3);

                // Crear vuelos de ejemplo
                if (vueloService.findAll().isEmpty()) {
                    Vuelo v1 = new Vuelo();
                    v1.setNumeroVuelo("AV001");
                    v1.setCiudadOrigen("San Salvador");
                    v1.setCiudadDestino("Miami");
                    v1.setFechaHoraSalida(LocalDateTime.now().plusHours(2));
                    v1.setDuracionMinutos(180);
                    v1.setTipoAvion("Boeing 737");
                    v1.setCapacidadTotal(150);
                    v1.setAsientosDisponibles(150);
                    v1.setEstado("PROGRAMADO");
                    v1.setTarifaEconomica(350.0);
                    v1.setTarifaEjecutiva(600.0);
                    v1.setTarifaPrimeraClase(900.0);
                    v1.setAerolinea(a1);
                    vueloService.save(v1);

                    Vuelo v2 = new Vuelo();
                    v2.setNumeroVuelo("CM202");
                    v2.setCiudadOrigen("San Salvador");
                    v2.setCiudadDestino("Ciudad de Mexico");
                    v2.setFechaHoraSalida(LocalDateTime.now().plusHours(4));
                    v2.setDuracionMinutos(120);
                    v2.setTipoAvion("Airbus A320");
                    v2.setCapacidadTotal(180);
                    v2.setAsientosDisponibles(180);
                    v2.setEstado("PROGRAMADO");
                    v2.setTarifaEconomica(250.0);
                    v2.setTarifaEjecutiva(450.0);
                    v2.setTarifaPrimeraClase(700.0);
                    v2.setAerolinea(a2);
                    vueloService.save(v2);

                    Vuelo v3 = new Vuelo();
                    v3.setNumeroVuelo("AA789");
                    v3.setCiudadOrigen("San Salvador");
                    v3.setCiudadDestino("Los Angeles");
                    v3.setFechaHoraSalida(LocalDateTime.now().plusHours(6));
                    v3.setDuracionMinutos(300);
                    v3.setTipoAvion("Boeing 777");
                    v3.setCapacidadTotal(300);
                    v3.setAsientosDisponibles(300);
                    v3.setEstado("PROGRAMADO");
                    v3.setTarifaEconomica(400.0);
                    v3.setTarifaEjecutiva(750.0);
                    v3.setTarifaPrimeraClase(1200.0);
                    v3.setAerolinea(a3);
                    vueloService.save(v3);
                }
            }

            logger.info("Datos iniciales cargados.");
        } catch (Exception e) {
            logger.error("Error cargando datos iniciales: {}", e.getMessage());
        }
    }
}
