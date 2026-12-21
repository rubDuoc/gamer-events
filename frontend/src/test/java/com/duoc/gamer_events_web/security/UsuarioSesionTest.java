package com.duoc.gamer_events_web.security;

import java.time.Instant;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioSesionTest {

    @Test
    void elTokenNoApareceAlMostrarElUsuario() {
        UsuarioSesion sesion = new UsuarioSesion("ana@correo.cl", "Ana", "jwt-secreto", null, null);
        assertThat(sesion.getName()).isEqualTo("ana@correo.cl");
        assertThat(sesion.toString()).isEqualTo("UsuarioSesion[email=ana@correo.cl]").doesNotContain("jwt-secreto");
        assertThat(sesion.token()).isEqualTo("jwt-secreto");
    }

    @Test
    void seRenuevaUnMinutoAntesDeExpirarYSoloSiTieneTokenDeRenovacion() {
        Instant ahora = Instant.parse("2026-12-15T10:00:00Z");
        UsuarioSesion vigente = new UsuarioSesion("a@b.cl", "A", "jwt", "refresh", ahora.plusSeconds(120));
        UsuarioSesion porVencer = new UsuarioSesion("a@b.cl", "A", "jwt", "refresh", ahora.plusSeconds(30));
        assertThat(vigente.debeRenovarse(ahora)).isFalse();
        assertThat(porVencer.debeRenovarse(ahora)).isTrue();
        assertThat(new UsuarioSesion("a@b.cl", "A", "jwt", null, null).debeRenovarse(ahora)).isFalse();
        assertThat(porVencer.toString()).doesNotContain("refresh");
    }
}
