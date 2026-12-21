package com.duoc.gamer_events;

import com.jayway.jsonpath.JsonPath;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

// Inicia sesion en la API de pruebas y devuelve el token JWT
public final class ApiLogin {

    public static final String JUGADOR1 = "jugador1@gamerevents.cl";
    public static final String JUGADOR2 = "jugador2@gamerevents.cl";
    public static final String ADMIN = "admin@gamerevents.cl";
    public static final String EMPRESA = "empresa@gamerevents.cl";

    private ApiLogin() {
    }

    public static String token(MockMvc mvc, String email, String password) throws Exception {
        String json = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(json, "$.token");
    }

    public static String jugador1(MockMvc mvc) throws Exception {
        return token(mvc, JUGADOR1, "Jugador1#2026");
    }

    public static String jugador2(MockMvc mvc) throws Exception {
        return token(mvc, JUGADOR2, "Jugador2#2026");
    }

    public static String admin(MockMvc mvc) throws Exception {
        return token(mvc, ADMIN, "Admin#2026");
    }

    public static String empresa(MockMvc mvc) throws Exception {
        return token(mvc, EMPRESA, "Empresa#2026");
    }
}
