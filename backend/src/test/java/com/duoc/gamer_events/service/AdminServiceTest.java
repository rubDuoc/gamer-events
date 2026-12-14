package com.duoc.gamer_events.service;

import com.duoc.gamer_events.Datos;
import com.duoc.gamer_events.dto.AdminDtos.ComentarioAdminResponse;
import com.duoc.gamer_events.dto.AdminDtos.CrearUsuarioRequest;
import com.duoc.gamer_events.dto.UsuarioResponse;
import com.duoc.gamer_events.model.Comentario;
import com.duoc.gamer_events.model.Evento;
import com.duoc.gamer_events.model.Rol;
import com.duoc.gamer_events.model.Usuario;
import com.duoc.gamer_events.repository.ComentarioRepository;
import com.duoc.gamer_events.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminServiceTest {

    private static final String ADMIN = "admin@gamerevents.cl";

    private UsuarioRepository usuarios;
    private ComentarioRepository comentarios;
    private AdminService service;
    private Usuario admin;
    private Usuario jugador;

    @BeforeEach
    void preparar() {
        usuarios = mock(UsuarioRepository.class);
        comentarios = mock(ComentarioRepository.class);
        service = new AdminService(usuarios, comentarios, new UsuarioService(usuarios, new BCryptPasswordEncoder()));
        admin = Datos.usuario(3L, ADMIN, Rol.ADMIN);
        jugador = Datos.usuario(1L, "jugador1@gamerevents.cl", Rol.USER);
        when(usuarios.findById(3L)).thenReturn(Optional.of(admin));
        when(usuarios.findById(1L)).thenReturn(Optional.of(jugador));
        when(usuarios.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void listaLosUsuariosOrdenadosSinContrasena() {
        when(usuarios.findAll()).thenReturn(List.of(admin, jugador));
        List<UsuarioResponse> lista = service.usuarios();
        assertThat(lista).extracting(UsuarioResponse::id).containsExactly(1L, 3L);
    }

    @Test
    void creaUsuariosYAdministradoresConContrasenaCifrada() {
        UsuarioResponse nuevo = service.crearUsuario(
                new CrearUsuarioRequest(" Nueva Admin ", " NUEVA@gamerevents.cl ", "Segura#2026", Rol.ADMIN), ADMIN);
        assertThat(nuevo.email()).isEqualTo("nueva@gamerevents.cl");
        assertThat(nuevo.nombre()).isEqualTo("Nueva Admin");
        assertThat(nuevo.rol()).isEqualTo(Rol.ADMIN);
        verify(usuarios).save(org.mockito.ArgumentMatchers.argThat(u -> u.getPassword().startsWith("$2")));
    }

    @Test
    void noCreaUnCorreoRepetido() {
        when(usuarios.existsByEmail("jugador1@gamerevents.cl")).thenReturn(true);
        CrearUsuarioRequest request = new CrearUsuarioRequest("Otro", "jugador1@gamerevents.cl", "Segura#2026", Rol.USER);
        assertThatThrownBy(() -> service.crearUsuario(request, ADMIN))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("Ya existe");
    }

    @Test
    void cambiaElRolYElBloqueoDeOtroUsuario() {
        assertThat(service.cambiarRol(1L, Rol.ADMIN, ADMIN).rol()).isEqualTo(Rol.ADMIN);
        assertThat(service.cambiarBloqueo(1L, true, ADMIN).bloqueado()).isTrue();
        assertThat(service.cambiarBloqueo(1L, false, ADMIN).bloqueado()).isFalse();
    }

    @Test
    void elAdminNoPuedeQuitarseElRolNiBloquearse() {
        assertThatThrownBy(() -> service.cambiarRol(3L, Rol.USER, ADMIN)).hasMessageContaining("tu propio rol");
        assertThatThrownBy(() -> service.cambiarBloqueo(3L, true, ADMIN)).hasMessageContaining("tu propia cuenta");
        assertThat(admin.getRol()).isEqualTo(Rol.ADMIN);
        assertThat(admin.isBloqueado()).isFalse();
    }

    @Test
    void usuarioInexistenteDevuelve404() {
        assertThatThrownBy(() -> service.cambiarRol(99L, Rol.USER, ADMIN)).hasMessageContaining("Usuario no encontrado");
    }

    @Test
    void ocultaYVuelveAPublicarComentariosConMotivo() {
        Evento evento = Datos.evento(1L, null);
        Comentario comentario = Datos.comentario(5L, evento, jugador, "Comentario reportado");
        when(comentarios.findById(5L)).thenReturn(Optional.of(comentario));
        when(comentarios.findAllByOrderByFechaDesc()).thenReturn(List.of(comentario));

        ComentarioAdminResponse oculto = service.moderarComentario(5L, true, " Lenguaje ofensivo ", ADMIN);
        assertThat(oculto.oculto()).isTrue();
        assertThat(oculto.motivo()).isEqualTo("Lenguaje ofensivo");
        assertThat(service.comentarios()).hasSize(1);

        ComentarioAdminResponse visible = service.moderarComentario(5L, false, null, ADMIN);
        assertThat(visible.oculto()).isFalse();
        assertThat(visible.motivo()).isNull();
    }

    @Test
    void ocultarExigeMotivoYUnComentarioExistente() {
        Comentario comentario = Datos.comentario(5L, Datos.evento(1L, null), jugador, "Texto");
        when(comentarios.findById(5L)).thenReturn(Optional.of(comentario));
        assertThatThrownBy(() -> service.moderarComentario(5L, true, " ", ADMIN)).hasMessageContaining("motivo");
        assertThatThrownBy(() -> service.moderarComentario(5L, true, null, ADMIN)).hasMessageContaining("motivo");
        assertThatThrownBy(() -> service.moderarComentario(9L, true, "x", ADMIN)).hasMessageContaining("no encontrado");
        verify(comentarios, never()).delete(any());
    }
}
