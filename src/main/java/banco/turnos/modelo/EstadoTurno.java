package banco.turnos.modelo;

/** Estados de un turno. El nombre de cada constante es el valor que se guarda en la base de datos. */
public enum EstadoTurno {
    EN_ESPERA,
    EN_ATENCION,
    ATENDIDO,
    NO_SE_PRESENTO
}
