package com.ispc.florappmovil.models;

public class ContactoRequest {
    private String nombre;
    private String email;
    private String mensaje;

    public ContactoRequest(String nombre, String email, String mensaje) {
        this.nombre = nombre;
        this.email = email;
        this.mensaje = mensaje;
    }

    public static boolean esNombreValido(String nombre) {
        if (nombre == null) {
            return false;
        }
        String limpio = nombre.trim();
        if (limpio.length() < 2 || limpio.length() > 80) {
            return false;
        }
        return limpio.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ\\s]+$");
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
}