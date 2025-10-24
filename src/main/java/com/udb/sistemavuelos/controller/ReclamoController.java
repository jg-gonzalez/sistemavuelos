package com.udb.sistemavuelos.controller;

import com.udb.sistemavuelos.model.*;
import com.udb.sistemavuelos.security.UsuarioPrincipal;
import com.udb.sistemavuelos.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/reclamos")
public class ReclamoController {

    @Autowired
    private ReclamoService reclamoService;

    @Autowired
    private ReservaService reservaService;

    @Autowired
    private UsuarioService usuarioService;

    // ==================== FORMULARIO NUEVO RECLAMO ====================
    @GetMapping("/nuevo")
    public String nuevoReclamoForm(@RequestParam Long reservaId,
                                   @AuthenticationPrincipal UsuarioPrincipal usuarioPrincipal,
                                   Model model) {
        try {
            // Verificar que la reserva pertenece al usuario
            Reserva reserva = reservaService.findById(reservaId)
                    .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));

            Usuario usuario = usuarioService.findByUsername(usuarioPrincipal.getUsername())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            if (!reserva.getUsuario().getId().equals(usuario.getId())) {
                model.addAttribute("error", "No tiene permisos para acceder a esta reserva");
                return "redirect:/reservas/mis-reservas";
            }

            // Verificar que la reserva está CONFIRMADA
            if (!"CONFIRMADA".equals(reserva.getEstado())) {
                model.addAttribute("error", "Solo puede generar reclamos para reservas confirmadas");
                return "redirect:/reservas/mis-reservas";
            }

            model.addAttribute("reserva", reserva);
            model.addAttribute("reclamo", new Reclamo());
            return "nuevo-reclamo";

        } catch (Exception e) {
            model.addAttribute("error", "Error: " + e.getMessage());
            return "redirect:/reservas/mis-reservas";
        }
    }

    // ==================== CREAR RECLAMO ====================
    @PostMapping("/nuevo")
    public String crearReclamo(@RequestParam Long reservaId,
                               @RequestParam String tipo,
                               @RequestParam String descripcion,
                               @AuthenticationPrincipal UsuarioPrincipal usuarioPrincipal,
                               Model model) {
        try {
            Reserva reserva = reservaService.findById(reservaId)
                    .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));

            Usuario usuario = usuarioService.findByUsername(usuarioPrincipal.getUsername())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            // Verificar permisos
            if (!reserva.getUsuario().getId().equals(usuario.getId())) {
                model.addAttribute("error", "No tiene permisos para esta acción");
                return "redirect:/reservas/mis-reservas";
            }

            // Crear reclamo
            Reclamo reclamo = reclamoService.createReclamo(tipo, descripcion, reserva, usuario);

            model.addAttribute("success", "Reclamo generado exitosamente. Código: " + reclamo.getCodigoReclamo());
            return "redirect:/reclamos/mis-reclamos";

        } catch (Exception e) {
            model.addAttribute("error", "Error al crear reclamo: " + e.getMessage());
            return "nuevo-reclamo";
        }
    }

    // ==================== MIS RECLAMOS ====================
    @GetMapping("/mis-reclamos")
    public String misReclamos(@AuthenticationPrincipal UsuarioPrincipal usuarioPrincipal, Model model) {
        try {
            Usuario usuario = usuarioService.findByUsername(usuarioPrincipal.getUsername())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            List<Reclamo> reclamos = reclamoService.findByUsuario(usuario.getId());
            model.addAttribute("reclamos", reclamos);
            return "mis-reclamos";

        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar reclamos: " + e.getMessage());
            return "mis-reclamos";
        }
    }

    // ==================== DETALLE RECLAMO ====================
    @GetMapping("/{id}")
    public String verReclamo(@PathVariable Long id,
                             @AuthenticationPrincipal UsuarioPrincipal usuarioPrincipal,
                             Model model) {
        try {
            Reclamo reclamo = reclamoService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Reclamo no encontrado"));

            // Verificar permisos (usuario o admin)
            Usuario usuario = usuarioService.findByUsername(usuarioPrincipal.getUsername())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            boolean isAdmin = "ADMIN".equals(usuario.getRol());
            boolean isOwner = reclamo.getUsuario().getId().equals(usuario.getId());

            if (!isAdmin && !isOwner) {
                model.addAttribute("error", "No tiene permisos para ver este reclamo");
                return "redirect:/reclamos/mis-reclamos";
            }

            model.addAttribute("reclamo", reclamo);
            return "detalle-reclamo";

        } catch (Exception e) {
            model.addAttribute("error", "Error: " + e.getMessage());
            return "redirect:/reclamos/mis-reclamos";
        }
    }
}