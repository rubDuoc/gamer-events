package com.duoc.gamer_events_web.controller;

import com.duoc.gamer_events_web.ErroresApi;
import com.duoc.gamer_events_web.Sesiones;
import com.duoc.gamer_events_web.client.BackendClient;
import com.duoc.gamer_events_web.client.Respuestas;
import com.duoc.gamer_events_web.model.NuevoUsuarioForm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.HttpClientErrorException;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Paginas de administracion: solo el rol ADMIN; las acciones se envian al backend con el token del admin
@SpringBootTest
@AutoConfigureMockMvc
class AdminControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private BackendClient backendClient;

    @BeforeEach
    void respuestas() {
        when(backendClient.adminUsuarios(Sesiones.TOKEN_ADMIN)).thenReturn(List.of(
                new Respuestas.Usuario(1L, "Jugador Uno", "jugador1@gamerevents.cl", "USER", false),
                new Respuestas.Usuario(2L, "Jugador Dos", "jugador2@gamerevents.cl", "ADMIN", true),
                new Respuestas.Usuario(3L, "Administrador", "admin@gamerevents.cl", "ADMIN", false)));
        when(backendClient.adminComentarios(Sesiones.TOKEN_ADMIN)).thenReturn(List.of(
                new Respuestas.ComentarioAdmin(5L, 1L, "Copa", "Jugador Uno", "jugador1@gamerevents.cl", "<b>hola</b>",
                        LocalDateTime.now(), false, null),
                new Respuestas.ComentarioAdmin(6L, 1L, "Copa", "Jugador Dos", "jugador2@gamerevents.cl", "spam",
                        LocalDateTime.now(), true, "Spam")));
    }

    private static HttpClientErrorException error(HttpStatus status, String mensaje) {
        return ErroresApi.mensaje(status, mensaje);
    }

    @Test
    void soloElAdminEntra() throws Exception {
        mvc.perform(get("/admin/usuarios")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/admin/usuarios").with(authentication(Sesiones.usuario()))).andExpect(status().isForbidden());
        mvc.perform(get("/admin/comentarios").with(authentication(Sesiones.usuario()))).andExpect(status().isForbidden());
        verify(backendClient, never()).adminUsuarios(any());
    }

    @Test
    void listaUsuariosSinAccionesSobreSiMismo() throws Exception {
        mvc.perform(get("/admin/usuarios").with(authentication(Sesiones.admin())))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("jugador2@gamerevents.cl")))
                .andExpect(content().string(containsString("Desbloquear")))
                .andExpect(content().string(containsString("Tu cuenta")));
    }

    @Test
    void creaUsuariosValidandoElFormulario() throws Exception {
        mvc.perform(post("/admin/usuarios").with(csrf()).with(authentication(Sesiones.admin()))
                        .param("nombre", "Nueva Moderadora").param("email", "mod@gamerevents.cl")
                        .param("password", "Modera#2026").param("rol", "ADMIN"))
                .andExpect(redirectedUrl("/admin/usuarios"))
                .andExpect(flash().attribute("mensaje", "Usuario mod@gamerevents.cl creado"));
        verify(backendClient).adminCrearUsuario(eq(Sesiones.TOKEN_ADMIN), any(NuevoUsuarioForm.class));

        mvc.perform(post("/admin/usuarios").with(csrf()).with(authentication(Sesiones.admin()))
                        .param("nombre", "x").param("email", "malo").param("password", "123").param("rol", "ROOT"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Rol no valido")));
    }

    @Test
    void muestraElErrorDelBackendAlCrear() throws Exception {
        doThrow(error(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo"))
                .when(backendClient).adminCrearUsuario(eq(Sesiones.TOKEN_ADMIN), any());
        mvc.perform(post("/admin/usuarios").with(csrf()).with(authentication(Sesiones.admin()))
                        .param("nombre", "Repetida").param("email", "jugador1@gamerevents.cl")
                        .param("password", "Modera#2026").param("rol", "USER"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ya existe una cuenta con ese correo")));
    }

    @Test
    void cambiaRolYBloqueo() throws Exception {
        mvc.perform(post("/admin/usuarios/1/rol").with(csrf()).with(authentication(Sesiones.admin())).param("rol", "ADMIN"))
                .andExpect(redirectedUrl("/admin/usuarios")).andExpect(flash().attribute("mensaje", "Rol actualizado"));
        mvc.perform(post("/admin/usuarios/1/bloqueo").with(csrf()).with(authentication(Sesiones.admin())).param("bloqueado", "true"))
                .andExpect(flash().attribute("mensaje", "Cuenta bloqueada"));
        mvc.perform(post("/admin/usuarios/1/bloqueo").with(csrf()).with(authentication(Sesiones.admin())).param("bloqueado", "false"))
                .andExpect(flash().attribute("mensaje", "Cuenta desbloqueada"));
        verify(backendClient).adminCambiarRol(Sesiones.TOKEN_ADMIN, 1L, "ADMIN");
        verify(backendClient).adminCambiarBloqueo(Sesiones.TOKEN_ADMIN, 1L, true);

        doThrow(error(HttpStatus.BAD_REQUEST, "No puedes bloquear tu propia cuenta"))
                .when(backendClient).adminCambiarBloqueo(Sesiones.TOKEN_ADMIN, 3L, true);
        mvc.perform(post("/admin/usuarios/3/bloqueo").with(csrf()).with(authentication(Sesiones.admin())).param("bloqueado", "true"))
                .andExpect(flash().attribute("error", "No puedes bloquear tu propia cuenta"));
    }

    @Test
    void moderaComentariosYEscapaElTexto() throws Exception {
        mvc.perform(get("/admin/comentarios").with(authentication(Sesiones.admin())))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("2 comentarios, 1 ocultos")))
                .andExpect(content().string(containsString("&lt;b&gt;hola&lt;/b&gt;")))
                .andExpect(content().string(not(containsString("<b>hola</b>"))));

        mvc.perform(post("/admin/comentarios/5/moderacion").with(csrf()).with(authentication(Sesiones.admin()))
                        .param("oculto", "true").param("motivo", "Lenguaje ofensivo"))
                .andExpect(redirectedUrl("/admin/comentarios")).andExpect(flash().attribute("mensaje", "Comentario ocultado"));
        mvc.perform(post("/admin/comentarios/6/moderacion").with(csrf()).with(authentication(Sesiones.admin())).param("oculto", "false"))
                .andExpect(flash().attribute("mensaje", "Comentario publicado nuevamente"));
        verify(backendClient).adminModerarComentario(Sesiones.TOKEN_ADMIN, 5L, true, "Lenguaje ofensivo");

        doThrow(error(HttpStatus.NOT_FOUND, "Comentario no encontrado"))
                .when(backendClient).adminModerarComentario(Sesiones.TOKEN_ADMIN, 9L, true, "x");
        mvc.perform(post("/admin/comentarios/9/moderacion").with(csrf()).with(authentication(Sesiones.admin()))
                        .param("oculto", "true").param("motivo", "x"))
                .andExpect(flash().attribute("error", "Comentario no encontrado"));
    }

    @Test
    void elMenuDeAdministracionSoloLoVeElAdmin() throws Exception {
        when(backendClient.perfil(any())).thenReturn(new com.duoc.gamer_events_web.model.Perfil());
        when(backendClient.opcionesPerfil(any())).thenReturn(new Respuestas.OpcionesPerfil(List.of(), List.of()));
        mvc.perform(get("/perfil").with(authentication(Sesiones.admin()))).andExpect(content().string(containsString("/admin/usuarios")));
        mvc.perform(get("/perfil").with(authentication(Sesiones.usuario())))
                .andExpect(content().string(not(containsString("/admin/usuarios"))));
        mvc.perform(get("/admin/usuarios").accept(MediaType.TEXT_HTML)).andExpect(status().is3xxRedirection());
    }
}
