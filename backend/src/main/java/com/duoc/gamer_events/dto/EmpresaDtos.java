package com.duoc.gamer_events.dto;

import com.duoc.gamer_events.model.Evento;
import com.duoc.gamer_events.model.Marca;
import com.duoc.gamer_events.model.Seccion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

// Peticiones y respuestas de la gestion de marcas (rol EMPRESA) y de la publicidad publica
public final class EmpresaDtos {

    private EmpresaDtos() {
    }

    // Datos que la empresa publica de su marca, donde se muestra y en que eventos estara presente
    public record MarcaRequest(
            @NotBlank(message = "El nombre de la marca es obligatorio")
            @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
            String nombre,
            @Size(max = 300, message = "La descripcion no puede superar 300 caracteres")
            String descripcion,
            Set<Seccion> secciones,
            Set<Long> eventos) {
    }

    public record EventoResumen(Long id, String nombre) {
        public static EventoResumen from(Evento e) {
            return new EventoResumen(e.getId(), e.getNombre());
        }
    }

    // Marca completa: solo la ve la empresa duena
    public record MarcaResponse(Long id, String nombre, String descripcion, List<Seccion> secciones,
                                List<EventoResumen> eventos) {
        public static MarcaResponse from(Marca m) {
            return new MarcaResponse(m.getId(), m.getNombre(), m.getDescripcion(),
                    m.getSecciones().stream().sorted().toList(),
                    m.getEventos().stream().sorted(Comparator.comparing(Evento::getId)).map(EventoResumen::from).toList());
        }
    }

    // Publicidad visible para los visitantes: no expone el correo de la empresa
    public record MarcaPublica(String nombre, String descripcion) {
        public static MarcaPublica from(Marca m) {
            return new MarcaPublica(m.getNombre(), m.getDescripcion());
        }
    }
}
