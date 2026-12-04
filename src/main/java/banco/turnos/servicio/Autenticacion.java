package banco.turnos.servicio;

import banco.turnos.datos.UsuarioDAO;
import banco.turnos.modelo.Usuario;

public class Autenticacion {
    private UsuarioDAO usuarioDAO;
    private Usuario usuarioActual;

    public Autenticacion(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    public Usuario iniciarSesion(String nombreUsuario, String contrasena) {
        if (nombreUsuario == null || nombreUsuario.isBlank() || contrasena == null || contrasena.isEmpty()) {
            throw new IllegalArgumentException("Escriba el usuario y la contraseña.");
        }
        Usuario usuario = usuarioDAO.buscar(nombreUsuario.trim());
        if (usuario == null || !usuario.contrasenaCorrecta(contrasena)) {
            throw new IllegalArgumentException("Usuario o contraseña incorrectos.");
        }
        usuarioActual = usuario;
        return usuario;
    }

    public void cerrarSesion() {
        usuarioActual = null;
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }
}
