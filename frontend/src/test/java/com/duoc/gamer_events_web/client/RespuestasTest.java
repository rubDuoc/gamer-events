package com.duoc.gamer_events_web.client;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class RespuestasTest {

    @Test
    void elMensajeDeErrorPrefiereElDetalleDelCampo() {
        assertThat(new Respuestas.ErrorApi("Datos invalidos", Map.of("email", "Correo invalido")).mensaje()).isEqualTo("Correo invalido");
        assertThat(new Respuestas.ErrorApi("No encontrado", Map.of()).mensaje()).isEqualTo("No encontrado");
        assertThat(new Respuestas.ErrorApi("Prohibido", null).mensaje()).isEqualTo("Prohibido");
    }

    @Test
    void registrosDeAdministracion() {
        Respuestas.Usuario u = new Respuestas.Usuario(1L, "Ana", "ana@correo.cl", "USER", true);
        assertThat(u.bloqueado()).isTrue();
        Respuestas.ComentarioAdmin c = new Respuestas.ComentarioAdmin(1L, 2L, "Copa", "Ana", "ana@correo.cl", "Hola", null, false, null);
        assertThat(c.evento()).isEqualTo("Copa");
        assertThat(new Respuestas.Compartido(1L, "Copa", "Ana", "SITIO", null).red()).isEqualTo("SITIO");
    }
}
