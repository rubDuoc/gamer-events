package com.duoc.gamer_events.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RegistroForm {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
    private String nombre;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Ingresa un correo valido")
    @Size(max = 150, message = "El correo no puede superar 150 caracteres")
    private String email;

    // Misma politica que la creacion de usuarios por el ADMIN (OWASP A07): antes solo se validaba el largo
    @NotBlank(message = "La contraseña es obligatoria")
    @Pattern(regexp = PoliticaPassword.REGEX, message = PoliticaPassword.MENSAJE)
    private String password;

    // Tipo de cuenta: falso = jugador (rol USER), verdadero = empresa (rol EMPRESA, gestiona marcas y publicidad)
    private boolean empresa;
}
