package com.example.ciberseguirdad.config;

import com.example.ciberseguirdad.service.CaptchaService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro que intercepta los POST a /login y /register para validar
 * el token CAPTCHA de Cloudflare Turnstile ANTES de que Spring Security
 * procese las credenciales del usuario.
 *
 * =====================================================================
 * POR QUÉ NO LLEVA @Component
 * =====================================================================
 * Cuando un filtro tiene @Component, Spring Boot lo registra
 * automáticamente en el FilterChain del Servlet Container (Tomcat).
 * Si además se registra con addFilterBefore() en SecurityConfig,
 * queda registrado DOS VECES:
 *
 *   1. Cadena de Tomcat        → intercepta TODAS las peticiones
 *   2. Cadena de Spring Security → intercepta dentro de la cadena de seguridad
 *
 * El resultado: GET /login pasa por el filtro en Tomcat, Spring Security
 * detecta que no hay sesión → redirige a /login → loop infinito →
 * "This page isn't working / too many redirects".
 *
 * Sin @Component el filtro solo existe en la cadena de Spring Security,
 * registrado explícitamente en SecurityConfig. Sin duplicados.
 * =====================================================================
 */
public class CaptchaFilter extends OncePerRequestFilter {

    // Nombre del campo que envía el widget de Cloudflare Turnstile en el formulario
    private static final String CAPTCHA_FIELD = "cf-turnstile-response";

    private final CaptchaService captchaService;

    public CaptchaFilter(CaptchaService captchaService) {
        this.captchaService = captchaService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String method = request.getMethod();
        String path   = request.getServletPath();

        // Solo interceptar POST a /login y /register
        boolean isLoginPost    = "POST".equalsIgnoreCase(method) && "/login".equals(path);
        boolean isRegisterPost = "POST".equalsIgnoreCase(method) && "/register".equals(path);

        if (isLoginPost || isRegisterPost) {
            String captchaToken = request.getParameter(CAPTCHA_FIELD);
            boolean captchaValid = captchaService.validateToken(captchaToken);

            if (!captchaValid) {
                if (isLoginPost) {
                    response.sendRedirect(request.getContextPath() + "/login?error=captcha");
                } else {
                    response.sendRedirect(request.getContextPath() + "/register?error=captcha");
                }
                return; // Detener la cadena de filtros
            }
        }

        // Token válido o ruta no interceptada: continuar normalmente
        filterChain.doFilter(request, response);
    }
}