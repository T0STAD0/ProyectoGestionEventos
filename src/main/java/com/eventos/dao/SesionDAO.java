package com.eventos.dao;

import com.eventos.model.Sesion;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SesionDAO {
    int crear(Sesion sesion);
    boolean actualizar(Sesion sesion);
    boolean eliminar(int id);
    Optional<Sesion> buscarPorId(int id);
    List<Sesion> listar();
    List<Sesion> listarPorEvento(int eventoId);
    int contarPorPonente(int ponenteId);

    /**
     * ¿El ponente tiene otra sesión que se empalme con [inicio, fin)?
     * @param excluirSesionId sesión a ignorar al editar (0 para ninguna)
     */
    boolean existeTraslape(int ponenteId, LocalDateTime inicio, LocalDateTime fin, int excluirSesionId);
}
