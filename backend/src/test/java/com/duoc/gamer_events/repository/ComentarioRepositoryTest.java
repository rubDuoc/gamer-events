package com.duoc.gamer_events.repository;

import com.duoc.gamer_events.model.Comentario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class ComentarioRepositoryTest {

    @Autowired
    private ComentarioRepository comentarios;

    @Autowired
    private EventoRepository eventos;

    @Autowired
    private UsuarioRepository usuarios;

    @Test
    void losComentariosOcultosNoSeListanEnElEvento() {
        var evento = eventos.findById(6L).orElseThrow();
        var usuario = usuarios.findByEmail("jugador1@gamerevents.cl").orElseThrow();
        Comentario visible = comentarios.save(new Comentario(evento, usuario, "Visible"));
        Comentario oculto = new Comentario(evento, usuario, "Oculto");
        oculto.setOculto(true);
        comentarios.save(oculto);

        assertThat(comentarios.findByEventoIdAndOcultoFalseOrderByFechaAsc(6L)).extracting(Comentario::getId)
                .contains(visible.getId()).doesNotContain(oculto.getId());
        assertThat(comentarios.findAllByOrderByFechaDesc()).extracting(Comentario::getId).contains(visible.getId(), oculto.getId());
    }
}
