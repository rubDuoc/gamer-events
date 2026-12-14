package com.duoc.gamer_events_web.controller;

import com.duoc.gamer_events_web.client.BackendClient;
import com.duoc.gamer_events_web.client.Respuestas;
import com.duoc.gamer_events_web.model.NuevoUsuarioForm;
import com.duoc.gamer_events_web.security.UsuarioSesion;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// [Privada, solo ADMIN] gestion de usuarios y administradores, y moderacion de comentarios.
// La ruta /admin/** esta protegida en WebSecurityConfig y el backend vuelve a exigir el rol ADMIN.
@Controller
public class AdminController {

    private final BackendClient backendClient;

    public AdminController(BackendClient backendClient) {
        this.backendClient = backendClient;
    }

    // ---------------- Usuarios
    @GetMapping("/admin/usuarios")
    public String usuarios(@AuthenticationPrincipal UsuarioSesion admin, Model model) {
        model.addAttribute("nuevoUsuarioForm", new NuevoUsuarioForm());
        return cargarUsuarios(admin, model);
    }

    @PostMapping("/admin/usuarios")
    public String crearUsuario(@Valid @ModelAttribute NuevoUsuarioForm nuevoUsuarioForm, BindingResult result,
                               @AuthenticationPrincipal UsuarioSesion admin, Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                backendClient.adminCrearUsuario(admin.token(), nuevoUsuarioForm);
                flash.addFlashAttribute("mensaje", "Usuario " + nuevoUsuarioForm.getEmail() + " creado");
                return "redirect:/admin/usuarios";
            } catch (HttpClientErrorException.BadRequest | HttpClientErrorException.Conflict e) {
                result.reject("api", MensajesApi.de(e));
            }
        }
        return cargarUsuarios(admin, model);
    }

    @PostMapping("/admin/usuarios/{id}/rol")
    public String cambiarRol(@PathVariable Long id, @RequestParam String rol,
                             @AuthenticationPrincipal UsuarioSesion admin, RedirectAttributes flash) {
        return ejecutar("/admin/usuarios", flash, "Rol actualizado", () -> backendClient.adminCambiarRol(admin.token(), id, rol));
    }

    @PostMapping("/admin/usuarios/{id}/bloqueo")
    public String cambiarBloqueo(@PathVariable Long id, @RequestParam boolean bloqueado,
                                 @AuthenticationPrincipal UsuarioSesion admin, RedirectAttributes flash) {
        return ejecutar("/admin/usuarios", flash, bloqueado ? "Cuenta bloqueada" : "Cuenta desbloqueada",
                () -> backendClient.adminCambiarBloqueo(admin.token(), id, bloqueado));
    }

    // ---------------- Moderacion de comentarios
    @GetMapping("/admin/comentarios")
    public String comentarios(@AuthenticationPrincipal UsuarioSesion admin, Model model) {
        var comentarios = backendClient.adminComentarios(admin.token());
        model.addAttribute("comentarios", comentarios);
        model.addAttribute("ocultos", comentarios.stream().filter(Respuestas.ComentarioAdmin::oculto).count());
        return "admin-comentarios";
    }

    @PostMapping("/admin/comentarios/{id}/moderacion")
    public String moderar(@PathVariable Long id, @RequestParam boolean oculto, @RequestParam(required = false) String motivo,
                          @AuthenticationPrincipal UsuarioSesion admin, RedirectAttributes flash) {
        return ejecutar("/admin/comentarios", flash, oculto ? "Comentario ocultado" : "Comentario publicado nuevamente",
                () -> backendClient.adminModerarComentario(admin.token(), id, oculto, motivo));
    }

    private String cargarUsuarios(UsuarioSesion admin, Model model) {
        model.addAttribute("usuarios", backendClient.adminUsuarios(admin.token()));
        model.addAttribute("emailAdmin", admin.email());
        return "admin-usuarios";
    }

    private String ejecutar(String pagina, RedirectAttributes flash, String exito, Runnable accion) {
        try {
            accion.run();
            flash.addFlashAttribute("mensaje", exito);
        } catch (HttpClientErrorException.BadRequest | HttpClientErrorException.NotFound e) {
            flash.addFlashAttribute("error", MensajesApi.de(e));
        }
        return "redirect:" + pagina;
    }
}
