package com.duoc.gamer_events.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class UsuarioRepositoryTest {

    @Autowired
    private UsuarioRepository repository;

    @Test
    void buscaPorCorreo() {
        assertThat(repository.existsByEmail("admin@gamerevents.cl")).isTrue();
        assertThat(repository.findByEmail("admin@gamerevents.cl")).get().extracting(u -> u.getPassword()).asString().startsWith("$2");
        assertThat(repository.findByEmail("nadie@gamerevents.cl")).isEmpty();
    }
}
