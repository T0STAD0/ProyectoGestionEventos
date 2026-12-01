package com.eventos.service;

import com.eventos.exception.NegocioException;
import com.eventos.model.Registro;
import java.util.List;

public interface RegistroService {
    void inscribir(int usuarioId, int sesionId) throws NegocioException;
    void cancelar(int registroId, int usuarioId) throws NegocioException;
    List<Registro> listarPorUsuario(int usuarioId);
}
