package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {

    // URL de la base de datos SQLite.
    private static final String URL_DB = "jdbc:sqlite:papeleria_pos.db";

    /**
     * Intenta establecer una conexión con la base de datos.
     * @return Objeto Connection si la conexión es exitosa, null en caso de error.
     */
    public static Connection conectar() {
        Connection conexion = null;
        try {
            // Conectamos sin hacer ruido en la consola
            conexion = DriverManager.getConnection(URL_DB);
        } catch (SQLException e) {
            System.err.println("Error CRÍTICO al conectar a la base de datos: " + e.getMessage());
        }
        return conexion;
    }
}