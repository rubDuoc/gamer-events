package com.duoc.gamer_events.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MarcaTest {

    @Test
    void guardaElNombre() {
        assertThat(new Marca("PixelForge").getNombre()).isEqualTo("PixelForge");
        assertThat(new Marca().getId()).isNull();
    }
}
