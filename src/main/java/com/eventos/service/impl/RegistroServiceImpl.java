package com.eventos.service.impl;

import com.eventos.dao.RegistroDAO;
import com.eventos.dao.SesionDAO;
import com.eventos.exception.CupoAgotadoException;
import com.eventos.exception.NegocioException;
import com.eventos.exception.RegistroDuplicadoException;
import com.eventos.model.Registro;
import com.eventos.model.Sesion;
import com.eventos.service.RegistroService;
import java.time.LocalDateTime;
import java.util.List;

public class RegistroServiceImpl implements RegistroService {

    private final RegistroDAO registroDAO;
    private final SesionDAO sesionDAO;

    public RegistroServiceImpl(RegistroDAO registroDAO, SesionDAO sesionDAO) {
        this.registroDAO = registroDAO;
        this.sesionDAO = sesionDAO;
    }

    @Override
    public void inscribir(int usuarioId, int sesionId) throws NegocioException {
        // Validaciones rápidas (mensajes claros). La transacción del DAO las revalida bajo bloqueo.
        Sesion sesion = sesionDAO.buscarPorId(sesionId)
                .orElseThrow(() -> new NegocioException("La sesión no existe."));
        if (!sesion.getInicio().isAfter(LocalDateTime.now())) {
            throw new NegocioException("La sesión ya inició o finalizó; no es posible inscribirse.");
        }
        if (sesion.getCupoActual() >= sesion.getCupoMaximo()) {
            throw new CupoAgotadoException("La sesión \"" + sesion.getTitulo() + "\" ya no tiene cupo disponible.");
        }
        if (registroDAO.existe(usuarioId, sesionId)) {
            throw new RegistroDuplicadoException("Ya estás inscrito en la sesión \"" + sesion.getTitulo() + "\".");
        }

        switch (registroDAO.inscribir(usuarioId, sesionId)) {
            case OK -> { /* inscripción confirmada */ }
            case SIN_CUPO -> throw new CupoAgotadoException("El cupo se agotó mientras te inscribías.");
            case DUPLICADO -> throw new RegistroDuplicadoException("Ya estás inscrito en esta sesión.");
            case SESION_NO_EXISTE -> throw new NegocioException("La sesión no existe.");
        }
    }

    @Override
    public void cancelar(int registroId, int usuarioId) throws NegocioException {
        if (!registroDAO.cancelar(registroId, usuarioId)) {
            throw new NegocioException("No se encontró el registro a cancelar.");
        }
    }

    @Override
    public List<Registro> listarPorUsuario(int usuarioId) {
        return registroDAO.listarPorUsuario(usuarioId);
    }
}
