package banco.turnos.interfaz;

import banco.turnos.modelo.Turno;
import banco.turnos.servicio.GestorTurnos;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Toolkit;

/** Pantalla de sala: muestra el último turno llamado y la ventanilla a la que debe ir el cliente. */
public class PantallaSala extends JFrame {

    private final GestorTurnos gestor;
    private final JLabel lblTurno = new JLabel("—", SwingConstants.CENTER);
    private final JLabel lblVentanilla = new JLabel("Esperando el primer llamado", SwingConstants.CENTER);
    private Turno mostrado;
    private int llamadasMostradas;

    public PantallaSala(GestorTurnos gestor) {
        super("Pantalla de sala");
        this.gestor = gestor;
        setLayout(new GridLayout(2, 1));
        getContentPane().setBackground(new Color(11, 31, 58));
        lblTurno.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 110));
        lblTurno.setForeground(Color.WHITE);
        lblVentanilla.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 36));
        lblVentanilla.setForeground(Color.YELLOW);
        add(lblTurno);
        add(lblVentanilla);
        setSize(750, 400);
        setDefaultCloseOperation(HIDE_ON_CLOSE);
    }

    /** Se llama después de cada operación: si hay un llamado nuevo, lo muestra. */
    public void actualizar() {
        Turno t = gestor.getUltimoLlamado();
        if (t == null) {
            return;
        }
        boolean esNuevo = t != mostrado || t.getLlamadas() != llamadasMostradas;
        if (esNuevo) {
            lblTurno.setText(t.getCodigo());
            String texto = "Diríjase a la VENTANILLA " + t.getVentanilla();
            if (t.getLlamadas() == 2) {
                texto += " (segundo llamado)";
            }
            lblVentanilla.setText(texto);
            Toolkit.getDefaultToolkit().beep();
            mostrado = t;
            llamadasMostradas = t.getLlamadas();
        }
    }
}
