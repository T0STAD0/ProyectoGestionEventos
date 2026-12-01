package com.eventos.controller;

import com.eventos.dao.impl.EventoDAOImpl;
import com.eventos.dao.impl.PonenteDAOImpl;
import com.eventos.dao.impl.RegistroDAOImpl;
import com.eventos.dao.impl.SesionDAOImpl;
import com.eventos.model.Usuario;
import com.eventos.service.EventoService;
import com.eventos.service.PonenteService;
import com.eventos.service.RegistroService;
import com.eventos.service.SesionService;
import com.eventos.service.impl.EventoServiceImpl;
import com.eventos.service.impl.PonenteServiceImpl;
import com.eventos.service.impl.RegistroServiceImpl;
import com.eventos.service.impl.SesionServiceImpl;
import com.eventos.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private EventoService eventoService;
    private PonenteService ponenteService;
    private SesionService sesionService;
    private RegistroService registroService;

    @Override
    public void init() {
        SesionDAOImpl sesionDAO = new SesionDAOImpl();
        EventoDAOImpl eventoDAO = new EventoDAOImpl();
        PonenteDAOImpl ponenteDAO = new PonenteDAOImpl();
        eventoService = new EventoServiceImpl(eventoDAO);
        ponenteService = new PonenteServiceImpl(ponenteDAO, sesionDAO);
        sesionService = new SesionServiceImpl(sesionDAO, eventoDAO, ponenteDAO);
        registroService = new RegistroServiceImpl(new RegistroDAOImpl(), sesionDAO);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Usuario usuario = (Usuario) req.getSession().getAttribute("usuario");
        req.setAttribute("totalEventos", eventoService.listar().size());
        req.setAttribute("totalSesiones", sesionService.listar().size());
        if (usuario.isAdmin()) {
            req.setAttribute("totalPonentes", ponenteService.listar().size());
        } else {
            req.setAttribute("totalMisRegistros", registroService.listarPorUsuario(usuario.getId()).size());
        }
        WebUtil.forward(req, resp, "dashboard.jsp");
    }
}
