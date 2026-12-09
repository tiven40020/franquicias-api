package com.franquicias.domain.exception;

public class ConflictException extends RuntimeException {
    public ConflictException(String mensaje) { super(mensaje); }
}