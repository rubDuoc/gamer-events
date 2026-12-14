package com.duoc.gamer_events.security;

import com.duoc.gamer_events.Datos;
import com.duoc.gamer_events.model.Rol;
import com.duoc.gamer_events.model.Usuario;
import com.duoc.gamer_events.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UsuarioDetailsServiceTest {

    private final UsuarioRepository repository = mock(UsuarioRepository.class);
    private final UsuarioDetailsService service = new UsuarioDetailsService(repository);

    @Test
    void cargaElUsuarioConSuRolDesdeLaBd() {
        when(repository.findByEmail("admin@correo.cl")).thenReturn(Optional.of(Datos.usuario(1L, "admin@correo.cl", Rol.ADMIN)));
        UserDetails usuario = service.loadUserByUsername(" ADMIN@correo.cl ");
        assertThat(usuario.getUsername()).isEqualTo("admin@correo.cl");
        assertThat(usuario.getAuthorities()).extracting(Object::toString).containsExactly("ROLE_ADMIN");
        assertThat(usuario.isEnabled()).isTrue();
    }

    @Test
    void unaCuentaBloqueadaQuedaDeshabilitada() {
        Usuario bloqueado = Datos.usuario(2L, "malo@correo.cl", Rol.USER);
        bloqueado.setBloqueado(true);
        when(repository.findByEmail("malo@correo.cl")).thenReturn(Optional.of(bloqueado));
        assertThat(service.loadUserByUsername("malo@correo.cl").isEnabled()).isFalse();
    }

    @Test
    void usuarioInexistente() {
        assertThatThrownBy(() -> service.loadUserByUsername("nadie@correo.cl")).isInstanceOf(UsernameNotFoundException.class);
    }
}
