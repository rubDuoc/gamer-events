package com.duoc.gamer_events.service;

import com.duoc.gamer_events.Datos;
import com.duoc.gamer_events.dto.ComunidadDtos.ValoracionResponse;
import com.duoc.gamer_events.model.Comentario;
import com.duoc.gamer_events.model.Compartido;
import com.duoc.gamer_events.model.Evento;
import com.duoc.gamer_events.model.Rol;
import com.duoc.gamer_events.model.Usuario;
import com.duoc.gamer_events.model.Valoracion;
import com.duoc.gamer_events.repository.ComentarioRepository;
import com.duoc.gamer_events.repository.CompartidoRepository;
import com.duoc.gamer_events.repository.EventoRepository;
import com.duoc.gamer_events.repository.UsuarioRepository;
import com.duoc.gamer_events.repository.ValoracionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Limit;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ComunidadServiceTest {

    private static final String JUAN = "juan@correo.cl";

    private EventoRepository eventos;
    private ComentarioRepository comentarios;
    private ValoracionRepository valoraciones;
    private CompartidoRepository compartidos;
    private ComunidadService service;
    private Evento evento;
    private Usuario juan;

    @BeforeEach
    void preparar() {
        eventos = mock(EventoRepository.class);
        UsuarioRepository usuarios = mock(UsuarioRepository.class);
        comentarios = mock(ComentarioRepository.class);
        valoraciones = mock(ValoracionRepository.class);
        compartidos = mock(CompartidoRepository.class);
        service = new ComunidadService(eventos, usuarios, comentarios, valoraciones, compartidos, new FiltroContenido());
        evento = Datos.evento(1L, null);
        juan = Datos.usuario(4L, JUAN, Rol.USER);
        when(eventos.findById(1L)).thenReturn(Optional.of(evento));
        when(usuarios.findByEmail(JUAN)).thenReturn(Optional.of(juan));
        when(comentarios.save(any(Comentario.class))).thenAnswer(i -> i.getArgument(0));
        when(compartidos.save(any(Compartido.class))).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void publicaComentariosLimpiosYListaSoloLosVisibles() {
        assertThat(service.comentar(1L, "  Gran evento  ", JUAN).texto()).isEqualTo("Gran evento");
        when(comentarios.findByEventoIdAndOcultoFalseOrderByFechaAsc(1L))
                .thenReturn(List.of(Datos.comentario(1L, evento, juan, "Hola")));
        assertThat(service.comentarios(1L)).hasSize(1);
    }

    @Test
    void rechazaComentariosOfensivosSinGuardarlos() {
        assertThatThrownBy(() -> service.comentar(1L, "eres un idiota", JUAN))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("lenguaje ofensivo");
        verify(comentarios, never()).save(any());
    }

    @Test
    void eventoOUsuarioInexistentes() {
        assertThatThrownBy(() -> service.comentarios(99L)).hasMessageContaining("Evento no encontrado");
        assertThatThrownBy(() -> service.comentar(1L, "Hola a todos", "nadie@correo.cl")).hasMessageContaining("Usuario no encontrado");
    }

    @Test
    void soloElAutorOUnAdminEliminaUnComentario() {
        Comentario comentario = Datos.comentario(7L, evento, juan, "Mi comentario");
        when(comentarios.findById(7L)).thenReturn(Optional.of(comentario));
        assertThatThrownBy(() -> service.eliminarComentario(7L, "otro@correo.cl", false)).hasMessageContaining("tus propios");
        service.eliminarComentario(7L, JUAN, false);
        service.eliminarComentario(7L, "admin@correo.cl", true);
        verify(comentarios, org.mockito.Mockito.times(2)).delete(comentario);
        assertThatThrownBy(() -> service.eliminarComentario(8L, JUAN, true)).hasMessageContaining("no encontrado");
    }

    @Test
    void valoraUnaVezPorUsuarioYCalculaElPromedio() {
        when(valoraciones.findByEventoIdAndUsuarioId(1L, 4L)).thenReturn(Optional.empty());
        when(valoraciones.promedio(1L)).thenReturn(null);
        ValoracionResponse sinVotos = service.resumenValoracion(1L, JUAN);
        assertThat(sinVotos.promedio()).isZero();
        assertThat(sinVotos.miPuntaje()).isNull();

        Valoracion existente = new Valoracion();
        existente.setPuntaje(4);
        when(valoraciones.findByEventoIdAndUsuarioId(1L, 4L)).thenReturn(Optional.of(existente));
        when(valoraciones.promedio(1L)).thenReturn(4.333);
        when(valoraciones.countByEventoId(1L)).thenReturn(3L);
        ValoracionResponse conVotos = service.valorar(1L, 5, JUAN);
        assertThat(existente.getPuntaje()).isEqualTo(5);
        assertThat(conVotos.promedio()).isEqualTo(4.3);
        assertThat(conVotos.cantidad()).isEqualTo(3);
        verify(valoraciones).saveAndFlush(existente);
    }

    @Test
    void comparteEnElSitioYEnRedes() {
        assertThat(service.compartir(1L, Compartido.Red.SITIO, JUAN).red()).isEqualTo(Compartido.Red.SITIO);
        when(compartidos.countByEventoId(1L)).thenReturn(2L);
        assertThat(service.vecesCompartido(1L)).isEqualTo(2);
        when(compartidos.findByRedOrderByFechaDesc(Compartido.Red.SITIO, Limit.of(6)))
                .thenReturn(List.of(new Compartido(evento, juan, Compartido.Red.SITIO)));
        assertThat(service.compartidosEnElSitio(6)).extracting(c -> c.evento()).containsExactly("Torneo de prueba");
    }
}
