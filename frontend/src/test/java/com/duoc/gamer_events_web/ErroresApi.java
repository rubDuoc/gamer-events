package com.duoc.gamer_events_web;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;

// Error HTTP del backend tal como lo entrega RestClient: con el cuerpo JSON y su conversor
public final class ErroresApi {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private ErroresApi() {
    }

    public static HttpClientErrorException con(HttpStatus status, String cuerpo) {
        byte[] bytes = cuerpo.getBytes(StandardCharsets.UTF_8);
        HttpClientErrorException e = HttpClientErrorException.create(status, status.getReasonPhrase(), HttpHeaders.EMPTY,
                bytes, StandardCharsets.UTF_8);
        e.setBodyConvertFunction(tipo -> JSON.readValue(bytes, tipo.toClass()));
        return e;
    }

    public static HttpClientErrorException mensaje(HttpStatus status, String mensaje) {
        return con(status, "{\"error\":\"" + mensaje + "\"}");
    }
}
