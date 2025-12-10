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
 */
public class Sistema {
    private List<Cliente> clientes;
    private List<Producto> productos;
    private List<Usuario> usuarios;
    private List<Factura> facturas;
    private int stockCritico = 5; // umbral por defecto

    public Sistema() {
        this.clientes = new ArrayList<>();
        this.productos = new ArrayList<>();
        this.usuarios = new ArrayList<>();
        this.facturas = new ArrayList<>();
        // Usuario admin por defecto
        usuarios.add(new Usuario("admin", "admin123", Usuario.Rol.ADMIN));
    }

    // ===== Getters de listas =====
    public List<Cliente> getClientes() { return clientes; }
    public List<Producto> getProductos() { return productos; }
    public List<Usuario> getUsuarios() { return usuarios; }
    public List<Factura> getFacturas() { return facturas; }

    // ===== Usuarios =====
    public void agregarUsuario(Usuario usuario) {
        if (usuario == null) throw new IllegalArgumentException("Usuario nulo.");
        boolean existe = usuarios.stream().anyMatch(u -> u.getUsername().equalsIgnoreCase(usuario.getUsername()));
        if (existe) throw new IllegalArgumentException("Ya existe un usuario con ese username.");
        usuarios.add(usuario);
    }

    public void actualizarUsuario(String username, String nuevoPassword, Usuario.Rol nuevoRol) {
        Usuario u = buscarUsuarioPorUsername(username);
        if (u == null) throw new IllegalArgumentException("Usuario no encontrado.");
        if (nuevoPassword != null && !nuevoPassword.isBlank()) u.setPassword(nuevoPassword);
        if (nuevoRol != null) u.setRol(nuevoRol);
    }

    public Usuario buscarUsuarioPorUsername(String username) {
        return usuarios.stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst().orElse(null);
    }

    // ===== Clientes =====
    public void registrarCliente(Cliente cliente) {
        if (cliente == null) throw new IllegalArgumentException("Cliente nulo.");
        boolean existe = clientes.stream().anyMatch(c -> c.getId().equalsIgnoreCase(cliente.getId()));
        if (existe) throw new IllegalArgumentException("Ya existe un cliente con esa identificación.");
        clientes.add(cliente);
    }

    /** Actualiza datos (excepto ID) del cliente identificado por su id. */
    public void actualizarCliente(Cliente actualizado) {
        if (actualizado == null) throw new IllegalArgumentException("Cliente nulo.");
        Cliente c = buscarClientePorId(actualizado.getId());
        if (c == null) throw new IllegalArgumentException("Cliente no encontrado.");
        c.setNombre(actualizado.getNombre());
        c.setDireccion(actualizado.getDireccion());
        c.setTelefono(actualizado.getTelefono());
        c.setEmail(actualizado.getEmail());
    }

    public Cliente buscarClientePorId(String id) {
        return clientes.stream()
                .filter(c -> c.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    // ===== Productos =====
    public void registrarProducto(Producto producto) {
        if (producto == null) throw new IllegalArgumentException("Producto nulo.");
        boolean existe = productos.stream().anyMatch(p -> p.getCodigo().equalsIgnoreCase(producto.getCodigo()));
        if (existe) throw new IllegalArgumentException("Ya existe un producto con ese código.");
        productos.add(producto);
    }

    /** Actualiza nombre, descripción, precio y stock del producto por código. */
    public void actualizarProducto(Producto actualizado) {
        if (actualizado == null) throw new IllegalArgumentException("Producto nulo.");
        Producto p = buscarProductoPorCodigo(actualizado.getCodigo());
        if (p == null) throw new IllegalArgumentException("Producto no encontrado.");
        p.setNombre(actualizado.getNombre());
        p.setDescripcion(actualizado.getDescripcion());
        p.setPrecio(actualizado.getPrecio());
        p.setStock(actualizado.getStock());
    }

    /** Ajuste directo del stock (set) por código. */
    public void actualizarStock(String codigo, int nuevoStock) {
        Producto p = buscarProductoPorCodigo(codigo);
        if (p == null) throw new IllegalArgumentException("Producto no encontrado.");
        p.setStock(nuevoStock);
    }

    public Producto buscarProductoPorCodigo(String codigo) {
        return productos.stream()
                .filter(p -> p.getCodigo().equalsIgnoreCase(codigo))
                .findFirst()
                .orElse(null);
    }

    // ===== Login =====
    public Usuario login(String username, String password) {
        Optional<Usuario> u = usuarios.stream()
                .filter(us -> us.getUsername().equalsIgnoreCase(username))
                .findFirst();
        if (u.isPresent() && u.get().validarPassword(password)) {
            return u.get();
        }
        throw new SecurityException("Credenciales inválidas.");
    }

    // ===== Facturas =====
    public Factura crearFactura(String numero, Cliente cliente) {
        Factura f = new Factura(numero, cliente);
        facturas.add(f);
        return f;
    }

    // ===== Inventario (consulta) =====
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
