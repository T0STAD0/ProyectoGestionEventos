package com.eventos.service;

import com.eventos.exception.NegocioException;
import com.eventos.model.Evento;
import java.util.List;

public interface EventoService {
    List<Evento> listar();
    Evento obtener(int id) throws NegocioException;
    /** Crea si id == 0; actualiza en otro caso. */
    void guardar(Evento evento) throws NegocioException;
    void eliminar(int id) throws NegocioException;
}
