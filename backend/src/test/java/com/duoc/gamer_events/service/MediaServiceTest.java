package com.duoc.gamer_events.service;

import com.duoc.gamer_events.Datos;
import com.duoc.gamer_events.model.Evento;
import com.duoc.gamer_events.model.Media;
import com.duoc.gamer_events.repository.EventoRepository;
import com.duoc.gamer_events.repository.MediaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MediaServiceTest {

    private static final String AUTOR = "autor@correo.cl";
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0};
    private static final byte[] JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0};
    private static final byte[] WEBP = {'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P'};

    private MediaRepository medias;
    private MediaService service;
    private Evento evento;

    @BeforeEach
    void preparar() {
        medias = mock(MediaRepository.class);
        EventoRepository eventos = mock(EventoRepository.class);
        service = new MediaService(medias, eventos);
        evento = Datos.evento(1L, AUTOR);
        when(eventos.findById(1L)).thenReturn(Optional.of(evento));
        when(medias.save(any(Media.class))).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void detectaElTipoRealPorLaFirmaDelArchivo() {
        assertThat(MediaService.detectarTipo(JPG)).isEqualTo("image/jpeg");
        assertThat(MediaService.detectarTipo(PNG)).isEqualTo("image/png");
        assertThat(MediaService.detectarTipo(WEBP)).isEqualTo("image/webp");
        assertThat(MediaService.detectarTipo("<?php echo 1;".getBytes())).isNull();
        assertThat(MediaService.detectarTipo(new byte[]{(byte) 0x89, 'P'})).isNull();
        assertThat(MediaService.detectarTipo(new byte[]{'R', 'I', 'F', 'F', 0, 0, 0, 0, 'A', 'V', 'I', ' '})).isNull();
    }

    // Si cualquier byte de la firma no coincide, el archivo se rechaza (no basta con "parecerse" a una imagen)
    @Test
    void unaFirmaIncompletaOAlteradaSeRechaza() {
        for (byte[] firma : List.of(JPG, PNG, WEBP)) {
            int largoFirma = firma == WEBP ? 12 : firma == PNG ? 8 : 3;
            for (int i = 0; i < largoFirma; i++) {
                if (firma == WEBP && i >= 4 && i < 8) {
                    continue; // bytes de tamaño: no forman parte de la firma
                }
                byte[] alterado = firma.clone();
                alterado[i] = (byte) (alterado[i] + 1);
                assertThat(MediaService.detectarTipo(alterado)).as("byte %d", i).isNull();
            }
        }
        assertThat(MediaService.detectarTipo(new byte[]{(byte) 0xFF, (byte) 0xD8})).isNull();
        assertThat(MediaService.detectarTipo(new byte[]{'R', 'I', 'F', 'F'})).isNull();
    }

    @Test
    void elAutorSubeFotosValidas() {
        MockMultipartFile foto = new MockMultipartFile("archivo", "foto.exe", "text/plain", PNG);
        assertThat(service.subirFoto(1L, foto, AUTOR, false).tipo()).isEqualTo(Media.Tipo.FOTO);
        verify(medias).save(org.mockito.ArgumentMatchers.argThat(m -> "image/png".equals(m.getContentType())));
    }

    @Test
    void rechazaFotosInvalidas() {
        assertThatThrownBy(() -> service.subirFoto(1L, null, AUTOR, false)).hasMessageContaining("Selecciona");
        assertThatThrownBy(() -> service.subirFoto(1L, new MockMultipartFile("a", new byte[0]), AUTOR, false))
                .hasMessageContaining("Selecciona");
        assertThatThrownBy(() -> service.subirFoto(1L, new MockMultipartFile("a", new byte[(int) MediaService.TAMANO_MAXIMO + 1]),
                AUTOR, false)).hasMessageContaining("2 MB");
        assertThatThrownBy(() -> service.subirFoto(1L, new MockMultipartFile("a", "x.png", "image/png", "falso".getBytes()),
                AUTOR, false)).hasMessageContaining("JPG, PNG o WEBP");
    }

    @Test
    void unArchivoIlegibleDevuelveError() throws IOException {
        MultipartFile roto = mock(MultipartFile.class);
        when(roto.isEmpty()).thenReturn(false);
        when(roto.getSize()).thenReturn(10L);
        when(roto.getBytes()).thenThrow(new IOException("disco"));
        assertThatThrownBy(() -> service.subirFoto(1L, roto, AUTOR, false)).hasMessageContaining("No se pudo leer");
    }

    @Test
    void soloElAutorOUnAdminAgreganContenido() {
        MockMultipartFile foto = new MockMultipartFile("archivo", JPG);
        assertThatThrownBy(() -> service.subirFoto(1L, foto, "otro@correo.cl", false)).hasMessageContaining("Solo quien publico");
        assertThat(service.subirFoto(1L, foto, "admin@correo.cl", true).autorEmail()).isEqualTo("admin@correo.cl");
    }

    @Test
    void limitaLaCantidadPorEvento() {
        when(medias.countByEventoIdAndTipo(1L, Media.Tipo.VIDEO)).thenReturn((long) MediaService.MAXIMO_POR_EVENTO);
        assertThatThrownBy(() -> service.agregarVideo(1L, "https://youtu.be/dQw4w9WgXcQ", AUTOR, false))
                .hasMessageContaining("maximo");
    }

    @Test
    void soloAceptaVideosDeYoutubeYGuardaElId() {
        assertThat(service.agregarVideo(1L, " https://www.youtube.com/watch?v=dQw4w9WgXcQ&t=5 ", AUTOR, false).videoId())
                .isEqualTo("dQw4w9WgXcQ");
        assertThat(service.agregarVideo(1L, "youtu.be/dQw4w9WgXcQ", AUTOR, false).videoId()).isEqualTo("dQw4w9WgXcQ");
        assertThatThrownBy(() -> service.agregarVideo(1L, "https://evil.com/watch?v=dQw4w9WgXcQ", AUTOR, false))
                .hasMessageContaining("YouTube");
    }

    @Test
    void entregaListaYEliminaFotos() {
        Media foto = new Media();
        foto.setTipo(Media.Tipo.FOTO);
        foto.setEvento(evento);
        foto.setContenido(PNG);
        foto.setContentType("image/png");
        Media video = new Media();
        video.setTipo(Media.Tipo.VIDEO);
        when(medias.findById(1L)).thenReturn(Optional.of(foto));
        when(medias.findById(2L)).thenReturn(Optional.of(video));
        when(medias.findByEventoIdOrderByFechaAsc(1L)).thenReturn(List.of(foto));

        assertThat(service.foto(1L).contentType()).isEqualTo("image/png");
        assertThatThrownBy(() -> service.foto(2L)).hasMessageContaining("Foto no encontrada");
        assertThat(service.listar(1L)).hasSize(1);
        service.eliminar(1L, AUTOR, false);
        verify(medias).delete(foto);
        assertThatThrownBy(() -> service.eliminar(9L, AUTOR, false)).hasMessageContaining("Contenido no encontrado");
        assertThatThrownBy(() -> service.listar(9L)).hasMessageContaining("Evento no encontrado");
    }

    @Test
    void elArchivoComparaSuContenidoYNoMuestraLosBytes() {
        MediaService.Archivo a = new MediaService.Archivo(new byte[]{1, 2}, "image/png");
        MediaService.Archivo b = new MediaService.Archivo(new byte[]{1, 2}, "image/png");
        assertThat(a).isEqualTo(b).hasSameHashCodeAs(b).isNotEqualTo(new MediaService.Archivo(new byte[]{3}, "image/png"));
        Object otroTipo = "otro objeto";
        assertThat(a).isNotEqualTo(otroTipo);
        assertThat(a.toString()).isEqualTo("Archivo[contentType=image/png, bytes=2]");
        assertThat(new MediaService.Archivo(null, "image/png").toString()).contains("bytes=0");
        assertThat(a).isNotEqualTo(new MediaService.Archivo(new byte[]{1, 2}, "image/jpeg"));
    }
}
