package com.duoc.gamer_events_web.model;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PerfilTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validaElNombreDeUsuario() {
        Perfil perfil = new Perfil();
        perfil.setNombreUsuario("ana_gamer");
        perfil.setAvatar("🎮");
        perfil.setJuegos(List.of("Valorant"));
        perfil.setNotificarPorEmail(true);
        perfil.setNotificarNuevosEventos(true);
        perfil.setNotificarRecordatorios(false);
        assertThat(validator.validate(perfil)).isEmpty();
        assertThat(perfil.getJuegos()).containsExactly("Valorant");
        perfil.setNombreUsuario("x y");
        assertThat(validator.validate(perfil)).isNotEmpty();
    }
}
