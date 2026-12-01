package com.eventos.dao.impl;

import com.eventos.dao.PonenteDAO;
import com.eventos.exception.DAOException;
import com.eventos.model.Ponente;
import com.eventos.util.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PonenteDAOImpl implements PonenteDAO {

    private static final String SELECT = "SELECT id, nombre, email, institucion, biografia FROM ponentes ";

    @Override
    public int crear(Ponente p) {
        String sql = "INSERT INTO ponentes (nombre, email, institucion, biografia) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            asignar(ps, p);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al crear el ponente", ex);
        }
    }

    @Override
    public boolean actualizar(Ponente p) {
        String sql = "UPDATE ponentes SET nombre = ?, email = ?, institucion = ?, biografia = ? WHERE id = ?";
        try (Connection con = ConexionDB.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            asignar(ps, p);
            ps.setInt(5, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DAOException("Error al actualizar el ponente", ex);
        }
    }

    @Override
    public boolean eliminar(int id) {
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement("DELETE FROM ponentes WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DAOException("Error al eliminar el ponente", ex);
        }
    }

    @Override
    public Optional<Ponente> buscarPorId(int id) {
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(SELECT + "WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al consultar el ponente", ex);
        }
    }

    @Override
    public List<Ponente> listar() {
        List<Ponente> lista = new ArrayList<>();
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(SELECT + "ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException ex) {
            throw new DAOException("Error al listar ponentes", ex);
        }
    }

    @Override
    public boolean existeEmail(String email, int excluirId) {
        String sql = "SELECT COUNT(*) FROM ponentes WHERE email = ? AND id <> ?";
        try (Connection con = ConexionDB.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setInt(2, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al validar el correo del ponente", ex);
        }
    }

    private void asignar(PreparedStatement ps, Ponente p) throws SQLException {
        ps.setString(1, p.getNombre());
        ps.setString(2, p.getEmail());
        ps.setString(3, p.getInstitucion());
        ps.setString(4, p.getBiografia());
    }

    private Ponente mapear(ResultSet rs) throws SQLException {
        return new Ponente(rs.getInt("id"), rs.getString("nombre"), rs.getString("email"),
                rs.getString("institucion"), rs.getString("biografia"));
    }
}
