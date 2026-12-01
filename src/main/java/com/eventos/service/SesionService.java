package com.eventos.service;

import com.eventos.exception.NegocioException;
import com.eventos.model.Sesion;
import java.util.List;

public interface SesionService {
    List<Sesion> listar();
    List<Sesion> listarPorEvento(int eventoId);
    Sesion obtener(int id) throws NegocioException;
    /** Crea si id == 0; actualiza en otro caso. Valida traslapes del ponente. */
    void guardar(Sesion sesion) throws NegocioException;
    void eliminar(int id) throws NegocioException;
}
