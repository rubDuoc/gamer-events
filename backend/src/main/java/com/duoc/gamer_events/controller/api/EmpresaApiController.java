package com.duoc.gamer_events.controller.api;

import com.duoc.gamer_events.dto.EmpresaDtos.MarcaRequest;
import com.duoc.gamer_events.dto.EmpresaDtos.MarcaResponse;
import com.duoc.gamer_events.service.MarcaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// [Privada, solo rol EMPRESA] protegida en WebSecurityConfig con hasRole("EMPRESA").
// La empresa siempre es la del token: nunca se recibe en la peticion.
@RestController
@RequestMapping("/api/empresa/marcas")
public class EmpresaApiController {

    private final MarcaService marcaService;

    public EmpresaApiController(MarcaService marcaService) {
        this.marcaService = marcaService;
    }

    @GetMapping
    public List<MarcaResponse> misMarcas(Authentication auth) {
        return marcaService.misMarcas(auth.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MarcaResponse crear(@Valid @RequestBody MarcaRequest request, Authentication auth) {
        return marcaService.crear(request, auth.getName());
    }

    @PutMapping("/{id}")
    public MarcaResponse actualizar(@PathVariable Long id, @Valid @RequestBody MarcaRequest request, Authentication auth) {
        return marcaService.actualizar(id, request, auth.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, Authentication auth) {
        marcaService.eliminar(id, auth.getName());
    }
}
