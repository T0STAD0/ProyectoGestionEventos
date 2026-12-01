package com.eventos.service.impl;

import com.eventos.dao.PonenteDAO;
import com.eventos.dao.SesionDAO;
import com.eventos.exception.NegocioException;
import com.eventos.model.Ponente;
import com.eventos.service.PonenteService;
import java.util.List;
import java.util.regex.Pattern;

public class PonenteServiceImpl implements PonenteService {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final PonenteDAO ponenteDAO;
    private final SesionDAO sesionDAO;

    public PonenteServiceImpl(PonenteDAO ponenteDAO, SesionDAO sesionDAO) {
        this.ponenteDAO = ponenteDAO;
        this.sesionDAO = sesionDAO;
    }

    @Override
    public List<Ponente> listar() {
        return ponenteDAO.listar();
    }

    @Override
    public Ponente obtener(int id) throws NegocioException {
        return ponenteDAO.buscarPorId(id).orElseThrow(() -> new NegocioException("El ponente no existe."));
    }

    @Override
    public void guardar(Ponente p) throws NegocioException {
        if (p.getNombre() == null || p.getNombre().isBlank() || p.getNombre().trim().length() > 120) {
            throw new NegocioException("El nombre del ponente es obligatorio (máximo 120 caracteres).");
        }
        if (p.getEmail() == null || !EMAIL.matcher(p.getEmail().trim()).matches() || p.getEmail().trim().length() > 120) {
            throw new NegocioException("Ingresa un correo electrónico válido para el ponente.");
        }
        if (p.getInstitucion() == null || p.getInstitucion().isBlank() || p.getInstitucion().trim().length() > 150) {
            throw new NegocioException("La institución es obligatoria (máximo 150 caracteres).");
        }
        p.setNombre(p.getNombre().trim());
        p.setEmail(p.getEmail().trim().toLowerCase());
        p.setInstitucion(p.getInstitucion().trim());
        p.setBiografia(p.getBiografia() == null ? null : p.getBiografia().trim());

        if (ponenteDAO.existeEmail(p.getEmail(), p.getId())) {
            throw new NegocioException("Ya existe un ponente con ese correo.");
        }
        if (p.getId() == 0) {
            ponenteDAO.crear(p);
        } else if (!ponenteDAO.actualizar(p)) {
            throw new NegocioException("El ponente que intentas editar ya no existe.");
        }
    }

    @Override
    public void eliminar(int id) throws NegocioException {
        if (sesionDAO.contarPorPonente(id) > 0) {
            throw new NegocioException("No se puede eliminar: el ponente tiene sesiones asignadas.");
        }
        if (!ponenteDAO.eliminar(id)) {
            throw new NegocioException("El ponente no existe.");
        }
    }
}
