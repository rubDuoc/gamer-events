package com.duoc.gamer_events.service;

import com.duoc.gamer_events.dto.EmpresaDtos.MarcaPublica;
import com.duoc.gamer_events.dto.EmpresaDtos.MarcaRequest;
import com.duoc.gamer_events.dto.EmpresaDtos.MarcaResponse;
import com.duoc.gamer_events.model.Evento;
import com.duoc.gamer_events.model.Marca;
import com.duoc.gamer_events.model.Seccion;
import com.duoc.gamer_events.repository.EventoRepository;
import com.duoc.gamer_events.repository.MarcaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

// [Privada, solo EMPRESA] Cada empresa gestiona sus propias marcas: nunca puede ver ni modificar las de otra.
// [Publica] La publicidad se muestra segun la seccion elegida y en los eventos donde la marca estara presente.
@Slf4j
@Service
@Transactional
public class MarcaService {

    private final MarcaRepository marcaRepository;
    private final EventoRepository eventoRepository;

    public MarcaService(MarcaRepository marcaRepository, EventoRepository eventoRepository) {
        this.marcaRepository = marcaRepository;
        this.eventoRepository = eventoRepository;
    }

    @Transactional(readOnly = true)
    public List<MarcaResponse> misMarcas(String empresaEmail) {
        return marcaRepository.findByEmpresaEmailOrderByNombre(empresaEmail).stream().map(MarcaResponse::from).toList();
    }

    public MarcaResponse crear(MarcaRequest request, String empresaEmail) {
        String nombre = request.nombre().trim();
        if (marcaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una marca con ese nombre");
        }
        Marca marca = new Marca(nombre, descripcion(request), empresaEmail, secciones(request));
        marca.setEventos(eventos(request));
        Marca guardada = marcaRepository.save(marca);
        log.info("EMPRESA {} creo la marca id={}", empresaEmail, guardada.getId());
        return MarcaResponse.from(guardada);
    }

    public MarcaResponse actualizar(Long id, MarcaRequest request, String empresaEmail) {
        Marca marca = propia(id, empresaEmail);
        String nombre = request.nombre().trim();
        if (!nombre.equalsIgnoreCase(marca.getNombre()) && marcaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una marca con ese nombre");
        }
        marca.setNombre(nombre);
        marca.setDescripcion(descripcion(request));
        marca.setSecciones(secciones(request));
        marca.setEventos(eventos(request));
        log.info("EMPRESA {} actualizo la marca id={}", empresaEmail, id);
        return MarcaResponse.from(marca);
    }

    public void eliminar(Long id, String empresaEmail) {
        marcaRepository.delete(propia(id, empresaEmail));
        log.info("EMPRESA {} elimino la marca id={}", empresaEmail, id);
    }

    @Transactional(readOnly = true)
    public List<MarcaPublica> publicidad(Seccion seccion) {
        return marcaRepository.findDistinctBySeccionesContainingOrderByNombre(seccion).stream()
                .map(MarcaPublica::from).toList();
    }

    @Transactional(readOnly = true)
    public List<MarcaPublica> presentesEn(Long eventoId) {
        return marcaRepository.findDistinctByEventosIdOrderByNombre(eventoId).stream().map(MarcaPublica::from).toList();
    }

    // Si la marca no existe o es de otra empresa se responde 404: no se revela que exista
    private Marca propia(Long id, String empresaEmail) {
        return marcaRepository.findById(id)
                .filter(m -> empresaEmail.equals(m.getEmpresaEmail()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Marca no encontrada"));
    }

    private static String descripcion(MarcaRequest request) {
        return request.descripcion() == null || request.descripcion().isBlank() ? null : request.descripcion().trim();
    }

    private static Set<Seccion> secciones(MarcaRequest request) {
        return request.secciones() == null ? new HashSet<>() : new HashSet<>(request.secciones());
    }

    // Solo se aceptan eventos que existen
    private Set<Evento> eventos(MarcaRequest request) {
        if (request.eventos() == null || request.eventos().isEmpty()) {
            return new HashSet<>();
        }
        List<Evento> encontrados = eventoRepository.findAllById(request.eventos());
        if (encontrados.size() != request.eventos().size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uno de los eventos elegidos no existe");
        }
        return new HashSet<>(encontrados);
    }
}
