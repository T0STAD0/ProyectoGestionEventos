package com.eventos.dao.impl;

import com.eventos.dao.SesionDAO;
import com.eventos.exception.DAOException;
import com.eventos.model.Sesion;
import com.eventos.util.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SesionDAOImpl implements SesionDAO {

    private static final String SELECT =
            "SELECT " + Mapeadores.SESION_COLUMNAS + " FROM sesiones s" + Mapeadores.SESION_JOINS + " ";

    @Override
    public int crear(Sesion s) {
        String sql = "INSERT INTO sesiones (evento_id, ponente_id, titulo, fecha_hora_inicio, "
                + "fecha_hora_fin, sala, cupo_maximo) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            asignar(ps, s);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al crear la sesión", ex);
        }
    }

    /** No modifica cupo_actual: lo gobiernan únicamente las inscripciones/cancelaciones. */
    @Override
    public boolean actualizar(Sesion s) {
        String sql = "UPDATE sesiones SET evento_id = ?, ponente_id = ?, titulo = ?, fecha_hora_inicio = ?, "
                + "fecha_hora_fin = ?, sala = ?, cupo_maximo = ? WHERE id = ?";
        try (Connection con = ConexionDB.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            asignar(ps, s);
            ps.setInt(8, s.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DAOException("Error al actualizar la sesión", ex);
        }
    }

    @Override
    public boolean eliminar(int id) {
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement("DELETE FROM sesiones WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DAOException("Error al eliminar la sesión", ex);
        }
    }

    @Override
    public Optional<Sesion> buscarPorId(int id) {
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(SELECT + "WHERE s.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(Mapeadores.sesion(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al consultar la sesión", ex);
        }
    }

    @Override
    public List<Sesion> listar() {
        return consultarLista(SELECT + "ORDER BY s.fecha_hora_inicio", 0);
    }

    @Override
    public List<Sesion> listarPorEvento(int eventoId) {
        return consultarLista(SELECT + "WHERE s.evento_id = ? ORDER BY s.fecha_hora_inicio", eventoId);
    }

    private List<Sesion> consultarLista(String sql, int parametro) {
        List<Sesion> lista = new ArrayList<>();
        try (Connection con = ConexionDB.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (sql.contains("?")) {
                ps.setInt(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(Mapeadores.sesion(rs));
                }
            }
            return lista;
        } catch (SQLException ex) {
            throw new DAOException("Error al listar sesiones", ex);
        }
    }

    @Override
    public int contarPorPonente(int ponenteId) {
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM sesiones WHERE ponente_id = ?")) {
            ps.setInt(1, ponenteId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al contar sesiones del ponente", ex);
        }
    }

    /** Dos rangos se empalman si inicioA < finB y finA > inicioB (los extremos que se tocan no cuentan). */
    @Override
    public boolean existeTraslape(int ponenteId, LocalDateTime inicio, LocalDateTime fin, int excluirSesionId) {
        String sql = "SELECT COUNT(*) FROM sesiones WHERE ponente_id = ? "
                + "AND fecha_hora_inicio < ? AND fecha_hora_fin > ? AND id <> ?";
        try (Connection con = ConexionDB.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, ponenteId);
            ps.setObject(2, fin);
            ps.setObject(3, inicio);
            ps.setInt(4, excluirSesionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al validar traslapes", ex);
        }
    }

    private void asignar(PreparedStatement ps, Sesion s) throws SQLException {
        ps.setInt(1, s.getEventoId());
        ps.setInt(2, s.getPonenteId());
        ps.setString(3, s.getTitulo());
        ps.setObject(4, s.getInicio());
        ps.setObject(5, s.getFin());
        ps.setString(6, s.getSala());
        ps.setInt(7, s.getCupoMaximo());
    }
}
