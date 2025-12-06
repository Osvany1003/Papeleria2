package dao;


import db.ConexionDB;
import modelos.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;


public class ProductoDAO {

    private static final String INSERTAR =
            "INSERT INTO Productos (nombre, precio_venta, costo, stock) VALUES (?, ?, ?, ?)";


    /**
     * Inserta un nuevo producto en la base de datos.
     * @param p El objeto Producto a insertar.
     * @return true si la inserción fue exitosa.
     */
    public boolean insertar(Producto p) {
        // El try-with-resources asegura que la conexión y el statement se cierren solos.
        try (Connection conn = ConexionDB.conectar();
             PreparedStatement pstmt = conn.prepareStatement(INSERTAR)) {

            // Asignar los valores del objeto Producto a los comodines (?) de la sentencia SQL
            pstmt.setString(1, p.getNombre());
            pstmt.setDouble(2, p.getPrecioVenta());
            pstmt.setDouble(3, p.getCosto());
            pstmt.setInt(4, p.getStock());

            // Ejecutar la actualización (INSERT, UPDATE, DELETE)
            int filasAfectadas = pstmt.executeUpdate();

            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.err.println("Error al insertar producto: " + e.getMessage());
            return false;
        }
    }


    private static final String OBTENER_TODOS = "SELECT * FROM Productos";
    /**
     * Recupera todos los productos de la base de datos.
     * @return Una lista de objetos Producto.
     */
    public List<Producto> obtenerTodos() {
        List<Producto> productos = new ArrayList<>();

        try (Connection conn = ConexionDB.conectar();
             PreparedStatement pstmt = conn.prepareStatement(OBTENER_TODOS);
             ResultSet rs = pstmt.executeQuery()) { // Ejecuta la consulta SQL

            // Itera sobre el conjunto de resultados (ResultSet)
            while (rs.next()) {
                // Mapea la fila actual de la DB a un objeto Producto
                Producto p = new Producto(
                        rs.getInt("id_producto"),
                        rs.getString("nombre"),
                        rs.getDouble("precio_venta"),
                        rs.getDouble("costo"),
                        rs.getInt("stock")
                );
                productos.add(p);
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener todos los productos: " + e.getMessage());
        }
        return productos;
    }

    private static final String BUSCAR_POR_ID = "SELECT * FROM Productos WHERE id_producto = ?";

    /**
     * Busca un producto por su ID.
     * @param id El ID del producto a buscar.
     * @return El objeto Producto si se encuentra, o null si no existe.
     */
    public Producto buscarPorId(int id) {
        Producto producto = null;

        try (Connection conn = ConexionDB.conectar();
             PreparedStatement pstmt = conn.prepareStatement(BUSCAR_POR_ID)) {

            pstmt.setInt(1, id); // Asigna el ID al comodín (?)

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    // Mapear el resultado de la DB al objeto Producto
                    producto = new Producto(
                            rs.getInt("id_producto"),
                            rs.getString("nombre"),
                            rs.getDouble("precio_venta"),
                            rs.getDouble("costo"),
                            rs.getInt("stock")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar producto por ID: " + e.getMessage());
        }
        return producto;
    }

    private static final String ACTUALIZAR_STOCK =
            "UPDATE Productos SET stock = stock + ? WHERE id_producto = ?";

    /**
     * Modifica el stock de un producto.
     * Si 'cambio' es positivo, se añade inventario (compra).
     * Si 'cambio' es negativo, se resta inventario (venta).
     * @param id ID del producto.
     * @param cambio Cantidad a sumar o restar (Ej: -5 si vendes 5 unidades).
     * @return true si la actualización fue exitosa.
     */
    public boolean actualizarStock(int id, int cambio, Connection conn) throws SQLException {
        String sql = "UPDATE Productos SET stock = stock + ? WHERE id_producto = ?";

        // NOTA: Ya no usamos try-with-resources con ConexionDB.conectar()
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, cambio);
            pstmt.setInt(2, id);

            int filasAfectadas = pstmt.executeUpdate();

            // No cerrar la conexión aquí. Se cerrará en VentaDAO (finally block).
            return filasAfectadas > 0;

        } catch (SQLException e) {
            // Relanzar la excepción para que el VentaDAO la atrape y ejecute el rollback
            throw new SQLException("Error al actualizar stock: " + e.getMessage());
        }

    }

    private static final String BUSCAR_POR_NOMBRE = "SELECT * FROM Productos WHERE nombre LIKE ?";

    /**
     * Busca productos cuyo nombre contenga el texto proporcionado (búsqueda flexible).
     */
    public List<Producto> buscarPorNombre(String texto) {
        List<Producto> productos = new ArrayList<>();
        try (Connection conn = ConexionDB.conectar();
             PreparedStatement pstmt = conn.prepareStatement(BUSCAR_POR_NOMBRE)) {

            // Los símbolos % permiten buscar texto en cualquier parte (inicio, medio, final)
            pstmt.setString(1, "%" + texto + "%");

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    productos.add(new Producto(
                            rs.getInt("id_producto"),
                            rs.getString("nombre"),
                            rs.getDouble("precio_venta"),
                            rs.getDouble("costo"),
                            rs.getInt("stock")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar por nombre: " + e.getMessage());
        }
        return productos;
    }

    private static final String ELIMINAR = "DELETE FROM Productos WHERE id_producto = ?";

    /**
     * Elimina un producto de la base de datos por su ID.
     */
    public boolean eliminar(int id) {
        try (Connection conn = ConexionDB.conectar();
             PreparedStatement pstmt = conn.prepareStatement(ELIMINAR)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al eliminar producto: " + e.getMessage());
            return false;
        }
    }













}
