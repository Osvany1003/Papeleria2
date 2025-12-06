package modelos;


import java.time.LocalDateTime;

public class Venta {

    private int id; // Corresponde a id_venta en la DB
    private LocalDateTime fecha; // Usaremos LocalDateTime para precisión
    private double total;

    // --- Constructor Vacío ---
    public Venta() {}

    // --- Constructor para Inserción (sin ID) ---
    public Venta(LocalDateTime fecha, double total) {
        this.fecha = fecha;
        this.total = total;
    }

    // --- Constructor Completo (para recuperar de la DB) ---
    public Venta(int id, LocalDateTime fecha, double total) {
        this.id = id;
        this.fecha = fecha;
        this.total = total;
    }

    // --- Getters y Setters ---
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }
}