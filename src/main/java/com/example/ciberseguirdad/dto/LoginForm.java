package com.example.ciberseguirdad.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO del formulario de login.
 *
 * NOTA IMPORTANTE sobre el flujo de autenticación:
 * Spring Security intercepta el POST /login y extrae los campos
 * "username" y "password" directamente del HttpServletRequest —
 * no usa este DTO para autenticar.
 *
 * Este DTO cumple dos propósitos:
 *  1. Binding limpio con Thymeleaf (th:object="${loginForm}") para
 *     que los campos del formulario tengan th:field y mantengan
 *     el valor si se necesita repopular.
 *  2. Validación client-side con Bean Validation antes de que
 *     Spring Security procese las credenciales.
 *
 * El CAPTCHA es validado por CaptchaFilter antes de llegar aquí.
 */
public class LoginForm {

    @NotBlank(message = "El nombre de usuario es obligatorio.")
    private String username;

    @NotBlank(message = "La contraseña es obligatoria.")
    private String password;

    // --- Getters y Setters ---

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}