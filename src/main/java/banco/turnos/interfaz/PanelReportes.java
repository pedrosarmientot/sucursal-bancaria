package banco.turnos.interfaz;

import banco.turnos.servicio.GestorTurnos;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class PanelReportes extends JPanel {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final String[] COLUMNAS = {"Trámite", "Atendidos", "No se presentaron",
            "Espera promedio (min)", "Atención promedio (min)"};

    private final GestorTurnos gestor;
    private final JTextField txtDesde = new JTextField(LocalDate.now().minusDays(7).format(FORMATO), 10);
    private final JTextField txtHasta = new JTextField(LocalDate.now().format(FORMATO), 10);
    private final JTable tabla = new JTable(new Object[0][0], COLUMNAS);

    public PanelReportes(GestorTurnos gestor) {
        super(new BorderLayout());
        this.gestor = gestor;

        JPanel filtros = new JPanel();
        filtros.add(new JLabel("Desde (dd/mm/aaaa):"));
        filtros.add(txtDesde);
        filtros.add(new JLabel("Hasta:"));
        filtros.add(txtHasta);
        JButton consultar = new JButton("Consultar");
        consultar.addActionListener(e -> consultar());
        filtros.add(consultar);

        add(filtros, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
    }

    private void consultar() {
        try {
            LocalDate desde = LocalDate.parse(txtDesde.getText().trim(), FORMATO);
            LocalDate hasta = LocalDate.parse(txtHasta.getText().trim(), FORMATO);
            Object[][] filas = gestor.reporteTiemposPromedio(desde, hasta);
            tabla.setModel(new javax.swing.table.DefaultTableModel(filas, COLUMNAS));
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Escriba las fechas con el formato dd/mm/aaaa, por ejemplo 26/11/2026.",
                    "Fecha no válida", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "No se pudo consultar", JOptionPane.WARNING_MESSAGE);
        }
    }
}
