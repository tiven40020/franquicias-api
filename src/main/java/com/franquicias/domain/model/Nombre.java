package com.franquicias.domain.model;

import com.franquicias.domain.exception.ValidacionException;

final class Nombre {

    static final int MAXIMO = 50;

    private Nombre() {}

    static String validar(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ValidacionException("El nombre es obligatorio");
        }
        String limpio = nombre.trim();
        if (limpio.length() > MAXIMO) {
            throw new ValidacionException("El nombre no puede superar " + MAXIMO + " caracteres");
        }
        return limpio;
    }
}