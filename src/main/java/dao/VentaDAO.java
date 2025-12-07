package dao;

import db.ConexionDB;
import modelos.Venta;
import modelos.DetalleVenta;
import modelos.Producto; // Necesario para verificar stock

import java.sql.*;
import java.util.List;
import java.time.format.DateTimeFormatter;

public class VentaDAO {

    private static final String INSERTAR_VENTA =
            "INSERT INTO Ventas (fecha, total) VALUES (?, ?)";
    private static final String INSERTAR_DETALLE =
            "INSERT INTO DetalleVenta (id_venta_fk, id_producto_fk, cantidad, precio_unitario) VALUES (?, ?, ?, ?)";

    private ProductoDAO productoDAO = new ProductoDAO();

    public boolean registrarVenta(Venta venta, List<DetalleVenta> detalles) {
        Connection conn = null;
        try {
            conn = ConexionDB.conectar();
            conn.setAutoCommit(false); // 1. INICIAR TRANSACCIÓN

            // --- 2. Insertar Encabezado de Venta ---
            try (PreparedStatement pstmtVenta = conn.prepareStatement(INSERTAR_VENTA, Statement.RETURN_GENERATED_KEYS)) {

                String fechaString = venta.getFecha().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                pstmtVenta.setString(1, fechaString);
                pstmtVenta.setDouble(2, venta.getTotal());
                pstmtVenta.executeUpdate();

                int idVentaGenerado = -1;
                try (ResultSet rs = pstmtVenta.getGeneratedKeys()) {
                    if (rs.next()) {
                        idVentaGenerado = rs.getInt(1);
                    }
                }

                // --- 3. Insertar Detalles y Actualizar Stock ---
                for (DetalleVenta detalle : detalles) {

                    // A) VALIDACIÓN DE STOCK (NUEVO)
                    Producto prodActual = productoDAO.buscarPorId(detalle.getIdProducto());
                    if (prodActual != null) {
                        // Si quieres permitir stock negativo (ej. copias), quita este IF
                        if (prodActual.getStock() < detalle.getCantidad()) {
                            throw new SQLException("No hay suficiente stock para: " + prodActual.getNombre()
                                    + ". Stock actual: " + prodActual.getStock());
                        }
                    }

                    // B) Registrar Detalle
                    try (PreparedStatement pstmtDetalle = conn.prepareStatement(INSERTAR_DETALLE)) {
                        pstmtDetalle.setInt(1, idVentaGenerado);
                        pstmtDetalle.setInt(2, detalle.getIdProducto());
                        pstmtDetalle.setInt(3, detalle.getCantidad());
                        pstmtDetalle.setDouble(4, detalle.getPrecioUnitario());
                        pstmtDetalle.executeUpdate();
                    }

                    // C) Actualizar Stock
                    boolean stockActualizado = productoDAO.actualizarStock(detalle.getIdProducto(), -detalle.getCantidad(), conn);
                    if (!stockActualizado) {
                        throw new SQLException("Error al descontar stock del producto ID: " + detalle.getIdProducto());
                    }
                }
            }

            conn.commit(); // 4. CONFIRMAR
            return true;

        } catch (SQLException e) {
            System.err.println("Transacción fallida. Rollback... " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}