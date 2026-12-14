package com.duoc.gamer_events_web.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioSesionTest {

    @Test
    void elTokenNoApareceAlMostrarElUsuario() {
        UsuarioSesion sesion = new UsuarioSesion("ana@correo.cl", "Ana", "jwt-secreto");
        assertThat(sesion.getName()).isEqualTo("ana@correo.cl");
        assertThat(sesion.toString()).isEqualTo("UsuarioSesion[email=ana@correo.cl]").doesNotContain("jwt-secreto");
        assertThat(sesion.token()).isEqualTo("jwt-secreto");
    }
}
