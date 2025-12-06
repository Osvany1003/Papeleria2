package modelos;

// Usamos java.sql.Date si necesitas fechas, pero para el producto no es necesario.
public class Producto {

    // Corresponden a las columnas de la tabla Productos
    private int id;
    private String nombre;
    private double precioVenta;
    private double costo;
    private int stock;

    // 1. Constructor vacío (siempre útil)
    public Producto() {}

    // 2. Constructor completo (opcional, pero útil)
    public Producto(int id, String nombre, double precioVenta, double costo, int stock) {
        this.id = id;
        this.nombre = nombre;
        this.precioVenta = precioVenta;
        this.costo = costo;
        this.stock = stock;
    }

    // 3. Getters y Setters (Necesarios para acceder y modificar los atributos)
    // Genera automáticamente en IntelliJ (Alt+Insert o Clic derecho -> Generate)

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public double getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(double precioVenta) { this.precioVenta = precioVenta; }

    public double getCosto() { return costo; }
    public void setCosto(double costo) { this.costo = costo; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
}