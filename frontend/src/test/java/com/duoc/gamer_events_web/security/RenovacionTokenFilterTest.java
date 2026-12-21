package com.duoc.gamer_events_web.security;

import com.duoc.gamer_events_web.client.BackendClient;
import com.duoc.gamer_events_web.client.Respuestas;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.client.HttpClientErrorException;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// El JWT se renueva antes de expirar; si la renovacion es rechazada se cierra la sesion
class RenovacionTokenFilterTest {

    private static final Instant AHORA = Instant.parse("2026-12-15T10:00:00Z");

    private final BackendClient backend = mock(BackendClient.class);
    private final RenovacionTokenFilter filtro = new RenovacionTokenFilter(backend, Clock.fixed(AHORA, ZoneOffset.UTC));

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    private static void sesion(Instant expiraEn) {
        UsuarioSesion usuario = new UsuarioSesion("ana@correo.cl", "Ana", "jwt-viejo", "refresh-viejo", expiraEn);
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                usuario, null, List.of(new SimpleGrantedAuthority("ROLE_USER"))));
    }

    @Test
    void renuevaElTokenPorVencerYLoGuardaEnLaSesion() throws Exception {
        sesion(AHORA.plusSeconds(30));
        when(backend.renovar("refresh-viejo")).thenReturn(new Respuestas.Token("jwt-nuevo", "Bearer", 900,
                "refresh-nuevo", "ana@correo.cl", "Ana", List.of("ROLE_USER")));
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockFilterChain cadena = new MockFilterChain();
        filtro.doFilter(request, new MockHttpServletResponse(), cadena);

        UsuarioSesion renovado = (UsuarioSesion) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        assertThat(renovado.token()).isEqualTo("jwt-nuevo");
        assertThat(renovado.refreshToken()).isEqualTo("refresh-nuevo");
        assertThat(request.getSession().getAttribute("SPRING_SECURITY_CONTEXT")).isNotNull();
        assertThat(cadena.getRequest()).isNotNull();
    }

    @Test
    void noLlamaAlBackendSiElTokenSigueVigenteOSinSesion() throws Exception {
        sesion(AHORA.plusSeconds(600));
        filtro.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), new MockFilterChain());
        SecurityContextHolder.clearContext();
        filtro.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), new MockFilterChain());
        verify(backend, never()).renovar(any());
    }

    @Test
    void siLaRenovacionFallaCierraLaSesion() throws Exception {
        sesion(AHORA.minusSeconds(5));
        when(backend.renovar("refresh-viejo"))
                .thenThrow(HttpClientErrorException.create(HttpStatus.UNAUTHORIZED, "", null, null, null));
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpSession session = new MockHttpSession();
        request.setSession(session);
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain cadena = new MockFilterChain();
        filtro.doFilter(request, response, cadena);

        assertThat(response.getRedirectedUrl()).isEqualTo("/login?expirada");
        assertThat(session.isInvalid()).isTrue();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        assertThat(cadena.getRequest()).isNull();

        // Sin sesion HTTP tambien redirige al login
        sesion(AHORA.minusSeconds(5));
        MockHttpServletResponse otra = new MockHttpServletResponse();
        filtro.doFilter(new MockHttpServletRequest(), otra, new MockFilterChain());
        assertThat(otra.getRedirectedUrl()).isEqualTo("/login?expirada");
    }
}
