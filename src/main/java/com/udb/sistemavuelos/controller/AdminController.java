package com.udb.sistemavuelos.controller;

import com.udb.sistemavuelos.model.*;
import com.udb.sistemavuelos.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private VueloService vueloService;

    @Autowired
    private ReservaService reservaService;

    @Autowired
    private ReclamoService reclamoService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PasajeroService pasajeroService;

    @Autowired
    private AvionService avionService;

    @Autowired
    private TripulacionService tripulacionService;

    @Autowired
    private AerolineaService aerolineaService;

    // --- DASHBOARD ---
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        try {
            // CONSULTAS OPTIMIZADAS - CORREGIDAS
            List<Vuelo> todosVuelos = vueloService.findAll();
            List<Reserva> todasReservas = reservaService.findAll();

            // Estadísticas del día - CORREGIDAS
            long vuelosHoy = todosVuelos.stream()
                    .filter(v -> v.getFechaHoraSalida() != null)
                    .filter(v -> v.getFechaHoraSalida().toLocalDate().equals(LocalDate.now()))
                    .count();

            long reservasHoy = todasReservas.stream()
                    .filter(r -> r.getFechaReserva() != null)
                    .filter(r -> r.getFechaReserva().toLocalDate().equals(LocalDate.now()))
                    .count();

            double ingresosHoy = todasReservas.stream()
                    .filter(r -> r.getFechaReserva() != null)
                    .filter(r -> r.getFechaReserva().toLocalDate().equals(LocalDate.now()))
                    .filter(r -> "CONFIRMADA".equals(r.getEstado()))
                    .mapToDouble(Reserva::getPrecioTotal)
                    .sum();

            // Totales generales
            model.addAttribute("totalVuelos", todosVuelos.size());
            model.addAttribute("vuelosHoy", vuelosHoy);
            model.addAttribute("totalReservas", todasReservas.size());
            model.addAttribute("reservasHoy", reservasHoy);
            model.addAttribute("reservasConfirmadas", reservaService.getTotalReservasConfirmadas());
            model.addAttribute("reservasCanceladas", reservaService.getTotalReservasCanceladas());
            model.addAttribute("reclamosPendientes", reclamoService.getReclamosPendientes());
            model.addAttribute("totalUsuarios", usuarioService.countTotalUsuarios());
            model.addAttribute("totalPasajeros", pasajeroService.countTotalPasajeros());
            model.addAttribute("ingresosHoy", ingresosHoy);
            model.addAttribute("totalAviones", avionService.countTotalAviones());
            model.addAttribute("totalTripulacion", tripulacionService.countTotalTripulacion());

            // Últimas reservas - CORREGIDO
            List<Reserva> ultimasReservas = todasReservas.stream()
                    .sorted((r1, r2) -> r2.getFechaReserva().compareTo(r1.getFechaReserva()))
                    .limit(5)
                    .collect(Collectors.toList());

            model.addAttribute("ultimasReservas", ultimasReservas);

            // Proximos vuelos - CORREGIDO
            List<Vuelo> proximosVuelos = todosVuelos.stream()
                    .filter(v -> v.getFechaHoraSalida() != null)
                    .filter(v -> v.getFechaHoraSalida().isAfter(LocalDateTime.now()))
                    .sorted(Comparator.comparing(Vuelo::getFechaHoraSalida))
                    .limit(5)
                    .collect(Collectors.toList());

            model.addAttribute("proximosVuelos", proximosVuelos);

            return "admin/dashboard";

        } catch (Exception e) {
            System.err.println("Error en dashboard: " + e.getMessage());
            e.printStackTrace();

            // Valores por defecto en caso de error
            setValoresPorDefectoDashboard(model);
            return "admin/dashboard";
        }
    }

    private void setValoresPorDefectoDashboard(Model model) {
        model.addAttribute("totalVuelos", 0);
        model.addAttribute("vuelosHoy", 0);
        model.addAttribute("totalReservas", 0);
        model.addAttribute("reservasHoy", 0);
        model.addAttribute("reservasConfirmadas", 0);
        model.addAttribute("reservasCanceladas", 0);
        model.addAttribute("reclamosPendientes", 0);
        model.addAttribute("totalUsuarios", 0);
        model.addAttribute("totalPasajeros", 0);
        model.addAttribute("ingresosHoy", 0.0);
        model.addAttribute("totalAviones", 0);
        model.addAttribute("totalTripulacion", 0);
        model.addAttribute("ultimasReservas", new ArrayList<>());
        model.addAttribute("proximosVuelos", new ArrayList<>());
    }

    // ========== GESTION DE AEROLINEAS =======================
    @GetMapping("/aerolineas")
    public String gestionAerolineas(Model model) {
        try {
            List<Aerolinea> aerolineas = aerolineaService.findAll();
            model.addAttribute("aerolineas", aerolineas);
            return "admin/aerolineas";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar aerolíneas: " + e.getMessage());
            return "admin/aerolineas";
        }
    }

    @PostMapping("/aerolineas")
    public String crearAerolinea(@ModelAttribute Aerolinea aerolinea) {
        aerolineaService.save(aerolinea);
        return "redirect:/admin/aerolineas";
    }

    // ========== GESTION DE AVIONES =======================
    @GetMapping("/aviones")
    public String gestionAviones(Model model) {
        try {
            List<Avion> aviones = avionService.findAll();
            List<Aerolinea> aerolineas = aerolineaService.findAll();
            model.addAttribute("aviones", aviones);
            model.addAttribute("aerolineas", aerolineas);
            return "admin/aviones";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar aviones: " + e.getMessage());
            return "admin/aviones";
        }
    }

    @PostMapping("/aviones")
    public String crearAvion(@ModelAttribute Avion avion, @RequestParam Long aerolineaId) {
        try {
            Aerolinea aerolinea = aerolineaService.findById(aerolineaId)
                    .orElseThrow(() -> new RuntimeException("Aerolínea no encontrada"));
            avion.setAerolinea(aerolinea);
            avionService.save(avion);
            return "redirect:/admin/aviones";
        } catch (Exception e) {
            return "redirect:/admin/aviones?error=" + e.getMessage();
        }
    }

    // ========== GESTION DE VUELOS =======================
    @GetMapping("/vuelos")
    public String gestionVuelos(Model model) {
        try {
            List<Vuelo> vuelos = vueloService.findAll();
            List<Aerolinea> aerolineas = aerolineaService.findAll();
            model.addAttribute("vuelos", vuelos);
            model.addAttribute("aerolineas", aerolineas);
            return "admin/vuelos";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar vuelos: " + e.getMessage());
            return "admin/vuelos";
        }
    }

    @PostMapping("/vuelos")
    public String crearVuelo(@ModelAttribute Vuelo vuelo,
                             @RequestParam Long aerolineaId,
                             @RequestParam String fechaHoraSalida) {
        try {
            Aerolinea aerolinea = aerolineaService.findById(aerolineaId)
                    .orElseThrow(() -> new RuntimeException("Aerolínea no encontrada"));

            vuelo.setAerolinea(aerolinea);
            vuelo.setFechaHoraSalida(LocalDateTime.parse(fechaHoraSalida));

            // Calcular fecha de llegada automáticamente
            if (vuelo.getDuracionMinutos() != null && vuelo.getFechaHoraSalida() != null) {
                vuelo.setFechaHoraLlegada(
                        vuelo.getFechaHoraSalida().plusMinutes(vuelo.getDuracionMinutos())
                );
            }

            vueloService.save(vuelo);
            return "redirect:/admin/vuelos";
        } catch (Exception e) {
            return "redirect:/admin/vuelos?error=" + e.getMessage();
        }
    }

    // ========== GESTION DE PASAJEROS =======================
    @GetMapping("/pasajeros")
    public String gestionPasajeros(Model model) {
        try {
            List<Pasajero> pasajeros = pasajeroService.findAll();
            model.addAttribute("pasajeros", pasajeros);
            return "admin/pasajeros";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar pasajeros: " + e.getMessage());
            return "admin/pasajeros";
        }
    }

    // ========== GESTION DE RECLAMOS =======================
    @GetMapping("/reclamos")
    public String gestionReclamos(Model model) {
        try {
            List<Reclamo> reclamos = reclamoService.findAll();
            model.addAttribute("reclamos", reclamos);
            model.addAttribute("reclamosPendientes", reclamoService.getReclamosPendientes());
            return "admin/reclamos";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar reclamos: " + e.getMessage());
            return "admin/reclamos";
        }
    }

    @PostMapping("/reclamos/{id}/resolver")
    public String resolverReclamo(@PathVariable Long id,
                                  @RequestParam String estado,
                                  @RequestParam String solucion) {
        try {
            reclamoService.actualizarEstado(id, estado, solucion);
            return "redirect:/admin/reclamos";
        } catch (Exception e) {
            return "redirect:/admin/reclamos?error=" + e.getMessage();
        }
    }

    // ========== GESTION DE USUARIOS =======================
    @GetMapping("/usuarios")
    public String gestionUsuarios(Model model) {
        try {
            List<Usuario> usuarios = usuarioService.findAll();
            model.addAttribute("usuarios", usuarios);
            return "admin/usuarios";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar usuarios: " + e.getMessage());
            return "admin/usuarios";
        }
    }

    // ========== GESTION DE TRIPULACION =======================
    @GetMapping("/tripulacion")
    public String gestionTripulacion(Model model) {
        try {
            List<Tripulacion> tripulacion = tripulacionService.findAll();
            List<Aerolinea> aerolineas = aerolineaService.findAll();
            model.addAttribute("tripulacion", tripulacion);
            model.addAttribute("aerolineas", aerolineas);
            return "admin/tripulacion";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar tripulación: " + e.getMessage());
            return "admin/tripulacion";
        }
    }

    @PostMapping("/tripulacion")
    public String crearTripulante(@ModelAttribute Tripulacion tripulacion,
                                  @RequestParam Long aerolineaId) {
        try {
            Aerolinea aerolinea = aerolineaService.findById(aerolineaId)
                    .orElseThrow(() -> new RuntimeException("Aerolínea no encontrada"));
            tripulacion.setAerolinea(aerolinea);
            tripulacionService.save(tripulacion);
            return "redirect:/admin/tripulacion";
        } catch (Exception e) {
            return "redirect:/admin/tripulacion?error=" + e.getMessage();
        }
    }

    // ========== GESTION DE RESERVAS (ADMIN) =======================
    @GetMapping("/reservas")
    public String gestionReservas(@RequestParam(required = false) String estado,
                                  @RequestParam(required = false) String usuario,
                                  @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fecha,
                                  Model model) {
        try {
            List<Reserva> reservas = reservaService.findAll();

            // Aplicar filtros
            if (estado != null && !estado.isEmpty()) {
                reservas = reservas.stream()
                        .filter(r -> estado.equals(r.getEstado()))
                        .collect(Collectors.toList());
            }

            if (usuario != null && !usuario.isEmpty()) {
                reservas = reservas.stream()
                        .filter(r -> r.getUsuario().getUsername().toLowerCase().contains(usuario.toLowerCase()))
                        .collect(Collectors.toList());
            }

            if (fecha != null) {
                reservas = reservas.stream()
                        .filter(r -> r.getFechaReserva().toLocalDate().equals(fecha))
                        .collect(Collectors.toList());
            }

            model.addAttribute("reservas", reservas);
            model.addAttribute("filtroEstado", estado);
            model.addAttribute("filtroUsuario", usuario);
            model.addAttribute("filtroFecha", fecha);
            return "admin/reservas";

        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar reservas: " + e.getMessage());
            return "admin/reservas";
        }
    }

    @GetMapping("/reservas/{id}")
    public String verDetalleReservaAdmin(@PathVariable Long id, Model model) {
        try {
            Reserva reserva = reservaService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));
            model.addAttribute("reserva", reserva);
            return "admin/detalle-reserva";
        } catch (Exception e) {
            model.addAttribute("error", "Error: " + e.getMessage());
            return "redirect:/admin/reservas";
        }
    }

    @PostMapping("/reservas/{id}/cancelar-admin")
    public String cancelarReservaAdmin(@PathVariable Long id, @RequestParam String motivo, Model model) {
        try {
            // Solo cancelar si hay una razón valida
            if (motivo == null || motivo.trim().isEmpty()) {
                model.addAttribute("error", "Debe especificar un motivo para la cancelación administrativa");
                return "redirect:/admin/reservas/" + id;
            }

            if (reservaService.cancelarReserva(id)) {
                // Aquí podrías registrar el motivo en un log o campo especial
                System.out.println("✔️ Reserva cancelada por admin. Motivo: " + motivo);
                model.addAttribute("success", "Reserva cancelada exitosamente");
            } else {
                model.addAttribute("error", "Error al cancelar la reserva");
            }
            return "redirect:/admin/reservas";

        } catch (Exception e) {
            model.addAttribute("error", "Error: " + e.getMessage());
            return "redirect:/admin/reservas";
        }
    }
}