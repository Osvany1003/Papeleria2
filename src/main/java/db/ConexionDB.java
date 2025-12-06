package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {

    // URL de la base de datos SQLite. Si el archivo no existe, lo crea automáticamente.
    private static final String URL_DB = "jdbc:sqlite:papeleria_pos.db";

    /**
     * Intenta establecer una conexión con la base de datos.
     * @return Objeto Connection si la conexión es exitosa, null en caso de error.
     */
    public static Connection conectar() {
        Connection conexion = null;
        try {
            // El driver es cargado automáticamente por JDBC 4.0+, pero lo mantenemos para claridad
            // Class.forName("org.sqlite.JDBC");

            conexion = DriverManager.getConnection(URL_DB);
            System.out.println("Conexión a SQLite establecida con éxito.");

        } catch (SQLException e) {
            // Manejo de la excepción (muestra el error en consola)
            System.err.println("Error al conectar a la base de datos: " + e.getMessage());
        }
        return conexion;
    }

    // Método para probar la conexión
    public static void main(String[] args) {
        Connection conn = conectar();
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}