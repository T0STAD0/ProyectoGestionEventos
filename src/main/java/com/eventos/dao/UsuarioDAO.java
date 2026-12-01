package com.eventos.dao;

import com.eventos.model.Usuario;
import java.util.Optional;

public interface UsuarioDAO {
    Optional<Usuario> buscarPorEmail(String email);
    Optional<Usuario> buscarPorId(int id);
    int crear(Usuario usuario);
}
