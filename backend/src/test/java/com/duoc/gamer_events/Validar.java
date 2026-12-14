package com.duoc.gamer_events;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import java.util.Set;
import java.util.stream.Collectors;

// Ejecuta las validaciones (@NotBlank, @Size, @Pattern...) y devuelve los campos con error
public final class Validar {

    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    private Validar() {
    }

    public static Set<String> camposConError(Object objeto) {
        return VALIDATOR.validate(objeto).stream()
                .map(ConstraintViolation::getPropertyPath).map(Object::toString)
                .map(p -> p.replaceAll("\\[.*", ""))
                .collect(Collectors.toSet());
    }
}
