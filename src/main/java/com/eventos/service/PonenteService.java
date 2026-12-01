package com.eventos.service;

import com.eventos.exception.NegocioException;
import com.eventos.model.Ponente;
import java.util.List;

public interface PonenteService {
    List<Ponente> listar();
    Ponente obtener(int id) throws NegocioException;
    void guardar(Ponente ponente) throws NegocioException;
    void eliminar(int id) throws NegocioException;
}
