package com.franquicias.domain.exception;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String mensaje) { super(mensaje); }
}