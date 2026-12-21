package com.duoc.gamer_events.service;

import com.duoc.gamer_events.model.RegistroForm;
import com.duoc.gamer_events.model.Rol;
import com.duoc.gamer_events.model.Usuario;
import com.duoc.gamer_events.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean existe(String email) {
        return usuarioRepository.existsByEmail(normalizar(email));
    }

    // Registra al jugador (rol USER) o a la empresa (rol EMPRESA); nunca se puede registrar un ADMIN.
    // La contraseña nunca se guarda en texto plano
    public Usuario registrar(RegistroForm form) {
        return usuarioRepository.save(nuevoUsuario(form.getNombre().trim(), normalizar(form.getEmail()),
                form.getPassword(), form.isEmpresa() ? Rol.EMPRESA : Rol.USER));
    }

    public Usuario nuevoUsuario(String nombre, String email, String password, Rol rol) {
        Usuario usuario = new Usuario(nombre, email, passwordEncoder.encode(password), rol);
        usuario.setAvatar(PerfilService.AVATARES.get(0));
        usuario.setNotificarPorEmail(true);
        return usuario;
    }

    public String obtenerNombre(String email) {
        return usuarioRepository.findByEmail(email).map(Usuario::getNombre).orElse(email);
    }

    private String normalizar(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
