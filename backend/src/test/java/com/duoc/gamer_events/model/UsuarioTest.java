package com.duoc.gamer_events.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioTest {

    @Test
    void unUsuarioNuevoNoEstaBloqueadoYGuardaSuPerfil() {
        Usuario u = new Usuario("Ana", "ana@correo.cl", "hash", Rol.USER);
        assertThat(u.isBloqueado()).isFalse();
        assertThat(u.getJuegos()).isEmpty();
        u.setNombreUsuario("ana_gamer");
        u.setAvatar("🎮");
        u.setJuegos(List.of("Valorant"));
        u.setNotificarNuevosEventos(true);
        u.setBloqueado(true);
        assertThat(u.getNombreUsuario()).isEqualTo("ana_gamer");
        assertThat(u.getJuegos()).containsExactly("Valorant");
        assertThat(u.isNotificarNuevosEventos()).isTrue();
        assertThat(u.isBloqueado()).isTrue();
        assertThat(new Usuario().getRol()).isNull();
    }
}
