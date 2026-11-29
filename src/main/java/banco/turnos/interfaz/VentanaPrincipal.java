package banco.turnos.interfaz;

import banco.turnos.modelo.Tramite;
import banco.turnos.modelo.Turno;
import banco.turnos.modelo.Ventanilla;
import banco.turnos.servicio.GestorTurnos;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

/**
 * Ventana principal. Arriba están las pestañas de trabajo y abajo, siempre visible,
 * la vista administrativa que dibuja las colas.
 */
public class VentanaPrincipal extends JFrame {

    private final GestorTurnos gestor;
    private final PantallaSala sala;
    private final PanelColas panelColas;

    // pestaña Recepción
    private final JButton[] botonesTramite;
    private final JLabel lblTurnoEntregado = new JLabel("Pulse el trámite que pide el cliente.");

    // pestaña Ventanillas
    private final JLabel[] lblVentanillas = new JLabel[Ventanilla.CANTIDAD];

    public VentanaPrincipal(GestorTurnos gestor, PantallaSala sala, String titulo) {
        super(titulo);
        this.gestor = gestor;
        this.sala = sala;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        Tramite[] tramites = gestor.getTramites();
        botonesTramite = new JButton[tramites.length];

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Recepción", crearPanelRecepcion(tramites));
        pestanas.addTab("Ventanillas", crearPanelVentanillas());
        pestanas.addTab("Configuración del día", new PanelConfiguracion(gestor));
        pestanas.addTab("Reportes", new PanelReportes(gestor));

        panelColas = new PanelColas(gestor);
        JSplitPane division = new JSplitPane(JSplitPane.VERTICAL_SPLIT, pestanas, panelColas);
        division.setDividerLocation(330);
        add(division);

        // cada vez que el gestor cambia algo, se actualiza la pantalla
        gestor.setAlCambiar(this::actualizar);
        // cada 30 segundos se actualizan los minutos de espera
        new Timer(30000, e -> actualizar()).start();

        actualizar();
        setSize(1250, 860);
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------------ Recepción

    private JPanel crearPanelRecepcion(Tramite[] tramites) {
        JPanel botones = new JPanel(new GridLayout(2, 2, 10, 10));
        for (int i = 0; i < tramites.length; i++) {
            Tramite t = tramites[i];
            botonesTramite[i] = new JButton();
            botonesTramite[i].setBackground(PanelColas.colorDe(t));
            botonesTramite[i].setForeground(Color.WHITE);
            botonesTramite[i].addActionListener(e -> emitirTurno(t));
            botones.add(botonesTramite[i]);
        }
        lblTurnoEntregado.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(botones, BorderLayout.CENTER);
        panel.add(lblTurnoEntregado, BorderLayout.SOUTH);
        return panel;
    }

    private void emitirTurno(Tramite tramite) {
        try {
            int personasDelante = gestor.personasEnCola(tramite);
            Turno turno = gestor.emitirTurno(tramite);
            int espera = gestor.tiempoEstimadoEspera(tramite, personasDelante);
            lblTurnoEntregado.setText("Turno entregado: " + turno.getCodigo()
                    + "   ·   personas por delante: " + personasDelante
                    + "   ·   espera estimada: " + textoEspera(espera));
        } catch (RuntimeException e) {
            mostrarError(e);
        }
    }

    // ------------------------------------------------------------------ Ventanillas

    private JPanel crearPanelVentanillas() {
        JPanel panel = new JPanel(new GridLayout(Ventanilla.CANTIDAD, 1, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        for (int i = 0; i < Ventanilla.CANTIDAD; i++) {
            int numero = i + 1;
            lblVentanillas[i] = new JLabel();
            JButton llamar = new JButton("Llamar siguiente");
            JButton volver = new JButton("Volver a llamar");
            JButton noVino = new JButton("No se presentó");
            JButton fin = new JButton("Fin de atención");
            llamar.addActionListener(e -> ejecutar(() -> gestor.llamarSiguiente(numero)));
            volver.addActionListener(e -> ejecutar(() -> gestor.volverALlamar(numero)));
            noVino.addActionListener(e -> ejecutar(() -> gestor.marcarNoPresentado(numero)));
            fin.addActionListener(e -> ejecutar(() -> gestor.finalizarAtencion(numero)));

            JPanel fila = new JPanel(new BorderLayout());
            fila.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            acciones.add(llamar);
            acciones.add(volver);
            acciones.add(noVino);
            acciones.add(fin);
            fila.add(lblVentanillas[i], BorderLayout.CENTER);
            fila.add(acciones, BorderLayout.EAST);
            panel.add(fila);
        }
        return panel;
    }

    /** Ejecuta una acción y, si hay un error, lo muestra con un mensaje claro. */
    private void ejecutar(Runnable accion) {
        try {
            accion.run();
        } catch (RuntimeException e) {
            mostrarError(e);
        }
    }

    private void mostrarError(RuntimeException e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "No se pudo realizar la operación",
                JOptionPane.WARNING_MESSAGE);
    }

    // ------------------------------------------------------------------ Actualizar

    private void actualizar() {
        Tramite[] tramites = gestor.getTramites();
        for (int i = 0; i < tramites.length; i++) {
            Tramite t = tramites[i];
            int personas = gestor.personasEnCola(t);
            botonesTramite[i].setText("<html><center><font size=6><b>" + t.getPrefijo() + "</b></font><br>"
                    + t.getNombre() + "<br>" + personas + " en cola · espera aprox. "
                    + textoEspera(gestor.tiempoEstimadoEspera(t, personas)) + "</center></html>");
        }
        for (int i = 0; i < Ventanilla.CANTIDAD; i++) {
            Ventanilla v = gestor.getVentanilla(i + 1);
            Turno t = v.getTurnoActual();
            String cajero = v.getCajero() == null ? "sin cajero" : v.getCajero().getNombre();
            String estado = v.isAbierta() ? "Abierta" : "Cerrada";
            String atendiendo = (t == null) ? "libre" : "<b>" + t.getCodigo() + "</b> (llamadas: " + t.getLlamadas() + ")";
            lblVentanillas[i].setText("<html>&nbsp;<b>Ventanilla " + v.getNumero() + "</b> — " + estado + " — "
                    + cajero + " — " + v.nombresDeTramites() + "<br>&nbsp;Atendiendo: " + atendiendo + "</html>");
        }
        panelColas.repaint();
        sala.actualizar();
    }

    private static String textoEspera(int minutos) {
        return minutos < 0 ? "sin ventanilla abierta" : minutos + " min";
    }
}
