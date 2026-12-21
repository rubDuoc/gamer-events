package com.duoc.gamer_events.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Proteccion contra fuerza bruta en el login (OWASP A07): tras 5 intentos fallidos seguidos, el correo queda
// bloqueado 15 minutos y la API responde 429 aunque la contraseña sea correcta. Un login exitoso reinicia el contador.
@Slf4j
@Service
public class LoginIntentosService {

    static final int MAX_INTENTOS = 5;
    static final Duration BLOQUEO = Duration.ofMinutes(15);
    static final String MENSAJE = "Demasiados intentos fallidos. Intenta nuevamente en 15 minutos";
    // Tope de correos registrados en memoria: sobre este numero se descartan los que ya no estan bloqueados
    static final int MAX_REGISTROS = 10_000;

    private final Clock clock;
    private final Map<String, Intentos> intentos = new ConcurrentHashMap<>();

    record Intentos(int fallidos, Instant bloqueadoHasta) {
        boolean bloqueado(Instant ahora) {
            return bloqueadoHasta != null && ahora.isBefore(bloqueadoHasta);
        }
    }

    @Autowired
    public LoginIntentosService() {
        this(Clock.systemUTC());
    }

    LoginIntentosService(Clock clock) {
        this.clock = clock;
    }

    // Se llama antes de validar la contraseña
    public void verificar(String email) {
        Intentos actual = intentos.get(clave(email));
        if (actual != null && actual.bloqueado(clock.instant())) {
            log.warn("Login rechazado: {} esta bloqueado temporalmente", LogSeguro.limpiar(email));
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, MENSAJE);
        }
    }

    public void fallido(String email) {
        Instant ahora = clock.instant();
        if (intentos.size() >= MAX_REGISTROS) {
            intentos.values().removeIf(i -> !i.bloqueado(ahora));
        }
        Intentos nuevo = intentos.merge(clave(email), new Intentos(1, null), (previo, uno) -> {
            // Si el bloqueo anterior ya vencio, el conteo parte de nuevo
            int fallidos = previo.bloqueadoHasta() != null ? 1 : previo.fallidos() + 1;
            return new Intentos(fallidos, fallidos >= MAX_INTENTOS ? ahora.plus(BLOQUEO) : null);
        });
        if (nuevo.bloqueadoHasta() != null) {
            log.warn("Cuenta {} bloqueada 15 minutos tras {} intentos fallidos de login",
                    LogSeguro.limpiar(email), nuevo.fallidos());
        } else {
            log.warn("Login fallido para {} (intento {} de {})", LogSeguro.limpiar(email), nuevo.fallidos(), MAX_INTENTOS);
        }
    }

    public void exitoso(String email) {
        intentos.remove(clave(email));
    }

    int registros() {
        return intentos.size();
    }

    private static String clave(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
