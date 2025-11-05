/**
 *
 * @author Roberto Araya
 */

package fidecomproapp;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Fachada de negocio: gestiona clientes, productos, usuarios y facturas.
 * Cumple con las siguientes historia de usuarios HU-01, HU-02, HU-03, HU-04, HU-06.
 */
public class Sistema {
    private List<Cliente> clientes;
    private List<Producto> productos;
    private List<Usuario> usuarios;
    private List<Factura> facturas;
    private int stockCritico = 5; // limite por defecto

    public Sistema() {
        this.clientes = new ArrayList<>();
        this.productos = new ArrayList<>();
        this.usuarios = new ArrayList<>();
        this.facturas = new ArrayList<>();
        // Usuario admin por defecto (HU-03)
        usuarios.add(new Usuario("admin", "admin123", Usuario.Rol.ADMIN));
    }

    public List<Cliente> getClientes() { return clientes; }
    public List<Producto> getProductos() { return productos; }
    public List<Usuario> getUsuarios() { return usuarios; }
    public List<Factura> getFacturas() { return facturas; }

    public void registrarCliente(Cliente cliente) {
        if (cliente == null) throw new IllegalArgumentException("Cliente nulo.");
        boolean existe = clientes.stream().anyMatch(c -> c.getId().equalsIgnoreCase(cliente.getId()));
        if (existe) throw new IllegalArgumentException("Ya existe un cliente con esa identificación.");
        clientes.add(cliente);
    }

    public void registrarProducto(Producto producto) {
        if (producto == null) throw new IllegalArgumentException("Producto nulo.");
        boolean existe = productos.stream().anyMatch(p -> p.getCodigo().equalsIgnoreCase(producto.getCodigo()));
        if (existe) throw new IllegalArgumentException("Ya existe un producto con ese código.");
        productos.add(producto);
    }

    public Usuario login(String username, String password) {
        Optional<Usuario> u = usuarios.stream()
                .filter(us -> us.getUsername().equalsIgnoreCase(username))
                .findFirst();
        if (u.isPresent() && u.get().validarPassword(password)) {
            return u.get();
        }
        throw new SecurityException("Credenciales inválidas.");
    }

    public Cliente buscarClientePorId(String id) {
        return clientes.stream()
                .filter(c -> c.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    public Producto buscarProductoPorCodigo(String codigo) {
        return productos.stream()
                .filter(p -> p.getCodigo().equalsIgnoreCase(codigo))
                .findFirst()
                .orElse(null);
    }

    public Factura crearFactura(String numero, Cliente cliente) {
        Factura f = new Factura(numero, cliente);
        facturas.add(f);
        return f;
    }

    /** Listado textual del inventario; marca "CRÍTICO" si stock <= umbral. */
    public String getInventario() {
        String header = String.format("%-12s %-24s %8s %12s %s\n", "Código", "Producto", "Stock", "Precio", "Estado");
        String body = productos.stream()
                .map(p -> {
                    String estado = (p.getStock() <= stockCritico) ? "CRÍTICO" : "OK";
                    return String.format("%-12s %-24s %8d %12.2f %s", p.getCodigo(), p.getNombre(), p.getStock(), p.getPrecio(), estado);
                })
                .collect(Collectors.joining("\n"));
        return header + body;
    }

    public int getStockCritico() { return stockCritico; }
    public void setStockCritico(int stockCritico) {
        if (stockCritico < 0) throw new IllegalArgumentException("El umbral no puede ser negativo.");
        this.stockCritico = stockCritico;
    }
}
