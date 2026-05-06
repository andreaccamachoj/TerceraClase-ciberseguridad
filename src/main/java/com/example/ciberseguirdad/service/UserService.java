package com.example.ciberseguirdad.service;

import com.example.ciberseguirdad.dto.RegisterForm;
import com.example.ciberseguirdad.exception.EmailAlreadyExistsException;
import com.example.ciberseguirdad.exception.PasswordMismatchException;
import com.example.ciberseguirdad.exception.UsernameAlreadyExistsException;
import com.example.ciberseguirdad.model.User;
import com.example.ciberseguirdad.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registra un nuevo usuario aplicando las siguientes reglas:
     * 1. Las contraseñas deben coincidir.
     * 2. El username debe ser único.
     * 3. El email debe ser único.
     * 4. La contraseña se hashea con BCrypt (factor 12) ANTES de persistir.
     *    Nunca se almacena en texto plano. (OWASP Authentication Cheat Sheet)
     *
     * @param form DTO con los datos del formulario de registro
     * @return el usuario persistido (sin exponer el hash de contraseña)
     * @throws PasswordMismatchException       si password y confirmPassword no coinciden
     * @throws UsernameAlreadyExistsException  si el username ya está en uso
     * @throws EmailAlreadyExistsException     si el email ya está registrado
     */
    @Transactional
    public User registerUser(RegisterForm form) {

        // 1. Validar que las contraseñas coincidan
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new PasswordMismatchException("Las contraseñas no coinciden.");
        }

        // 2. Verificar unicidad del username
        if (userRepository.existsByUsername(form.getUsername())) {
            throw new UsernameAlreadyExistsException(
                    "El nombre de usuario ya está en uso."
            );
        }

        // 3. Verificar unicidad del email
        if (userRepository.existsByEmail(form.getEmail())) {
            throw new EmailAlreadyExistsException(
                    "El email ya está registrado."
            );
        }

        // 4. Construir la entidad — hashear la contraseña con BCrypt (OWASP #3)
        //    encode() aplica un salt aleatorio en cada llamada, por lo que
        //    dos usuarios con la misma contraseña tendrán hashes distintos.
        User user = new User();
        user.setUsername(form.getUsername().trim().toLowerCase());
        user.setEmail(form.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(form.getPassword())); // ← NUNCA texto plano

        return userRepository.save(user);
    }
}
