package cl.duoc.arte.database;

import cl.duoc.arte.dao.PersistenciaException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * ÚNICA clase con los parámetros de conexión (URL, usuario y clave).
 */
public final class ConexionMySQL {

    private static final String URL = "jdbc:mysql://localhost:3306/artemuro";
    private static final String USUARIO = "alumno_java";
    private static final String CLAVE = "duoc2026";   // la clave real de tu usuario

    private ConexionMySQL() {
    }

    // Abre una conexión nueva. Los DAO la cierran solos con try-with-resources.
    public static Connection abrir() {
        try {
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectarse a la base de datos.", e);
        }
    }

    // Cierra una conexión. La rúbrica pide que exista este método.
    public static void cerrar(Connection cn) {
        if (cn != null) {
            try {
                cn.close();
            } catch (SQLException e) {
                throw new PersistenciaException("No fue posible cerrar la conexión.", e);
            }
        }
    }
}