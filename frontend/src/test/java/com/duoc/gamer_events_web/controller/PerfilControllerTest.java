package com.duoc.gamer_events_web.controller;

import com.duoc.gamer_events_web.client.BackendClient;
import com.duoc.gamer_events_web.client.Respuestas;
import com.duoc.gamer_events_web.model.Perfil;
import com.duoc.gamer_events_web.security.UsuarioSesion;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ConcurrentModel;
import org.springframework.validation.BeanPropertyBindingResult;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PerfilControllerTest {

    private final BackendClient backend = mock(BackendClient.class);
    private final PerfilController controller = new PerfilController(backend);
    private final UsuarioSesion ana = new UsuarioSesion("ana@correo.cl", "Ana", "jwt", null, null);

    @Test
    void guardaElPerfilSoloSiEsValido() {
        when(backend.opcionesPerfil("jwt")).thenReturn(new Respuestas.OpcionesPerfil(List.of("Valorant"), List.of("🎮")));
        Perfil perfil = new Perfil();
        BeanPropertyBindingResult conErrores = new BeanPropertyBindingResult(perfil, "perfil");
        conErrores.rejectValue("nombreUsuario", "invalido");
        ConcurrentModel model = new ConcurrentModel();
        assertThat(controller.guardarPerfil(perfil, conErrores, ana, model)).isEqualTo("perfil");
        assertThat(model.getAttribute("nombre")).isEqualTo("Ana");
        verify(backend, never()).guardarPerfil("jwt", perfil);

        assertThat(controller.guardarPerfil(perfil, new BeanPropertyBindingResult(perfil, "perfil"), ana, model))
                .isEqualTo("redirect:/perfil?guardado");
        verify(backend).guardarPerfil("jwt", perfil);
    }
}
