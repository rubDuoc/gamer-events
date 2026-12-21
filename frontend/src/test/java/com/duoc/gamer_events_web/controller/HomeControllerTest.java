package com.duoc.gamer_events_web.controller;

import com.duoc.gamer_events_web.client.BackendClient;
import com.duoc.gamer_events_web.client.Respuestas;
import com.duoc.gamer_events_web.model.Evento;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HomeControllerTest {

    private final BackendClient backend = mock(BackendClient.class);
    private final HomeController controller = new HomeController(backend);

    @Test
    void elInicioUsaLaApiPublica() {
        when(backend.inicio()).thenReturn(new Respuestas.Inicio(List.of(new Evento()), List.of(), List.of(new Respuestas.MarcaPublica("Pixel", "Perifericos"))));
        when(backend.compartidosRecientes()).thenReturn(List.of());
        Model model = new ConcurrentModel();
        assertThat(controller.home(model)).isEqualTo("home");
        assertThat(model.getAttribute("marcas")).isEqualTo(List.of(new Respuestas.MarcaPublica("Pixel", "Perifericos")));
        assertThat(controller.login()).isEqualTo("login");
    }
}
