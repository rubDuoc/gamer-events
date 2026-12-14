package com.duoc.gamer_events.repository;

import com.duoc.gamer_events.model.Compartido;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Limit;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class CompartidoRepositoryTest {

    @Autowired
    private CompartidoRepository compartidos;

    @Autowired
    private EventoRepository eventos;

    @Autowired
    private UsuarioRepository usuarios;

    @Test
    void listaLoCompartidoEnElSitio() {
        var usuario = usuarios.findByEmail("jugador1@gamerevents.cl").orElseThrow();
        compartidos.save(new Compartido(eventos.findById(2L).orElseThrow(), usuario, Compartido.Red.SITIO));
        compartidos.save(new Compartido(eventos.findById(2L).orElseThrow(), usuario, Compartido.Red.X));
        assertThat(compartidos.findByRedOrderByFechaDesc(Compartido.Red.SITIO, Limit.of(50)))
                .allMatch(c -> c.getRed() == Compartido.Red.SITIO).isNotEmpty();
        assertThat(compartidos.countByEventoId(2L)).isGreaterThanOrEqualTo(2);
    }
}
