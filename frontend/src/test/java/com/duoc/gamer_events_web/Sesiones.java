package com.duoc.gamer_events_web;

import com.duoc.gamer_events_web.security.UsuarioSesion;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

// Usuarios autenticados para las pruebas (el token es ficticio: el backend se simula con un mock)
public final class Sesiones {

    public static final String TOKEN = "token-de-prueba";
    public static final String TOKEN_ADMIN = "token-admin";

    private Sesiones() {
    }

    public static UsernamePasswordAuthenticationToken usuario() {
        return UsernamePasswordAuthenticationToken.authenticated(
                new UsuarioSesion("jugador1@gamerevents.cl", "Jugador Uno", TOKEN), null,
                List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }

    public static UsernamePasswordAuthenticationToken admin() {
        return UsernamePasswordAuthenticationToken.authenticated(
                new UsuarioSesion("admin@gamerevents.cl", "Administrador", TOKEN_ADMIN), null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
    }
}
