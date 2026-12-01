package com.eventos.controller;

import com.eventos.dao.impl.EventoDAOImpl;
import com.eventos.dao.impl.PonenteDAOImpl;
import com.eventos.dao.impl.RegistroDAOImpl;
import com.eventos.dao.impl.SesionDAOImpl;
import com.eventos.exception.NegocioException;
import com.eventos.model.Registro;
import com.eventos.model.Sesion;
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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** GET: listar (todos; filtro opcional ?eventoId=) | nuevo, editar (ADMIN).  POST: guardar, eliminar (ADMIN). */
@WebServlet("/sesiones")
public class SesionServlet extends HttpServlet {

    private SesionService sesionService;
    private EventoService eventoService;
    private PonenteService ponenteService;
    private RegistroService registroService;

    @Override
    public void init() {
        SesionDAOImpl sesionDAO = new SesionDAOImpl();
        EventoDAOImpl eventoDAO = new EventoDAOImpl();
        PonenteDAOImpl ponenteDAO = new PonenteDAOImpl();
        sesionService = new SesionServiceImpl(sesionDAO, eventoDAO, ponenteDAO);
        eventoService = new EventoServiceImpl(eventoDAO);
        ponenteService = new PonenteServiceImpl(ponenteDAO, sesionDAO);
        registroService = new RegistroServiceImpl(new RegistroDAOImpl(), sesionDAO);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String accion = req.getParameter("accion") == null ? "listar" : req.getParameter("accion");
        try {
            switch (accion) {
                case "nuevo" -> {
                    Sesion nueva = new Sesion();
                    nueva.setEventoId(WebUtil.parseInt(req.getParameter("eventoId"), 0));
                    mostrarFormulario(req, resp, nueva);
                }
                case "editar" -> mostrarFormulario(req, resp, sesionService.obtener(WebUtil.parseInt(req.getParameter("id"), 0)));
                default -> listar(req, resp);
            }
        } catch (NegocioException e) {
            WebUtil.flashError(req, e.getMessage());
            WebUtil.redirigir(req, resp, "/sesiones");
        }
    }

    private void listar(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int eventoId = WebUtil.parseInt(req.getParameter("eventoId"), 0);
        List<Sesion> sesiones = eventoId > 0 ? sesionService.listarPorEvento(eventoId) : sesionService.listar();

        // Para que el asistente vea en qué sesiones ya está inscrito.
        Usuario usuario = (Usuario) req.getSession().getAttribute("usuario");
        Set<Integer> inscritas = new HashSet<>();
        if (!usuario.isAdmin()) {
            for (Registro r : registroService.listarPorUsuario(usuario.getId())) {
                inscritas.add(r.getSesionId());
            }
        }
        req.setAttribute("sesiones", sesiones);
        req.setAttribute("inscritas", inscritas);
        req.setAttribute("eventoId", eventoId);
        WebUtil.forward(req, resp, "sesiones/lista.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("eliminar".equals(req.getParameter("accion"))) {
            try {
                sesionService.eliminar(WebUtil.parseInt(req.getParameter("id"), 0));
                WebUtil.flashOk(req, "Sesión eliminada (junto con sus registros).");
            } catch (NegocioException e) {
                WebUtil.flashError(req, e.getMessage());
            }
            WebUtil.redirigir(req, resp, "/sesiones");
            return;
        }

        Sesion sesion = new Sesion();
        sesion.setId(WebUtil.parseInt(req.getParameter("id"), 0));
        sesion.setEventoId(WebUtil.parseInt(req.getParameter("eventoId"), 0));
        sesion.setPonenteId(WebUtil.parseInt(req.getParameter("ponenteId"), 0));
        sesion.setTitulo(WebUtil.texto(req, "titulo"));
        sesion.setInicio(WebUtil.parseFechaHora(req.getParameter("inicio")));
        sesion.setFin(WebUtil.parseFechaHora(req.getParameter("fin")));
        sesion.setSala(WebUtil.texto(req, "sala"));
        sesion.setCupoMaximo(WebUtil.parseInt(req.getParameter("cupoMaximo"), 0));
        try {
            sesionService.guardar(sesion);
            WebUtil.flashOk(req, "Sesión guardada correctamente.");
            WebUtil.redirigir(req, resp, "/sesiones");
        } catch (NegocioException e) {
            req.setAttribute("error", e.getMessage());
            mostrarFormulario(req, resp, sesion);
        }
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp, Sesion sesion)
            throws ServletException, IOException {
        req.setAttribute("sesion", sesion);
        req.setAttribute("eventos", eventoService.listar());
        req.setAttribute("ponentes", ponenteService.listar());
        WebUtil.forward(req, resp, "sesiones/form.jsp");
    }
}
