package banco.turnos.servicio;

import banco.turnos.datos.ConfiguracionDAO;
import banco.turnos.datos.ReporteDAO;
import banco.turnos.datos.TurnoDAO;
import banco.turnos.estructuras.ColaEnlazada;
import banco.turnos.modelo.Cajero;
import banco.turnos.modelo.EstadoTurno;
import banco.turnos.modelo.Tramite;
import banco.turnos.modelo.Turno;
import banco.turnos.modelo.Ventanilla;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Clase controladora del sistema de turnos.
 * Tiene una cola enlazada por cada trámite y las cinco ventanillas, y coordina
 * cada operación con la base de datos.
 * <p>
 * Si turnoDAO es null, el gestor trabaja solo en memoria (pruebas y modo demostración).
 */
public class GestorTurnos {

    private Tramite[] tramites;
    private ColaEnlazada<Turno>[] colas;      // colas[i] es la cola de tramites[i]
    private int[] ultimoNumero;               // último número emitido hoy por trámite
    private Ventanilla[] ventanillas;
    private Cajero[] cajeros;
    private Turno ultimoLlamado;

    private TurnoDAO turnoDAO;
    private ConfiguracionDAO configuracionDAO;
    private Runnable alCambiar;               // la interfaz se redibuja cuando algo cambia

    @SuppressWarnings("unchecked")
    public GestorTurnos(Tramite[] tramites, Cajero[] cajeros, Ventanilla[] ventanillas,
                        TurnoDAO turnoDAO, ConfiguracionDAO configuracionDAO) {
        this.tramites = tramites;
        this.cajeros = cajeros;
        this.ventanillas = ventanillas;
        this.turnoDAO = turnoDAO;
        this.configuracionDAO = configuracionDAO;
        this.colas = new ColaEnlazada[tramites.length];
        this.ultimoNumero = new int[tramites.length];
        for (int i = 0; i < tramites.length; i++) {
            colas[i] = new ColaEnlazada<>();
        }
    }

    // ------------------------------------------------------------------
    // Carga de la jornada
    // ------------------------------------------------------------------

    /** Carga la jornada de hoy desde PostgreSQL y reconstruye las colas en orden de llegada. */
    public static GestorTurnos cargarDesdeBaseDeDatos() {
        ConfiguracionDAO configuracionDAO = new ConfiguracionDAO();
        TurnoDAO turnoDAO = new TurnoDAO();
        Tramite[] tramites = configuracionDAO.listarTramites();
        Cajero[] cajeros = configuracionDAO.listarCajeros();
        Ventanilla[] ventanillas = configuracionDAO.cargarVentanillas(tramites, cajeros);

        GestorTurnos gestor = new GestorTurnos(tramites, cajeros, ventanillas, turnoDAO, configuracionDAO);
        for (int i = 0; i < tramites.length; i++) {
            gestor.ultimoNumero[i] = turnoDAO.ultimoNumeroDeHoy(tramites[i].getCodigo());
        }
        for (Turno t : turnoDAO.listarDeHoy(EstadoTurno.EN_ESPERA, tramites)) {
            gestor.agregarTurnoCargado(t);
        }
        for (Turno t : turnoDAO.listarDeHoy(EstadoTurno.EN_ATENCION, tramites)) {
            gestor.agregarTurnoCargado(t);
        }
        return gestor;
    }

