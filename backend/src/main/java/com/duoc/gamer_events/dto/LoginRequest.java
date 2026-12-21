package com.duoc.gamer_events.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Largo maximo (CWE-20): evita procesar credenciales gigantes, que de todas formas nunca serian validas
public record LoginRequest(
        @NotBlank(message = "El correo es obligatorio")
        @Size(max = 150, message = "El correo no puede superar 150 caracteres")
        String email,
        @NotBlank(message = "La contraseña es obligatoria")
        @Size(max = 64, message = "La contraseña no puede superar 64 caracteres")
        String password) {
}
