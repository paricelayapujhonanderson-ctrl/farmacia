package pe.upeu.farmacia.model;

import java.time.LocalDate;

public class Compra {

    private Long id;
    private Long proveedorId;
    private LocalDate fecha;
    private double total;

    public Compra() { }

    public Compra(Long id, Long proveedorId,
                  LocalDate fecha, double total) {
        this.id = id;
        this.proveedorId = proveedorId;
        this.fecha = fecha;
        this.total = total;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProveedorId() { return proveedorId; }
    public void setProveedorId(Long proveedorId) {
        this.proveedorId = proveedorId;
    }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public double getTotal() { return total; }
    public void setTotal(double total) {
        this.total = total;
    }
}