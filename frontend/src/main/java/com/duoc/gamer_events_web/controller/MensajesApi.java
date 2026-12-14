package com.duoc.gamer_events_web.controller;

import com.duoc.gamer_events_web.client.Respuestas;
import org.springframework.web.client.HttpClientErrorException;

// Extrae el mensaje de error que devuelve la API del backend para mostrarlo en la pagina
final class MensajesApi {

    static final String GENERICO = "No se pudo completar la accion";

    private MensajesApi() {
    }

    static String de(HttpClientErrorException e) {
        try {
            Respuestas.ErrorApi error = e.getResponseBodyAs(Respuestas.ErrorApi.class);
            return error != null && error.mensaje() != null ? error.mensaje() : GENERICO;
        } catch (RuntimeException ex) {
            return GENERICO;
        }
    }
}
