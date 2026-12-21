package com.duoc.gamer_events.service;

import com.duoc.gamer_events.Datos;
import com.duoc.gamer_events.dto.EmpresaDtos.MarcaPublica;
import com.duoc.gamer_events.dto.EmpresaDtos.MarcaRequest;
import com.duoc.gamer_events.dto.EmpresaDtos.MarcaResponse;
import com.duoc.gamer_events.model.Evento;
import com.duoc.gamer_events.model.Marca;
import com.duoc.gamer_events.model.Seccion;
import com.duoc.gamer_events.repository.EventoRepository;
import com.duoc.gamer_events.repository.MarcaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Cada empresa gestiona solo sus marcas; la publicidad se filtra por seccion y por evento
class MarcaServiceTest {

    private static final String EMPRESA = "empresa@correo.cl";

    private final MarcaRepository marcas = mock(MarcaRepository.class);
    private final EventoRepository eventos = mock(EventoRepository.class);
    private final MarcaService service = new MarcaService(marcas, eventos);

    private static Marca marca(Long id, String nombre, String empresa) {
        Marca m = new Marca(nombre, "Descripcion", empresa, Set.of(Seccion.INICIO));
        ReflectionTestUtils.setField(m, "id", id);
        return m;
    }

    @Test
    void creaLaMarcaConLosDatosLimpiosYLaEmpresaDelToken() {
        Evento evento = Datos.evento(1L, null);
        when(eventos.findAllById(Set.of(1L))).thenReturn(List.of(evento));
        when(marcas.save(any(Marca.class))).thenAnswer(i -> i.getArgument(0));
        MarcaResponse r = service.crear(new MarcaRequest(" PixelForge ", "  ", Set.of(Seccion.EVENTOS), Set.of(1L)), EMPRESA);
        assertThat(r.nombre()).isEqualTo("PixelForge");
        assertThat(r.descripcion()).isNull();
        assertThat(r.secciones()).containsExactly(Seccion.EVENTOS);
        assertThat(r.eventos()).extracting(e -> e.id()).containsExactly(1L);
    }

    @Test
    void sinSeccionesNiEventosQuedanVacios() {
        when(marcas.save(any(Marca.class))).thenAnswer(i -> i.getArgument(0));
        MarcaResponse r = service.crear(new MarcaRequest("Nueva", null, null, null), EMPRESA);
        assertThat(r.secciones()).isEmpty();
        assertThat(r.eventos()).isEmpty();
        MarcaResponse vacia = service.crear(new MarcaRequest("Otra", " Texto ", Set.of(), Set.of()), EMPRESA);
        assertThat(vacia.descripcion()).isEqualTo("Texto");
    }

    @Test
    void noPermiteNombresRepetidosNiEventosInexistentes() {
        when(marcas.existsByNombreIgnoreCase("PixelForge")).thenReturn(true);
        assertThatThrownBy(() -> service.crear(new MarcaRequest("PixelForge", null, null, null), EMPRESA))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
        when(eventos.findAllById(Set.of(99L))).thenReturn(List.of());
        assertThatThrownBy(() -> service.crear(new MarcaRequest("Nueva", null, null, Set.of(99L)), EMPRESA))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
        verify(marcas, never()).save(any());
    }

    @Test
    void actualizaSoloLasMarcasPropias() {
        Marca propia = marca(1L, "PixelForge", EMPRESA);
        when(marcas.findById(1L)).thenReturn(Optional.of(propia));
        when(marcas.findById(2L)).thenReturn(Optional.of(marca(2L, "Ajena", "otra@correo.cl")));
        MarcaResponse r = service.actualizar(1L, new MarcaRequest("pixelforge", "Nueva info", Set.of(Seccion.EVENTOS), null), EMPRESA);
        assertThat(r.nombre()).isEqualTo("pixelforge");
        assertThat(r.descripcion()).isEqualTo("Nueva info");
        assertThat(propia.getSecciones()).containsExactly(Seccion.EVENTOS);
        // La marca de otra empresa o una que no existe responden igual: 404
        assertThatThrownBy(() -> service.actualizar(2L, new MarcaRequest("X1", null, null, null), EMPRESA))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
        assertThatThrownBy(() -> service.eliminar(3L, EMPRESA)).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void alRenombrarNoPuedeUsarElNombreDeOtraMarca() {
        when(marcas.findById(1L)).thenReturn(Optional.of(marca(1L, "PixelForge", EMPRESA)));
        when(marcas.existsByNombreIgnoreCase("Titan")).thenReturn(true);
        assertThatThrownBy(() -> service.actualizar(1L, new MarcaRequest("Titan", null, null, null), EMPRESA))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
    }

    @Test
    void eliminaYListaLasMarcasDeLaEmpresa() {
        Marca propia = marca(1L, "PixelForge", EMPRESA);
        when(marcas.findById(1L)).thenReturn(Optional.of(propia));
        when(marcas.findByEmpresaEmailOrderByNombre(EMPRESA)).thenReturn(List.of(propia));
        assertThat(service.misMarcas(EMPRESA)).extracting(MarcaResponse::nombre).containsExactly("PixelForge");
        service.eliminar(1L, EMPRESA);
        verify(marcas).delete(propia);
    }

    @Test
    void publicidadPorSeccionYPorEvento() {
        when(marcas.findDistinctBySeccionesContainingOrderByNombre(Seccion.INICIO)).thenReturn(List.of(marca(1L, "A", EMPRESA)));
        when(marcas.findDistinctByEventosIdOrderByNombre(5L)).thenReturn(List.of(marca(2L, "B", EMPRESA)));
        assertThat(service.publicidad(Seccion.INICIO)).containsExactly(new MarcaPublica("A", "Descripcion"));
        assertThat(service.presentesEn(5L)).extracting(MarcaPublica::nombre).containsExactly("B");
    }
}
