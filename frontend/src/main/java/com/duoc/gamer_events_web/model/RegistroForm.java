package com.duoc.gamer_events_web.model;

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

    // Misma politica que el backend (OWASP A07): largo, mayuscula, minuscula, numero y simbolo
    @NotBlank(message = "La contraseña es obligatoria")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{8,64}$",
            message = "La contraseña debe tener entre 8 y 64 caracteres, mayuscula, minuscula, numero y simbolo")
    private String password;

    // Tipo de cuenta: falso = jugador, verdadero = empresa (gestiona marcas y publicidad)
    private boolean empresa;
}
