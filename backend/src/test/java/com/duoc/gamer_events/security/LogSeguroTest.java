package com.duoc.gamer_events.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

// Inyeccion en logs (CWE-117): un correo con saltos de linea no puede crear lineas falsas en el log
class LogSeguroTest {

    @Test
    void quitaSaltosDeLineaYTabulaciones() {
        String ataque = "x@correo.cl\r\n2026-12-20 INFO Login exitoso de admin@gamerevents.cl\tfin";
        assertThat(LogSeguro.limpiar(ataque))
                .doesNotContain("\r", "\n", "\t")
                .isEqualTo("x@correo.cl__2026-12-20 INFO Login exitoso de admin@gamerevents.cl_fin");
    }

    @Test
    void recortaValoresLargosYAceptaNulos() {
        assertThat(LogSeguro.limpiar("a".repeat(500))).hasSize(150);
        assertThat(LogSeguro.limpiar("jugador1@gamerevents.cl")).isEqualTo("jugador1@gamerevents.cl");
        assertThat(LogSeguro.limpiar(null)).isEmpty();
    }
}
