package com.duoc.gamer_events.dto;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OpcionesPerfilResponseTest {

    @Test
    void guardaLosDatos() {
        OpcionesPerfilResponse respuesta = new OpcionesPerfilResponse(List.of("Valorant"), List.of("🎮"));
        assertThat(respuesta.juegos()).containsExactly("Valorant");
        assertThat(respuesta).isEqualTo(new OpcionesPerfilResponse(List.of("Valorant"), List.of("🎮")));
    }
}
