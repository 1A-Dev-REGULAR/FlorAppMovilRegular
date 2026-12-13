package com.ispc.florappmovil.util;

import java.util.regex.Pattern;

public class ContactoValidador {

    private static final Pattern PATRON_EMAIL = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    public static boolean esNombreValido(String nombre) {
        if (nombre == null) {
            return false;
        }
        String nombreLimpio = nombre.trim();

        // Reglas: No vacío, longitud entre 3 y 30 caracteres, solo letras y espacios
        if (nombreLimpio.isEmpty() || nombreLimpio.length() < 3 || nombreLimpio.length() > 30) {
            return false;
        }

        return nombreLimpio.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+");
    }

    public static boolean esEmailValido(String email) {
        if (email == null) {
            return false;
        }
        String emailLimpio = email.trim();
        if (emailLimpio.isEmpty()) {
            return false;
        }
        return PATRON_EMAIL.matcher(emailLimpio).matches();
    }
}