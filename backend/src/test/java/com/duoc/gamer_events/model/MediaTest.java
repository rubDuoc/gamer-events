package com.duoc.gamer_events.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class MediaTest {

    @Test
    void guardaFotoOVideo() {
        Media m = new Media();
        m.setId(1L);
        m.setTipo(Media.Tipo.FOTO);
        m.setContenido(new byte[]{1});
        m.setContentType("image/png");
        m.setAutorEmail("a@b.cl");
        m.setFecha(LocalDateTime.now());
        assertThat(m.getId()).isEqualTo(1L);
        assertThat(m.getContenido()).hasSize(1);
        assertThat(m.getAutorEmail()).isEqualTo("a@b.cl");
        assertThat(m.getFecha()).isNotNull();
        assertThat(Media.Tipo.valueOf("VIDEO")).isEqualTo(Media.Tipo.VIDEO);
    }
}
