package com.duoc.gamer_events.dto;

import com.duoc.gamer_events.Datos;
import com.duoc.gamer_events.Validar;
import com.duoc.gamer_events.dto.ComunidadDtos.ComentarioRequest;
import com.duoc.gamer_events.dto.ComunidadDtos.ComentarioResponse;
import com.duoc.gamer_events.dto.ComunidadDtos.CompartidoResponse;
import com.duoc.gamer_events.dto.ComunidadDtos.CompartirRequest;
import com.duoc.gamer_events.dto.ComunidadDtos.MediaResponse;
import com.duoc.gamer_events.dto.ComunidadDtos.ValoracionRequest;
import com.duoc.gamer_events.dto.ComunidadDtos.VideoRequest;
import com.duoc.gamer_events.model.Compartido;
import com.duoc.gamer_events.model.Media;
import com.duoc.gamer_events.model.Rol;
import com.duoc.gamer_events.model.Usuario;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ComunidadDtosTest {

    @Test
    void validacionesDeLasPeticiones() {
        assertThat(Validar.camposConError(new ComentarioRequest("ok"))).containsExactly("texto");
        assertThat(Validar.camposConError(new ComentarioRequest("Buen evento"))).isEmpty();
        assertThat(Validar.camposConError(new ValoracionRequest(6))).containsExactly("puntaje");
        assertThat(Validar.camposConError(new ValoracionRequest(0))).containsExactly("puntaje");
        assertThat(Validar.camposConError(new ValoracionRequest(null))).containsExactly("puntaje");
        assertThat(Validar.camposConError(new VideoRequest(""))).containsExactly("url");
        assertThat(Validar.camposConError(new CompartirRequest(null))).containsExactly("red");
    }

    @Test
    void lasRespuestasNoIncluyenLaContrasena() {
        Usuario ana = Datos.usuario(1L, "ana@correo.cl", Rol.USER);
        ComentarioResponse c = ComentarioResponse.from(Datos.comentario(1L, Datos.evento(1L, null), ana, "Hola"));
        assertThat(c.autorEmail()).isEqualTo("ana@correo.cl");
        assertThat(c.toString()).doesNotContain("hash");

        Media media = new Media();
        media.setTipo(Media.Tipo.VIDEO);
        media.setVideoId("dQw4w9WgXcQ");
        assertThat(MediaResponse.from(media).videoId()).isEqualTo("dQw4w9WgXcQ");

        CompartidoResponse compartido = CompartidoResponse.from(new Compartido(Datos.evento(5L, null), ana, Compartido.Red.X));
        assertThat(compartido.eventoId()).isEqualTo(5L);
        assertThat(compartido.usuario()).isEqualTo("Nombre 1");
    }
}
