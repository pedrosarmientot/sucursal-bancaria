package banco.turnos.modelo;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class Usuario {
    private String nombreUsuario;
    private String nombre;
    private Rol rol;
    private String hashContrasena;

    public Usuario(String nombreUsuario, String nombre, Rol rol, String hashContrasena) {
        this.nombreUsuario = nombreUsuario;
        this.nombre = nombre;
        this.rol = rol;
        this.hashContrasena = hashContrasena;
    }

    public boolean contrasenaCorrecta(String contrasena) {
        return hashContrasena.equals(calcularHash(contrasena));
    }

    public static String calcularHash(String contrasena) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            byte[] resumen = sha256.digest(contrasena.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(resumen);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no está disponible.", e);
        }
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public Rol getRol() {
        return rol;
    }

    @Override
    public String toString() {
        return nombre + " (" + rol + ")";
    }
}
