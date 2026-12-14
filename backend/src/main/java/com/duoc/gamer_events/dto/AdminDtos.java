package com.duoc.gamer_events.dto;

import com.duoc.gamer_events.model.Comentario;
import com.duoc.gamer_events.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

// Peticiones y respuestas de la administracion (solo rol ADMIN): gestion de usuarios y moderacion de comentarios
public final class AdminDtos {

    private AdminDtos() {
    }

    // El ADMIN crea usuarios o administradores; la contraseña sigue las mismas reglas que el registro
    public record CrearUsuarioRequest(
            @NotBlank(message = "El nombre es obligatorio")
            @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
            String nombre,
            @NotBlank(message = "El correo es obligatorio")
            @Email(message = "El correo no tiene un formato valido")
            @Size(max = 150, message = "El correo es demasiado largo")
            String email,
            @NotBlank(message = "La contraseña es obligatoria")
            @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{8,64}$",
                    message = "La contraseña debe tener entre 8 y 64 caracteres, mayuscula, minuscula, numero y simbolo")
            String password,
            @NotNull(message = "El rol es obligatorio")
            Rol rol) {
    }

    public record CambiarRolRequest(@NotNull(message = "El rol es obligatorio") Rol rol) {
    }

    public record CambiarBloqueoRequest(@NotNull(message = "Indica si la cuenta queda bloqueada") Boolean bloqueado) {
    }

    public record ModerarComentarioRequest(
            @NotNull(message = "Indica si el comentario queda oculto") Boolean oculto,
            @Size(max = 200, message = "El motivo no puede superar 200 caracteres") String motivo) {
    }

    // Comentario con su estado de moderacion (solo lo ve el ADMIN)
    public record ComentarioAdminResponse(Long id, Long eventoId, String evento, String autor, String autorEmail,
                                          String texto, LocalDateTime fecha, boolean oculto, String motivo) {
        public static ComentarioAdminResponse from(Comentario c) {
            return new ComentarioAdminResponse(c.getId(), c.getEvento().getId(), c.getEvento().getNombre(),
                    c.getUsuario().getNombre(), c.getUsuario().getEmail(), c.getTexto(), c.getFecha(),
                    c.isOculto(), c.getMotivoModeracion());
        }
    }
}
