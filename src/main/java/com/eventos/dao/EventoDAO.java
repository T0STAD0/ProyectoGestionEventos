package com.eventos.dao;

import com.eventos.model.Evento;
import java.util.List;
import java.util.Optional;

public interface EventoDAO {
    int crear(Evento evento);
    boolean actualizar(Evento evento);
    boolean eliminar(int id);
    Optional<Evento> buscarPorId(int id);
    List<Evento> listar();
}
