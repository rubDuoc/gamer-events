package com.duoc.gamer_events.repository;

import com.duoc.gamer_events.model.Media;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class MediaRepositoryTest {

    @Autowired
    private MediaRepository medias;

    @Autowired
    private EventoRepository eventos;

    @Test
    void cuentaPorTipoYListaPorEvento() {
        Media video = new Media();
        video.setEvento(eventos.findById(6L).orElseThrow());
        video.setTipo(Media.Tipo.VIDEO);
        video.setVideoId("dQw4w9WgXcQ");
        video.setAutorEmail("admin@gamerevents.cl");
        video.setFecha(LocalDateTime.now());
        medias.save(video);
        assertThat(medias.countByEventoIdAndTipo(6L, Media.Tipo.VIDEO)).isPositive();
        assertThat(medias.findByEventoIdOrderByFechaAsc(6L)).extracting(Media::getVideoId).contains("dQw4w9WgXcQ");
    }
}
