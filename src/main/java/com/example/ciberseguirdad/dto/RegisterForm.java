package com.example.ciberseguirdad.dto;

import com.example.ciberseguirdad.dto.validation.SafeInput;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterForm {

    @NotBlank(message = "El nombre de usuario es obligatorio.")
    @Size(min = 3, max = 50, message = "El usuario debe tener entre 3 y 50 caracteres.")
    @SafeInput
    private String username;

    @NotBlank(message = "El email es obligatorio.")
    @Email(message = "Ingresa un email válido.")
    @Size(max = 100, message = "El email no puede superar los 100 caracteres.")
    @SafeInput
    private String email;

    @NotBlank(message = "La contraseña es obligatoria.")
    @Size(min = 8, max = 100, message = "La contraseña debe tener al menos 8 caracteres.")
    private String password;

    @NotBlank(message = "Debes confirmar la contraseña.")
    private String confirmPassword;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
