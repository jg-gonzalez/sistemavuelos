package com.udb.sistemavuelos.controller;

import com.udb.sistemavuelos.model.Vuelo;
import com.udb.sistemavuelos.service.VueloService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Controller
@RequestMapping("/vuelos")
public class VueloController {

    private final VueloService vueloService;

    public VueloController(VueloService vueloService) {
        this.vueloService = vueloService;
    }

    @GetMapping("/buscar")
    public String buscarVuelosForm(Model model) {
        model.addAttribute("origen", "");
        model.addAttribute("destino", "");
        model.addAttribute("fecha", LocalDate.now());
        return "buscar-vuelos";
    }

    @PostMapping("/buscar")
    public String buscarVuelos(@RequestParam String origen,
                               @RequestParam String destino,
                               @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fecha,
                               Model model) {

        if (origen == null || origen.trim().isEmpty() ||
                destino == null || destino.trim().isEmpty() || fecha == null) {

            model.addAttribute("error", "Por favor complete todos los campos requeridos");
            model.addAttribute("origen", origen);
            model.addAttribute("destino", destino);
            model.addAttribute("fecha", fecha);
            return "buscar-vuelos";
        }

        origen = origen.trim();
        destino = destino.trim();

        // Conversión de LocalDate a rango de LocalDateTime (inicio y fin del día)
        LocalDateTime fechaInicio = fecha.atStartOfDay();
        LocalDateTime fechaFin = fecha.atTime(LocalTime.MAX);

        List<Vuelo> vuelos = vueloService.buscarVuelosDisponibles(origen, destino, fechaInicio, fechaFin);

        model.addAttribute("vuelos", vuelos);
        model.addAttribute("origen", origen);
        model.addAttribute("destino", destino);
        model.addAttribute("fecha", fecha);

        if (vuelos.isEmpty()) {
            model.addAttribute("info", "No se encontraron vuelos. Intente con otros parámetros.");
        }

        return "resultados-vuelos";
    }

    @GetMapping("/disponibles")
    public String listarVuelosDisponibles(Model model) {
        List<Vuelo> vuelos = vueloService.findAll()
                .stream()
                .filter(v -> v.getAsientosDisponibles() != null && v.getAsientosDisponibles() > 0)
                .toList();
        model.addAttribute("vuelos", vuelos);
        return "vuelos-disponibles";
    }

    @GetMapping("/{id}")
    public String verVuelo(@PathVariable Long id, Model model) {
        Vuelo vuelo = vueloService.findById(id)
                .orElseThrow(() -> new RuntimeException("Vuelo no encontrado"));
        model.addAttribute("vuelo", vuelo);
        return "detalle-vuelo";
    }
}
