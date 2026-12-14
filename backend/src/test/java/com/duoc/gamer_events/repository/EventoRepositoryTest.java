package com.duoc.gamer_events.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Limit;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

// Consultas sobre la base H2 de pruebas cargada con los datos iniciales
@SpringBootTest
@Transactional
class EventoRepositoryTest {

    @Autowired
    private EventoRepository repository;

    @Test
    void buscaConFiltrosEnlazadosSinDistinguirMayusculas() {
        assertThat(repository.buscar("torneo", null, null)).allMatch(e -> e.getCategoria().equals("Torneo")).isNotEmpty();
        assertThat(repository.buscar(null, null, "SANTIAGO")).allMatch(e -> e.getUbicacion().equals("Santiago"));
        assertThat(repository.buscar("Torneo' OR '1'='1", null, null)).isEmpty();
        assertThat(repository.buscar(null, LocalDate.of(2026, 11, 14), null)).hasSize(1);
    }

    @Test
    void categoriasUbicacionesYDestacados() {
        assertThat(repository.categorias()).contains("Torneo", "Taller");
        assertThat(repository.ubicaciones()).contains("Santiago", "Valparaiso");
        assertThat(repository.findByDestacadoTrueOrderByFechaAsc()).isNotEmpty().allMatch(e -> e.isDestacado());
        assertThat(repository.findByFechaGreaterThanEqualOrderByFechaAsc(LocalDate.of(2000, 1, 1), Limit.of(2))).hasSize(2);
    }
}
