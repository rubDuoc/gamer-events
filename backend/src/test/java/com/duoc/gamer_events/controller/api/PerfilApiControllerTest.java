package com.duoc.gamer_events.controller.api;

import com.duoc.gamer_events.ApiLogin;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PerfilApiControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void elUsuarioVeYEditaSoloSuPerfil() throws Exception {
        String token = "Bearer " + ApiLogin.jugador2(mvc);
        mvc.perform(get("/api/perfil/opciones").header("Authorization", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.juegos").isArray());
        mvc.perform(put("/api/perfil").header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreUsuario\":\"jugador_dos\",\"avatar\":\"👾\",\"juegos\":[\"Valorant\"]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nombreUsuario").value("jugador_dos"));
        mvc.perform(get("/api/perfil").header("Authorization", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.juegos[0]").value("Valorant"));
        mvc.perform(put("/api/perfil").header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreUsuario\":\"<b>x</b>\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/perfil")).andExpect(status().isUnauthorized());
    }
}
