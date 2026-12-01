package com.eventos.dao.impl;

import com.eventos.dao.UsuarioDAO;
import com.eventos.exception.DAOException;
import com.eventos.model.Rol;
import com.eventos.model.Usuario;
import com.eventos.util.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class UsuarioDAOImpl implements UsuarioDAO {

    private static final String COLUMNAS = "SELECT id, nombre, email, password_hash, rol FROM usuarios ";

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        return buscar(COLUMNAS + "WHERE email = ?", email);
    }

    @Override
    public Optional<Usuario> buscarPorId(int id) {
        return buscar(COLUMNAS + "WHERE id = ?", id);
    }

    private Optional<Usuario> buscar(String sql, Object parametro) {
        try (Connection con = ConexionDB.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DAOException("Error al consultar usuario", e);
        }
    }

    @Override
    public int crear(Usuario u) {
        String sql = "INSERT INTO usuarios (nombre, email, password_hash, rol) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPasswordHash());
            ps.setString(4, u.getRol().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DAOException("Error al crear usuario", e);
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(rs.getInt("id"), rs.getString("nombre"), rs.getString("email"),
                rs.getString("password_hash"), Rol.valueOf(rs.getString("rol")));
    }
}
