package com.duoc.gamer_events.service;

import com.duoc.gamer_events.Datos;
import com.duoc.gamer_events.model.Perfil;
import com.duoc.gamer_events.model.Rol;
import com.duoc.gamer_events.model.Usuario;
import com.duoc.gamer_events.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PerfilServiceTest {

    private final UsuarioRepository repository = mock(UsuarioRepository.class);
    private final PerfilService service = new PerfilService(repository);

    @Test
    void guardaSoloJuegosYAvataresPermitidos() {
        Usuario usuario = Datos.usuario(1L, "ana@correo.cl", Rol.USER);
        when(repository.findByEmail("ana@correo.cl")).thenReturn(Optional.of(usuario));
        Perfil perfil = new Perfil();
        perfil.setNombreUsuario("ana_gamer");
        perfil.setAvatar("<script>");
        perfil.setJuegos(List.of("Valorant", "Juego inventado", "Valorant"));
        perfil.setNotificarRecordatorios(true);
        service.guardar("ana@correo.cl", perfil);
        verify(repository).save(usuario);
        assertThat(usuario.getAvatar()).isEqualTo(PerfilService.AVATARES.get(0));
        assertThat(usuario.getJuegos()).containsExactly("Valorant");

        Perfil leido = service.obtener("ana@correo.cl");
        assertThat(leido.getNombreUsuario()).isEqualTo("ana_gamer");
        assertThat(leido.isNotificarRecordatorios()).isTrue();

        perfil.setJuegos(null);
        perfil.setAvatar("🐉");
        service.guardar("ana@correo.cl", perfil);
        assertThat(usuario.getJuegos()).isEmpty();
        assertThat(service.obtener("ana@correo.cl").getAvatar()).isEqualTo("🐉");
    }

    @Test
    void avatarDesconocidoSeMuestraComoElPrimero() {
        Usuario usuario = Datos.usuario(1L, "ana@correo.cl", Rol.USER);
        usuario.setAvatar("x");
        when(repository.findByEmail("ana@correo.cl")).thenReturn(Optional.of(usuario));
        assertThat(service.obtener("ana@correo.cl").getAvatar()).isEqualTo(PerfilService.AVATARES.get(0));
        assertThatThrownBy(() -> service.obtener("nadie@correo.cl")).isInstanceOf(UsernameNotFoundException.class);
    }
}
