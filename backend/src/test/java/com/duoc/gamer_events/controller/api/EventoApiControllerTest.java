package com.duoc.gamer_events.controller.api;

import com.duoc.gamer_events.ApiLogin;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.equalTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EventoApiControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void inicioEsPublico() throws Exception {
        mvc.perform(get("/api/inicio")).andExpect(status().isOk()).andExpect(jsonPath("$.marcas").isArray());
    }

    @Test
    void buscarFiltrarYVerDetalleConToken() throws Exception {
        String token = "Bearer " + ApiLogin.jugador1(mvc);
        mvc.perform(get("/api/eventos").param("categoria", "Torneo").header("Authorization", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$[*].categoria", everyItem(equalTo("Torneo"))));
        mvc.perform(get("/api/eventos/filtros").header("Authorization", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ubicaciones").isArray());
        mvc.perform(get("/api/eventos/1").header("Authorization", token)).andExpect(status().isOk());
        mvc.perform(get("/api/eventos/9999").header("Authorization", token)).andExpect(status().isNotFound());
    }
}
