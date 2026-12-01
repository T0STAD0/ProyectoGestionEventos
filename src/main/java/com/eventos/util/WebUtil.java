package com.eventos.util;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Utilidades para los controladores: parseo seguro de parámetros, mensajes flash y forward a vistas. */
public final class WebUtil {

    private static final String VISTAS = "/WEB-INF/views/";

    private WebUtil() {
    }

    public static int parseInt(String s, int porDefecto) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return porDefecto;
        }
    }

    /** @return la fecha o null si el texto está vacío o es inválido (el Service reporta el error). */
    public static LocalDate parseFecha(String s) {
        try {
            return LocalDate.parse(s.trim());
        } catch (Exception e) {
            return null;
        }
    }

    /** Acepta el formato de &lt;input type="datetime-local"&gt; (yyyy-MM-ddTHH:mm). */
    public static LocalDateTime parseFechaHora(String s) {
        try {
            return LocalDateTime.parse(s.trim());
        } catch (Exception e) {
            return null;
        }
    }

    public static String texto(HttpServletRequest req, String nombre) {
        String v = req.getParameter(nombre);
        return v == null ? "" : v.trim();
    }

    public static void flashOk(HttpServletRequest req, String mensaje) {
        req.getSession().setAttribute("flashOk", mensaje);
    }

    public static void flashError(HttpServletRequest req, String mensaje) {
        req.getSession().setAttribute("flashError", mensaje);
    }

    public static void forward(HttpServletRequest req, HttpServletResponse resp, String vista)
            throws ServletException, IOException {
        req.getRequestDispatcher(VISTAS + vista).forward(req, resp);
    }

    public static void redirigir(HttpServletRequest req, HttpServletResponse resp, String ruta) throws IOException {
        resp.sendRedirect(req.getContextPath() + ruta);
    }
}
