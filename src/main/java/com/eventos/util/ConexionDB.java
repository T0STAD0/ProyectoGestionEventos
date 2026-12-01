package com.eventos.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Gestión de conexiones JDBC. Lee db.properties del classpath; las variables de
 * entorno DB_URL, DB_USER y DB_PASSWORD tienen prioridad.
 * (Para producción conviene sustituir DriverManager por un DataSource con pool.)
 */
public final class ConexionDB {

    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    static {
        Properties props = new Properties();
        try (InputStream in = ConexionDB.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
        URL = valor("DB_URL", props.getProperty("db.url"));
        USER = valor("DB_USER", props.getProperty("db.user"));
        PASSWORD = valor("DB_PASSWORD", props.getProperty("db.password"));
    }

    private ConexionDB() {
    }

    private static String valor(String variableEntorno, String porDefecto) {
        String v = System.getenv(variableEntorno);
        return (v != null && !v.isBlank()) ? v : porDefecto;
    }

    /** Devuelve una conexión nueva; quien la solicita debe cerrarla (try-with-resources). */
    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
