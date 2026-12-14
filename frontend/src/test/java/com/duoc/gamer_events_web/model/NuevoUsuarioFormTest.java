package com.duoc.gamer_events_web.model;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class NuevoUsuarioFormTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void exigeContrasenaSeguraYUnRolValido() {
        NuevoUsuarioForm form = new NuevoUsuarioForm();
        assertThat(form.getRol()).isEqualTo("USER");
        form.setNombre("Ana Diaz");
        form.setEmail("ana@correo.cl");
        form.setPassword("Segura#2026");
        assertThat(validator.validate(form)).isEmpty();

        form.setPassword("soloLetras");
        form.setRol("ROOT");
        assertThat(validator.validate(form).stream().map(ConstraintViolation::getPropertyPath).map(Object::toString)
                .collect(Collectors.toSet())).containsExactlyInAnyOrder("password", "rol");
    }
}
