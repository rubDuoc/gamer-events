package com.duoc.gamer_events.dto;

import java.util.List;

// token: JWT de acceso (dura poco). refreshToken: sirve una sola vez para pedir un par nuevo en /api/auth/refresh
public record TokenResponse(String token, String tipo, long expiraEnSegundos, String refreshToken, String email,
                            String nombre, List<String> roles) {
}
