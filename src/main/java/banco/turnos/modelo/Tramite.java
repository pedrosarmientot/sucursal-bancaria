package banco.turnos.modelo;

/** Tipo de trámite: depósitos y extracciones (D), pagos (P), tarjetas (T) o créditos (C). */
public class Tramite {

    private String codigo;
    private String nombre;
    private char prefijo;
    private int minutosEstimados;

    public Tramite(String codigo, String nombre, char prefijo, int minutosEstimados) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.prefijo = prefijo;
        this.minutosEstimados = minutosEstimados;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public char getPrefijo() {
        return prefijo;
    }

    public int getMinutosEstimados() {
        return minutosEstimados;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
