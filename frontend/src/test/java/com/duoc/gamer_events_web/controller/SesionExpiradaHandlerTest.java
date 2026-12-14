package com.duoc.gamer_events_web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;

import static org.assertj.core.api.Assertions.assertThat;

class SesionExpiradaHandlerTest {

    private final SesionExpiradaHandler handler = new SesionExpiradaHandler();

    @Test
    void cierraLaSesionCuandoElBackendRechazaElToken() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpSession sesion = new MockHttpSession();
        request.setSession(sesion);
        assertThat(handler.tokenRechazado(request)).isEqualTo("redirect:/login?expirada");
        assertThat(sesion.isInvalid()).isTrue();

        assertThat(handler.tokenRechazado(new MockHttpServletRequest())).isEqualTo("redirect:/login?expirada");
    }
}
