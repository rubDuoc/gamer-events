package com.duoc.gamer_events.model;

import com.duoc.gamer_events.Datos;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ValoracionTest {

    @Test
    void guardaElPuntajeDelUsuario() {
        Valoracion v = new Valoracion();
        v.setId(1L);
        v.setEvento(Datos.evento(1L, null));
        v.setUsuario(Datos.usuario(1L, "a@b.cl", Rol.USER));
        v.setPuntaje(5);
        v.setFecha(LocalDateTime.now());
        assertThat(v.getPuntaje()).isEqualTo(5);
        assertThat(v.getUsuario().getEmail()).isEqualTo("a@b.cl");
        assertThat(v.getEvento().getId()).isEqualTo(1L);
        assertThat(v.getId()).isEqualTo(1L);
        assertThat(v.getFecha()).isNotNull();
    }
}
