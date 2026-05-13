package com.example.ciberseguirdad.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(DataAccessException.class)
    public String handleDataAccessException(DataAccessException ex,
                                            RedirectAttributes redirectAttributes) {
        log.error("[SECURITY] DataAccessException capturada — posible error de BD o intento de ataque", ex);

        redirectAttributes.addFlashAttribute("errorMessage",
                "Ocurrió un error interno. Por favor intenta más tarde.");
        return "redirect:/login?error";
    }
}