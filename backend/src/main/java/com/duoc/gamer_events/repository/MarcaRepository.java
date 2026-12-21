package com.duoc.gamer_events.repository;

import com.duoc.gamer_events.model.Marca;
import com.duoc.gamer_events.model.Seccion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MarcaRepository extends JpaRepository<Marca, Long> {

    List<Marca> findByEmpresaEmailOrderByNombre(String empresaEmail);

    boolean existsByNombreIgnoreCase(String nombre);

    // Publicidad de una seccion del sitio
    List<Marca> findDistinctBySeccionesContainingOrderByNombre(Seccion seccion);

    // Marcas que estaran presentes en un evento
    List<Marca> findDistinctByEventosIdOrderByNombre(Long eventoId);
}
