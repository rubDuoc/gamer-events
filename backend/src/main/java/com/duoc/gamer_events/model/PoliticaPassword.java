package com.duoc.gamer_events.model;

// Politica de contraseñas de toda la aplicacion (registro publico y usuarios creados por el ADMIN):
// 8 a 64 caracteres con al menos una minuscula, una mayuscula, un numero y un simbolo
public final class PoliticaPassword {

    public static final String REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{8,64}$";
    public static final String MENSAJE =
            "La contraseña debe tener entre 8 y 64 caracteres, mayuscula, minuscula, numero y simbolo";

    private PoliticaPassword() {
    }
}
