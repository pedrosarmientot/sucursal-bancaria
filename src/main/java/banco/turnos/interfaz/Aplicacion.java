package banco.turnos.interfaz;

import banco.turnos.servicio.GestorTurnos;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.time.LocalTime;

/** Punto de entrada de la aplicación. */
public class Aplicacion {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Aplicacion::iniciar);
    }

    private static void iniciar() {
        GestorTurnos gestor;
        String titulo = "Turnos de la sucursal bancaria";
        try {
            gestor = GestorTurnos.cargarDesdeBaseDeDatos();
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
            titulo += " (MODO DEMOSTRACIÓN)";
        }
        PantallaSala sala = new PantallaSala(gestor);
        VentanaPrincipal ventana = new VentanaPrincipal(gestor, sala, titulo);
        ventana.setVisible(true);
        sala.setVisible(true);
    }
}
