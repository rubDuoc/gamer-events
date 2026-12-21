package com.duoc.gamer_events.model;

import com.duoc.gamer_events.Validar;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RegistroFormTest {

    @Test
    void validaNombreCorreoYContrasena() {
        RegistroForm form = new RegistroForm();
        assertThat(Validar.camposConError(form)).containsExactlyInAnyOrder("nombre", "email", "password");
        form.setNombre("Ana");
        form.setEmail("ana@correo.cl");
        form.setPassword("corta");
        assertThat(Validar.camposConError(form)).containsExactly("password");
    }

    @Test
    void exigeMayusculaMinusculaNumeroYSimbolo() {
        RegistroForm form = new RegistroForm();
        form.setNombre("Ana");
        form.setEmail("ana@correo.cl");
        for (String debil : new String[]{"12345678", "password", "Password1", "PASSWORD#1", "password#1", "Pass#1", "A".repeat(60) + "a#1bcdef"}) {
            form.setPassword(debil);
            assertThat(Validar.camposConError(form)).as(debil).containsExactly("password");
        }
        form.setPassword("Segura#2026");
        assertThat(Validar.camposConError(form)).isEmpty();
    }
}
