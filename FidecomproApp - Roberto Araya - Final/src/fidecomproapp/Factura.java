/**
 *
 * @author Roberto Araya
 */
package fidecomproapp;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Factura emitida a un cliente.
 * Ahora incluye el usuario que la generó.
 */
public class Factura {
    private String numeroFactura;
    private Cliente cliente;
    private LocalDateTime fecha;
    private List<ItemFactura> items;
    private double total;
    private Usuario usuarioCreador; // << NUEVO

    /** Constructor legado (sin usuario) para compatibilidad. */
    public Factura(String numeroFactura, Cliente cliente) {
        this(numeroFactura, cliente, null);
    }

    /** Nuevo constructor con usuario creador. */
    public Factura(String numeroFactura, Cliente cliente, Usuario usuarioCreador) {
        if (numeroFactura == null || numeroFactura.isBlank()) throw new IllegalArgumentException("El número de factura es obligatorio.");
        if (cliente == null) throw new IllegalArgumentException("El cliente es obligatorio.");
        this.numeroFactura = numeroFactura.trim();
        this.cliente = cliente;
        this.fecha = LocalDateTime.now();
        this.items = new ArrayList<>();
        this.total = 0.0;
        this.usuarioCreador = usuarioCreador;
    }

    public String getNumeroFactura() { return numeroFactura; }
    public Cliente getCliente() { return cliente; }
    public LocalDateTime getFecha() { return fecha; }
    public List<ItemFactura> getItems() { return items; }
    public double getTotal() { return total; }

    /** Devuelve el usuario que creó la factura (puede ser null si fue creada con el constructor legado). */
    public Usuario getUsuarioCreador() { return usuarioCreador; }

    public void agregarItem(ItemFactura item) {
        if (item == null) throw new IllegalArgumentException("El ítem de factura es obligatorio.");
        item.getProducto().restarStock(item.getCantidad()); // valida y descuenta
        items.add(item);
        total += item.getSubtotal();
    }

    public String generarTextoFactura() {
        StringBuilder sb = new StringBuilder();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        sb.append("Fidecompro - Facturación\n");
        sb.append("Factura No: ").append(numeroFactura).append("\n");
        sb.append("Fecha: ").append(fecha.format(fmt)).append("\n");
        if (usuarioCreador != null) {
            sb.append("Usuario: ").append(usuarioCreador.getUsername())
              .append(" [").append(usuarioCreador.getRol()).append("]\n");
        }
        sb.append("\n");

        sb.append("Cliente:\n");
        sb.append("  ID: ").append(cliente.getId()).append("\n");
        sb.append("  Nombre: ").append(cliente.getNombre()).append("\n");
        sb.append("  Dirección: ").append(cliente.getDireccion()).append("\n");
        sb.append("  Teléfono: ").append(cliente.getTelefono()).append("\n");
        sb.append("  Email: ").append(cliente.getEmail()).append("\n\n");

        sb.append("Detalle:\n");
        sb.append(String.format("%-12s %-24s %8s %10s %12s\n", "Código", "Producto", "Cant.", "Precio", "Subtotal"));
        sb.append("----------------------------------------------------------------------\n");
        for (ItemFactura it : items) {
            Producto p = it.getProducto();
            sb.append(String.format("%-12s %-24s %8d %10.2f %12.2f\n",
                    p.getCodigo(), p.getNombre(), it.getCantidad(), p.getPrecio(), it.getSubtotal()));
        }
        sb.append("----------------------------------------------------------------------\n");
        sb.append(String.format("%-48s %12.2f\n", "TOTAL (CRC):", total));
        return sb.toString();
    }

    public File guardarComoArchivo() throws IOException {
        File carpeta = new File("Facturas");
        if (!carpeta.exists()) carpeta.mkdirs();
        String nombre = String.format("factura_%s_%d.txt", numeroFactura, System.currentTimeMillis());
        File archivo = new File(carpeta, nombre);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivo, false))) {
            bw.write(generarTextoFactura());
        }
        return archivo;
    }
}
