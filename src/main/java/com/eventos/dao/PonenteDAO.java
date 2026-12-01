package com.eventos.dao;

import com.eventos.model.Ponente;
import java.util.List;
import java.util.Optional;

public interface PonenteDAO {
    int crear(Ponente ponente);
    boolean actualizar(Ponente ponente);
    boolean eliminar(int id);
    Optional<Ponente> buscarPorId(int id);
    List<Ponente> listar();
    /** @param excluirId id del ponente a ignorar (0 para ninguno) */
    boolean existeEmail(String email, int excluirId);
}
