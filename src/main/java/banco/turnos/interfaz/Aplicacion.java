package banco.turnos.interfaz;

import banco.turnos.modelo.Usuario;
import banco.turnos.servicio.Autenticacion;
import banco.turnos.servicio.GestorTurnos;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.time.LocalTime;

public class Aplicacion {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Aplicacion::iniciar);
    }

    private static void iniciar() {
        GestorTurnos gestor;
        Autenticacion autenticacion;
        String titulo = "Turnos de la sucursal bancaria";
        try {
            gestor = GestorTurnos.cargarDesdeBaseDeDatos();
            autenticacion = Autenticacion.conBaseDeDatos();
        } catch (RuntimeException e) {
            int opcion = JOptionPane.showConfirmDialog(null,
                    "No se pudo conectar con la base de datos:\n" + e.getMessage()
                            + "\n\n¿Desea abrir el programa en modo demostración (los datos no se guardan)?",
                    "Error de conexión", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (opcion != JOptionPane.YES_OPTION) {
                System.exit(1);
                return;
            }
            gestor = GestorTurnos.crearEjemplo(LocalTime.now());
            autenticacion = Autenticacion.crearEjemplo();
            titulo += " (MODO DEMOSTRACIÓN)";
        }
        PantallaSala sala = new PantallaSala(gestor);
        sala.setVisible(true);
        abrirSesion(gestor, autenticacion, sala, titulo);
    }

    private static void abrirSesion(GestorTurnos gestor, Autenticacion autenticacion, PantallaSala sala,
                                    String titulo) {
        Usuario usuario = new VentanaInicioSesion(autenticacion, titulo).pedirUsuario();
        if (usuario == null) {
            System.exit(0);
            return;
        }
        VentanaPrincipal ventana = new VentanaPrincipal(gestor, sala, usuario, titulo, () -> {
            autenticacion.cerrarSesion();
            abrirSesion(gestor, autenticacion, sala, titulo);
        });
        ventana.setVisible(true);
    }
}
