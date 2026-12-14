package com.duoc.gamer_events.controller.api;

import com.duoc.gamer_events.dto.AdminDtos.CambiarBloqueoRequest;
import com.duoc.gamer_events.dto.AdminDtos.CambiarRolRequest;
import com.duoc.gamer_events.dto.AdminDtos.ComentarioAdminResponse;
import com.duoc.gamer_events.dto.AdminDtos.CrearUsuarioRequest;
import com.duoc.gamer_events.dto.AdminDtos.ModerarComentarioRequest;
import com.duoc.gamer_events.dto.UsuarioResponse;
import com.duoc.gamer_events.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// [Privada, solo rol ADMIN] protegida en WebSecurityConfig con hasRole("ADMIN")
// Gestion de usuarios y administradores, y moderacion de comentarios ofensivos o ilegales
@RestController
@RequestMapping("/api/admin")
public class AdminApiController {

    private final AdminService adminService;

    public AdminApiController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/usuarios")
    public List<UsuarioResponse> usuarios() {
        return adminService.usuarios();
    }

    @PostMapping("/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse crearUsuario(@Valid @RequestBody CrearUsuarioRequest request, Authentication auth) {
        return adminService.crearUsuario(request, auth.getName());
    }

    @PutMapping("/usuarios/{id}/rol")
    public UsuarioResponse cambiarRol(@PathVariable Long id, @Valid @RequestBody CambiarRolRequest request, Authentication auth) {
        return adminService.cambiarRol(id, request.rol(), auth.getName());
    }

    @PutMapping("/usuarios/{id}/bloqueo")
    public UsuarioResponse cambiarBloqueo(@PathVariable Long id, @Valid @RequestBody CambiarBloqueoRequest request,
                                          Authentication auth) {
        return adminService.cambiarBloqueo(id, request.bloqueado(), auth.getName());
    }

    @GetMapping("/comentarios")
    public List<ComentarioAdminResponse> comentarios() {
        return adminService.comentarios();
    }

    @PutMapping("/comentarios/{id}/moderacion")
    public ComentarioAdminResponse moderarComentario(@PathVariable Long id, @Valid @RequestBody ModerarComentarioRequest request,
                                                     Authentication auth) {
        return adminService.moderarComentario(id, request.oculto(), request.motivo(), auth.getName());
    }
}
