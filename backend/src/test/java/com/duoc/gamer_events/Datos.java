package com.duoc.gamer_events;

import com.duoc.gamer_events.model.Comentario;
import com.duoc.gamer_events.model.Evento;
import com.duoc.gamer_events.model.Rol;
import com.duoc.gamer_events.model.Usuario;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

// Objetos de prueba reutilizados por las pruebas unitarias (sin base de datos)
public final class Datos {

    private Datos() {
    }

    public static Usuario usuario(Long id, String email, Rol rol) {
        Usuario u = new Usuario("Nombre " + id, email, "hash", rol);
        u.setId(id);
        return u;
    }

    public static Evento evento(Long id, String autorEmail) {
        return new Evento(id, "Torneo de prueba", "Torneo", LocalDate.now().plusDays(7), LocalTime.NOON, "Santiago",
                "Av. Siempre Viva 123", "Descripcion del torneo de prueba", new ArrayList<>(List.of("Org")),
                new ArrayList<>(List.of("Expo")), true, false, true, false, false, autorEmail);
    }

    public static Comentario comentario(Long id, Evento evento, Usuario autor, String texto) {
        Comentario c = new Comentario(evento, autor, texto);
        ReflectionTestUtils.setField(c, "id", id);
        return c;
    }
}
