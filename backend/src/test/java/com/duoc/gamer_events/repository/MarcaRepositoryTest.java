package com.duoc.gamer_events.repository;

import com.duoc.gamer_events.model.Seccion;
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

    @Test
    void buscaPorEmpresaSeccionYEvento() {
        assertThat(repository.findByEmpresaEmailOrderByNombre("empresa@gamerevents.cl")).hasSizeGreaterThanOrEqualTo(4);
        assertThat(repository.existsByNombreIgnoreCase("pixelforge perifericos")).isTrue();
        assertThat(repository.findDistinctBySeccionesContainingOrderByNombre(Seccion.EVENTOS))
                .extracting(m -> m.getNombre()).contains("PixelForge Perifericos", "Titan Sillas Gamer");
        assertThat(repository.findDistinctByEventosIdOrderByNombre(3L)).extracting(m -> m.getNombre())
                .containsExactly("NovaByte Energy Drink");
    }
}
