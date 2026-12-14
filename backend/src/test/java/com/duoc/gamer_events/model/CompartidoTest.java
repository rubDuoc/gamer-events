package com.duoc.gamer_events.model;

import com.duoc.gamer_events.Datos;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CompartidoTest {

    @Test
    void registraLaRedYLaFecha() {
        Compartido c = new Compartido(Datos.evento(1L, null), Datos.usuario(1L, "a@b.cl", Rol.USER), Compartido.Red.FACEBOOK);
        assertThat(c.getRed()).isEqualTo(Compartido.Red.FACEBOOK);
        assertThat(c.getFecha()).isNotNull();
        assertThat(Compartido.Red.values()).hasSize(4);
        assertThat(new Compartido().getId()).isNull();
    }
}