    /**
     * Situación de ejemplo del enunciado, solo en memoria:
     * 6 personas en pagos (P-014 lleva 22 min), 2 en tarjetas (T-005 lleva 9 min)
     * y la ventanilla 3, libre, atiende pagos y tarjetas.
     */
    public static GestorTurnos crearEjemplo(LocalTime ahora) {
        Tramite dep = new Tramite("DEP", "Depósitos y extracciones", 'D', 4);
        Tramite pag = new Tramite("PAG", "Pagos de servicios", 'P', 5);
        Tramite tar = new Tramite("TAR", "Tarjetas magnéticas", 'T', 8);
        Tramite cre = new Tramite("CRE", "Créditos", 'C', 15);
        Tramite[] tramites = {dep, pag, tar, cre};
        Cajero[] cajeros = {new Cajero("CJ01", "Ana Martínez"), new Cajero("CJ02", "Luis Pérez"),
                new Cajero("CJ03", "María Gómez"), new Cajero("CJ04", "Carlos Díaz"),
                new Cajero("CJ05", "Rosa Fernández")};
        Ventanilla[] v = new Ventanilla[Ventanilla.CANTIDAD];
        Tramite[][] tramitesDe = {{dep}, {dep, pag}, {pag, tar}, {cre}, {tar}};
        for (int i = 0; i < v.length; i++) {
            v[i] = new Ventanilla(i + 1);
            v[i].setCajero(cajeros[i]);
            v[i].setTramites(tramitesDe[i]);
            v[i].setAbierta(i != 4);              // la ventanilla 5 está cerrada
        }
        GestorTurnos g = new GestorTurnos(tramites, cajeros, v, null, null);
        LocalDate hoy = LocalDate.now();

        // colas (minutos que lleva esperando cada turno)
        int[] minutosPagos = {22, 18, 15, 11, 6, 2};
        for (int i = 0; i < minutosPagos.length; i++) {
            g.agregarTurnoCargado(new Turno(pag, hoy, 14 + i, ahora.minusMinutes(minutosPagos[i])));
        }
        g.agregarTurnoCargado(new Turno(tar, hoy, 5, ahora.minusMinutes(9)));
        g.agregarTurnoCargado(new Turno(tar, hoy, 6, ahora.minusMinutes(4)));
        g.agregarTurnoCargado(new Turno(dep, hoy, 12, ahora.minusMinutes(7)));
        g.agregarTurnoCargado(new Turno(dep, hoy, 13, ahora.minusMinutes(1)));

        // ventanillas 1 y 4 ocupadas
        Turno d11 = new Turno(dep, hoy, 11, ahora.minusMinutes(12));
        d11.llamar(1, ahora.minusMinutes(3));
        g.agregarTurnoCargado(d11);
        Turno c3 = new Turno(cre, hoy, 3, ahora.minusMinutes(30));
        c3.llamar(4, ahora.minusMinutes(10));
        g.agregarTurnoCargado(c3);
        return g;
    }

    /** Coloca un turno ya existente en su cola (en espera) o en su ventanilla (en atención). */
    public void agregarTurnoCargado(Turno t) {
        int i = indiceDe(t.getTramite());
        if (t.getNumero() > ultimoNumero[i]) {
            ultimoNumero[i] = t.getNumero();
        }
        if (t.getEstado() == EstadoTurno.EN_ESPERA) {
            colas[i].encolar(t);
        } else if (t.getEstado() == EstadoTurno.EN_ATENCION) {
            ventanillas[t.getVentanilla() - 1].setTurnoActual(t);
        }
    }

    // ------------------------------------------------------------------
    // CU Solicitar turno (recepcionista)
    // ------------------------------------------------------------------

    /** Emite un turno para el trámite y lo añade al FINAL de su cola. */
    public Turno emitirTurno(Tramite tramite) {
        if (tramite == null) {
            throw new IllegalArgumentException("Seleccione el trámite que desea realizar el cliente.");
        }
        int i = indiceDe(tramite);
        int numero = ultimoNumero[i] + 1;
        if (numero > Turno.NUMERO_MAXIMO) {
            throw new IllegalStateException("Se agotaron los turnos de hoy para " + tramite.getNombre()
                    + " (máximo 999).");
        }
        Turno nuevo = new Turno(tramite, LocalDate.now(), numero, LocalTime.now());
        if (turnoDAO != null) {
            turnoDAO.insertar(nuevo);          // si falla, lanza excepción y no se encola
        }
        ultimoNumero[i] = numero;
        colas[i].encolar(nuevo);
        avisarCambio();
        return nuevo;
    }

