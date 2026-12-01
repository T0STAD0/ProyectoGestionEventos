package com.eventos.controller;

import com.eventos.dao.impl.RegistroDAOImpl;
import com.eventos.dao.impl.SesionDAOImpl;
import com.eventos.exception.NegocioException;
import com.eventos.model.Usuario;
import com.eventos.service.RegistroService;
import com.eventos.service.impl.RegistroServiceImpl;
import com.eventos.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Historial del usuario (GET) e inscripción / cancelación (POST). Siempre opera sobre el usuario en sesión. */
@WebServlet("/registros")
public class RegistroServlet extends HttpServlet {

    private RegistroService servicio;

    @Override
    public void init() {
        servicio = new RegistroServiceImpl(new RegistroDAOImpl(), new SesionDAOImpl());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Usuario usuario = (Usuario) req.getSession().getAttribute("usuario");
        req.setAttribute("registros", servicio.listarPorUsuario(usuario.getId()));
        WebUtil.forward(req, resp, "registros/mis-registros.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Usuario usuario = (Usuario) req.getSession().getAttribute("usuario");
        String accion = req.getParameter("accion");
        String destino = "/registros";
        try {
            if ("inscribir".equals(accion)) {
                servicio.inscribir(usuario.getId(), WebUtil.parseInt(req.getParameter("sesionId"), 0));
                WebUtil.flashOk(req, "¡Inscripción realizada con éxito!");
            } else if ("cancelar".equals(accion)) {
                servicio.cancelar(WebUtil.parseInt(req.getParameter("registroId"), 0), usuario.getId());
                WebUtil.flashOk(req, "Registro cancelado; el cupo fue liberado.");
            } else {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Acción no soportada.");
                return;
            }
        } catch (NegocioException e) {
            WebUtil.flashError(req, e.getMessage());
            if ("inscribir".equals(accion)) {
                destino = "/sesiones";
            }
        }
        WebUtil.redirigir(req, resp, destino);
    }
}
