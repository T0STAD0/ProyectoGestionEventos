package com.eventos.exception;

/** El usuario ya está inscrito en la sesión. */
public class RegistroDuplicadoException extends NegocioException {
    private static final long serialVersionUID = 1L;

    public RegistroDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
