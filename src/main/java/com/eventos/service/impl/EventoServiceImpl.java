package com.eventos.service.impl;

import com.eventos.dao.EventoDAO;
import com.eventos.exception.NegocioException;
import com.eventos.model.Evento;
import com.eventos.service.EventoService;
import java.util.List;

public class EventoServiceImpl implements EventoService {

    private final EventoDAO eventoDAO;

    public EventoServiceImpl(EventoDAO eventoDAO) {
        this.eventoDAO = eventoDAO;
    }

    @Override
    public List<Evento> listar() {
        return eventoDAO.listar();
    }

    @Override
    public Evento obtener(int id) throws NegocioException {
        return eventoDAO.buscarPorId(id).orElseThrow(() -> new NegocioException("El evento no existe."));
    }

    @Override
    public void guardar(Evento e) throws NegocioException {
        if (e.getNombre() == null || e.getNombre().isBlank() || e.getNombre().trim().length() > 150) {
            throw new NegocioException("El nombre del evento es obligatorio (máximo 150 caracteres).");
        }
        if (e.getTipo() == null) {
            throw new NegocioException("Selecciona el tipo de evento.");
        }
        if (e.getFechaInicio() == null || e.getFechaFin() == null) {
            throw new NegocioException("Las fechas de inicio y fin son obligatorias y deben ser válidas.");
        }
        if (e.getFechaFin().isBefore(e.getFechaInicio())) {
            throw new NegocioException("La fecha de fin no puede ser anterior a la de inicio.");
        }
        if (e.getLugar() == null || e.getLugar().isBlank() || e.getLugar().trim().length() > 150) {
            throw new NegocioException("El lugar es obligatorio (máximo 150 caracteres).");
        }
        e.setNombre(e.getNombre().trim());
        e.setLugar(e.getLugar().trim());
        e.setDescripcion(e.getDescripcion() == null ? null : e.getDescripcion().trim());

        if (e.getId() == 0) {
            eventoDAO.crear(e);
        } else if (!eventoDAO.actualizar(e)) {
            throw new NegocioException("El evento que intentas editar ya no existe.");
        }
    }

    @Override
    public void eliminar(int id) throws NegocioException {
        if (!eventoDAO.eliminar(id)) {
            throw new NegocioException("El evento no existe.");
        }
    }
}
