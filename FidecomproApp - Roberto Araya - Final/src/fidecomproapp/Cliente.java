/**
 *
 * @author Roberto Araya
 */
package fidecomproapp;

/**
 * Representa a un cliente de la cadena Fidecompro.
 * Cumple con historia de usuario HU-01.
 */
public class Cliente {
    private String id;
    private String nombre;
    private String direccion;
    private String telefono;
    private String email;

    public Cliente(String id, String nombre, String direccion, String telefono, String email) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("El id del cliente es obligatorio.");
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre es obligatorio.");
        this.id = id.trim();
        this.nombre = nombre.trim();
        this.direccion = (direccion == null) ? "" : direccion.trim();
        this.telefono = (telefono == null) ? "" : telefono.trim();
        this.email = (email == null) ? "" : email.trim();
    }

    public String getId() { return id; }
    public void setId(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("El id del cliente es obligatorio.");
        this.id = id.trim();
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre es obligatorio.");
        this.nombre = nombre.trim();
    }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = (direccion == null) ? "" : direccion.trim(); }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = (telefono == null) ? "" : telefono.trim(); }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = (email == null) ? "" : email.trim(); }

    @Override
    public String toString() {
        return String.format("%s - %s", id, nombre);
    }
}

