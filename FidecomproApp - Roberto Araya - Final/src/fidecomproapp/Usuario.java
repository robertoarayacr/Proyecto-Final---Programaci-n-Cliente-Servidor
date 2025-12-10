/**
 *
 * @author Roberto Araya
 */
package fidecomproapp;

/**
 * Usuario del sistema (ADMIN o VENDEDOR).
 * Cumple con la historia de usuario HU-03.
 */
public class Usuario {
    public enum Rol { ADMIN, VENDEDOR }

    private String username;
    private String password; // Nota: para producción, usar hashing
    private Rol rol;

    public Usuario(String username, String password, Rol rol) {
        if (username == null || username.isBlank()) throw new IllegalArgumentException("El usuario es obligatorio.");
        if (password == null || password.isBlank()) throw new IllegalArgumentException("La contraseña es obligatoria.");
        this.username = username.trim();
        this.password = password;
        this.rol = (rol == null) ? Rol.VENDEDOR : rol;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) {
        if (username == null || username.isBlank()) throw new IllegalArgumentException("El usuario es obligatorio.");
        this.username = username.trim();
    }

    public String getPassword() { return password; }
    public void setPassword(String password) {
        if (password == null || password.isBlank()) throw new IllegalArgumentException("La contraseña es obligatoria.");
        this.password = password;
    }

    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = (rol == null) ? Rol.VENDEDOR : rol; }

    public boolean validarPassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    @Override
    public String toString() {
        return username + " [" + rol + "]";
    }
}