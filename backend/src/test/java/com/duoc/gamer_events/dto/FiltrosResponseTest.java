package com.duoc.gamer_events.dto;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FiltrosResponseTest {

    @Test
    void guardaLosDatos() {
        FiltrosResponse respuesta = new FiltrosResponse(List.of("Torneo"), List.of("Santiago"));
        assertThat(respuesta.categorias()).containsExactly("Torneo");
        assertThat(respuesta).isEqualTo(new FiltrosResponse(List.of("Torneo"), List.of("Santiago")));
    }
}
