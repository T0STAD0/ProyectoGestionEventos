package com.eventos.exception;

/** El ponente ya tiene otra sesión en el mismo rango de fecha y hora. */
public class TraslapeException extends NegocioException {
    private static final long serialVersionUID = 1L;

    public TraslapeException(String mensaje) {
        super(mensaje);
    }
}
