package com.duoc.gamer_events.dto;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class InicioResponseTest {

    @Test
    void guardaLosDatos() {
        InicioResponse respuesta = new InicioResponse(List.of(), List.of(), List.of("PixelForge"));
        assertThat(respuesta.marcas()).containsExactly("PixelForge");
        assertThat(respuesta).isEqualTo(new InicioResponse(List.of(), List.of(), List.of("PixelForge")));
    }
}
