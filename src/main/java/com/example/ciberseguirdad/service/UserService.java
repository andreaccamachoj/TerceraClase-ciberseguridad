package com.example.ciberseguirdad.service;

import com.example.ciberseguirdad.dto.RegisterForm;
import com.example.ciberseguirdad.exception.EmailAlreadyExistsException;
import com.example.ciberseguirdad.exception.PasswordMismatchException;
import com.example.ciberseguirdad.exception.UsernameAlreadyExistsException;
import com.example.ciberseguirdad.model.User;
import com.example.ciberseguirdad.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User registerUser(RegisterForm form) {

        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new PasswordMismatchException("Las contraseñas no coinciden.");
        }

        if (userRepository.existsByUsername(form.getUsername())) {
            throw new UsernameAlreadyExistsException(
                    "El nombre de usuario ya está en uso."
            );
        }
        if (userRepository.existsByEmail(form.getEmail())) {
            throw new EmailAlreadyExistsException(
                    "El email ya está registrado."
            );
        }
        User user = new User();
        user.setUsername(form.getUsername().trim().toLowerCase());
        user.setEmail(form.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(form.getPassword()));

        return userRepository.save(user);
    }
}