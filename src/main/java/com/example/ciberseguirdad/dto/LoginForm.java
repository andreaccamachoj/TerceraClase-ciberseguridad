package com.example.ciberseguirdad.dto;

import com.example.ciberseguirdad.dto.validation.SafeInput;
import jakarta.validation.constraints.NotBlank;

public class LoginForm {

    @NotBlank(message = "El nombre de usuario es obligatorio.")
    @SafeInput
    private String username;

    @NotBlank(message = "La contraseña es obligatoria.")
    @SafeInput
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}