package com.duoc.gamer_events.controller.api;

import com.duoc.gamer_events.dto.EmpresaDtos.MarcaPublica;
import com.duoc.gamer_events.model.Seccion;
import com.duoc.gamer_events.service.MarcaService;
import com.duoc.gamer_events.dto.EventoRequest;
import com.duoc.gamer_events.dto.FiltrosResponse;
import com.duoc.gamer_events.dto.InicioResponse;
import com.duoc.gamer_events.model.Evento;
import com.duoc.gamer_events.service.EventoService;
import org.springframework.format.annotation.DateTimeFormat;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class EventoApiController {

    private final EventoService eventoService;
    private final MarcaService marcaService;

    public EventoApiController(EventoService eventoService, MarcaService marcaService) {
        this.eventoService = eventoService;
        this.marcaService = marcaService;
    }

    // [Publica] proximos eventos, destacados y la publicidad que las empresas eligieron mostrar en el inicio
    @GetMapping("/inicio")
    public InicioResponse inicio() {
        return new InicioResponse(eventoService.proximos(3), eventoService.destacados(),
                marcaService.publicidad(Seccion.INICIO));
    }

    // [Publica] publicidad de una seccion del sitio (INICIO o EVENTOS)
    @GetMapping("/publicidad")
    public List<MarcaPublica> publicidad(@RequestParam Seccion seccion) {
        return marcaService.publicidad(seccion);
    }

    // [Privada] marcas que estaran presentes en un evento
    @GetMapping("/eventos/{id}/marcas")
    public List<MarcaPublica> marcasDelEvento(@PathVariable Long id) {
        return marcaService.presentesEn(id);
    }

    // [Privada] buscar eventos por categoria, fecha y ubicacion
    @GetMapping("/eventos")
    public List<Evento> buscar(@RequestParam(required = false) String categoria,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                               @RequestParam(required = false) String ubicacion) {
        return eventoService.buscar(categoria, fecha, ubicacion);
    }

    // [Privada] categorias y ubicaciones disponibles para filtrar
    @GetMapping("/eventos/filtros")
    public FiltrosResponse filtros() {
        return new FiltrosResponse(eventoService.categorias(), eventoService.ubicaciones());
    }

    // [Privada] publicar un evento; el autor es el usuario del token
    @PostMapping("/eventos")
    @ResponseStatus(HttpStatus.CREATED)
    public Evento publicar(@Valid @RequestBody EventoRequest request, Authentication auth) {
        return eventoService.publicar(request, auth.getName());
    }

    // [Privada] detalle de un evento
    @GetMapping("/eventos/{id}")
    public Evento detalle(@PathVariable Long id) {
        return eventoService.obtenerPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento no encontrado"));
    }
}
