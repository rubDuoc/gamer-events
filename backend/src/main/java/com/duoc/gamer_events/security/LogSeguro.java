package com.duoc.gamer_events.security;

// Prepara datos ingresados por el usuario antes de escribirlos en el log (CWE-117, inyeccion en logs):
// quita los saltos de linea para que nadie pueda inventar lineas falsas en el registro de auditoria
public final class LogSeguro {

    private static final int LARGO_MAXIMO = 150;

    private LogSeguro() {
    }

    public static String limpiar(String valor) {
        if (valor == null) {
            return "";
        }
        String limpio = valor.replaceAll("[\\r\\n\\t]", "_");
        return limpio.length() > LARGO_MAXIMO ? limpio.substring(0, LARGO_MAXIMO) : limpio;
    }
}