    /**
     * Tiempo estimado de espera = (personas por delante × minutos del trámite)
     * / ventanillas abiertas que atienden el trámite. Devuelve -1 si ninguna lo atiende.
     */
    public int tiempoEstimadoEspera(Tramite tramite, int personasDelante) {
        int cantidadVentanillas = ventanillasQueAtienden(tramite);
        if (cantidadVentanillas == 0) {
            return -1;
        }
        return (int) Math.ceil((double) personasDelante * tramite.getMinutosEstimados() / cantidadVentanillas);
    }

    public int ventanillasQueAtienden(Tramite tramite) {
        int cantidad = 0;
        for (Ventanilla v : ventanillas) {
            if (v.isAbierta() && v.atiende(tramite)) {
                cantidad++;
            }
        }
        return cantidad;
    }

    // ------------------------------------------------------------------
    // CU Llamar al siguiente cliente (cajero)
    // ------------------------------------------------------------------

    /**
     * La ventanilla compara el frente de las colas de los trámites que atiende y llama
     * al turno que más tiempo lleva esperando. Ese turno sale de su cola.
     */
    public Turno llamarSiguiente(int numeroVentanilla) {
        // 1. Validaciones
        if (numeroVentanilla < 1 || numeroVentanilla > Ventanilla.CANTIDAD) {
            throw new IllegalArgumentException("La ventanilla " + numeroVentanilla
                    + " no existe. Las ventanillas válidas son de la 1 a la 5.");
        }
        Ventanilla v = ventanillas[numeroVentanilla - 1];
        if (!v.isAbierta()) {
            throw new IllegalStateException("La ventanilla " + numeroVentanilla + " está cerrada.");
        }
        if (!v.estaLibre()) {
            throw new IllegalStateException("La ventanilla " + numeroVentanilla + " está atendiendo al turno "
                    + v.getTurnoActual().getCodigo() + ". Primero registre el fin de la atención.");
        }
        if (v.getTramites().length == 0) {
            throw new IllegalStateException("La ventanilla " + numeroVentanilla + " no tiene trámites asignados.");
        }

        // 2. Comparar los frentes de las colas de sus trámites
        ColaEnlazada<Turno> colaElegida = null;
        for (Tramite t : v.getTramites()) {
            ColaEnlazada<Turno> cola = colas[indiceDe(t)];
            if (!cola.estaVacia()) {
                if (colaElegida == null
                        || cola.frente().getHoraEmision().isBefore(colaElegida.frente().getHoraEmision())) {
                    colaElegida = cola;
                }
            }
        }
        if (colaElegida == null) {
            throw new IllegalStateException("No hay clientes esperando para los trámites de la ventanilla "
                    + numeroVentanilla + " (" + v.nombresDeTramites() + ").");
        }

        // 3. Guardar la llamada en la base de datos (sobre una copia, por si falla)
        Turno llamado = colaElegida.frente().copia();
        llamado.llamar(numeroVentanilla, LocalTime.now());
        guardar(llamado);

        // 4. Se guardó bien: el turno sale de la cola y pasa a la ventanilla
        colaElegida.desencolar();
        v.setTurnoActual(llamado);
        ultimoLlamado = llamado;
        avisarCambio();
        return llamado;
    }

    /** Segunda llamada al turno de la ventanilla. */
    public Turno volverALlamar(int numeroVentanilla) {
        Ventanilla v = ventanillaOcupada(numeroVentanilla);
        Turno t = v.getTurnoActual().copia();
        t.volverALlamar();
        guardar(t);
        v.setTurnoActual(t);
        ultimoLlamado = t;
        avisarCambio();
        return t;
    }

    /** Tras dos llamadas sin respuesta, el turno queda como «no se presentó». */
    public Turno marcarNoPresentado(int numeroVentanilla) {
        Ventanilla v = ventanillaOcupada(numeroVentanilla);
        Turno t = v.getTurnoActual().copia();
        t.marcarNoPresentado();
        guardar(t);
        v.setTurnoActual(null);
        avisarCambio();
        return t;
    }

