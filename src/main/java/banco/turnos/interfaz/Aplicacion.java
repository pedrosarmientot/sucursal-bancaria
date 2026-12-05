package banco.turnos.interfaz;

import banco.turnos.datos.UsuarioDAO;
import banco.turnos.modelo.Usuario;
import banco.turnos.servicio.Autenticacion;
import banco.turnos.servicio.GestorTurnos;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Aplicacion {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> iniciar());
    }

    private static void iniciar() {
        GestorTurnos gestor;
        try {
            gestor = GestorTurnos.cargarDesdeBaseDeDatos();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(null, "No se pudo conectar con la base de datos:\n" + e.getMessage(),
                    "Error de conexión", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Autenticacion autenticacion = new Autenticacion(new UsuarioDAO());
        PantallaSala sala = new PantallaSala(gestor);
        sala.actualizar();
        sala.setVisible(true);
        abrirSesion(gestor, autenticacion, sala);
    }

    public static void abrirSesion(GestorTurnos gestor, Autenticacion autenticacion, PantallaSala sala) {
        Usuario usuario = new VentanaInicioSesion(autenticacion).pedirUsuario();
        if (usuario == null) {
            System.exit(0);
        }
        new VentanaPrincipal(gestor, sala, autenticacion, usuario).setVisible(true);
    }
}
