package com.example.ciberseguirdad.config;

import com.example.ciberseguirdad.service.CaptchaService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class CaptchaFilter extends OncePerRequestFilter {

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
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}