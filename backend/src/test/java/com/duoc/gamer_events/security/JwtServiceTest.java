package com.duoc.gamer_events.security;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private final UserDetails usuario = User.withUsername("ana@correo.cl").password("x").roles("USER").build();

    @Test
    void generaYValidaElToken() {
        JwtService service = new JwtService("clave-de-pruebas-con-mas-de-32-caracteres", 60);
        String token = service.generarToken(usuario);
        assertThat(service.obtenerEmail(token)).isEqualTo("ana@correo.cl");
        assertThat(service.getExpiracionSegundos()).isEqualTo(3600);
    }

    @Test
    void rechazaTokensDeOtraClaveOAlterados() {
        JwtService service = new JwtService("clave-de-pruebas-con-mas-de-32-caracteres", 60);
        JwtService otro = new JwtService("", 60);
        String token = otro.generarToken(usuario);
        assertThatThrownBy(() -> service.obtenerEmail(token)).isInstanceOf(JwtException.class);
        assertThatThrownBy(() -> service.obtenerEmail("abc.def.ghi")).isInstanceOf(JwtException.class);
    }

    @Test
    void unTokenExpiradoNoSirve() {
        JwtService service = new JwtService("clave-de-pruebas-con-mas-de-32-caracteres", -1);
        String token = service.generarToken(usuario);
        assertThatThrownBy(() -> service.obtenerEmail(token)).isInstanceOf(JwtException.class);
    }
}
