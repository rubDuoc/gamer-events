package com.duoc.gamer_events.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RefreshRequest(
        @NotBlank(message = "El token de renovacion es obligatorio")
        @Size(max = 100, message = "El token de renovacion no es valido")
        String refreshToken) {
}
