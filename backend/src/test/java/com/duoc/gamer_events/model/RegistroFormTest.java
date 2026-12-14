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
}
