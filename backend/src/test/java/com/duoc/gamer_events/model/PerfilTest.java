package com.duoc.gamer_events.model;

import com.duoc.gamer_events.Validar;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PerfilTest {

    @Test
    void elNombreDeUsuarioSoloAceptaLetrasNumerosYGuionBajo() {
        Perfil perfil = new Perfil();
        perfil.setNombreUsuario("ana_gamer");
        perfil.setNotificarPorEmail(true);
        assertThat(Validar.camposConError(perfil)).isEmpty();
        assertThat(perfil.isNotificarPorEmail()).isTrue();
        perfil.setNombreUsuario("<b>");
        assertThat(Validar.camposConError(perfil)).containsExactly("nombreUsuario");
    }
}
