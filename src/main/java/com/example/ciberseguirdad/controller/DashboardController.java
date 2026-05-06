package com.example.ciberseguirdad.controller;

import com.example.ciberseguirdad.repository.UserRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final UserRepository userRepository;

    public DashboardController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Muestra el dashboard del usuario autenticado.
     *
     * Spring Security garantiza que solo usuarios con sesión activa lleguen aquí.
     * Si no hay sesión → Spring Security redirige automáticamente a /login
     * (configurado en SecurityConfig con .anyRequest().authenticated()).
     *
     * @param userDetails datos del usuario autenticado inyectados por Spring Security
     * @param model       modelo de Thymeleaf para pasar datos a la vista
     */
    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails,
                            Model model) {

        String username = userDetails.getUsername();
        model.addAttribute("username", username);

        // Obtener datos completos del usuario desde la BD para mostrar info adicional
        // (email, fecha de creación, etc.) si la vista lo requiere.
        userRepository.findByUsername(username).ifPresent(user -> {
            model.addAttribute("email", user.getEmail());
            model.addAttribute("createdAt", user.getCreatedAt());
        });

        return "dashboard/index";
    }
}