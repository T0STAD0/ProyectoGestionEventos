package com.eventos.controller;

import com.eventos.dao.impl.UsuarioDAOImpl;
import com.eventos.exception.NegocioException;
import com.eventos.model.Usuario;
import com.eventos.service.AuthService;
import com.eventos.service.impl.AuthServiceImpl;
import com.eventos.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

/** Inicio de sesión, cierre de sesión y alta de asistentes. */
@WebServlet({"/login", "/logout", "/registrarse"})
public class LoginServlet extends HttpServlet {

    private static final SecureRandom RANDOM = new SecureRandom();
    private AuthService authService;

    @Override
    public void init() {
        authService = new AuthServiceImpl(new UsuarioDAOImpl());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/logout" -> {
                HttpSession sesion = req.getSession(false);
                if (sesion != null) {
                    sesion.invalidate();
                }
                WebUtil.redirigir(req, resp, "/login");
            }
            case "/registrarse" -> WebUtil.forward(req, resp, "registrarse.jsp");
            default -> {
                HttpSession sesion = req.getSession(false);
                if (sesion != null && sesion.getAttribute("usuario") != null) {
                    WebUtil.redirigir(req, resp, "/dashboard");
                } else {
                    WebUtil.forward(req, resp, "login.jsp");
                }
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/registrarse".equals(req.getServletPath())) {
            registrar(req, resp);
        } else {
            iniciarSesion(req, resp);
        }
    }

    private void iniciarSesion(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = WebUtil.texto(req, "email");
        try {
            Usuario usuario = authService.autenticar(email, req.getParameter("password"));

            HttpSession anterior = req.getSession(false);
            if (anterior != null) {
                anterior.invalidate(); // evita fijación de sesión
            }
            HttpSession sesion = req.getSession(true);
            sesion.setAttribute("usuario", usuario);
            sesion.setAttribute("csrfToken", generarToken());
            WebUtil.redirigir(req, resp, "/dashboard");
        } catch (NegocioException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("email", email);
            WebUtil.forward(req, resp, "login.jsp");
        }
    }

    private void registrar(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String nombre = WebUtil.texto(req, "nombre");
        String email = WebUtil.texto(req, "email");
        try {
            authService.registrarAsistente(nombre, email, req.getParameter("password"));
            WebUtil.flashOk(req, "Cuenta creada. Ya puedes iniciar sesión.");
            WebUtil.redirigir(req, resp, "/login");
        } catch (NegocioException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("nombre", nombre);
            req.setAttribute("email", email);
            WebUtil.forward(req, resp, "registrarse.jsp");
        }
    }

    private String generarToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
