package com.eventos.dao.impl;

import com.eventos.dao.RegistroDAO;
import com.eventos.dao.ResultadoRegistro;
import com.eventos.exception.DAOException;
import com.eventos.model.Registro;
import com.eventos.util.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RegistroDAOImpl implements RegistroDAO {

    /**
     * Transacción: bloquea la fila de la sesión (SELECT ... FOR UPDATE), revalida duplicado y cupo,
     * inserta el registro e incrementa cupo_actual. Todo o nada.
     */
    @Override
    public ResultadoRegistro inscribir(int usuarioId, int sesionId) {
        try (Connection con = ConexionDB.getConexion()) {
            con.setAutoCommit(false);
            try {
                ResultadoRegistro resultado = ejecutarInscripcion(con, usuarioId, sesionId);
                if (resultado == ResultadoRegistro.OK) {
                    con.commit();
                } else {
                    con.rollback();
                }
                return resultado;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DAOException("Error al registrar la inscripción", e);
        }
    }

    private ResultadoRegistro ejecutarInscripcion(Connection con, int usuarioId, int sesionId) throws SQLException {
        int cupoMaximo;
        int cupoActual;
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT cupo_maximo, cupo_actual FROM sesiones WHERE id = ? FOR UPDATE")) {
            ps.setInt(1, sesionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return ResultadoRegistro.SESION_NO_EXISTE;
                }
                cupoMaximo = rs.getInt("cupo_maximo");
                cupoActual = rs.getInt("cupo_actual");
            }
        }
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT 1 FROM registros WHERE usuario_id = ? AND sesion_id = ?")) {
            ps.setInt(1, usuarioId);
            ps.setInt(2, sesionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return ResultadoRegistro.DUPLICADO;
                }
            }
        }
        if (cupoActual >= cupoMaximo) {
            return ResultadoRegistro.SIN_CUPO;
        }
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO registros (usuario_id, sesion_id) VALUES (?, ?)")) {
            ps.setInt(1, usuarioId);
            ps.setInt(2, sesionId);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE sesiones SET cupo_actual = cupo_actual + 1 WHERE id = ?")) {
            ps.setInt(1, sesionId);
            ps.executeUpdate();
        }
        return ResultadoRegistro.OK;
    }

    /** Mismo orden de bloqueo que inscribir (primero la sesión) para evitar interbloqueos. */
    @Override
    public boolean cancelar(int registroId, int usuarioId) {
        try (Connection con = ConexionDB.getConexion()) {
            con.setAutoCommit(false);
            try {
                int sesionId = 0;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT sesion_id FROM registros WHERE id = ? AND usuario_id = ?")) {
                    ps.setInt(1, registroId);
                    ps.setInt(2, usuarioId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            sesionId = rs.getInt(1);
                        }
                    }
                }
                if (sesionId == 0) {
                    con.rollback();
                    return false;
                }
                try (PreparedStatement ps = con.prepareStatement("SELECT id FROM sesiones WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, sesionId);
                    ps.executeQuery().close();
                }
                int borrados;
                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM registros WHERE id = ? AND usuario_id = ?")) {
                    ps.setInt(1, registroId);
                    ps.setInt(2, usuarioId);
                    borrados = ps.executeUpdate();
                }
                if (borrados == 1) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "UPDATE sesiones SET cupo_actual = cupo_actual - 1 WHERE id = ? AND cupo_actual > 0")) {
                        ps.setInt(1, sesionId);
                        ps.executeUpdate();
                    }
                }
                con.commit();
                return borrados == 1;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DAOException("Error al cancelar el registro", e);
        }
    }

    @Override
    public boolean existe(int usuarioId, int sesionId) {
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT 1 FROM registros WHERE usuario_id = ? AND sesion_id = ?")) {
            ps.setInt(1, usuarioId);
            ps.setInt(2, sesionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DAOException("Error al consultar el registro", e);
        }
    }

    @Override
    public List<Registro> listarPorUsuario(int usuarioId) {
        String sql = "SELECT r.id AS registro_id, r.usuario_id, r.sesion_id, r.fecha_registro, "
                + Mapeadores.SESION_COLUMNAS
                + " FROM registros r JOIN sesiones s ON s.id = r.sesion_id" + Mapeadores.SESION_JOINS
                + " WHERE r.usuario_id = ? ORDER BY s.fecha_hora_inicio";
        List<Registro> lista = new ArrayList<>();
        try (Connection con = ConexionDB.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Registro r = new Registro(rs.getInt("registro_id"), rs.getInt("usuario_id"),
                            rs.getInt("sesion_id"), rs.getObject("fecha_registro", LocalDateTime.class));
                    r.setSesion(Mapeadores.sesion(rs));
                    lista.add(r);
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new DAOException("Error al listar los registros del usuario", e);
        }
    }
}
