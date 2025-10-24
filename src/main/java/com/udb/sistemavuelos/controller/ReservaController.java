package com.udb.sistemavuelos.controller;

import com.udb.sistemavuelos.model.*;
import com.udb.sistemavuelos.security.UsuarioPrincipal;
import com.udb.sistemavuelos.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/reservas")
public class ReservaController {

    @Autowired private ReservaService reservaService;
    @Autowired private VueloService vueloService;
    @Autowired private PasajeroService pasajeroService;
    @Autowired private UsuarioService usuarioService;

    @GetMapping("/nueva")
    public String nuevaReservaForm(@RequestParam Long vueloId, Model model, RedirectAttributes redirectAttributes) {
        try {
            Optional<Vuelo> vueloOpt = vueloService.findById(vueloId);
            if (vueloOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Vuelo no encontrado");
                return "redirect:/vuelos/buscar";
            }

            Vuelo vuelo = vueloOpt.get();
            if (vuelo.getAsientosDisponibles() == null || vuelo.getAsientosDisponibles() <= 0) {
                redirectAttributes.addFlashAttribute("error", "No hay asientos disponibles para este vuelo");
                return "redirect:/vuelos/buscar";
            }

            model.addAttribute("vuelo", vuelo);
            model.addAttribute("pasajero", new Pasajero());
            return "nueva-reserva";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al cargar el vuelo: " + e.getMessage());
            return "redirect:/vuelos/buscar";
        }
    }

    @PostMapping("/nueva")
    public String crearReserva(@RequestParam Long vueloId,
                               @ModelAttribute Pasajero pasajero,
                               @RequestParam String tipoClase,
                               @RequestParam(required = false) String observaciones,
                               @AuthenticationPrincipal UsuarioPrincipal usuarioPrincipal,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        try {
            // Validar datos requeridos
            if (pasajero.getNombreCompleto() == null || pasajero.getNombreCompleto().trim().isEmpty() ||
                    pasajero.getNumeroPasaporte() == null || pasajero.getNumeroPasaporte().trim().isEmpty()) {
                model.addAttribute("error", "Nombre completo y número de pasaporte son obligatorios");
                Vuelo vuelo = vueloService.findById(vueloId).orElse(null);
                model.addAttribute("vuelo", vuelo);
                model.addAttribute("pasajero", pasajero);
                return "nueva-reserva";
            }

            Vuelo vuelo = vueloService.findById(vueloId)
                    .orElseThrow(() -> new RuntimeException("Vuelo no encontrado"));

            Usuario usuario = usuarioService.findByUsername(usuarioPrincipal.getUsername())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            // Buscar o crear pasajero
            Optional<Pasajero> pasajeroExistente = pasajeroService.findByPasaporte(pasajero.getNumeroPasaporte());
            if (pasajeroExistente.isPresent()) {
                pasajero = pasajeroExistente.get();
            } else {
                pasajero = pasajeroService.save(pasajero);
            }

            // Crear reserva
            Reserva reserva = reservaService.crearReserva(vuelo, pasajero, usuario, tipoClase, observaciones);

            // ✅ Cargar relaciones para evitar LazyInitializationException
            Reserva reservaConRelaciones = reservaService.findByIdWithRelations(reserva.getId())
                    .orElseThrow(() -> new RuntimeException("Error al cargar reserva"));

            model.addAttribute("reserva", reservaConRelaciones);
            model.addAttribute("success", "Reserva creada exitosamente. Estado: " + reserva.getEstado());

            return "confirmacion-reserva";

        } catch (Exception e) {
            model.addAttribute("error", "Error al crear la reserva: " + e.getMessage());
            try {
                Vuelo vuelo = vueloService.findById(vueloId).orElse(null);
                model.addAttribute("vuelo", vuelo);
                model.addAttribute("pasajero", pasajero);
            } catch (Exception ex) {
                // Ignorar error secundario
            }
            return "nueva-reserva";
        }
    }

    @PostMapping("/{id}/confirmar")
    public String confirmarReserva(@PathVariable Long id,
                                   @RequestParam String metodoPago,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        try {
            Reserva reserva = reservaService.confirmarReserva(id, metodoPago);
            if (reserva != null) {
                // ✅ Cargar relaciones completas
                Reserva reservaConRelaciones = reservaService.findByIdWithRelations(id)
                        .orElseThrow(() -> new RuntimeException("Error al cargar reserva confirmada"));

                model.addAttribute("reserva", reservaConRelaciones);
                model.addAttribute("success", "¡Pago confirmado! Su reserva ha sido completada.");
                return "confirmacion-reserva";
            } else {
                redirectAttributes.addFlashAttribute("error", "No se pudo procesar el pago o la reserva no existe.");
                return "redirect:/reservas/mis-reservas";
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al confirmar la reserva: " + e.getMessage());
            return "redirect:/reservas/mis-reservas";
        }
    }

    @PostMapping("/{id}/cancelar")
    public String cancelarReserva(@PathVariable Long id,
                                  @AuthenticationPrincipal UsuarioPrincipal usuarioPrincipal,
                                  RedirectAttributes redirectAttributes) {
        try {
            Optional<Reserva> reservaOpt = reservaService.findById(id);
            if (reservaOpt.isPresent()) {
                Reserva reserva = reservaOpt.get();
                Usuario usuario = usuarioService.findByUsername(usuarioPrincipal.getUsername())
                        .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

                if (!reserva.getUsuario().getId().equals(usuario.getId())) {
                    redirectAttributes.addFlashAttribute("error", "No tiene permisos para cancelar esta reserva");
                    return "redirect:/reservas/mis-reservas";
                }
            }

            if (reservaService.cancelarReserva(id)) {
                redirectAttributes.addFlashAttribute("success", "Reserva cancelada exitosamente");
            } else {
                redirectAttributes.addFlashAttribute("error", "Error al cancelar la reserva");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al cancelar la reserva: " + e.getMessage());
        }
        return "redirect:/reservas/mis-reservas";
    }

    @GetMapping("/mis-reservas")
    public String misReservas(@AuthenticationPrincipal UsuarioPrincipal usuarioPrincipal, Model model) {
        try {
            Usuario usuario = usuarioService.findByUsername(usuarioPrincipal.getUsername())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            // ✅ Usar método que carga relaciones
            List<Reserva> reservas = reservaService.findByUsuarioIdWithRelations(usuario.getId());
            model.addAttribute("reservas", reservas);

        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar reservas: " + e.getMessage());
        }
        return "mis-reservas";
    }

    @GetMapping("/{id}")
    public String detalleReserva(@PathVariable Long id, Model model) {
        try {
            // ✅ Cargar con relaciones
            Optional<Reserva> reservaOpt = reservaService.findByIdWithRelations(id);
            if (reservaOpt.isPresent()) {
                model.addAttribute("reserva", reservaOpt.get());
                return "detalle-reserva";
            } else {
                model.addAttribute("error", "Reserva no encontrada");
                return "redirect:/reservas/mis-reservas";
            }
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar reserva: " + e.getMessage());
            return "redirect:/reservas/mis-reservas";
        }
    }
}