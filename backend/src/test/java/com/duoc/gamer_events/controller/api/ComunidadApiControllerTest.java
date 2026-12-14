package com.duoc.gamer_events.controller.api;

import com.duoc.gamer_events.ApiLogin;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ComunidadApiControllerTest {

    private static final byte[] JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0, 1, 2};

    @Autowired
    private MockMvc mvc;

    @Test
    void elAdminSubeVeYEliminaUnaFotoDeUnEventoInicial() throws Exception {
        String admin = "Bearer " + ApiLogin.admin(mvc);
        String json = mvc.perform(multipart("/api/eventos/3/fotos").file(new MockMultipartFile("archivo", "a.jpg", "image/jpeg", JPG))
                        .header("Authorization", admin))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(json, "$.id");

        mvc.perform(get("/api/media/" + id + "/archivo").header("Authorization", admin))
                .andExpect(status().isOk()).andExpect(header().string("Content-Type", "image/jpeg"));
        mvc.perform(get("/api/eventos/3/media").header("Authorization", admin)).andExpect(status().isOk());
        mvc.perform(delete("/api/media/" + id).header("Authorization", admin)).andExpect(status().isNoContent());
        mvc.perform(get("/api/media/" + id + "/archivo").header("Authorization", admin)).andExpect(status().isNotFound());
    }

    @Test
    void comentarioOfensivoSeRechazaConUnMensajeClaro() throws Exception {
        String token = "Bearer " + ApiLogin.jugador1(mvc);
        mvc.perform(post("/api/eventos/1/comentarios").header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"texto\":\"eres un imbecil\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El comentario contiene lenguaje ofensivo o contenido ilegal y no fue publicado"));
    }

    @Test
    void videoCompartirYValoracion() throws Exception {
        String admin = "Bearer " + ApiLogin.admin(mvc);
        mvc.perform(post("/api/eventos/4/videos").header("Authorization", admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://youtu.be/dQw4w9WgXcQ\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.videoId").value("dQw4w9WgXcQ"));
        mvc.perform(post("/api/eventos/4/compartir").header("Authorization", admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"red\":\"WHATSAPP\"}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/eventos/4/valoracion").header("Authorization", admin)).andExpect(status().isOk());
        mvc.perform(post("/api/eventos/4/compartir").header("Authorization", admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"red\":"))
                .andExpect(status().isBadRequest());
    }
}
