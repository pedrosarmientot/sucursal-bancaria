package banco.turnos.interfaz;

import banco.turnos.estructuras.ColaEnlazada;
import banco.turnos.modelo.Cajero;
import banco.turnos.modelo.Tramite;
import banco.turnos.modelo.Ventanilla;
import banco.turnos.servicio.GestorTurnos;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.GridLayout;

public class PanelConfiguracion extends JPanel {
    private final GestorTurnos gestor;
    private final Tramite[] tramites;
    private final JComboBox<Object>[] combosCajero;
    private final JCheckBox[][] casillasTramite;
    private final JCheckBox[] casillasAbierta;

    @SuppressWarnings("unchecked")
    public PanelConfiguracion(GestorTurnos gestor) {
        this.gestor = gestor;
        this.tramites = gestor.getTramites();
        int columnas = 3 + tramites.length + 1;
        setLayout(new GridLayout(Ventanilla.CANTIDAD + 1, columnas, 6, 6));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(new JLabel("Ventanilla"));
        add(new JLabel("Cajero"));
        for (Tramite t : tramites) {
            add(new JLabel(t.getNombre()));
        }
        add(new JLabel("Abierta"));
        add(new JLabel(""));

        combosCajero = new JComboBox[Ventanilla.CANTIDAD];
        casillasTramite = new JCheckBox[Ventanilla.CANTIDAD][tramites.length];
        casillasAbierta = new JCheckBox[Ventanilla.CANTIDAD];

        for (int i = 0; i < Ventanilla.CANTIDAD; i++) {
            int numero = i + 1;
            add(new JLabel("Ventanilla " + numero));

            combosCajero[i] = new JComboBox<>();
            combosCajero[i].addItem("(sin cajero)");
            for (Cajero c : gestor.getCajeros()) {
                combosCajero[i].addItem(c);
            }
            add(combosCajero[i]);

            for (int j = 0; j < tramites.length; j++) {
                casillasTramite[i][j] = new JCheckBox();
                add(casillasTramite[i][j]);
            }
            casillasAbierta[i] = new JCheckBox();
            add(casillasAbierta[i]);

            JButton guardar = new JButton("Guardar");
            guardar.addActionListener(e -> guardar(numero));
            add(guardar);

            mostrarVentanilla(numero);
        }
    }

    private void mostrarVentanilla(int numero) {
        int i = numero - 1;
        Ventanilla v = gestor.getVentanilla(numero);
        combosCajero[i].setSelectedIndex(0);
        for (Cajero c : gestor.getCajeros()) {
            if (v.getCajero() != null && v.getCajero().getCodigo().equals(c.getCodigo())) {
                combosCajero[i].setSelectedItem(c);
            }
        }
        for (int j = 0; j < tramites.length; j++) {
            casillasTramite[i][j].setSelected(v.atiende(tramites[j]));
        }
        casillasAbierta[i].setSelected(v.isAbierta());
    }

    private void guardar(int numero) {
        int i = numero - 1;
        Object elegido = combosCajero[i].getSelectedItem();
        Cajero cajero = (elegido instanceof Cajero) ? (Cajero) elegido : null;

        ColaEnlazada<Tramite> elegidos = new ColaEnlazada<>();
        for (int j = 0; j < tramites.length; j++) {
            if (casillasTramite[i][j].isSelected()) {
                elegidos.encolar(tramites[j]);
            }
        }
        try {
            gestor.configurarVentanilla(numero, cajero, elegidos.aArreglo(new Tramite[elegidos.tamano()]),
                    casillasAbierta[i].isSelected());
            JOptionPane.showMessageDialog(this, "Se guardó la configuración de la ventanilla " + numero + ".");
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "No se pudo guardar", JOptionPane.WARNING_MESSAGE);
            mostrarVentanilla(numero);
        }
    }
}
