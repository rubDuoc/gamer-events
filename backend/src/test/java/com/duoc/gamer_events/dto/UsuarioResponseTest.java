package com.duoc.gamer_events.dto;

import com.duoc.gamer_events.Datos;
import com.duoc.gamer_events.model.Rol;
import com.duoc.gamer_events.model.Usuario;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioResponseTest {

    @Test
    void noExponeLaContrasenaEIncluyeElBloqueo() {
        Usuario u = Datos.usuario(1L, "ana@correo.cl", Rol.USER);
        u.setBloqueado(true);
        UsuarioResponse r = UsuarioResponse.from(u);
        assertThat(r.bloqueado()).isTrue();
        assertThat(r.toString()).doesNotContain("hash");
    }
}
