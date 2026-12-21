package com.duoc.gamer_events.model;

import java.util.Set;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MarcaTest {

    @Test
    void guardaElNombre() {
        Marca marca = new Marca("PixelForge", "Perifericos", "empresa@correo.cl", Set.of(Seccion.INICIO));
        assertThat(marca.getNombre()).isEqualTo("PixelForge");
        assertThat(marca.getDescripcion()).isEqualTo("Perifericos");
        assertThat(marca.getEmpresaEmail()).isEqualTo("empresa@correo.cl");
        assertThat(marca.getSecciones()).containsExactly(Seccion.INICIO);
        assertThat(marca.getEventos()).isEmpty();
        assertThat(new Marca().getId()).isNull();
    }
}
