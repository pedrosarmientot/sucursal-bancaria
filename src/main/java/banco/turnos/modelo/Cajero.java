package banco.turnos.modelo;

/** Cajero de la sucursal, identificado por un código y su nombre. */
public class Cajero {

    private String codigo;
    private String nombre;

    public Cajero(String codigo, String nombre) {
        this.codigo = codigo;
        this.nombre = nombre;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
