package banco.turnos.modelo;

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
