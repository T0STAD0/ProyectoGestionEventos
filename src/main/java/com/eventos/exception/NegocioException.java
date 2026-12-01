package com.eventos.exception;

/** Violación de una regla de negocio; el mensaje es apto para mostrarse al usuario. */
public class NegocioException extends Exception {
    private static final long serialVersionUID = 1L;

    public NegocioException(String mensaje) {
        super(mensaje);
    }
}
