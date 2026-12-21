package com.duoc.gamer_events.config;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Rutas publicas y privadas de la API y cifrado de contraseñas
@SpringBootTest
@AutoConfigureMockMvc
class WebSecurityConfigTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void rutasPublicasYPrivadas() throws Exception {
        mvc.perform(get("/api/inicio")).andExpect(status().isOk());
        mvc.perform(get("/api/compartidos/recientes")).andExpect(status().isOk());
        mvc.perform(get("/api/eventos"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.error").value("Token ausente, invalido o expirado"));
        mvc.perform(get("/api/admin/usuarios").header("Authorization", "Bearer basura")).andExpect(status().isUnauthorized());
    }

    @Test
    void csrfSoloSeExigeAPeticionesQueModificanDatosConCookies() {
        MockHttpServletRequest post = new MockHttpServletRequest("POST", "/api/auth/login");
        assertThat(WebSecurityConfig.modificaConCookies(post)).isFalse();
        post.setCookies(new Cookie[0]);
        assertThat(WebSecurityConfig.modificaConCookies(post)).isFalse();
        post.setCookies(new Cookie("JSESSIONID", "abc"));
        assertThat(WebSecurityConfig.modificaConCookies(post)).isTrue();
        MockHttpServletRequest lectura = new MockHttpServletRequest("GET", "/api/inicio");
        lectura.setCookies(new Cookie("JSESSIONID", "abc"));
        assertThat(WebSecurityConfig.modificaConCookies(lectura)).isFalse();
    }

    @Test
    void lasContrasenasSeCifranConBcrypt() {
        String hash = passwordEncoder.encode("Admin#2026");
        assertThat(hash).startsWith("$2").isNotEqualTo("Admin#2026");
        assertThat(passwordEncoder.matches("Admin#2026", hash)).isTrue();
    }
}
