package com.duoc.gamer_events_web.model;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RegistroFormTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validaLosCamposDelRegistro() {
        RegistroForm form = new RegistroForm();
        assertThat(validator.validate(form)).hasSize(3);
        form.setNombre("Ana");
        form.setEmail("ana@correo.cl");
        form.setPassword("Segura#2026");
        assertThat(validator.validate(form)).isEmpty();
        assertThat(form.getEmail()).isEqualTo("ana@correo.cl");
    }
}
