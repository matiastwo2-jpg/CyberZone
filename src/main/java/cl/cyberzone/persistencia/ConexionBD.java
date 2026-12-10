package cl.cyberzone.persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase centralizada de conexion a MySQL (IE 3.2.2).
 * Todos los parametros de conexion estan solo aqui.
 */
public final class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/cyberzone?serverTimezone=America/Santiago";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";   // <-- cambiar por la clave de su MySQL

    private ConexionBD() {
    }

    /** Abre una conexion nueva. Quien la pide debe cerrarla (try-with-resources). */
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    /** Cierra la conexion sin propagar errores (se usa en bloques finally). */
    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.err.println("No se pudo cerrar la conexion: " + e.getMessage());
            }
        }
    }
}
