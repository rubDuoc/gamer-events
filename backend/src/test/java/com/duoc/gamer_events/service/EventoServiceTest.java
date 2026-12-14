package com.duoc.gamer_events.service;

import com.duoc.gamer_events.dto.EventoRequest;
import com.duoc.gamer_events.model.Evento;
import com.duoc.gamer_events.model.Marca;
import com.duoc.gamer_events.repository.EventoRepository;
import com.duoc.gamer_events.repository.MarcaRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EventoServiceTest {

    private final EventoRepository eventos = mock(EventoRepository.class);
    private final MarcaRepository marcas = mock(MarcaRepository.class);
    private final EventoService service = new EventoService(eventos, marcas);

    @Test
    void losFiltrosVaciosSeIgnoran() {
        LocalDate fecha = LocalDate.of(2026, 12, 20);
        service.buscar("  ", fecha, null);
        verify(eventos).buscar(isNull(), org.mockito.ArgumentMatchers.eq(fecha), isNull());
        service.buscar(" Torneo ", null, " Santiago ");
        verify(eventos).buscar("Torneo", null, "Santiago");
    }

    @Test
    void publicaConElAutorDelTokenYLimpiaLasListas() {
        when(eventos.save(any(Evento.class))).thenAnswer(i -> i.getArgument(0));
        EventoRequest request = new EventoRequest(" Copa Gamer ", "Torneo", LocalDate.now().plusDays(3), LocalTime.NOON,
                " Santiago ", " Calle 123 ", " Descripcion del evento de prueba ", Arrays.asList(" Org ", "Org", " "),
                null, true, null, Boolean.FALSE, true);
        service.publicar(request, "autor@correo.cl");
        ArgumentCaptor<Evento> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventos).save(captor.capture());
        Evento evento = captor.getValue();
        assertThat(evento.getNombre()).isEqualTo("Copa Gamer");
        assertThat(evento.getAutorEmail()).isEqualTo("autor@correo.cl");
        assertThat(evento.getOrganizadores()).containsExactly("Org");
        assertThat(evento.getExpositores()).isEmpty();
        assertThat(evento.isEstacionamiento()).isTrue();
        assertThat(evento.isLocomocionColectiva()).isFalse();
        assertThat(evento.isDestacado()).isFalse();
    }

    @Test
    void consultasDelInicioYFiltros() {
        when(eventos.findById(1L)).thenReturn(Optional.empty());
        when(eventos.categorias()).thenReturn(List.of("Torneo"));
        when(eventos.ubicaciones()).thenReturn(List.of("Santiago"));
        when(eventos.findByDestacadoTrueOrderByFechaAsc()).thenReturn(List.of());
        when(marcas.findAll()).thenReturn(List.of(new Marca("PixelForge")));
        assertThat(service.obtenerPorId(1L)).isEmpty();
        assertThat(service.categorias()).containsExactly("Torneo");
        assertThat(service.ubicaciones()).containsExactly("Santiago");
        assertThat(service.destacados()).isEmpty();
        assertThat(service.marcas()).containsExactly("PixelForge");
        assertThat(service.proximos(3)).isEmpty();
    }
}
