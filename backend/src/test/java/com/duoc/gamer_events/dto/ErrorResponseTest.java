package com.duoc.gamer_events.dto;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ErrorResponseTest {

    @Test
    void sinDetallesUsaUnMapaVacio() {
        assertThat(new ErrorResponse(404, "No encontrado").detalles()).isEmpty();
        assertThat(new ErrorResponse(400, "Invalido", Map.of("email", "malo")).detalles()).containsKey("email");
    }
}
