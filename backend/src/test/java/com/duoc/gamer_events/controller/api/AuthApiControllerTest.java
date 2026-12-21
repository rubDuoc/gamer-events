package com.duoc.gamer_events.controller.api;

import com.duoc.gamer_events.model.Usuario;
import com.duoc.gamer_events.repository.UsuarioRepository;
import com.jayway.jsonpath.JsonPath;
import org.springframework.test.web.servlet.ResultActions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthApiControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioRepository usuarios;

    @Test
    void loginEntregaUnJwtConLosRoles() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@gamerevents.cl\",\"password\":\"Admin#2026\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.nombre").value("Administrador"))
                .andExpect(jsonPath("$.roles[0]").value("ROLE_ADMIN"));
    }

    @Test
    void credencialesIncorrectasMismoMensaje() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"noexiste@gamerevents.cl\",\"password\":\"Clave#2026\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Correo o contraseña incorrectos"));
    }

    @Test
    void registroCreaUnUsuarioYRechazaDuplicados() throws Exception {
        String cuerpo = "{\"nombre\":\"Nueva Jugadora\",\"email\":\"nueva.auth@gamerevents.cl\",\"password\":\"Nueva#2026\"}";
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.rol").value("USER"));
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"malo\"}"))
                .andExpect(status().isBadRequest());
    }

    private String login(String email, String password) throws Exception {
        return mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andReturn().getResponse().getContentAsString();
    }

    private ResultActions refresh(String refreshToken) throws Exception {
        return mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\"" + refreshToken + "\"}"));
    }

    @Test
    void elTokenSeRenuevaUnaSolaVezYSuReutilizacionCierraLaSesion() throws Exception {
        String r1 = JsonPath.read(login("jugador2@gamerevents.cl", "Jugador2#2026"), "$.refreshToken");
        String respuesta = refresh(r1).andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.expiraEnSegundos").value(3600))
                .andReturn().getResponse().getContentAsString();
        String r2 = JsonPath.read(respuesta, "$.refreshToken");
        String jwt = JsonPath.read(respuesta, "$.token");
        mvc.perform(get("/api/perfil").header("Authorization", "Bearer " + jwt)).andExpect(status().isOk());

        // Alguien reutiliza el token anterior (robado): se rechaza y tambien se revoca el vigente
        refresh(r1).andExpect(status().isUnauthorized());
        refresh(r2).andExpect(status().isUnauthorized());
        refresh("no-existe").andExpect(status().isUnauthorized());
        refresh("").andExpect(status().isBadRequest());
    }

    @Test
    void cerrarSesionRevocaElTokenDeRenovacion() throws Exception {
        String r = JsonPath.read(login("admin@gamerevents.cl", "Admin#2026"), "$.refreshToken");
        mvc.perform(post("/api/auth/logout").contentType(MediaType.APPLICATION_JSON).content("{\"refreshToken\":\"" + r + "\"}"))
                .andExpect(status().isNoContent());
        refresh(r).andExpect(status().isUnauthorized());
    }

    @Test
    void unaCuentaBloqueadaNoRenuevaElToken() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Bloqueable\",\"email\":\"bloqueable@gamerevents.cl\",\"password\":\"Bloquea#2026\"}"));
        String r = JsonPath.read(login("bloqueable@gamerevents.cl", "Bloquea#2026"), "$.refreshToken");
        Usuario usuario = usuarios.findByEmail("bloqueable@gamerevents.cl").orElseThrow();
        usuario.setBloqueado(true);
        usuarios.save(usuario);
        refresh(r).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.error").value("La cuenta esta bloqueada"));
    }
}
