package com.duoc.gamer_events_web.security;

import org.springframework.security.core.AuthenticatedPrincipal;

import java.io.Serializable;
import java.time.Instant;

// Usuario autenticado. Se guarda en la sesion HTTP del servidor (nunca en el navegador),
// asi cada usuario tiene su propio token JWT y este no queda compartido entre usuarios.
// El JWT dura poco: antes de que expire se renueva con el token de renovacion (ver RenovacionTokenFilter).
public record UsuarioSesion(String email, String nombre, String token, String refreshToken, Instant expiraEn)
        implements AuthenticatedPrincipal, Serializable {

    @Override
    public String getName() {
        return email;
    }

    // Se renueva un minuto antes de expirar, para que el backend nunca reciba un token vencido
    public boolean debeRenovarse(Instant ahora) {
        return refreshToken != null && ahora.isAfter(expiraEn.minusSeconds(60));
    }

    // Evita que los tokens aparezcan en los logs
    @Override
    public String toString() {
        return "UsuarioSesion[email=" + email + "]";
    }
}
