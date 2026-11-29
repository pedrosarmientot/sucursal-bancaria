package banco.turnos.modelo;

/**
 * Ventanilla de atención. El gerente fija cada día su cajero, los trámites que
 * atiende y si está abierta. Atiende a un solo cliente a la vez (turnoActual).
 */
public class Ventanilla {

    public static final int CANTIDAD = 5;

    private int numero;
    private Cajero cajero;
    private Tramite[] tramites = new Tramite[0];
    private boolean abierta;
    private Turno turnoActual;

    public Ventanilla(int numero) {
        this.numero = numero;
    }

    /** Indica si la ventanilla atiende el trámite (se compara por código). */
    public boolean atiende(Tramite tramite) {
        for (Tramite t : tramites) {
            if (t.getCodigo().equals(tramite.getCodigo())) {
                return true;
            }
        }
        return false;
    }

    public boolean estaLibre() {
        return turnoActual == null;
    }

    /** Nombres de los trámites separados por comas, para los mensajes. */
    public String nombresDeTramites() {
        String texto = "";
        for (int i = 0; i < tramites.length; i++) {
            if (i > 0) {
                texto += ", ";
            }
            texto += tramites[i].getNombre();
        }
        return texto.isEmpty() ? "ninguno" : texto;
    }

    public int getNumero() {
        return numero;
    }

    public Cajero getCajero() {
        return cajero;
    }

    public void setCajero(Cajero cajero) {
        this.cajero = cajero;
    }

    public Tramite[] getTramites() {
        return tramites;
    }

    public void setTramites(Tramite[] tramites) {
        this.tramites = tramites;
    }

    public boolean isAbierta() {
        return abierta;
    }

    public void setAbierta(boolean abierta) {
        this.abierta = abierta;
    }

    public Turno getTurnoActual() {
        return turnoActual;
    }

    public void setTurnoActual(Turno turnoActual) {
        this.turnoActual = turnoActual;
    }
}
