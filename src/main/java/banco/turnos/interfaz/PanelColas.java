package banco.turnos.interfaz;

import banco.turnos.modelo.Tramite;
import banco.turnos.modelo.Turno;
import banco.turnos.modelo.Ventanilla;
import banco.turnos.servicio.GestorTurnos;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.time.LocalTime;

/**
 * Vista administrativa: dibuja cada cola de izquierda (frente) a derecha (final),
 * con flechas entre los nodos. A la derecha están las ventanillas y, junto a cada
 * una, el nodo del turno que está atendiendo.
 */
public class PanelColas extends JPanel {

    private static final int ANCHO_NODO = 70;
    private static final int ALTO_NODO = 40;
    private static final int ESPACIO = 25;
    private static final int ALTO_FILA = 95;
    private static final int X_COLAS = 200;
    private static final int MAX_NODOS_VISIBLES = 7;

    private final GestorTurnos gestor;

    public PanelColas(GestorTurnos gestor) {
        this.gestor = gestor;
        setBackground(Color.WHITE);
    }

    /** Color de cada trámite según su prefijo. */
    public static Color colorDe(Tramite t) {
        switch (t.getPrefijo()) {
            case 'D': return new Color(30, 111, 217);
            case 'P': return new Color(46, 158, 79);
            case 'T': return new Color(224, 123, 0);
            default:  return new Color(142, 68, 173);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        LocalTime ahora = LocalTime.now();
        Tramite[] tramites = gestor.getTramites();

        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        g.setColor(Color.DARK_GRAY);
        g.drawString("COLAS (frente a la izquierda)", 10, 20);
        int xVentanillas = getWidth() - 190;
        g.drawString("VENTANILLAS", xVentanillas - 80, 20);

        // una fila por cada cola
        for (int fila = 0; fila < tramites.length; fila++) {
            Tramite t = tramites[fila];
            int y = 35 + fila * ALTO_FILA;
            Turno[] turnos = gestor.turnosEnCola(t);

            g.setColor(colorDe(t));
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            g.drawString(t.getPrefijo() + " - " + t.getNombre(), 10, y + 30);
            g.setColor(Color.GRAY);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            g.drawString("tamaño: " + turnos.length, 10, y + 48);

            if (turnos.length == 0) {
                g.drawString("cola vacía (frente = final = null)", X_COLAS, y + 40);
                continue;
            }
            int visibles = Math.min(turnos.length, MAX_NODOS_VISIBLES);
            for (int i = 0; i < visibles; i++) {
                int x = X_COLAS + i * (ANCHO_NODO + ESPACIO);
                dibujarNodo(g, turnos[i], x, y + 18, turnos[i].minutosEsperando(ahora) + " min");
                if (i < visibles - 1) {
                    flecha(g, x + ANCHO_NODO, y + 18 + ALTO_NODO / 2, ESPACIO);
                }
            }
            g.setColor(Color.BLUE);
            g.drawString("frente", X_COLAS, y + 12);
            int xFinal = X_COLAS + (visibles - 1) * (ANCHO_NODO + ESPACIO);
            g.drawString(turnos.length > visibles ? "... +" + (turnos.length - visibles) + " más" : "final",
                    xFinal + (visibles == 1 ? 40 : 0), y + 12);
        }

        // las cinco ventanillas, con el turno que atienden a su izquierda
        for (int n = 1; n <= Ventanilla.CANTIDAD; n++) {
            Ventanilla v = gestor.getVentanilla(n);
            int y = 35 + (n - 1) * 75;
            g.setColor(v.isAbierta() ? new Color(220, 240, 220) : new Color(245, 220, 220));
            g.fillRect(xVentanillas, y, 175, 60);
            g.setColor(v.isAbierta() ? new Color(46, 125, 50) : new Color(198, 40, 40));
            g.drawRect(xVentanillas, y, 175, 60);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            g.drawString("Ventanilla " + n + (v.isAbierta() ? "" : " (cerrada)"), xVentanillas + 8, y + 18);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            g.setColor(Color.DARK_GRAY);
            g.drawString(v.getCajero() == null ? "sin cajero" : v.getCajero().getNombre(), xVentanillas + 8, y + 34);
            String prefijos = "";
            for (Tramite t : v.getTramites()) {
                prefijos += t.getPrefijo() + " ";
            }
            g.drawString("Trámites: " + prefijos, xVentanillas + 8, y + 50);

            Turno actual = v.getTurnoActual();
            if (actual != null) {
                dibujarNodo(g, actual, xVentanillas - ANCHO_NODO - 20, y + 10, "en atención");
                flecha(g, xVentanillas - 20, y + 30, 20);
            }
        }
    }

    private void dibujarNodo(Graphics g, Turno t, int x, int y, String texto) {
        g.setColor(colorDe(t.getTramite()));
        g.fillRoundRect(x, y, ANCHO_NODO, ALTO_NODO, 10, 10);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        g.drawString(t.getCodigo(), x + 10, y + 17);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
        g.drawString(texto, x + 10, y + 32);
    }

    private void flecha(Graphics g, int x, int y, int largo) {
        g.setColor(Color.GRAY);
        g.drawLine(x, y, x + largo - 2, y);
        g.fillPolygon(new int[]{x + largo, x + largo - 7, x + largo - 7}, new int[]{y, y - 4, y + 4}, 3);
    }
}
