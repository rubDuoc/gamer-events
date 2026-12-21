package com.duoc.gamer_events_web.controller;

import com.duoc.gamer_events_web.ErroresApi;
import com.duoc.gamer_events_web.Sesiones;
import com.duoc.gamer_events_web.client.BackendClient;
import com.duoc.gamer_events_web.client.Respuestas;
import com.duoc.gamer_events_web.model.Evento;
import com.duoc.gamer_events_web.model.EventoForm;
import com.duoc.gamer_events_web.security.UsuarioSesion;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.ui.ConcurrentModel;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EventoControllerTest {

    private final BackendClient backend = mock(BackendClient.class);
    private final EventoController controller = new EventoController(backend);
    private final UsuarioSesion ana = new UsuarioSesion("jugador1@gamerevents.cl", "Ana", "jwt", null, null);
    private Evento evento;

    @BeforeEach
    void preparar() {
        evento = new Evento();
        evento.setId(7L);
        evento.setNombre("Copa Smash");
        evento.setAutorEmail("otro@correo.cl");
        when(backend.evento("jwt", 7L)).thenReturn(evento);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));
    }

    @AfterEach
    void limpiar() {
        RequestContextHolder.resetRequestAttributes();
    }

    private static HttpClientErrorException error(HttpStatus status, String mensaje) {
        return ErroresApi.mensaje(status, mensaje);
    }

    @Test
    void listaEventosConFiltros() {
        when(backend.filtros("jwt")).thenReturn(new Respuestas.Filtros(List.of("Torneo"), List.of("Santiago")));
        ConcurrentModel model = new ConcurrentModel();
        assertThat(controller.listar("Torneo", LocalDate.now(), null, ana, model)).isEqualTo("eventos");
        assertThat(model.getAttribute("categorias")).isEqualTo(List.of("Torneo"));
        assertThat(controller.formularioEvento(model)).isEqualTo("evento-nuevo");
    }

    @Test
    void publicarEvento() {
        EventoForm form = new EventoForm();
        BeanPropertyBindingResult conErrores = new BeanPropertyBindingResult(form, "eventoForm");
        conErrores.rejectValue("nombre", "x");
        assertThat(controller.publicar(form, conErrores, ana, new ConcurrentModel())).isEqualTo("evento-nuevo");
        verify(backend, never()).publicarEvento(any(), any());

        when(backend.publicarEvento("jwt", form)).thenReturn(evento);
        assertThat(controller.publicar(form, new BeanPropertyBindingResult(form, "eventoForm"), ana, new ConcurrentModel()))
                .isEqualTo("redirect:/eventos/7?publicado");

        when(backend.publicarEvento("jwt", form)).thenThrow(error(HttpStatus.BAD_REQUEST, "Fecha pasada"));
        BeanPropertyBindingResult resultado = new BeanPropertyBindingResult(form, "eventoForm");
        assertThat(controller.publicar(form, resultado, ana, new ConcurrentModel())).isEqualTo("evento-nuevo");
        assertThat(resultado.getGlobalError().getDefaultMessage()).isEqualTo("Fecha pasada");
    }

    @Test
    void detalleIndicaSiPuedeEditarElContenido() {
        Authentication usuario = Sesiones.usuario();
        ConcurrentModel model = new ConcurrentModel();
        assertThat(controller.detalle(7L, ana, usuario, model)).isEqualTo("evento-detalle");
        assertThat(model.getAttribute("puedeEditarMedia")).isEqualTo(false);

        evento.setAutorEmail("jugador1@gamerevents.cl");
        controller.detalle(7L, ana, usuario, model);
        assertThat(model.getAttribute("puedeEditarMedia")).isEqualTo(true);

        evento.setAutorEmail(null);
        controller.detalle(7L, ana, Sesiones.admin(), model);
        assertThat(model.getAttribute("esAdmin")).isEqualTo(true);
        assertThat(model.getAttribute("puedeEditarMedia")).isEqualTo(true);

        when(backend.evento("jwt", 99L)).thenThrow(error(HttpStatus.NOT_FOUND, "No"));
        assertThatThrownBy(() -> controller.detalle(99L, ana, usuario, model)).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void accionesMuestranExitoOElErrorDeLaApi() {
        RedirectAttributesModelMap flash = new RedirectAttributesModelMap();
        assertThat(controller.comentar(7L, "Hola", ana, flash)).isEqualTo("redirect:/eventos/7#comentarios");
        assertThat(flash.getFlashAttributes().get("mensaje")).isEqualTo("Comentario publicado");

        doThrow(error(HttpStatus.BAD_REQUEST, "El comentario contiene lenguaje ofensivo"))
                .when(backend).comentar("jwt", 7L, "idiota");
        flash = new RedirectAttributesModelMap();
        controller.comentar(7L, "idiota", ana, flash);
        assertThat(flash.getFlashAttributes().get("error")).isEqualTo("El comentario contiene lenguaje ofensivo");

        doThrow(error(HttpStatus.FORBIDDEN, "Solo tus comentarios")).when(backend).eliminarComentario("jwt", 1L);
        flash = new RedirectAttributesModelMap();
        controller.eliminarComentario(7L, 1L, ana, flash);
        assertThat(flash.getFlashAttributes().get("error")).isEqualTo("Solo tus comentarios");

        doThrow(error(HttpStatus.NOT_FOUND, "No existe")).when(backend).eliminarMedia("jwt", 2L);
        flash = new RedirectAttributesModelMap();
        controller.eliminarMedia(7L, 2L, ana, flash);
        assertThat(flash.getFlashAttributes().get("error")).isEqualTo("No existe");

        controller.valorar(7L, 5, ana, new RedirectAttributesModelMap());
        controller.agregarVideo(7L, "https://youtu.be/dQw4w9WgXcQ", ana, new RedirectAttributesModelMap());
        controller.compartirEnSitio(7L, ana, new RedirectAttributesModelMap());
        verify(backend).valorar("jwt", 7L, 5);
        verify(backend).compartir("jwt", 7L, "SITIO");
    }

    @Test
    void subirFotoExigeUnArchivo() {
        RedirectAttributesModelMap flash = new RedirectAttributesModelMap();
        controller.subirFoto(7L, new MockMultipartFile("archivo", new byte[0]), ana, flash);
        assertThat(flash.getFlashAttributes().get("error")).isEqualTo("Selecciona una imagen");

        flash = new RedirectAttributesModelMap();
        controller.subirFoto(7L, new MockMultipartFile("archivo", new byte[]{1}), ana, flash);
        assertThat(flash.getFlashAttributes().get("mensaje")).isEqualTo("Foto agregada");
    }

    @Test
    void entregaLaFotoConElTipoDelBackend() {
        when(backend.foto("jwt", 3L)).thenReturn(ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(new byte[]{1}));
        ResponseEntity<byte[]> foto = controller.foto(7L, 3L, ana);
        assertThat(foto.getHeaders().getContentType()).isEqualTo(MediaType.IMAGE_PNG);
        assertThat(foto.getHeaders().getCacheControl()).contains("private");
    }

    @Test
    void compartirEnRedSoloAceptaRedesConocidas() {
        assertThat(controller.compartirEnRed(7L, "facebook", ana)).startsWith("redirect:https://www.facebook.com/sharer/");
        assertThat(controller.compartirEnRed(7L, "X", ana)).startsWith("redirect:https://twitter.com/intent/tweet");
        verify(backend).compartir("jwt", 7L, "FACEBOOK");
        assertThatThrownBy(() -> controller.compartirEnRed(7L, "evil.com", ana)).isInstanceOf(ResponseStatusException.class);
    }
}
