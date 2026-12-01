package com.eventos.dao.impl;

import com.eventos.dao.EventoDAO;
import com.eventos.exception.DAOException;
import com.eventos.model.Evento;
import com.eventos.model.TipoEvento;
import com.eventos.util.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EventoDAOImpl implements EventoDAO {

    private static final String SELECT =
            "SELECT id, nombre, descripcion, tipo, fecha_inicio, fecha_fin, lugar FROM eventos ";

    @Override
    public int crear(Evento e) {
        String sql = "INSERT INTO eventos (nombre, descripcion, tipo, fecha_inicio, fecha_fin, lugar) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            asignar(ps, e);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al crear el evento", ex);
        }
    }

    @Override
    public boolean actualizar(Evento e) {
        String sql = "UPDATE eventos SET nombre = ?, descripcion = ?, tipo = ?, fecha_inicio = ?, "
                + "fecha_fin = ?, lugar = ? WHERE id = ?";
        try (Connection con = ConexionDB.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            asignar(ps, e);
            ps.setInt(7, e.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DAOException("Error al actualizar el evento", ex);
        }
    }

    @Override
    public boolean eliminar(int id) {
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement("DELETE FROM eventos WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DAOException("Error al eliminar el evento", ex);
        }
    }

    @Override
    public Optional<Evento> buscarPorId(int id) {
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(SELECT + "WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al consultar el evento", ex);
        }
    }

    @Override
    public List<Evento> listar() {
        List<Evento> lista = new ArrayList<>();
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(SELECT + "ORDER BY fecha_inicio, nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException ex) {
            throw new DAOException("Error al listar eventos", ex);
        }
    }

    private void asignar(PreparedStatement ps, Evento e) throws SQLException {
        ps.setString(1, e.getNombre());
        ps.setString(2, e.getDescripcion());
        ps.setString(3, e.getTipo().name());
        ps.setObject(4, e.getFechaInicio());
        ps.setObject(5, e.getFechaFin());
        ps.setString(6, e.getLugar());
    }

    private Evento mapear(ResultSet rs) throws SQLException {
        return new Evento(rs.getInt("id"), rs.getString("nombre"), rs.getString("descripcion"),
                TipoEvento.valueOf(rs.getString("tipo")),
                rs.getObject("fecha_inicio", LocalDate.class),
                rs.getObject("fecha_fin", LocalDate.class),
                rs.getString("lugar"));
    }
}
