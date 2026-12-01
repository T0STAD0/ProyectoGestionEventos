package com.eventos.dao.impl;

import com.eventos.model.Evento;
import com.eventos.model.Ponente;
import com.eventos.model.Sesion;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Consultas y mapeos compartidos entre DAOs que leen sesiones con sus relaciones. */
final class Mapeadores {

    static final String SESION_COLUMNAS =
            "s.id, s.evento_id, s.ponente_id, s.titulo, s.fecha_hora_inicio, s.fecha_hora_fin, "
            + "s.sala, s.cupo_maximo, s.cupo_actual, e.nombre AS evento_nombre, p.nombre AS ponente_nombre";

    static final String SESION_JOINS =
            " JOIN eventos e ON e.id = s.evento_id JOIN ponentes p ON p.id = s.ponente_id";

    private Mapeadores() {
    }

    static Sesion sesion(ResultSet rs) throws SQLException {
        Sesion s = new Sesion();
        s.setId(rs.getInt("id"));
        s.setEventoId(rs.getInt("evento_id"));
        s.setPonenteId(rs.getInt("ponente_id"));
        s.setTitulo(rs.getString("titulo"));
        s.setInicio(rs.getObject("fecha_hora_inicio", java.time.LocalDateTime.class));
        s.setFin(rs.getObject("fecha_hora_fin", java.time.LocalDateTime.class));
        s.setSala(rs.getString("sala"));
        s.setCupoMaximo(rs.getInt("cupo_maximo"));
        s.setCupoActual(rs.getInt("cupo_actual"));

        Evento e = new Evento();
        e.setId(s.getEventoId());
        e.setNombre(rs.getString("evento_nombre"));
        s.setEvento(e);

        Ponente p = new Ponente();
        p.setId(s.getPonenteId());
        p.setNombre(rs.getString("ponente_nombre"));
        s.setPonente(p);
        return s;
    }
}
