package com.duoc.gamer_events.dto;

import com.duoc.gamer_events.Datos;
import com.duoc.gamer_events.Validar;
import com.duoc.gamer_events.dto.AdminDtos.CambiarBloqueoRequest;
import com.duoc.gamer_events.dto.AdminDtos.CambiarRolRequest;
import com.duoc.gamer_events.dto.AdminDtos.ComentarioAdminResponse;
import com.duoc.gamer_events.dto.AdminDtos.CrearUsuarioRequest;
import com.duoc.gamer_events.dto.AdminDtos.ModerarComentarioRequest;
import com.duoc.gamer_events.model.Comentario;
import com.duoc.gamer_events.model.Rol;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AdminDtosTest {

    @Test
    void crearUsuarioExigeContrasenaSeguraYRol() {
        assertThat(Validar.camposConError(new CrearUsuarioRequest("Ana Diaz", "ana@correo.cl", "Segura#2026", Rol.USER))).isEmpty();
        assertThat(Validar.camposConError(new CrearUsuarioRequest("A", "no-es-correo", "sinsimbolo1A", null)))
                .containsExactlyInAnyOrder("nombre", "email", "password", "rol");
    }

    @Test
    void cambiosDeRolBloqueoYModeracionSonObligatorios() {
        assertThat(Validar.camposConError(new CambiarRolRequest(null))).containsExactly("rol");
        assertThat(Validar.camposConError(new CambiarBloqueoRequest(null))).containsExactly("bloqueado");
        assertThat(Validar.camposConError(new ModerarComentarioRequest(true, "x".repeat(201)))).containsExactly("motivo");
        assertThat(Validar.camposConError(new ModerarComentarioRequest(false, null))).isEmpty();
    }

    @Test
    void comentarioAdminIncluyeElEstadoDeModeracion() {
        Comentario c = Datos.comentario(3L, Datos.evento(2L, null), Datos.usuario(1L, "ana@correo.cl", Rol.USER), "Hola");
        c.setOculto(true);
        c.setMotivoModeracion("Spam");
        ComentarioAdminResponse r = ComentarioAdminResponse.from(c);
        assertThat(r.eventoId()).isEqualTo(2L);
        assertThat(r.autorEmail()).isEqualTo("ana@correo.cl");
        assertThat(r.oculto()).isTrue();
        assertThat(r.motivo()).isEqualTo("Spam");
    }
}
