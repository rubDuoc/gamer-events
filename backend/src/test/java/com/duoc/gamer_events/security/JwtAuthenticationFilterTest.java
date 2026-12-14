package com.duoc.gamer_events.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JwtAuthenticationFilterTest {

    private final JwtService jwt = new JwtService("clave-de-pruebas-con-mas-de-32-caracteres", 60);
    private final UserDetailsService usuarios = mock(UserDetailsService.class);
    private final JwtAuthenticationFilter filtro = new JwtAuthenticationFilter(jwt, usuarios);

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    private boolean autenticado(String header) throws Exception {
        SecurityContextHolder.clearContext();
        MockHttpServletRequest request = new MockHttpServletRequest();
        if (header != null) {
            request.addHeader("Authorization", header);
        }
        MockFilterChain cadena = new MockFilterChain();
        filtro.doFilter(request, new MockHttpServletResponse(), cadena);
        assertThat(cadena.getRequest()).isNotNull();
        return SecurityContextHolder.getContext().getAuthentication() != null;
    }

    @Test
    void autenticaConUnTokenValido() throws Exception {
        UserDetails ana = User.withUsername("ana@correo.cl").password("x").roles("USER").build();
        when(usuarios.loadUserByUsername("ana@correo.cl")).thenReturn(ana);
        assertThat(autenticado("Bearer " + jwt.generarToken(ana))).isTrue();
    }

    @Test
    void sinTokenOConTokenInvalidoNoAutentica() throws Exception {
        assertThat(autenticado(null)).isFalse();
        assertThat(autenticado("Basic abc")).isFalse();
        assertThat(autenticado("Bearer token-falso")).isFalse();
    }

    @Test
    void unaCuentaBloqueadaOEliminadaPierdeElAcceso() throws Exception {
        UserDetails bloqueada = User.withUsername("malo@correo.cl").password("x").roles("USER").disabled(true).build();
        when(usuarios.loadUserByUsername("malo@correo.cl")).thenReturn(bloqueada);
        assertThat(autenticado("Bearer " + jwt.generarToken(bloqueada))).isFalse();

        UserDetails borrada = User.withUsername("borrada@correo.cl").password("x").roles("USER").build();
        when(usuarios.loadUserByUsername("borrada@correo.cl")).thenThrow(new UsernameNotFoundException("no"));
        assertThat(autenticado("Bearer " + jwt.generarToken(borrada))).isFalse();
    }
}
