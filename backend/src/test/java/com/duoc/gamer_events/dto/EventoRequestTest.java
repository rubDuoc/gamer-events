package com.duoc.gamer_events.dto;

import com.duoc.gamer_events.Validar;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class EventoRequestTest {

    @Test
    void unEventoValidoNoTieneErrores() {
        EventoRequest ok = new EventoRequest("Copa Gamer", "Torneo", LocalDate.now().plusDays(1), LocalTime.NOON, "Viña del Mar",
                "Av. Libertad 100", "Descripcion suficientemente larga", List.of("Org"), List.of(), true, false, null, null);
        assertThat(Validar.camposConError(ok)).isEmpty();
    }

    @Test
    void rechazaCategoriaFechaPasadaYCiudadConCodigo() {
        EventoRequest malo = new EventoRequest("x", "Hackeo", LocalDate.now().minusDays(1), null, "<script>", "", "corta",
                List.of("a", "b", "c", "d", "e", "f"), null, null, null, null, null);
        assertThat(Validar.camposConError(malo))
                .contains("nombre", "categoria", "fecha", "hora", "ubicacion", "direccion", "descripcion", "organizadores");
    }
}
