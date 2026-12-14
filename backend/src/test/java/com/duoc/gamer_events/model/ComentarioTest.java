package com.duoc.gamer_events.model;

import com.duoc.gamer_events.Datos;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ComentarioTest {

    @Test
    void unComentarioNuevoEsVisibleYTieneFecha() {
        Comentario c = new Comentario(Datos.evento(1L, null), Datos.usuario(1L, "a@b.cl", Rol.USER), "Hola");
        assertThat(c.isOculto()).isFalse();
        assertThat(c.getFecha()).isNotNull();
        c.setOculto(true);
        c.setMotivoModeracion("Ofensivo");
        assertThat(c.getMotivoModeracion()).isEqualTo("Ofensivo");
        assertThat(new Comentario().getTexto()).isNull();
    }
}
