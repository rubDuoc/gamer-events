package com.duoc.gamer_events_web.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class EventoTest {

    @Test
    void guardaLosDatosQueEntregaLaApi() {
        Evento e = new Evento();
        e.setId(1L);
        e.setNombre("Copa");
        e.setCategoria("Torneo");
        e.setFecha(LocalDate.of(2027, 1, 1));
        e.setHora(LocalTime.NOON);
        e.setUbicacion("Santiago");
        e.setDireccion("Calle 1");
        e.setDescripcion("Descripcion");
        e.setOrganizadores(List.of("Org"));
        e.setExpositores(List.of());
        e.setEstacionamiento(true);
        e.setLocomocionColectiva(true);
        e.setServicioComidas(false);
        e.setAlojamiento(false);
        e.setDestacado(true);
        e.setAutorEmail("a@b.cl");
        assertThat(e.getNombre()).isEqualTo("Copa");
        assertThat(e.isDestacado()).isTrue();
        assertThat(e.isLocomocionColectiva()).isTrue();
        assertThat(e.getOrganizadores()).containsExactly("Org");
        assertThat(e.getAutorEmail()).isEqualTo("a@b.cl");
    }
}
