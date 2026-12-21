package com.duoc.gamer_events_web.security;

import com.duoc.gamer_events_web.client.BackendClient;
import com.duoc.gamer_events_web.client.Respuestas;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ApiAuthenticationProviderTest {

    private final BackendClient backend = mock(BackendClient.class);
    private final ApiAuthenticationProvider provider = new ApiAuthenticationProvider(backend);

    @Test
    void autenticaConElJwtYLosRolesDelBackend() {
        when(backend.login("admin@correo.cl", "Admin#2026"))
                .thenReturn(new Respuestas.Token("jwt", "Bearer", 3600, "refresh", "admin@correo.cl", "Admin", List.of("ROLE_ADMIN")));
        Authentication auth = provider.authenticate(UsernamePasswordAuthenticationToken.unauthenticated("admin@correo.cl", "Admin#2026"));
        assertThat(((UsuarioSesion) auth.getPrincipal()).token()).isEqualTo("jwt");
        assertThat(auth.getAuthorities()).extracting(Object::toString).containsExactly("ROLE_ADMIN");
        assertThat(auth.getCredentials()).isNull();
        assertThat(provider.supports(UsernamePasswordAuthenticationToken.class)).isTrue();
        assertThat(provider.supports(Authentication.class)).isFalse();
    }

    @Test
    void credencialesInvalidasOCuentaBloqueadaMismoMensaje() {
        when(backend.login("ana@correo.cl", "mala")).thenThrow(
                HttpClientErrorException.create(HttpStatus.UNAUTHORIZED, "Unauthorized", HttpHeaders.EMPTY, new byte[0], null));
        assertThatThrownBy(() -> provider.authenticate(UsernamePasswordAuthenticationToken.unauthenticated("ana@correo.cl", "mala")))
                .isInstanceOf(BadCredentialsException.class).hasMessage("Correo o contraseña incorrectos");
    }

    @Test
    void correoBloqueadoPorIntentosFallidos() {
        when(backend.login("ana@correo.cl", "x")).thenThrow(
                HttpClientErrorException.create(HttpStatus.TOO_MANY_REQUESTS, "Too Many Requests", HttpHeaders.EMPTY, new byte[0], null));
        assertThatThrownBy(() -> provider.authenticate(UsernamePasswordAuthenticationToken.unauthenticated("ana@correo.cl", "x")))
                .isInstanceOf(LockedException.class).hasMessageContaining("15 minutos");
    }

    @Test
    void backendCaido() {
        when(backend.login("ana@correo.cl", "x")).thenThrow(new ResourceAccessException("Connection refused"));
        assertThatThrownBy(() -> provider.authenticate(UsernamePasswordAuthenticationToken.unauthenticated("ana@correo.cl", "x")))
                .isInstanceOf(AuthenticationServiceException.class);
    }
}
