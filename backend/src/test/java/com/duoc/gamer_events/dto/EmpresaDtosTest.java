package com.duoc.gamer_events.dto;

import com.duoc.gamer_events.Datos;
import com.duoc.gamer_events.Validar;
import com.duoc.gamer_events.dto.EmpresaDtos.EventoResumen;
import com.duoc.gamer_events.dto.EmpresaDtos.MarcaPublica;
import com.duoc.gamer_events.dto.EmpresaDtos.MarcaRequest;
import com.duoc.gamer_events.dto.EmpresaDtos.MarcaResponse;
import com.duoc.gamer_events.model.Marca;
import com.duoc.gamer_events.model.Seccion;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class EmpresaDtosTest {

    @Test
    void laMarcaExigeNombreYLimitaLaDescripcion() {
        assertThat(Validar.camposConError(new MarcaRequest("", "x".repeat(301), null, null)))
                .containsExactlyInAnyOrder("nombre", "descripcion");
        assertThat(Validar.camposConError(new MarcaRequest("PixelForge", null, Set.of(Seccion.INICIO), Set.of(1L)))).isEmpty();
    }

    @Test
    void lasRespuestasOrdenanYNoExponenLaEmpresa() {
        Marca marca = new Marca("PixelForge", "Perifericos", "empresa@correo.cl", Set.of(Seccion.EVENTOS, Seccion.INICIO));
        marca.setEventos(Set.of(Datos.evento(2L, null), Datos.evento(1L, null)));
        MarcaResponse r = MarcaResponse.from(marca);
        assertThat(r.secciones()).containsExactly(Seccion.INICIO, Seccion.EVENTOS);
        assertThat(r.eventos()).extracting(EventoResumen::id).containsExactly(1L, 2L);
        assertThat(MarcaPublica.from(marca)).isEqualTo(new MarcaPublica("PixelForge", "Perifericos"));
    }
}
