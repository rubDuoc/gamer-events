package com.duoc.gamer_events.security;

import com.duoc.gamer_events.model.RefreshToken;
import com.duoc.gamer_events.repository.RefreshTokenRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

// Renovacion del JWT. El token de acceso dura poco (15 min) y se renueva con un token de renovacion:
//  - aleatorio (256 bits), de un solo uso: cada renovacion lo revoca y entrega uno nuevo (rotacion)
//  - si se presenta uno ya revocado, alguien lo copio (token hijacking): se revocan todos los del usuario
//  - expira y se revoca al cerrar sesion
@Slf4j
@Service
@Transactional(noRollbackFor = ResponseStatusException.class)
public class RefreshTokenService {

    private static final SecureRandom ALEATORIO = new SecureRandom();
    private static final String INVALIDO = "Token de renovacion invalido o expirado";

    private final RefreshTokenRepository repository;
    private final Duration duracion;

    public RefreshTokenService(RefreshTokenRepository repository,
                               @Value("${jwt.refresh-horas:8}") long horas) {
        this.repository = repository;
        this.duracion = Duration.ofHours(horas);
    }

    // Entrega el token en texto plano (solo esta vez); en la base de datos queda su hash
    public String emitir(String email) {
        byte[] bytes = new byte[32];
        ALEATORIO.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        repository.save(new RefreshToken(hash(token), email, Instant.now().plus(duracion)));
        return token;
    }

    // Valida el token, lo revoca y devuelve el correo de su dueno para emitir un par nuevo
    public String usar(String token) {
        RefreshToken guardado = repository.findByTokenHash(hash(token))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, INVALIDO));
        if (guardado.isRevocado()) {
            repository.revocarTodos(guardado.getUsuarioEmail());
            log.warn("Reutilizacion de un token de renovacion de {}: se revocan todas sus sesiones",
                    guardado.getUsuarioEmail());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, INVALIDO);
        }
        guardado.setRevocado(true);
        if (guardado.getExpiraEn().isBefore(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, INVALIDO);
        }
        return guardado.getUsuarioEmail();
    }

    // Cierre de sesion: el token deja de servir (si no existe no se informa nada)
    public void revocar(String token) {
        repository.findByTokenHash(hash(token)).ifPresent(t -> t.setRevocado(true));
    }

    public long getDuracionSegundos() {
        return duracion.toSeconds();
    }

    static String hash(String token) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(sha.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }
}
