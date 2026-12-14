package com.duoc.gamer_events.model;

import com.duoc.gamer_events.Datos;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EventoTest {

    @Test
    void guardaLosDatosDelEvento() {
        Evento e = Datos.evento(7L, "autor@correo.cl");
        assertThat(e.getId()).isEqualTo(7L);
        assertThat(e.getCategoria()).isEqualTo("Torneo");
        assertThat(e.getUbicacion()).isEqualTo("Santiago");
        assertThat(e.getDireccion()).isNotBlank();
        assertThat(e.getDescripcion()).isNotBlank();
        assertThat(e.getHora()).isNotNull();
        assertThat(e.getExpositores()).containsExactly("Expo");
        assertThat(e.isServicioComidas()).isTrue();
        assertThat(e.isAlojamiento()).isFalse();
        assertThat(e.getAutorEmail()).isEqualTo("autor@correo.cl");
        assertThat(new Evento().getNombre()).isNull();
    }
}
