package modelos;


public class DetalleVenta {

    private int id; // Corresponde a id_detalle en la DB
    private int idVenta; // Clave Foránea a la Venta
    private int idProducto; // Clave Foránea al Producto
    private int cantidad;
    private double precioUnitario; // Precio del producto al momento de la venta

    // --- Constructor Vacío ---
    public DetalleVenta() {}

    // --- Constructor para Inserción (sin ID ni idVenta, se añaden después) ---
    // Usado cuando el cajero añade productos al carrito.
    public DetalleVenta(int idProducto, int cantidad, double precioUnitario) {
        this.idProducto = idProducto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    // --- Constructor Completo (para recuperar de la DB) ---
    public DetalleVenta(int id, int idVenta, int idProducto, int cantidad, double precioUnitario) {
        this.id = id;
        this.idVenta = idVenta;
        this.idProducto = idProducto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    // --- Getters y Setters ---
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(int idVenta) {
        this.idVenta = idVenta;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(double precioUnitario) {
        this.precioUnitario = precioUnitario;
    }
}