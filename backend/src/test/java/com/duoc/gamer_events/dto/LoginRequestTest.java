package com.duoc.gamer_events.dto;

import com.duoc.gamer_events.Validar;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LoginRequestTest {

    @Test
    void correoYContrasenaSonObligatorios() {
        assertThat(Validar.camposConError(new LoginRequest("", " "))).containsExactlyInAnyOrder("email", "password");
        assertThat(Validar.camposConError(new LoginRequest("ana@correo.cl", "Clave#2026"))).isEmpty();
        assertThat(Validar.camposConError(new LoginRequest("a".repeat(150) + "@correo.cl", "x".repeat(65))))
                .containsExactlyInAnyOrder("email", "password");
    }
}
