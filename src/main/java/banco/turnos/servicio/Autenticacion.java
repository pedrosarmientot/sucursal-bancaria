package banco.turnos.servicio;

import banco.turnos.datos.UsuarioDAO;
import banco.turnos.modelo.Rol;
import banco.turnos.modelo.Usuario;

public class Autenticacion {
    private UsuarioDAO usuarioDAO;
    private Usuario[] usuariosEjemplo;
    private Usuario usuarioActual;

    public Autenticacion(UsuarioDAO usuarioDAO, Usuario[] usuariosEjemplo) {
        this.usuarioDAO = usuarioDAO;
        this.usuariosEjemplo = usuariosEjemplo;
    }

    public static Autenticacion conBaseDeDatos() {
        return new Autenticacion(new UsuarioDAO(), null);
    }

    public static Autenticacion crearEjemplo() {
        String hash = Usuario.calcularHash("1234");
        Usuario[] usuarios = {
                new Usuario("recepcion", "Elena Ruiz", Rol.RECEPCIONISTA, hash),
                new Usuario("cajero", "María Gómez", Rol.CAJERO, hash),
                new Usuario("gerente", "Jorge Castro", Rol.GERENTE, hash)};
        return new Autenticacion(null, usuarios);
    }

    public Usuario iniciarSesion(String nombreUsuario, String contrasena) {
        if (nombreUsuario == null || nombreUsuario.isBlank() || contrasena == null || contrasena.isEmpty()) {
            throw new IllegalArgumentException("Escriba el usuario y la contraseña.");
        }
        Usuario usuario = buscar(nombreUsuario.trim());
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

    private Usuario buscar(String nombreUsuario) {
        if (usuarioDAO != null) {
            return usuarioDAO.buscar(nombreUsuario);
        }
        for (Usuario u : usuariosEjemplo) {
            if (u.getNombreUsuario().equals(nombreUsuario)) {
                return u;
            }
        }
        return null;
    }
}
