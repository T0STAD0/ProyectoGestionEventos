package com.eventos.service.impl;

import com.eventos.dao.EventoDAO;
import com.eventos.dao.PonenteDAO;
import com.eventos.dao.SesionDAO;
import com.eventos.exception.NegocioException;
import com.eventos.exception.TraslapeException;
import com.eventos.model.Evento;
import com.eventos.model.Ponente;
import com.eventos.model.Sesion;
import com.eventos.service.SesionService;
import java.util.List;

public class SesionServiceImpl implements SesionService {

    private final SesionDAO sesionDAO;
    private final EventoDAO eventoDAO;
    private final PonenteDAO ponenteDAO;

    public SesionServiceImpl(SesionDAO sesionDAO, EventoDAO eventoDAO, PonenteDAO ponenteDAO) {
        this.sesionDAO = sesionDAO;
        this.eventoDAO = eventoDAO;
        this.ponenteDAO = ponenteDAO;
    }

    @Override
    public List<Sesion> listar() {
        return sesionDAO.listar();
    }

    @Override
    public List<Sesion> listarPorEvento(int eventoId) {
        return sesionDAO.listarPorEvento(eventoId);
    }

    @Override
    public Sesion obtener(int id) throws NegocioException {
        return sesionDAO.buscarPorId(id).orElseThrow(() -> new NegocioException("La sesión no existe."));
    }

    @Override
    public void guardar(Sesion s) throws NegocioException {
        validarCampos(s);

        Evento evento = eventoDAO.buscarPorId(s.getEventoId())
                .orElseThrow(() -> new NegocioException("Selecciona un evento válido."));
        Ponente ponente = ponenteDAO.buscarPorId(s.getPonenteId())
                .orElseThrow(() -> new NegocioException("Selecciona un ponente válido."));

        // La sesión debe ocurrir dentro de las fechas del evento.
        if (s.getInicio().toLocalDate().isBefore(evento.getFechaInicio())
                || s.getFin().toLocalDate().isAfter(evento.getFechaFin())) {
            throw new NegocioException("La sesión debe realizarse entre el " + evento.getFechaInicio()
                    + " y el " + evento.getFechaFin() + " (fechas del evento).");
        }

        // Al editar, el nuevo cupo máximo no puede ser menor que los inscritos actuales.
        if (s.getId() != 0) {
            Sesion existente = sesionDAO.buscarPorId(s.getId())
                    .orElseThrow(() -> new NegocioException("La sesión que intentas editar ya no existe."));
            if (s.getCupoMaximo() < existente.getCupoActual()) {
                throw new NegocioException("El cupo máximo no puede ser menor que los asistentes ya inscritos ("
                        + existente.getCupoActual() + ").");
            }
        }

        // Regla de negocio: el ponente no puede tener dos sesiones empalmadas.
        if (sesionDAO.existeTraslape(s.getPonenteId(), s.getInicio(), s.getFin(), s.getId())) {
            throw new TraslapeException("El ponente " + ponente.getNombre()
                    + " ya tiene otra sesión que se empalma con ese horario.");
        }

        s.setTitulo(s.getTitulo().trim());
        s.setSala(s.getSala().trim());
        if (s.getId() == 0) {
            sesionDAO.crear(s);
        } else if (!sesionDAO.actualizar(s)) {
            throw new NegocioException("La sesión que intentas editar ya no existe.");
        }
    }

    private void validarCampos(Sesion s) throws NegocioException {
        if (s.getTitulo() == null || s.getTitulo().isBlank() || s.getTitulo().trim().length() > 200) {
            throw new NegocioException("El título es obligatorio (máximo 200 caracteres).");
        }
        if (s.getSala() == null || s.getSala().isBlank() || s.getSala().trim().length() > 80) {
            throw new NegocioException("La sala es obligatoria (máximo 80 caracteres).");
        }
        if (s.getInicio() == null || s.getFin() == null) {
            throw new NegocioException("La fecha y hora de inicio y fin son obligatorias y deben ser válidas.");
        }
        if (!s.getFin().isAfter(s.getInicio())) {
            throw new NegocioException("La hora de fin debe ser posterior a la de inicio.");
        }
        if (s.getCupoMaximo() <= 0) {
            throw new NegocioException("El cupo máximo debe ser mayor que cero.");
        }
    }

    @Override
    public void eliminar(int id) throws NegocioException {
        if (!sesionDAO.eliminar(id)) {
            throw new NegocioException("La sesión no existe.");
        }
    }
}
