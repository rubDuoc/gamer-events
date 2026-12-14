package com.duoc.gamer_events.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class MarcaRepositoryTest {

    @Autowired
    private MarcaRepository repository;

    @Test
    void contieneLasMarcasAsociadas() {
        assertThat(repository.findAll()).extracting(m -> m.getNombre()).contains("PixelForge Perifericos");
    }
}
