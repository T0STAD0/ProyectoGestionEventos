package com.eventos.controller;

import com.eventos.dao.impl.PonenteDAOImpl;
import com.eventos.dao.impl.SesionDAOImpl;
import com.eventos.exception.NegocioException;
import com.eventos.model.Ponente;
import com.eventos.service.PonenteService;
import com.eventos.service.impl.PonenteServiceImpl;
import com.eventos.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** CRUD de ponentes (solo ADMIN; el AuthFilter lo garantiza). */
@WebServlet("/ponentes")
public class PonenteServlet extends HttpServlet {

    private PonenteService servicio;

    @Override
    public void init() {
        servicio = new PonenteServiceImpl(new PonenteDAOImpl(), new SesionDAOImpl());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String accion = req.getParameter("accion") == null ? "listar" : req.getParameter("accion");
        try {
            switch (accion) {
                case "nuevo" -> mostrarFormulario(req, resp, new Ponente());
                case "editar" -> mostrarFormulario(req, resp, servicio.obtener(WebUtil.parseInt(req.getParameter("id"), 0)));
                default -> {
                    req.setAttribute("ponentes", servicio.listar());
                    WebUtil.forward(req, resp, "ponentes/lista.jsp");
                }
            }
        } catch (NegocioException e) {
            WebUtil.flashError(req, e.getMessage());
            WebUtil.redirigir(req, resp, "/ponentes");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("eliminar".equals(req.getParameter("accion"))) {
            try {
                servicio.eliminar(WebUtil.parseInt(req.getParameter("id"), 0));
                WebUtil.flashOk(req, "Ponente eliminado.");
            } catch (NegocioException e) {
                WebUtil.flashError(req, e.getMessage());
            }
            WebUtil.redirigir(req, resp, "/ponentes");
            return;
        }

        Ponente ponente = new Ponente();
        ponente.setId(WebUtil.parseInt(req.getParameter("id"), 0));
        ponente.setNombre(WebUtil.texto(req, "nombre"));
        ponente.setEmail(WebUtil.texto(req, "email"));
        ponente.setInstitucion(WebUtil.texto(req, "institucion"));
        ponente.setBiografia(WebUtil.texto(req, "biografia"));
        try {
            servicio.guardar(ponente);
            WebUtil.flashOk(req, "Ponente guardado correctamente.");
            WebUtil.redirigir(req, resp, "/ponentes");
        } catch (NegocioException e) {
            req.setAttribute("error", e.getMessage());
            mostrarFormulario(req, resp, ponente);
        }
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp, Ponente ponente)
            throws ServletException, IOException {
        req.setAttribute("ponente", ponente);
        WebUtil.forward(req, resp, "ponentes/form.jsp");
    }
}
