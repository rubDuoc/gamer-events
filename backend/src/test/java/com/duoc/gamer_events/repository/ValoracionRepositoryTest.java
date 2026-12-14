package com.duoc.gamer_events.repository;

import com.duoc.gamer_events.model.Valoracion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class ValoracionRepositoryTest {

    @Autowired
    private ValoracionRepository valoraciones;

    @Autowired
    private EventoRepository eventos;

    @Autowired
    private UsuarioRepository usuarios;

    @Test
    void calculaElPromedioYCuentaLasValoraciones() {
        var evento = eventos.findById(5L).orElseThrow();
        long antes = valoraciones.countByEventoId(5L);
        Valoracion v = new Valoracion();
        v.setEvento(evento);
        v.setUsuario(usuarios.findByEmail("admin@gamerevents.cl").orElseThrow());
        v.setPuntaje(4);
        v.setFecha(LocalDateTime.now());
        valoraciones.save(v);
        assertThat(valoraciones.countByEventoId(5L)).isEqualTo(antes + 1);
        assertThat(valoraciones.promedio(5L)).isNotNull();
        assertThat(valoraciones.findByEventoIdAndUsuarioId(5L, v.getUsuario().getId())).isPresent();
        assertThat(valoraciones.promedio(9999L)).isNull();
    }
}
