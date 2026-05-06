package com.example.ciberseguirdad.service;

import com.example.ciberseguirdad.model.User;
import com.example.ciberseguirdad.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        // Buscar el usuario por username (normalizado a minúsculas al registrar)
        User user = userRepository.findByUsername(username.trim().toLowerCase())
                .orElseThrow(() ->
                        // NOTA DE SEGURIDAD: aunque lanzamos una excepción con el username,
                        // Spring Security (con hideUserNotFoundExceptions=true) la convierte
                        // en BadCredentialsException antes de llegar al cliente.
                        // El log de este mensaje es solo interno — nunca llega al navegador.
                        new UsernameNotFoundException(
                                "Usuario no encontrado: " + username
                        )
                );

        // Construir el UserDetails de Spring Security con:
        // - username
        // - password (hash BCrypt tal como está en la BD)
        // - authorities (rol básico ROLE_USER)
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),  // Spring Security compara el hash con BCryptPasswordEncoder
                true,                // enabled
                true,                // accountNonExpired
                true,                // credentialsNonExpired
                true,                // accountNonLocked
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
    }
}
