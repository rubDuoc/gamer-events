package com.duoc.gamer_events.repository;

import com.duoc.gamer_events.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    // Revoca todos los tokens de renovacion de un usuario (reutilizacion detectada)
    @Modifying
    @Query("update RefreshToken r set r.revocado = true where r.usuarioEmail = :email")
    int revocarTodos(@Param("email") String email);
}
