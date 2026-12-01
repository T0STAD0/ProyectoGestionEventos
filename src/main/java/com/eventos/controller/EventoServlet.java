package com.eventos.controller;

import com.eventos.dao.impl.EventoDAOImpl;
import com.eventos.exception.NegocioException;
import com.eventos.model.Evento;
import com.eventos.model.TipoEvento;
import com.eventos.service.EventoService;
import com.eventos.service.impl.EventoServiceImpl;
import com.eventos.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** GET: listar (todos) | nuevo, editar (ADMIN).  POST: guardar, eliminar (ADMIN). */
@WebServlet("/eventos")
public class EventoServlet extends HttpServlet {

    private EventoService servicio;

    @Override
    public void init() {
        servicio = new EventoServiceImpl(new EventoDAOImpl());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String accion = req.getParameter("accion") == null ? "listar" : req.getParameter("accion");
        try {
            switch (accion) {
                case "nuevo" -> mostrarFormulario(req, resp, new Evento());
                case "editar" -> mostrarFormulario(req, resp, servicio.obtener(WebUtil.parseInt(req.getParameter("id"), 0)));
                default -> {
                    req.setAttribute("eventos", servicio.listar());
                    WebUtil.forward(req, resp, "eventos/lista.jsp");
                }
            }
        } catch (NegocioException e) {
            WebUtil.flashError(req, e.getMessage());
            WebUtil.redirigir(req, resp, "/eventos");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("eliminar".equals(req.getParameter("accion"))) {
            try {
                servicio.eliminar(WebUtil.parseInt(req.getParameter("id"), 0));
                WebUtil.flashOk(req, "Evento eliminado (junto con sus sesiones y registros).");
            } catch (NegocioException e) {
                WebUtil.flashError(req, e.getMessage());
            }
            WebUtil.redirigir(req, resp, "/eventos");
            return;
        }

        Evento evento = new Evento();
        evento.setId(WebUtil.parseInt(req.getParameter("id"), 0));
        evento.setNombre(WebUtil.texto(req, "nombre"));
        evento.setDescripcion(WebUtil.texto(req, "descripcion"));
        try {
            evento.setTipo(TipoEvento.valueOf(WebUtil.texto(req, "tipo")));
        } catch (IllegalArgumentException e) {
            evento.setTipo(null);
        }
        evento.setFechaInicio(WebUtil.parseFecha(req.getParameter("fechaInicio")));
        evento.setFechaFin(WebUtil.parseFecha(req.getParameter("fechaFin")));
        evento.setLugar(WebUtil.texto(req, "lugar"));

        try {
            servicio.guardar(evento);
            WebUtil.flashOk(req, "Evento guardado correctamente.");
            WebUtil.redirigir(req, resp, "/eventos");
        } catch (NegocioException e) {
            req.setAttribute("error", e.getMessage());
            mostrarFormulario(req, resp, evento);
        }
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp, Evento evento)
            throws ServletException, IOException {
        req.setAttribute("evento", evento);
        req.setAttribute("tipos", TipoEvento.values());
        WebUtil.forward(req, resp, "eventos/form.jsp");
    }
}
