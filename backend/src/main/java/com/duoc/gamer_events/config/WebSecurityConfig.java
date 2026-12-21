package com.duoc.gamer_events.config;

import com.duoc.gamer_events.security.JwtAuthenticationFilter;
import com.duoc.gamer_events.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

import java.io.IOException;
import java.util.Set;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    private static final Set<String> METODOS_SEGUROS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

    // API REST: sin sesion, se autentica con un token JWT en cada peticion.
    // java:S4502 revisado y aceptado: la API es stateless y el JWT viaja en el header Authorization, que el navegador
    // nunca envia solo, por lo que un sitio externo no puede falsificar peticiones (OWASP CSRF Prevention Cheat Sheet).
    // Aun asi la proteccion CSRF sigue activa para cualquier peticion que modifique datos y llegue con cookies.
    @SuppressWarnings("java:S4502")
    @Bean
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http, JwtService jwtService,
                                                      UserDetailsService userDetailsService) throws Exception {
        http
            // CSRF (OWASP A01): el JWT viaja en el header Authorization y la API no usa cookies, asi que un sitio
            // externo no puede aprovechar credenciales guardadas en el navegador. En vez de desactivar CSRF, se exige
            // el token CSRF a toda peticion que modifique datos y llegue con cookies (se rechaza con 403).
            .csrf(csrf -> csrf.requireCsrfProtectionMatcher(WebSecurityConfig::modificaConCookies))
            // Cabeceras de seguridad para la API (OWASP A05, REST Security Cheat Sheet): las respuestas JSON no se
            // pueden cargar como pagina ni dentro de un iframe, y no se envia la URL de origen a otros sitios
            .headers(headers -> headers
                .contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'none'; frame-ancestors 'none'"))
                .referrerPolicy(referrer -> referrer.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER)))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(requests -> requests
                // APIs publicas: login, registro, renovacion y cierre de sesion (usan el token de renovacion),
                // inicio, publicidad y eventos compartidos por la comunidad
                .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/registro", "/api/auth/refresh",
                        "/api/auth/logout").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/inicio", "/api/publicidad", "/api/compartidos/recientes").permitAll()
                // Solo administradores
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                // Solo empresas: gestion de sus marcas y publicidad
                .requestMatchers("/api/empresa/**").hasRole("EMPRESA")
                // Todo lo demas (eventos, perfil) requiere token
                .anyRequest().authenticated()
            )
            .exceptionHandling(errors -> errors
                .authenticationEntryPoint((request, response, e) ->
                        responderError(response, HttpServletResponse.SC_UNAUTHORIZED, "Token ausente, invalido o expirado"))
                .accessDeniedHandler((request, response, e) ->
                        responderError(response, HttpServletResponse.SC_FORBIDDEN, "No tienes permisos para este recurso"))
            )
            .addFilterBefore(new JwtAuthenticationFilter(jwtService, userDetailsService),
                    UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    // Valida email y contraseña contra los usuarios de la BD (lo usa la API de login)
    @Bean
    public AuthenticationManager authenticationManager(UserDetailsService userDetailsService,
                                                       PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Peticion que modifica datos (POST, PUT, PATCH, DELETE) y que trae cookies
    static boolean modificaConCookies(HttpServletRequest request) {
        return !METODOS_SEGUROS.contains(request.getMethod())
                && request.getCookies() != null && request.getCookies().length > 0;
    }

    private static void responderError(HttpServletResponse response, int status, String mensaje) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"status\":" + status + ",\"error\":\"" + mensaje + "\"}");
    }
}
