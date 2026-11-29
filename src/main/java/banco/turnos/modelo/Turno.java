package banco.turnos.modelo;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Turno que recibe un cliente. Su código es el prefijo del trámite más el número
 * con tres cifras, por ejemplo P-014.
 */
public class Turno {

    public static final int NUMERO_MAXIMO = 999;
    public static final int MAXIMO_LLAMADAS = 2;

    private int id;                // lo asigna la base de datos
    private Tramite tramite;
    private LocalDate fecha;
    private int numero;
    private LocalTime horaEmision;
    private LocalTime horaLlamada;
    private LocalTime horaFin;
    private int ventanilla;        // 0 mientras no ha sido llamado
    private EstadoTurno estado;
    private int llamadas;

    public Turno(Tramite tramite, LocalDate fecha, int numero, LocalTime horaEmision) {
        if (numero < 1 || numero > NUMERO_MAXIMO) {
            throw new IllegalArgumentException("El número de turno debe estar entre 001 y 999.");
        }
        this.tramite = tramite;
        this.fecha = fecha;
        this.numero = numero;
        this.horaEmision = horaEmision;
        this.estado = EstadoTurno.EN_ESPERA;
    }

    /** Devuelve una copia del turno (se modifica la copia y solo se usa si se guardó en la BD). */
    public Turno copia() {
        Turno c = new Turno(tramite, fecha, numero, horaEmision);
        c.id = id;
        c.horaLlamada = horaLlamada;
        c.horaFin = horaFin;
        c.ventanilla = ventanilla;
        c.estado = estado;
        c.llamadas = llamadas;
        return c;
    }

    /** Primera llamada desde una ventanilla: el turno pasa a «en atención». */
    public void llamar(int numeroVentanilla, LocalTime hora) {
        if (estado != EstadoTurno.EN_ESPERA) {
            throw new IllegalStateException("El turno " + getCodigo() + " no está en espera.");
        }
        ventanilla = numeroVentanilla;
        horaLlamada = hora;
        estado = EstadoTurno.EN_ATENCION;
        llamadas = 1;
    }

    /** Segunda llamada, cuando el cliente no acudió a la primera. */
    public void volverALlamar() {
        if (llamadas >= MAXIMO_LLAMADAS) {
            throw new IllegalStateException("Ya se llamó dos veces al turno " + getCodigo()
                    + ". Si no acude, márquelo como «No se presentó».");
        }
        llamadas++;
    }

    /** El cliente no acudió tras dos llamadas. Este estado no se puede deshacer. */
    public void marcarNoPresentado() {
        if (llamadas < MAXIMO_LLAMADAS) {
            throw new IllegalStateException("Debe llamar dos veces al turno " + getCodigo()
                    + " antes de marcarlo como no presentado.");
        }
        estado = EstadoTurno.NO_SE_PRESENTO;
    }

    /** El cajero terminó de atender al cliente. */
    public void finalizar(LocalTime hora) {
        horaFin = hora;
        estado = EstadoTurno.ATENDIDO;
    }

    /** Minutos que lleva esperando (o que esperó hasta que lo llamaron). */
    public long minutosEsperando(LocalTime ahora) {
        LocalTime hasta = (horaLlamada != null) ? horaLlamada : ahora;
        return Math.max(0, Duration.between(horaEmision, hasta).toMinutes());
    }

    public String getCodigo() {
        return String.format("%c-%03d", tramite.getPrefijo(), numero);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Tramite getTramite() {
        return tramite;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public int getNumero() {
        return numero;
    }

    public LocalTime getHoraEmision() {
        return horaEmision;
    }

    public LocalTime getHoraLlamada() {
        return horaLlamada;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public int getVentanilla() {
        return ventanilla;
    }

    public EstadoTurno getEstado() {
        return estado;
    }

    public int getLlamadas() {
        return llamadas;
    }

    /** Se usa al leer un turno de la base de datos. */
    public void cargarDatos(int id, LocalTime horaLlamada, LocalTime horaFin, int ventanilla,
                            EstadoTurno estado, int llamadas) {
        this.id = id;
        this.horaLlamada = horaLlamada;
        this.horaFin = horaFin;
        this.ventanilla = ventanilla;
        this.estado = estado;
        this.llamadas = llamadas;
    }

    @Override
    public String toString() {
        return getCodigo();
    }
}
