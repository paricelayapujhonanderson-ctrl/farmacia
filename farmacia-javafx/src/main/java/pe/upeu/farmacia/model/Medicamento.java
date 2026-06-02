package pe.upeu.farmacia.model;

// MODELO - Representa un medicamento de la farmacia
// PILAR POO: ENCAPSULAMIENTO
public class Medicamento {

    private Long id;
    private String nombre;
    private String categoria;
    private String marca;
    private double precioCompra;
    private double precioVenta;
    private int stock;
    private String fechaVencimiento;

    // constructor vacio
    public Medicamento() { }

    // constructor con Long id (para el Repository)
    public Medicamento(Long id, String nombre,
                       String categoria, String marca,
                       double precioCompra,
                       double precioVenta,
                       int stock,
                       String fechaVencimiento) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.marca = marca;
        this.precioCompra = precioCompra;
        this.precioVenta = precioVenta;
        this.stock = stock;
        this.fechaVencimiento = fechaVencimiento;
    }

    // getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getMarca() { return marca; }
    public void setMarca(String marca) {
        this.marca = marca;
    }

    public double getPrecioCompra() { return precioCompra; }
    public void setPrecioCompra(double precioCompra) {
        this.precioCompra = precioCompra;
    }

    public double getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(double precioVenta) {
        this.precioVenta = precioVenta;
    }

    public int getStock() { return stock; }
    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getFechaVencimiento() {
        return fechaVencimiento;
    }
    public void setFechaVencimiento(
            String fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    @Override
    public String toString() {
        return "Medicamento{id=" + id +
                ", nombre='" + nombre + "'" +
                ", stock=" + stock + "}";
    }
}