/**
 *
 * @author Roberto Araya
 */
package fidecomproapp;

/**
 * Ítem (línea) de una factura.
 * Cumple una parte de la historia de usuario HU-04.
 */
public class ItemFactura {
    private Producto producto;
    private int cantidad;
    private double subtotal;

    public ItemFactura(Producto producto, int cantidad) {
        if (producto == null) throw new IllegalArgumentException("El producto es obligatorio.");
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        this.producto = producto;
        this.cantidad = cantidad;
        this.subtotal = producto.getPrecio() * cantidad;
    }

    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) {
        if (producto == null) throw new IllegalArgumentException("El producto es obligatorio.");
        this.producto = producto;
        recomputarSubtotal();
    }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        this.cantidad = cantidad;
        recomputarSubtotal();
    }

    public double getSubtotal() { return subtotal; }

    private void recomputarSubtotal() {
        this.subtotal = (producto == null) ? 0.0 : producto.getPrecio() * cantidad;
    }

    @Override
    public String toString() {
        return String.format("%s x%d  ₡%.2f", producto.getNombre(), cantidad, subtotal);
    }
}

