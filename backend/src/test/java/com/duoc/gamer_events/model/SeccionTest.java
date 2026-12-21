package com.duoc.gamer_events.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SeccionTest {

    @Test
    void seccionesDondeSeMuestraLaPublicidad() {
        assertThat(Seccion.values()).containsExactly(Seccion.INICIO, Seccion.EVENTOS);
    }
}
