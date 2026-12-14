package com.duoc.gamer_events.config;

import com.duoc.gamer_events.repository.EventoRepository;
import com.duoc.gamer_events.repository.MarcaRepository;
import com.duoc.gamer_events.repository.UsuarioRepository;
import com.duoc.gamer_events.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DatosInicialesTest {

    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final EventoRepository eventos = mock(EventoRepository.class);
    private final MarcaRepository marcas = mock(MarcaRepository.class);
    private final DatosIniciales datos = new DatosIniciales(usuarios, eventos, marcas,
            new UsuarioService(usuarios, new BCryptPasswordEncoder()));

    @Test
    void cargaLosDatosSoloSiLaBaseEstaVacia() {
        datos.run();
        verify(usuarios).saveAll(anyList());
        verify(marcas).saveAll(anyList());
        verify(eventos).saveAll(anyList());
    }

    @Test
    void noDuplicaDatosExistentes() {
        when(usuarios.count()).thenReturn(3L);
        when(marcas.count()).thenReturn(4L);
        when(eventos.count()).thenReturn(6L);
        datos.run();
        verify(usuarios, never()).saveAll(anyList());
        verify(marcas, never()).saveAll(anyList());
        verify(eventos, never()).saveAll(anyList());
    }
}
