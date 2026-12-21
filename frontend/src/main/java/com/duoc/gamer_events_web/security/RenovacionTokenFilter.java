package com.duoc.gamer_events_web.security;

import com.duoc.gamer_events_web.client.BackendClient;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.client.RestClientException;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Clock;

// Antes de que el JWT expire se pide uno nuevo al backend con el token de renovacion y se guarda en la sesion.
// Si la renovacion falla (token revocado, cuenta bloqueada o sesion vencida) se cierra la sesion.
@Slf4j
public class RenovacionTokenFilter extends OncePerRequestFilter {

    private final BackendClient backendClient;
    private final Clock reloj;
    private final SecurityContextRepository repositorio = new HttpSessionSecurityContextRepository();

    public RenovacionTokenFilter(BackendClient backendClient, Clock reloj) {
        this.backendClient = backendClient;
        this.reloj = reloj;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication actual = SecurityContextHolder.getContext().getAuthentication();
        if (actual != null && actual.getPrincipal() instanceof UsuarioSesion usuario && usuario.debeRenovarse(reloj.instant())) {
            try {
                SecurityContext contexto = SecurityContextHolder.createEmptyContext();
                contexto.setAuthentication(ApiAuthenticationProvider.autenticacion(backendClient.renovar(usuario.refreshToken())));
                SecurityContextHolder.setContext(contexto);
                repositorio.saveContext(contexto, request, response);
            } catch (RestClientException e) {
                log.debug("No se pudo renovar el token de {}: {}", usuario.email(), e.getMessage());
                SecurityContextHolder.clearContext();
                if (request.getSession(false) != null) {
                    request.getSession(false).invalidate();
                }
                response.sendRedirect(request.getContextPath() + "/login?expirada");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
