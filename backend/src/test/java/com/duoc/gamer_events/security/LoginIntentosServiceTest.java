package com.duoc.gamer_events.security;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Bloqueo por intentos fallidos con un reloj controlado (sin esperar 15 minutos reales)
class LoginIntentosServiceTest {

    private static final String CORREO = "jugador1@gamerevents.cl";

    // Reloj que se puede adelantar dentro de la prueba
    private static final class RelojManual extends Clock {
        private Instant ahora = Instant.parse("2026-12-20T12:00:00Z");

        void avanzar(Duration tiempo) {
            ahora = ahora.plus(tiempo);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return ahora;
        }
    }

    private final RelojManual reloj = new RelojManual();
    private final LoginIntentosService servicio = new LoginIntentosService(reloj);

    private void fallar(int veces, String correo) {
        for (int i = 0; i < veces; i++) {
            servicio.fallido(correo);
        }
    }

    @Test
    void cuatroFallosNoBloqueanYElQuintoSi() {
        fallar(4, CORREO);
        assertThatCode(() -> servicio.verificar(CORREO)).doesNotThrowAnyException();
        servicio.fallido(CORREO);
        assertThatThrownBy(() -> servicio.verificar(CORREO))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS))
                .hasMessageContaining("15 minutos");
    }

    @Test
    void elBloqueoNoDistingueMayusculasNiEspacios() {
        fallar(5, " Jugador1@GamerEvents.cl ");
        assertThatThrownBy(() -> servicio.verificar(CORREO)).isInstanceOf(ResponseStatusException.class);
        assertThatCode(() -> servicio.verificar("otro@gamerevents.cl")).doesNotThrowAnyException();
    }

    @Test
    void elBloqueoVenceALos15MinutosYElConteoParteDeNuevo() {
        fallar(5, CORREO);
        reloj.avanzar(Duration.ofMinutes(14));
        assertThatThrownBy(() -> servicio.verificar(CORREO)).isInstanceOf(ResponseStatusException.class);
        reloj.avanzar(Duration.ofMinutes(1));
        assertThatCode(() -> servicio.verificar(CORREO)).doesNotThrowAnyException();
        // Tras el bloqueo vencido, un nuevo fallo cuenta como el primero
        fallar(4, CORREO);
        assertThatCode(() -> servicio.verificar(CORREO)).doesNotThrowAnyException();
        servicio.fallido(CORREO);
        assertThatThrownBy(() -> servicio.verificar(CORREO)).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void unLoginExitosoReiniciaElContador() {
        fallar(4, CORREO);
        servicio.exitoso(CORREO);
        fallar(4, CORREO);
        assertThatCode(() -> servicio.verificar(CORREO)).doesNotThrowAnyException();
    }

    @Test
    void conDemasiadosCorreosSeDescartanLosQueNoEstanBloqueados() {
        fallar(5, CORREO);
        for (int i = 1; i < LoginIntentosService.MAX_REGISTROS; i++) {
            servicio.fallido("usuario" + i + "@correo.cl");
        }
        assertThat(servicio.registros()).isEqualTo(LoginIntentosService.MAX_REGISTROS);
        servicio.fallido("nuevo@correo.cl");
        // Solo quedan el correo bloqueado y el nuevo
        assertThat(servicio.registros()).isEqualTo(2);
        assertThatThrownBy(() -> servicio.verificar(CORREO)).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void elConstructorPorDefectoUsaElRelojDelSistema() {
        LoginIntentosService real = new LoginIntentosService();
        real.fallido(CORREO);
        assertThatCode(() -> real.verificar(CORREO)).doesNotThrowAnyException();
    }
}
