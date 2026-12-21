package com.duoc.gamer_events.repository;

import com.duoc.gamer_events.model.RefreshToken;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class RefreshTokenRepositoryTest {

    @Autowired
    private RefreshTokenRepository repository;

    @Test
    void buscaPorHashYRevocaTodosLosDelUsuario() {
        repository.save(new RefreshToken("a".repeat(64), "repo@correo.cl", Instant.now().plusSeconds(60)));
        repository.save(new RefreshToken("b".repeat(64), "repo@correo.cl", Instant.now().plusSeconds(60)));
        assertThat(repository.findByTokenHash("a".repeat(64))).isPresent();
        assertThat(repository.revocarTodos("repo@correo.cl")).isEqualTo(2);
        assertThat(repository.findByTokenHash("x".repeat(64))).isEmpty();
    }
}
