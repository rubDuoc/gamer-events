package com.duoc.gamer_events.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class RefreshTokenTest {

    @Test
    void naceVigenteYSePuedeRevocar() {
        Instant expira = Instant.now();
        RefreshToken token = new RefreshToken("hash", "ana@correo.cl", expira);
        assertThat(token.isRevocado()).isFalse();
        assertThat(token.getExpiraEn()).isEqualTo(expira);
        token.setRevocado(true);
        assertThat(token.isRevocado()).isTrue();
        assertThat(new RefreshToken().getId()).isNull();
    }
}
