package dao;

import db.ConexionDB;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class ReporteDAO {

    // Consultas predefinidas usando la función date() de SQLite para comparar fechas
    private static final String SQL_HOY =
            "SELECT * FROM ReporteDeVentas WHERE date(Fecha) = date('now', 'localtime')";

    private static final String SQL_AYER =
            "SELECT * FROM ReporteDeVentas WHERE date(Fecha) = date('now', '-1 day', 'localtime')";

    private static final String SQL_SEMANA =
            "SELECT * FROM ReporteDeVentas WHERE date(Fecha) >= date('now', '-7 days', 'localtime')";

    private static final String SQL_TODO =
            "SELECT * FROM ReporteDeVentas";

    /**
     * Obtiene los datos de la vista ReporteDeVentas según el filtro seleccionado.
     * @param filtro "Hoy", "Ayer", "Últimos 7 Días", "Todo"
     * @return Un modelo de tabla listo para usarse en el JTable
     */
    public DefaultTableModel obtenerReporte(String filtro) {
        // Nombres de las columnas tal como salen de la Vista SQL
        String[] columnas = {"Folio", "Fecha", "Producto", "Cant.", "Precio Unit.", "Subtotal"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; } // Tabla de solo lectura
        };

        String sql = switch (filtro) {
            case "Hoy" -> SQL_HOY;
            case "Ayer" -> SQL_AYER;
            case "Últimos 7 Días" -> SQL_SEMANA;
            default -> SQL_TODO;
        };

        try (Connection conn = ConexionDB.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                modelo.addRow(new Object[]{
                        rs.getInt("Folio Venta"),
                        rs.getString("Fecha"),
                        rs.getString("Producto"),
                        rs.getInt("Cantidad"),
                        rs.getDouble("Precio Unitario"),
                        rs.getDouble("Subtotal")
                });
            }
        } catch (SQLException e) {
            System.err.println("Error al generar reporte: " + e.getMessage());
        }
        return modelo;
    }
}