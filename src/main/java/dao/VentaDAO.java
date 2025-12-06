package dao;

import db.ConexionDB;
import modelos.Venta;
import modelos.DetalleVenta;

import java.sql.*;
import java.util.List;
import java.time.format.DateTimeFormatter;

public class VentaDAO {

    private static final String INSERTAR_VENTA =
            "INSERT INTO Ventas (fecha, total) VALUES (?, ?)";
    private static final String INSERTAR_DETALLE =
            "INSERT INTO DetalleVenta (id_venta_fk, id_producto_fk, cantidad, precio_unitario) VALUES (?, ?, ?, ?)";

    private ProductoDAO productoDAO = new ProductoDAO(); // Instancia para llamar al actualizador de stock

    public boolean registrarVenta(Venta venta, List<DetalleVenta> detalles) {
        Connection conn = null;
        try {
            conn = ConexionDB.conectar();
            conn.setAutoCommit(false); // 1. INICIAR TRANSACCIÓN

            // --- 2. Insertar Encabezado de Venta (Ventas) ---
            try (PreparedStatement pstmtVenta = conn.prepareStatement(INSERTAR_VENTA, Statement.RETURN_GENERATED_KEYS)) {

                // Formatear la fecha para SQLite (TEXT)
                String fechaString = venta.getFecha().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

                pstmtVenta.setString(1, fechaString);
                pstmtVenta.setDouble(2, venta.getTotal());
                pstmtVenta.executeUpdate();

                // Obtener el ID generado (ID de la venta recién insertada)
                int idVentaGenerado = -1;
                try (ResultSet rs = pstmtVenta.getGeneratedKeys()) {
                    if (rs.next()) {
                        idVentaGenerado = rs.getInt(1);
                    }
                }

                // --- 3. Insertar Detalles y Actualizar Stock ---
                for (DetalleVenta detalle : detalles) {

                    // a) Registrar Detalle de Venta
                    try (PreparedStatement pstmtDetalle = conn.prepareStatement(INSERTAR_DETALLE)) {
                        pstmtDetalle.setInt(1, idVentaGenerado);
                        pstmtDetalle.setInt(2, detalle.getIdProducto());
                        pstmtDetalle.setInt(3, detalle.getCantidad());
                        pstmtDetalle.setDouble(4, detalle.getPrecioUnitario());
                        pstmtDetalle.executeUpdate();
                    }

                    // b) Actualizar Stock (Restar la cantidad vendida)
                    // Usamos el método que creaste en ProductoDAO (el cambio es negativo)
                    boolean stockActualizado = productoDAO.actualizarStock(detalle.getIdProducto(), -detalle.getCantidad(), conn);

                    // Si el stock falló (Ej: stock final negativo, aunque se debería validar antes)
                    if (!stockActualizado) {
                        // Lanzar una excepción para forzar el ROLLBACK
                        throw new SQLException("Error de stock para producto ID: " + detalle.getIdProducto());
                    }
                }
            }

            conn.commit(); // 4. CONFIRMAR TRANSACCIÓN
            return true;

        } catch (SQLException e) {
            System.err.println("Error en la transacción de venta. Se hará ROLLBACK: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback(); // 5. REVERTIR si algo falló
                } catch (SQLException ex) {
                    System.err.println("Error al realizar rollback: " + ex.getMessage());
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // Devolver al estado inicial
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}