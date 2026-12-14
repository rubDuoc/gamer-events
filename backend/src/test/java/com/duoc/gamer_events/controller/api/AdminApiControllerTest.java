package com.duoc.gamer_events.controller.api;

import com.duoc.gamer_events.ApiLogin;
import com.duoc.gamer_events.repository.UsuarioRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Gestion de usuarios y moderacion de comentarios: solo un ADMIN puede usar estas APIs
@SpringBootTest
@AutoConfigureMockMvc
class AdminApiControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioRepository usuarios;

    private String admin;
    private String jugador;

    @BeforeEach
    void login() throws Exception {
        admin = ApiLogin.admin(mvc);
        jugador = ApiLogin.jugador1(mvc);
    }

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder req, String token, String cuerpo) {
        return req.header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON).content(cuerpo);
    }

    @Test
    void unUsuarioComunNoPuedeAdministrar() throws Exception {
        mvc.perform(get("/api/admin/usuarios").header("Authorization", "Bearer " + jugador)).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/comentarios").header("Authorization", "Bearer " + jugador)).andExpect(status().isForbidden());
        mvc.perform(json(put("/api/admin/usuarios/1/rol"), jugador, "{\"rol\":\"ADMIN\"}")).andExpect(status().isForbidden());
    }

    @Test
    void elAdminCreaUnUsuarioYLeCambiaElRol() throws Exception {
        String respuesta = mvc.perform(json(post("/api/admin/usuarios"), admin,
                        "{\"nombre\":\"Moderadora\",\"email\":\"moderadora@gamerevents.cl\",\"password\":\"Modera#2026\",\"rol\":\"USER\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(respuesta, "$.id");

        mvc.perform(json(put("/api/admin/usuarios/" + id + "/rol"), admin, "{\"rol\":\"ADMIN\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("ADMIN"));
        mvc.perform(get("/api/admin/usuarios").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$[?(@.email=='moderadora@gamerevents.cl')].rol").value("ADMIN"));

        // Correo repetido y datos invalidos
        mvc.perform(json(post("/api/admin/usuarios"), admin,
                        "{\"nombre\":\"Otra\",\"email\":\"moderadora@gamerevents.cl\",\"password\":\"Modera#2026\",\"rol\":\"USER\"}"))
                .andExpect(status().isConflict());
        mvc.perform(json(post("/api/admin/usuarios"), admin, "{\"nombre\":\"\",\"email\":\"x\",\"password\":\"123\",\"rol\":null}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles.password").exists())
                .andExpect(jsonPath("$.detalles.rol").exists());
    }

    @Test
    void bloquearImpideIniciarSesionYAnulaElToken() throws Exception {
        Long id = usuarios.findByEmail(ApiLogin.JUGADOR2).orElseThrow().getId();
        String tokenAntes = ApiLogin.jugador2(mvc);
        try {
            mvc.perform(json(put("/api/admin/usuarios/" + id + "/bloqueo"), admin, "{\"bloqueado\":true}"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.bloqueado").value(true));
            mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"" + ApiLogin.JUGADOR2 + "\",\"password\":\"Jugador2#2026\"}"))
                    .andExpect(status().isUnauthorized());
            mvc.perform(get("/api/eventos").header("Authorization", "Bearer " + tokenAntes)).andExpect(status().isUnauthorized());
        } finally {
            mvc.perform(json(put("/api/admin/usuarios/" + id + "/bloqueo"), admin, "{\"bloqueado\":false}"))
                    .andExpect(status().isOk());
        }
        mvc.perform(get("/api/eventos").header("Authorization", "Bearer " + ApiLogin.jugador2(mvc))).andExpect(status().isOk());
    }

    @Test
    void elAdminNoSePuedeBloquearASiMismo() throws Exception {
        Long id = usuarios.findByEmail(ApiLogin.ADMIN).orElseThrow().getId();
        mvc.perform(json(put("/api/admin/usuarios/" + id + "/bloqueo"), admin, "{\"bloqueado\":true}"))
                .andExpect(status().isBadRequest());
        mvc.perform(json(put("/api/admin/usuarios/9999/rol"), admin, "{\"rol\":\"USER\"}")).andExpect(status().isNotFound());
    }

    @Test
    void moderaComentarios() throws Exception {
        String respuesta = mvc.perform(json(post("/api/eventos/2/comentarios"), jugador, "{\"texto\":\"Comentario para moderar\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(respuesta, "$.id");

        mvc.perform(json(put("/api/admin/comentarios/" + id + "/moderacion"), admin, "{\"oculto\":true,\"motivo\":\"Spam\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.oculto").value(true)).andExpect(jsonPath("$.motivo").value("Spam"));
        mvc.perform(get("/api/eventos/2/comentarios").header("Authorization", "Bearer " + jugador))
                .andExpect(jsonPath("$[?(@.id==" + id + ")]").isEmpty());
        mvc.perform(get("/api/admin/comentarios").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$[?(@.id==" + id + ")].oculto").value(true));

        mvc.perform(json(put("/api/admin/comentarios/" + id + "/moderacion"), admin, "{\"oculto\":false}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.oculto").value(false));
        mvc.perform(json(put("/api/admin/comentarios/" + id + "/moderacion"), admin, "{\"oculto\":true}"))
                .andExpect(status().isBadRequest());
    }
}
