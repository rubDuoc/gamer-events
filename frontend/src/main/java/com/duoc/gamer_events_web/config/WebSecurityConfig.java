package com.duoc.gamer_events_web.config;

import com.duoc.gamer_events_web.client.BackendClient;
import com.duoc.gamer_events_web.security.ApiAuthenticationProvider;
import com.duoc.gamer_events_web.security.RenovacionTokenFilter;
import com.duoc.gamer_events_web.security.UsuarioSesion;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.web.client.RestClientException;

import java.io.IOException;
import java.time.Clock;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    // Paginas web (Thymeleaf): login con formulario y sesion; las credenciales se validan en el backend
    @Bean
    public SecurityFilterChain webSecurityFilterChain(HttpSecurity http,
                                                      ApiAuthenticationProvider apiAuthenticationProvider,
                                                      BackendClient backendClient) throws Exception {
        http
            .authenticationProvider(apiAuthenticationProvider)
            .authorizeHttpRequests(requests -> requests
                // Paginas publicas: inicio, registro, login y recursos estaticos
                .requestMatchers("/", "/home", "/registro", "/login", "/css/**", "/error").permitAll()
                // Administracion de usuarios y moderacion de comentarios: solo rol ADMIN
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // Gestion de marcas y publicidad: solo rol EMPRESA
                .requestMatchers("/empresa/**").hasRole("EMPRESA")
                // Todo lo demas (perfil, eventos) requiere autenticacion
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/eventos")
                // Si el backend bloqueo el correo por intentos fallidos se muestra un aviso distinto
                .failureHandler(WebSecurityConfig::loginFallido)
                .permitAll()
            )
            // Renueva el JWT de la sesion antes de que expire
            .addFilterBefore(new RenovacionTokenFilter(backendClient, Clock.systemUTC()), AuthorizationFilter.class)
            .logout(logout -> logout
                // Al cerrar sesion se revoca tambien el token de renovacion en el backend
                .addLogoutHandler((request, response, auth) -> revocar(backendClient, auth))
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            // Content Security Policy (hallazgo de ZAP, OWASP A05): el navegador solo carga recursos del propio
            // sitio, no ejecuta scripts externos ni en linea, y la pagina no puede mostrarse dentro de un iframe.
            // Unica excepcion: los videos de los eventos se incrustan solo desde youtube-nocookie.com
            .headers(headers -> headers
                .contentSecurityPolicy(csp -> csp.policyDirectives(
                    "default-src 'self'; script-src 'self'; style-src 'self'; img-src 'self' data:; "
                    + "frame-src https://www.youtube-nocookie.com; object-src 'none'; base-uri 'self'; form-action 'self'; "
                    + "frame-ancestors 'none'"))
            );
        return http.build();
    }

    // Correo bloqueado por intentos fallidos: /login?bloqueado; cualquier otro error: /login?error
    static void loginFallido(HttpServletRequest request, HttpServletResponse response, AuthenticationException e)
            throws IOException {
        String destino = e instanceof LockedException ? "/login?bloqueado" : "/login?error";
        response.sendRedirect(request.getContextPath() + destino);
    }

    static void revocar(BackendClient backendClient, org.springframework.security.core.Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof UsuarioSesion usuario && usuario.refreshToken() != null) {
            try {
                backendClient.cerrarSesion(usuario.refreshToken());
            } catch (RestClientException e) {
                // Si el backend no responde la sesion igual se cierra; el token expira solo
            }
        }
    }
}
