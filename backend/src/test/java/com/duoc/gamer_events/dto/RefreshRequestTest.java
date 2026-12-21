package com.duoc.gamer_events.dto;

import com.duoc.gamer_events.Validar;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RefreshRequestTest {

    @Test
    void elTokenEsObligatorioYTieneLargoMaximo() {
        assertThat(Validar.camposConError(new RefreshRequest(" "))).containsExactly("refreshToken");
        assertThat(Validar.camposConError(new RefreshRequest("x".repeat(101)))).containsExactly("refreshToken");
        assertThat(Validar.camposConError(new RefreshRequest("abc"))).isEmpty();
    }
}
