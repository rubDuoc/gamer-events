package com.duoc.gamer_events.dto;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TokenResponseTest {

    @Test
    void guardaLosDatos() {
        TokenResponse respuesta = new TokenResponse("jwt", "Bearer", 3600, "refresh", "a@b.cl", "Ana", List.of("ROLE_USER"));
        assertThat(respuesta.roles()).containsExactly("ROLE_USER");
        assertThat(respuesta).isEqualTo(new TokenResponse("jwt", "Bearer", 3600, "refresh", "a@b.cl", "Ana", List.of("ROLE_USER")));
    }
}
