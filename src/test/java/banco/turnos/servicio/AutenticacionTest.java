package banco.turnos.servicio;

import banco.turnos.datos.UsuarioDAO;
import banco.turnos.modelo.Rol;
import banco.turnos.modelo.Usuario;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AutenticacionTest {
    private final Autenticacion autenticacion = new Autenticacion(new UsuarioDAO() {
        @Override
        public Usuario buscar(String nombreUsuario) {
            String hash = Usuario.calcularHash("1234");
            switch (nombreUsuario) {
                case "recepcion": return new Usuario("recepcion", "Elena Ruiz", Rol.RECEPCIONISTA, hash);
                case "cajero": return new Usuario("cajero", "María Gómez", Rol.CAJERO, hash);
                case "gerente": return new Usuario("gerente", "Jorge Castro", Rol.GERENTE, hash);
                default: return null;
            }
        }
    });

    @Test
    void cp14_datosCorrectos_iniciaSesionConSuRol() {
        Usuario usuario = autenticacion.iniciarSesion("cajero", "1234");
        assertEquals(Rol.CAJERO, usuario.getRol());
        assertEquals(usuario, autenticacion.getUsuarioActual());
    }

    @Test
    void cp15_contrasenaIncorrecta_noIniciaSesion() {
        Exception e = assertThrows(IllegalArgumentException.class,
                () -> autenticacion.iniciarSesion("gerente", "0000"));
        assertEquals("Usuario o contraseña incorrectos.", e.getMessage());
        assertNull(autenticacion.getUsuarioActual());
    }

    @Test
    void cp16_usuarioInexistente_noIniciaSesion() {
        Exception e = assertThrows(IllegalArgumentException.class,
                () -> autenticacion.iniciarSesion("pedro", "1234"));
        assertEquals("Usuario o contraseña incorrectos.", e.getMessage());
    }

    @Test
    void cp17_camposVacios_noIniciaSesion() {
        Exception e = assertThrows(IllegalArgumentException.class,
                () -> autenticacion.iniciarSesion(" ", ""));
        assertEquals("Escriba el usuario y la contraseña.", e.getMessage());
    }

    @Test
    void cp18_cerrarSesion_quedaSinUsuario() {
        autenticacion.iniciarSesion("recepcion", "1234");
        autenticacion.cerrarSesion();
        assertNull(autenticacion.getUsuarioActual());
    }

    @Test
    void cp19_contrasenaGuardadaComoHash() {
        String hash = Usuario.calcularHash("1234");
        assertEquals("03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4", hash);
        assertNotEquals("1234", hash);
    }
}
