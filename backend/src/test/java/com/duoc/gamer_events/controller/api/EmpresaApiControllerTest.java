package com.duoc.gamer_events.controller.api;

import com.duoc.gamer_events.ApiLogin;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Gestion de marcas: solo una cuenta EMPRESA, y cada empresa solo sobre sus propias marcas
@SpringBootTest
@AutoConfigureMockMvc
class EmpresaApiControllerTest {

    @Autowired
    private MockMvc mvc;

    private String empresa;

    @BeforeEach
    void login() throws Exception {
        empresa = ApiLogin.empresa(mvc);
    }

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder req, String token, String cuerpo) {
        return req.header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON).content(cuerpo);
    }

    @Test
    void soloLasEmpresasGestionanMarcas() throws Exception {
        mvc.perform(get("/api/empresa/marcas")).andExpect(status().isUnauthorized());
        String jugador = ApiLogin.jugador1(mvc);
        mvc.perform(get("/api/empresa/marcas").header("Authorization", "Bearer " + jugador)).andExpect(status().isForbidden());
        mvc.perform(json(post("/api/empresa/marcas"), ApiLogin.admin(mvc), "{\"nombre\":\"Hack\"}")).andExpect(status().isForbidden());
    }

    @Test
    void laEmpresaCreaEditaYEliminaSuMarca() throws Exception {
        String creada = mvc.perform(json(post("/api/empresa/marcas"), empresa,
                        "{\"nombre\":\"Arcade Audio\",\"descripcion\":\"Audifonos\",\"secciones\":[\"EVENTOS\"],\"eventos\":[4]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.eventos[0].id").value(4))
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(creada, "$.id");

        // Aparece en la publicidad de EVENTOS y en el evento 4, pero no en el inicio
        mvc.perform(get("/api/publicidad").param("seccion", "EVENTOS"))
                .andExpect(jsonPath("$[*].nombre", hasItem("Arcade Audio")))
                .andExpect(jsonPath("$[0].empresaEmail").doesNotExist());
        mvc.perform(get("/api/inicio")).andExpect(jsonPath("$.marcas[*].nombre", not(hasItem("Arcade Audio"))));

        mvc.perform(json(put("/api/empresa/marcas/" + id), empresa,
                        "{\"nombre\":\"Arcade Audio\",\"descripcion\":\"Audifonos pro\",\"secciones\":[\"INICIO\"],\"eventos\":[]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.secciones[0]").value("INICIO"));
        mvc.perform(get("/api/empresa/marcas").header("Authorization", "Bearer " + empresa))
                .andExpect(status().isOk()).andExpect(jsonPath("$[*].nombre", hasItem("Arcade Audio")));

        mvc.perform(delete("/api/empresa/marcas/" + id).header("Authorization", "Bearer " + empresa))
                .andExpect(status().isNoContent());
        mvc.perform(delete("/api/empresa/marcas/" + id).header("Authorization", "Bearer " + empresa))
                .andExpect(status().isNotFound());
    }

    @Test
    void validaLosDatosYNoTocaMarcasDeOtraEmpresa() throws Exception {
        mvc.perform(json(post("/api/empresa/marcas"), empresa, "{\"nombre\":\"\",\"secciones\":[\"INICIO\"]}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detalles.nombre").exists());
        mvc.perform(json(post("/api/empresa/marcas"), empresa, "{\"nombre\":\"Marca X\",\"secciones\":[\"PORTADA\"]}"))
                .andExpect(status().isBadRequest());
        mvc.perform(json(post("/api/empresa/marcas"), empresa, "{\"nombre\":\"PixelForge Perifericos\"}"))
                .andExpect(status().isConflict());

        // Una empresa recien registrada no puede modificar las marcas de la empresa de prueba
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Otra Empresa\",\"email\":\"otra.empresa@gamerevents.cl\",\"password\":\"Otra#2026x\",\"empresa\":true}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.rol").value("EMPRESA"));
        String otra = ApiLogin.token(mvc, "otra.empresa@gamerevents.cl", "Otra#2026x");
        mvc.perform(get("/api/empresa/marcas").header("Authorization", "Bearer " + otra))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        mvc.perform(json(put("/api/empresa/marcas/1"), otra, "{\"nombre\":\"Robada\"}")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/empresa/marcas/1").header("Authorization", "Bearer " + otra)).andExpect(status().isNotFound());
    }
}
