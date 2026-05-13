package com.example.ciberseguirdad.dto.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;

public class SafeInputValidator implements ConstraintValidator<SafeInput, String> {

    @Autowired
    private SqlInjectionGuard guard;

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return guard.isSafe(value);
    }
}
