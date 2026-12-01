package com.eventos.filter;

import com.eventos.model.Usuario;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Autenticación (HttpSession), autorización por rol y protección CSRF para peticiones POST.
 * Rutas públicas: /login, /registrarse y /css/*.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        req.setCharacterEncoding("UTF-8");
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("X-Frame-Options", "DENY");

        String ruta = req.getServletPath();
        if (esPublica(ruta)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession sesion = req.getSession(false);
        Usuario usuario = (sesion == null) ? null : (Usuario) sesion.getAttribute("usuario");
        if (usuario == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if ("POST".equalsIgnoreCase(req.getMethod()) && !tokenCsrfValido(req, sesion)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Token CSRF inválido o ausente.");
            return;
        }

        if (requiereAdmin(req, ruta) && !usuario.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "No tienes permiso para realizar esta acción.");
            return;
        }

        resp.setHeader("Cache-Control", "no-store"); // no cachear páginas autenticadas
        chain.doFilter(request, response);
    }

    private boolean esPublica(String ruta) {
        return "/login".equals(ruta) || "/registrarse".equals(ruta) || ruta.startsWith("/css/");
    }

    /**
     * ADMIN: todo /ponentes; en /eventos y /sesiones, los formularios (nuevo/editar) y cualquier POST.
     * ASISTENTE: consulta de eventos y sesiones, dashboard y /registros.
     */
    private boolean requiereAdmin(HttpServletRequest req, String ruta) {
        String accion = req.getParameter("accion");
        switch (ruta) {
            case "/ponentes":
                return true;
            case "/eventos":
            case "/sesiones":
                return "POST".equalsIgnoreCase(req.getMethod())
                        || "nuevo".equals(accion) || "editar".equals(accion);
            default:
                return false;
        }
    }

    private boolean tokenCsrfValido(HttpServletRequest req, HttpSession sesion) {
        String esperado = (String) sesion.getAttribute("csrfToken");
        String recibido = req.getParameter("_csrf");
        return esperado != null && recibido != null
                && MessageDigest.isEqual(esperado.getBytes(StandardCharsets.UTF_8),
                                         recibido.getBytes(StandardCharsets.UTF_8));
    }
}
