package com.eventos.exception;

/** La sesión no tiene cupo disponible. */
public class CupoAgotadoException extends NegocioException {
    private static final long serialVersionUID = 1L;

    public CupoAgotadoException(String mensaje) {
        super(mensaje);
    }
}
