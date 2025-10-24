package com.udb.sistemavuelos.controller;

import com.udb.sistemavuelos.model.Usuario;
import com.udb.sistemavuelos.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/registro")
    public String registro(Model model) {
        return "registro";
    }

    @PostMapping("/registro")
    public String registrarUsuario(@RequestParam String username,
                                   @RequestParam String password,
                                   @RequestParam String email,
                                   Model model) {
        try {
            if (usuarioService.existsByUsername(username)) {
                model.addAttribute("error", "El nombre de usuario ya existe");
                return "registro";
            }

            if (usuarioService.existsByEmail(email)) {
                model.addAttribute("error", "El email ya está registrado");
                return "registro";
            }

            // Siempre se registra como CLIENTE
            Usuario usuario = new Usuario(username, password, email, "CLIENTE");
            usuarioService.save(usuario);

            model.addAttribute("success", "Usuario registrado exitosamente. Ahora puedes iniciar sesión.");
            return "login";

        } catch (Exception e) {
            model.addAttribute("error", "Error al registrar usuario: " + e.getMessage());
            return "registro";
        }
    }

    @GetMapping("/inicio")
    public String inicio() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // Verificar si el usuario tiene rol de ADMIN
        boolean isAdmin = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_ADMIN"));

        if (isAdmin) {
            return "redirect:/admin/dashboard";
        } else {
            return "inicio-cliente";
        }
    }
}