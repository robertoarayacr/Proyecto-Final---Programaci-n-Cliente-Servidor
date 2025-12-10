/**
 *
 * @author Roberto Araya
 */
package fidecomproapp;

/**
 * Producto en inventario.
 * Cumple con la historia de usuario HU-02.
 */
public class Producto {
    private String codigo;
    private String nombre;
    private String descripcion;
    private double precio;
    private int stock;

    public Producto(String codigo, String nombre, String descripcion, double precio, int stock) {
        if (codigo == null || codigo.isBlank()) throw new IllegalArgumentException("El código del producto es obligatorio.");
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        if (precio <= 0) throw new IllegalArgumentException("El precio debe ser mayor que cero.");
        if (stock < 0) throw new IllegalArgumentException("El stock no puede ser negativo.");
        this.codigo = codigo.trim();
        this.nombre = nombre.trim();
        this.descripcion = (descripcion == null) ? "" : descripcion.trim();
        this.precio = precio;
        this.stock = stock;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) throw new IllegalArgumentException("El código es obligatorio.");
        this.codigo = codigo.trim();
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre es obligatorio.");
        this.nombre = nombre.trim();
    }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = (descripcion == null) ? "" : descripcion.trim(); }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) {
        if (precio <= 0) throw new IllegalArgumentException("El precio debe ser mayor que cero.");
        this.precio = precio;
    }

    public int getStock() { return stock; }
    public void setStock(int stock) {
        if (stock < 0) throw new IllegalArgumentException("El stock no puede ser negativo.");
        this.stock = stock;
    }

    public void restarStock(int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad a restar debe ser positiva.");
        if (cantidad > stock) throw new IllegalStateException("Stock insuficiente para el producto " + codigo);
        stock -= cantidad;
    }

    public void aumentarStock(int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad a aumentar debe ser positiva.");
        stock += cantidad;
    }

    @Override
    public String toString() {
        return String.format("%s - %s (₡%.2f) Stock:%d", codigo, nombre, precio, stock);
    }
}