    /** El cajero registra el fin de la atención y la ventanilla queda libre. */
    public Turno finalizarAtencion(int numeroVentanilla) {
        Ventanilla v = ventanillaOcupada(numeroVentanilla);
        Turno t = v.getTurnoActual().copia();
        t.finalizar(LocalTime.now());
        guardar(t);
        v.setTurnoActual(null);
        avisarCambio();
        return t;
    }

    private Ventanilla ventanillaOcupada(int numeroVentanilla) {
        Ventanilla v = ventanillas[numeroVentanilla - 1];
        if (v.estaLibre()) {
            throw new IllegalStateException("La ventanilla " + numeroVentanilla + " no está atendiendo a ningún cliente.");
        }
        return v;
    }

    private void guardar(Turno t) {
        if (turnoDAO != null) {
            turnoDAO.actualizar(t);
        }
    }

    // ------------------------------------------------------------------
    // CU Configurar ventanillas (gerente)
    // ------------------------------------------------------------------

    public void configurarVentanilla(int numero, Cajero cajero, Tramite[] tramitesElegidos, boolean abierta) {
        Ventanilla v = ventanillas[numero - 1];
        if (abierta && cajero == null) {
            throw new IllegalArgumentException("Seleccione el cajero de la ventanilla " + numero + ".");
        }
        if (abierta && tramitesElegidos.length == 0) {
            throw new IllegalArgumentException("Marque al menos un trámite para la ventanilla " + numero + ".");
        }
        if (!abierta && !v.estaLibre()) {
            throw new IllegalStateException("No se puede cerrar la ventanilla " + numero + " mientras atiende a un cliente.");
        }
        for (Ventanilla otra : ventanillas) {
            if (cajero != null && otra != v && otra.getCajero() != null
                    && otra.getCajero().getCodigo().equals(cajero.getCodigo())) {
                throw new IllegalArgumentException("El cajero " + cajero.getNombre()
                        + " ya está asignado a la ventanilla " + otra.getNumero() + ".");
            }
        }
        // se guarda una ventanilla nueva para no modificar la actual si falla la BD
        Ventanilla nueva = new Ventanilla(numero);
        nueva.setCajero(cajero);
        nueva.setTramites(tramitesElegidos);
        nueva.setAbierta(abierta);
        nueva.setTurnoActual(v.getTurnoActual());
        if (configuracionDAO != null) {
            configuracionDAO.guardarVentanilla(nueva);
        }
        ventanillas[numero - 1] = nueva;
        avisarCambio();
    }

    // ------------------------------------------------------------------
    // CU Consultar tiempos promedio (gerente)
    // ------------------------------------------------------------------

    public Object[][] reporteTiemposPromedio(LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la final.");
        }
        if (turnoDAO == null) {
            throw new IllegalStateException("El reporte necesita la base de datos (está en modo demostración).");
        }
        return new ReporteDAO().tiemposPromedio(desde, hasta);
    }

    // ------------------------------------------------------------------
    // Consultas para la interfaz
    // ------------------------------------------------------------------

    public Tramite[] getTramites() {
        return tramites;
    }

    public Cajero[] getCajeros() {
        return cajeros;
    }

    public Ventanilla getVentanilla(int numero) {
        return ventanillas[numero - 1];
    }

    /** Turnos de la cola del trámite, del frente al final. */
    public Turno[] turnosEnCola(Tramite tramite) {
        ColaEnlazada<Turno> cola = colas[indiceDe(tramite)];
        return cola.aArreglo(new Turno[cola.tamano()]);
    }

    public int personasEnCola(Tramite tramite) {
        return colas[indiceDe(tramite)].tamano();
    }

    public Turno getUltimoLlamado() {
        return ultimoLlamado;
    }

    public void setAlCambiar(Runnable alCambiar) {
        this.alCambiar = alCambiar;
    }

    private void avisarCambio() {
        if (alCambiar != null) {
            alCambiar.run();
        }
    }

    private int indiceDe(Tramite tramite) {
        for (int i = 0; i < tramites.length; i++) {
            if (tramites[i].getCodigo().equals(tramite.getCodigo())) {
                return i;
            }
        }
        throw new IllegalArgumentException("El trámite " + tramite.getNombre() + " no existe.");
    }
}
