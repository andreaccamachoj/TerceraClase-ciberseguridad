package com.example.ciberseguirdad.service;

import com.example.ciberseguirdad.dto.validation.SqlInjectionGuard;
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
    private final SqlInjectionGuard sqlInjectionGuard;

    public CustomUserDetailsService(UserRepository userRepository,
                                    SqlInjectionGuard sqlInjectionGuard) {
        this.userRepository = userRepository;
        this.sqlInjectionGuard = sqlInjectionGuard;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        if (!sqlInjectionGuard.isSafe(username)) {
            throw new UsernameNotFoundException("El campo contiene caracteres no permitidos.");
        }

        User user = userRepository.findByUsername(username.trim().toLowerCase())
                .orElseThrow(() ->
                        new UsernameNotFoundException("Credenciales inválidas")
                );

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                true,                // enabled
                true,                // accountNonExpired
                true,                // credentialsNonExpired
                true,                // accountNonLocked
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
    }
}
