package com.duoc.gamer_events.security;

import com.duoc.gamer_events.model.RefreshToken;
import com.duoc.gamer_events.repository.RefreshTokenRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Token de renovacion: un solo uso, se guarda hasheado y su reutilizacion revoca todas las sesiones
class RefreshTokenServiceTest {

    private final RefreshTokenRepository repository = mock(RefreshTokenRepository.class);
    private final RefreshTokenService service = new RefreshTokenService(repository, 8);

    @Test
    void emiteUnTokenAleatorioYGuardaSoloSuHash() {
        String token = service.emitir("ana@correo.cl");
        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(repository).save(captor.capture());
        RefreshToken guardado = captor.getValue();
        assertThat(token).hasSize(43).isNotEqualTo(service.emitir("ana@correo.cl"));
        assertThat(guardado.getTokenHash()).isEqualTo(RefreshTokenService.hash(token)).isNotEqualTo(token).hasSize(64);
        assertThat(guardado.getUsuarioEmail()).isEqualTo("ana@correo.cl");
        assertThat(guardado.getExpiraEn()).isAfter(Instant.now().plusSeconds(7 * 3600));
        assertThat(service.getDuracionSegundos()).isEqualTo(8 * 3600);
    }

    @Test
    void usarloLoRevocaYEntregaElDueno() {
        RefreshToken guardado = new RefreshToken("h", "ana@correo.cl", Instant.now().plusSeconds(60));
        when(repository.findByTokenHash(RefreshTokenService.hash("abc"))).thenReturn(Optional.of(guardado));
        assertThat(service.usar("abc")).isEqualTo("ana@correo.cl");
        assertThat(guardado.isRevocado()).isTrue();
    }

    @Test
    void reutilizarUnTokenRevocadoCierraTodasLasSesiones() {
        RefreshToken usado = new RefreshToken("h", "ana@correo.cl", Instant.now().plusSeconds(60));
        usado.setRevocado(true);
        when(repository.findByTokenHash(anyString())).thenReturn(Optional.of(usado));
        assertThatThrownBy(() -> service.usar("robado"))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED));
        verify(repository).revocarTodos("ana@correo.cl");
    }

    @Test
    void rechazaTokensExpiradosODesconocidos() {
        RefreshToken vencido = new RefreshToken("h", "ana@correo.cl", Instant.now().minusSeconds(1));
        when(repository.findByTokenHash(RefreshTokenService.hash("vencido"))).thenReturn(Optional.of(vencido));
        assertThatThrownBy(() -> service.usar("vencido")).isInstanceOf(ResponseStatusException.class);
        assertThat(vencido.isRevocado()).isTrue();
        when(repository.findByTokenHash(RefreshTokenService.hash("otro"))).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.usar("otro")).isInstanceOf(ResponseStatusException.class);
        verify(repository, never()).revocarTodos(any());
    }

    @Test
    void cerrarSesionRevocaElToken() {
        RefreshToken guardado = new RefreshToken("h", "ana@correo.cl", Instant.now().plusSeconds(60));
        when(repository.findByTokenHash(RefreshTokenService.hash("abc"))).thenReturn(Optional.of(guardado));
        service.revocar("abc");
        service.revocar("desconocido");
        assertThat(guardado.isRevocado()).isTrue();
    }
}
