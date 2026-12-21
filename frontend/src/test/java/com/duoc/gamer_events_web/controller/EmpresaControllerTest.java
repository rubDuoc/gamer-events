package com.duoc.gamer_events_web.controller;

import com.duoc.gamer_events_web.ErroresApi;
import com.duoc.gamer_events_web.Sesiones;
import com.duoc.gamer_events_web.client.BackendClient;
import com.duoc.gamer_events_web.client.Respuestas;
import com.duoc.gamer_events_web.model.Evento;
import com.duoc.gamer_events_web.model.MarcaForm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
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

// Pagina "Mis marcas": solo el rol EMPRESA; las acciones se envian al backend con el token de la empresa
@SpringBootTest
@AutoConfigureMockMvc
class EmpresaControllerTest {

    private static final String TOKEN = Sesiones.TOKEN_EMPRESA;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private BackendClient backendClient;

    @BeforeEach
    void respuestas() {
        when(backendClient.misMarcas(TOKEN)).thenReturn(List.of(new Respuestas.Marca(1L, "PixelForge", "Perifericos",
                List.of("INICIO", "EVENTOS"), List.of(new Respuestas.EventoResumen(2L, "LAN Party")))));
        Evento evento = new Evento();
        evento.setId(2L);
        evento.setNombre("LAN Party");
        when(backendClient.eventos(eq(TOKEN), isNull(), isNull(), isNull())).thenReturn(List.of(evento));
    }

    @Test
    void soloLasEmpresasEntran() throws Exception {
        mvc.perform(get("/empresa/marcas")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/empresa/marcas").with(authentication(Sesiones.usuario()))).andExpect(status().isForbidden());
        mvc.perform(post("/empresa/marcas").with(csrf()).with(authentication(Sesiones.admin()))
                .param("nombre", "Hack")).andExpect(status().isForbidden());
        verify(backendClient, never()).misMarcas(any());
    }

    @Test
    void muestraSusMarcasYElFormularioParaCrearOEditar() throws Exception {
        mvc.perform(get("/empresa/marcas").with(authentication(Sesiones.empresa())))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("PixelForge")))
                .andExpect(content().string(containsString("Nueva marca")));
        mvc.perform(get("/empresa/marcas").param("editar", "1").with(authentication(Sesiones.empresa())))
                .andExpect(content().string(containsString("Editar marca")))
                .andExpect(content().string(containsString("/empresa/marcas/1")));
        mvc.perform(get("/empresa/marcas").param("editar", "99").with(authentication(Sesiones.empresa())))
                .andExpect(content().string(containsString("Nueva marca")));
    }

    @Test
    void creaActualizaYEliminaConElTokenDeLaEmpresa() throws Exception {
        mvc.perform(post("/empresa/marcas").with(csrf()).with(authentication(Sesiones.empresa()))
                        .param("nombre", "Arcade Audio").param("secciones", "EVENTOS").param("eventos", "2"))
                .andExpect(redirectedUrl("/empresa/marcas")).andExpect(flash().attribute("mensaje", "Marca Arcade Audio creada"));
        verify(backendClient).crearMarca(eq(TOKEN), any(MarcaForm.class));

        mvc.perform(post("/empresa/marcas/1").with(csrf()).with(authentication(Sesiones.empresa()))
                        .param("nombre", "PixelForge Pro"))
                .andExpect(flash().attribute("mensaje", "Marca PixelForge Pro actualizada"));
        verify(backendClient).actualizarMarca(eq(TOKEN), eq(1L), any(MarcaForm.class));

        mvc.perform(post("/empresa/marcas/1/eliminar").with(csrf()).with(authentication(Sesiones.empresa())))
                .andExpect(flash().attribute("mensaje", "Marca eliminada"));
        verify(backendClient).eliminarMarca(TOKEN, 1L);
    }

    @Test
    void muestraLosErroresDeValidacionYDelBackend() throws Exception {
        mvc.perform(post("/empresa/marcas").with(csrf()).with(authentication(Sesiones.empresa())).param("nombre", ""))
                .andExpect(status().isOk()).andExpect(content().string(containsString("obligatorio")));
        doThrow(ErroresApi.mensaje(HttpStatus.CONFLICT, "Ya existe una marca con ese nombre"))
                .when(backendClient).crearMarca(eq(TOKEN), any(MarcaForm.class));
        mvc.perform(post("/empresa/marcas").with(csrf()).with(authentication(Sesiones.empresa())).param("nombre", "PixelForge"))
                .andExpect(content().string(containsString("Ya existe una marca con ese nombre")));
        doThrow(ErroresApi.mensaje(HttpStatus.NOT_FOUND, "Marca no encontrada"))
                .when(backendClient).eliminarMarca(TOKEN, 7L);
        mvc.perform(post("/empresa/marcas/7/eliminar").with(csrf()).with(authentication(Sesiones.empresa())))
                .andExpect(flash().attribute("error", "Marca no encontrada"));
    }
}
