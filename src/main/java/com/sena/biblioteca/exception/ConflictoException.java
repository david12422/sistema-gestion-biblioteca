package com.sena.biblioteca.exception;

/** Se lanza cuando una operación viola una regla de negocio (HTTP 409). */
public class ConflictoException extends RuntimeException {
    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
