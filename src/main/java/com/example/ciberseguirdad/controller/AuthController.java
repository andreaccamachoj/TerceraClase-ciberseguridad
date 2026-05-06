package com.example.ciberseguirdad.controller;

import com.example.ciberseguirdad.dto.LoginForm;
import com.example.ciberseguirdad.dto.RegisterForm;
import com.example.ciberseguirdad.exception.EmailAlreadyExistsException;
import com.example.ciberseguirdad.exception.PasswordMismatchException;
import com.example.ciberseguirdad.exception.UsernameAlreadyExistsException;
import com.example.ciberseguirdad.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserService userService;

    // Lee el flag del application.properties y lo inyecta aquí
    // Si la propiedad no existe, el valor por defecto es false
    @Value("${captcha.disabled:false}")
    private boolean captchaDisabled;
    @Value("${turnstile.site-key}")
    private String turnstileSiteKey;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("loginForm", new LoginForm());
        model.addAttribute("captchaDisabled", captchaDisabled);
        model.addAttribute("turnstileSiteKey", turnstileSiteKey);
        return "auth/login";
    }

    // =========================================================================
    // REGISTRO
    // =========================================================================

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        model.addAttribute("captchaDisabled", captchaDisabled);
        model.addAttribute("turnstileSiteKey", turnstileSiteKey);
        model.addAttribute("captchaDisabled", false);
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerSubmit(
            @Valid @ModelAttribute("registerForm") RegisterForm form,
            BindingResult bindingResult,
            Model model) {

        model.addAttribute("captchaDisabled", captchaDisabled);
        model.addAttribute("turnstileSiteKey", turnstileSiteKey);
        model.addAttribute("captchaDisabled", false);

        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        try {
            userService.registerUser(form);
            return "redirect:/login?registered";

        } catch (PasswordMismatchException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "auth/register";

        } catch (UsernameAlreadyExistsException | EmailAlreadyExistsException e) {
            // OWASP: mismo mensaje genérico para ambos casos
            model.addAttribute("errorMessage",
                    "No se pudo completar el registro. Verifica los datos e intenta de nuevo.");
            return "auth/register";
        }
    }
}
