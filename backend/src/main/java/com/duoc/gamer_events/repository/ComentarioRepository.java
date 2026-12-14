package com.duoc.gamer_events.repository;

import com.duoc.gamer_events.model.Comentario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComentarioRepository extends JpaRepository<Comentario, Long> {

    // Comentarios visibles de un evento (sin los ocultados por moderacion)
    List<Comentario> findByEventoIdAndOcultoFalseOrderByFechaAsc(Long eventoId);

    // Todos los comentarios, del mas reciente al mas antiguo (panel de moderacion del ADMIN)
    List<Comentario> findAllByOrderByFechaDesc();
}
