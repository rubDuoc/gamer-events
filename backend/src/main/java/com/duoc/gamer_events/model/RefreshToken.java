package com.duoc.gamer_events.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

// Token de renovacion. Solo se guarda su hash SHA-256: si alguien lee la base de datos no obtiene tokens validos.
@Entity
@Table(name = "refresh_tokens")
@Getter
@NoArgsConstructor
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(nullable = false, length = 150)
    private String usuarioEmail;

    @Column(nullable = false)
    private Instant expiraEn;

    // Se revoca al usarlo (rotacion), al cerrar sesion o si se detecta su reutilizacion
    @Setter
    @Column(nullable = false)
    private boolean revocado;

    public RefreshToken(String tokenHash, String usuarioEmail, Instant expiraEn) {
        this.tokenHash = tokenHash;
        this.usuarioEmail = usuarioEmail;
        this.expiraEn = expiraEn;
    }
}
