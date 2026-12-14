package com.duoc.gamer_events.service;

import com.duoc.gamer_events.dto.AdminDtos.ComentarioAdminResponse;
import com.duoc.gamer_events.dto.AdminDtos.CrearUsuarioRequest;
import com.duoc.gamer_events.dto.UsuarioResponse;
import com.duoc.gamer_events.model.Comentario;
import com.duoc.gamer_events.model.Rol;
import com.duoc.gamer_events.model.Usuario;
import com.duoc.gamer_events.repository.ComentarioRepository;
import com.duoc.gamer_events.repository.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

// [Privada, solo ADMIN] Gestion de usuarios y administradores, y moderacion de comentarios.
// Cada accion queda registrada en el log con el administrador que la realizo.
@Slf4j
@Service
@Transactional
public class AdminService {

    private final UsuarioRepository usuarioRepository;
    private final ComentarioRepository comentarioRepository;
    private final UsuarioService usuarioService;

    public AdminService(UsuarioRepository usuarioRepository, ComentarioRepository comentarioRepository,
                        UsuarioService usuarioService) {
        this.usuarioRepository = usuarioRepository;
        this.comentarioRepository = comentarioRepository;
        this.usuarioService = usuarioService;
    }

    // ---------------- Usuarios
    @Transactional(readOnly = true)
    public List<UsuarioResponse> usuarios() {
        return usuarioRepository.findAll().stream()
                .sorted(Comparator.comparing(Usuario::getId))
                .map(UsuarioResponse::from).toList();
    }

    public UsuarioResponse crearUsuario(CrearUsuarioRequest request, String emailAdmin) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo");
        }
        Usuario usuario = usuarioRepository.save(
                usuarioService.nuevoUsuario(request.nombre().trim(), email, request.password(), request.rol()));
        log.info("ADMIN {} creo el usuario id={} con rol {}", emailAdmin, usuario.getId(), usuario.getRol());
        return UsuarioResponse.from(usuario);
    }

    // Un ADMIN no puede quitarse su propio rol: evita que el sitio quede sin administradores por error
    public UsuarioResponse cambiarRol(Long id, Rol rol, String emailAdmin) {
        Usuario usuario = buscarOtroUsuario(id, emailAdmin, "No puedes cambiar tu propio rol");
        usuario.setRol(rol);
        log.info("ADMIN {} cambio el rol del usuario id={} a {}", emailAdmin, id, rol);
        return UsuarioResponse.from(usuario);
    }

    // Bloquear impide iniciar sesion y anula los tokens vigentes de esa cuenta
    public UsuarioResponse cambiarBloqueo(Long id, boolean bloqueado, String emailAdmin) {
        Usuario usuario = buscarOtroUsuario(id, emailAdmin, "No puedes bloquear tu propia cuenta");
        usuario.setBloqueado(bloqueado);
        log.info("ADMIN {} {} al usuario id={}", emailAdmin, bloqueado ? "bloqueo" : "desbloqueo", id);
        return UsuarioResponse.from(usuario);
    }

    // ---------------- Moderacion de comentarios
    @Transactional(readOnly = true)
    public List<ComentarioAdminResponse> comentarios() {
        return comentarioRepository.findAllByOrderByFechaDesc().stream().map(ComentarioAdminResponse::from).toList();
    }

    public ComentarioAdminResponse moderarComentario(Long id, boolean oculto, String motivo, String emailAdmin) {
        Comentario comentario = comentarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comentario no encontrado"));
        if (oculto && (motivo == null || motivo.isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indica el motivo para ocultar el comentario");
        }
        comentario.setOculto(oculto);
        comentario.setMotivoModeracion(oculto ? motivo.trim() : null);
        log.info("ADMIN {} {} el comentario id={}", emailAdmin, oculto ? "oculto" : "volvio a publicar", id);
        return ComentarioAdminResponse.from(comentario);
    }

    private Usuario buscarOtroUsuario(Long id, String emailAdmin, String mensajePropio) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        if (usuario.getEmail().equals(emailAdmin)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, mensajePropio);
        }
        return usuario;
    }
}
