package banco.turnos.modelo;

public enum Rol {
    RECEPCIONISTA("Recepcionista"),
    CAJERO("Cajero"),
    GERENTE("Gerente");

    private final String nombre;

    Rol(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
