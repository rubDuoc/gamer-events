package com.duoc.gamer_events_web.controller;

import com.duoc.gamer_events_web.ErroresApi;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class MensajesApiTest {

    private static HttpClientErrorException con(String cuerpo) {
        return ErroresApi.con(HttpStatus.BAD_REQUEST, cuerpo);
    }

    @Test
    void extraeElMensajeDeLaApiOUsaUnoGenerico() {
        assertThat(MensajesApi.de(con("{\"error\":\"Datos invalidos\",\"detalles\":{\"texto\":\"Muy corto\"}}"))).isEqualTo("Muy corto");
        assertThat(MensajesApi.de(con("{\"error\":\"Prohibido\"}"))).isEqualTo("Prohibido");
        assertThat(MensajesApi.de(con("{}"))).isEqualTo(MensajesApi.GENERICO);
        assertThat(MensajesApi.de(con(""))).isEqualTo(MensajesApi.GENERICO);
        assertThat(MensajesApi.de(con("no es json"))).isEqualTo(MensajesApi.GENERICO);
    }
}
