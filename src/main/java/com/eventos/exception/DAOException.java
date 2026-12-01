package com.eventos.exception;

/** Error técnico de acceso a datos (no recuperable por el usuario). */
public class DAOException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DAOException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
