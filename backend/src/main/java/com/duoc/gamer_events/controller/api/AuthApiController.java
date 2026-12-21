package com.duoc.gamer_events.controller.api;

import com.duoc.gamer_events.dto.LoginRequest;
import com.duoc.gamer_events.dto.RefreshRequest;
import com.duoc.gamer_events.dto.TokenResponse;
import com.duoc.gamer_events.dto.UsuarioResponse;
import com.duoc.gamer_events.model.RegistroForm;
import com.duoc.gamer_events.security.JwtService;
import com.duoc.gamer_events.security.RefreshTokenService;
import com.duoc.gamer_events.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final UserDetailsService userDetailsService;
    private final UsuarioService usuarioService;

    public AuthApiController(AuthenticationManager authenticationManager, JwtService jwtService,
                             RefreshTokenService refreshTokenService, UserDetailsService userDetailsService,
                             UsuarioService usuarioService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.userDetailsService = userDetailsService;
        this.usuarioService = usuarioService;
    }

    // Valida las credenciales contra la BD y entrega el JWT y el token de renovacion; si fallan responde 401
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password()));
        return tokens((UserDetails) auth.getPrincipal());
    }

    // Renueva el JWT: el token de renovacion se usa una sola vez y se entrega uno nuevo (rotacion).
    // Si la cuenta fue bloqueada despues del login, ya no se renueva.
    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest request) {
        UserDetails usuario = userDetailsService.loadUserByUsername(refreshTokenService.usar(request.refreshToken()));
        if (!usuario.isEnabled()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "La cuenta esta bloqueada");
        }
        return tokens(usuario);
    }

    // Cierre de sesion: revoca el token de renovacion (el JWT de acceso expira solo en pocos minutos)
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshRequest request) {
        refreshTokenService.revocar(request.refreshToken());
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registro(@Valid @RequestBody RegistroForm form) {
        if (usuarioService.existe(form.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con este correo");
        }
        return UsuarioResponse.from(usuarioService.registrar(form));
    }

    private TokenResponse tokens(UserDetails usuario) {
        return new TokenResponse(jwtService.generarToken(usuario), "Bearer", jwtService.getExpiracionSegundos(),
                refreshTokenService.emitir(usuario.getUsername()), usuario.getUsername(),
                usuarioService.obtenerNombre(usuario.getUsername()),
                usuario.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList());
    }
}
