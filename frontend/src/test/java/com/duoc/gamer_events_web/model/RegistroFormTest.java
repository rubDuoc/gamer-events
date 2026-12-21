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

    @Test
    void rechazaContrasenasSinMayusculaMinusculaNumeroOSimbolo() {
        RegistroForm form = new RegistroForm();
        form.setNombre("Ana");
        form.setEmail("ana@correo.cl");
        for (String debil : new String[]{"12345678", "password", "Password1", "PASSWORD#1", "password#1", "Pass#1"}) {
            form.setPassword(debil);
            assertThat(validator.validate(form)).as(debil).hasSize(1);
        }
    }
}
