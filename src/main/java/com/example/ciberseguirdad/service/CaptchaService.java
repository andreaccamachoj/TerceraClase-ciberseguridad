package com.example.ciberseguirdad.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class CaptchaService {

    private static final Logger log = LoggerFactory.getLogger(CaptchaService.class);
    private static final String TURNSTILE_VERIFY_URL =
            "https://challenges.cloudflare.com/turnstile/v0/siteverify";

    @Value("${turnstile.secret-key}")
    private String secretKey;

    // RestTemplate es thread-safe si no se modifica después de la construcción
    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Valida el token CAPTCHA enviado por el widget de Turnstile en el formulario.
     *
     * @param token Valor del campo cf-turnstile-response del formulario
     * @return true si el token es válido, false en cualquier otro caso
     */
    public boolean validateToken(String token) {
        // Token ausente o vacío: fallo inmediato sin llamar a la API
        if (token == null || token.isBlank()) {
            log.warn("CAPTCHA: token ausente o vacío");
            return false;
        }

        try {
            // Construir el body como form-data (requerido por la API de Cloudflare)
            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("secret", secretKey);
            body.add("response", token);

            ResponseEntity<Map> responseEntity =
                    restTemplate.postForEntity(TURNSTILE_VERIFY_URL, body, Map.class);

            Map<?, ?> responseBody = responseEntity.getBody();

            if (responseBody == null) {
                log.warn("CAPTCHA: respuesta vacía de Cloudflare");
                return false;
            }

            boolean success = Boolean.TRUE.equals(responseBody.get("success"));

            if (!success) {
                // "error-codes" contiene la razón del fallo para debugging
                log.warn("CAPTCHA: validación fallida. Códigos de error: {}",
                        responseBody.get("error-codes"));
            }

            return success;

        } catch (Exception e) {
            // Ante cualquier error de red o parsing, denegar por seguridad
            log.error("CAPTCHA: error al contactar API de Cloudflare: {}", e.getMessage());
            return false;
        }
    }
}
