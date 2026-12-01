package com.eventos.dao;

import com.eventos.model.Registro;
import java.util.List;

public interface RegistroDAO {
    /** Inscribe y actualiza el cupo en una sola transacción JDBC (bloqueando la fila de la sesión). */
    ResultadoRegistro inscribir(int usuarioId, int sesionId);

    /** Cancela el registro del usuario y libera el cupo en una sola transacción. */
    boolean cancelar(int registroId, int usuarioId);

    boolean existe(int usuarioId, int sesionId);
    List<Registro> listarPorUsuario(int usuarioId);
}
