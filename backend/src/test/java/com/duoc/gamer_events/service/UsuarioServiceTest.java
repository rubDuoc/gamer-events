package com.duoc.gamer_events.service;

import com.duoc.gamer_events.Datos;
import com.duoc.gamer_events.model.RegistroForm;
import com.duoc.gamer_events.model.Rol;
import com.duoc.gamer_events.model.Usuario;
import com.duoc.gamer_events.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UsuarioServiceTest {

    private final UsuarioRepository repository = mock(UsuarioRepository.class);
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final UsuarioService service = new UsuarioService(repository, encoder);

    @Test
    void registraSiempreComoUserConCorreoNormalizadoYClaveCifrada() {
        when(repository.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));
        RegistroForm form = new RegistroForm();
        form.setNombre("  Ana  ");
        form.setEmail(" ANA@Correo.CL ");
        form.setPassword("Segura#2026");
        Usuario u = service.registrar(form);
        assertThat(u.getRol()).isEqualTo(Rol.USER);
        assertThat(u.getEmail()).isEqualTo("ana@correo.cl");
        assertThat(u.getNombre()).isEqualTo("Ana");
        assertThat(encoder.matches("Segura#2026", u.getPassword())).isTrue();
        assertThat(u.getAvatar()).isEqualTo(PerfilService.AVATARES.get(0));
        assertThat(u.isNotificarPorEmail()).isTrue();
        assertThat(u.isBloqueado()).isFalse();
    }

    @Test
    void unaEmpresaSeRegistraConRolEmpresa() {
        when(repository.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));
        RegistroForm form = new RegistroForm();
        form.setNombre("GameZone SpA");
        form.setEmail("contacto@gamezone.cl");
        form.setPassword("Empresa#2026");
        form.setEmpresa(true);
        assertThat(service.registrar(form).getRol()).isEqualTo(Rol.EMPRESA);
    }

    @Test
    void verificaSiExisteYObtieneElNombre() {
        when(repository.existsByEmail("ana@correo.cl")).thenReturn(true);
        when(repository.findByEmail("ana@correo.cl")).thenReturn(Optional.of(Datos.usuario(1L, "ana@correo.cl", Rol.USER)));
        assertThat(service.existe(" Ana@Correo.cl")).isTrue();
        assertThat(service.obtenerNombre("ana@correo.cl")).isEqualTo("Nombre 1");
        assertThat(service.obtenerNombre("otro@correo.cl")).isEqualTo("otro@correo.cl");
    }
}
