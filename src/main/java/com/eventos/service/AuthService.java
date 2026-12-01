package com.eventos.service;

import com.eventos.exception.NegocioException;
import com.eventos.model.Usuario;

public interface AuthService {
    /** @return el usuario autenticado (sin hash de contraseña). */
    Usuario autenticar(String email, String password) throws NegocioException;

    /** Alta pública de un usuario con rol ASISTENTE. */
    Usuario registrarAsistente(String nombre, String email, String password) throws NegocioException;
}
