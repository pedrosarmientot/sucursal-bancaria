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

public class GestorTurnos {
    private Tramite[] tramites;
    private ColaEnlazada<Turno>[] colas;
    private int[] ultimoNumero;
    private LocalDate fechaNumeracion = LocalDate.now();
    private Ventanilla[] ventanillas;
    private Cajero[] cajeros;
    private Turno ultimoLlamado;

    private TurnoDAO turnoDAO;
    private ConfiguracionDAO configuracionDAO;
    private Runnable alCambiar;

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

    public static GestorTurnos cargarDesdeBaseDeDatos() {
        ConfiguracionDAO configuracionDAO = new ConfiguracionDAO();
        TurnoDAO turnoDAO = new TurnoDAO();
        Tramite[] tramites = configuracionDAO.listarTramites();
        Cajero[] cajeros = configuracionDAO.listarCajeros();
        Ventanilla[] ventanillas = configuracionDAO.cargarVentanillas(tramites, cajeros);

        GestorTurnos gestor = new GestorTurnos(tramites, cajeros, ventanillas, turnoDAO, configuracionDAO);
        for (Turno t : turnoDAO.listarDeHoy(tramites)) {
            gestor.agregarTurnoCargado(t);
        }
        return gestor;
    }

    public void agregarTurnoCargado(Turno t) {
        int i = indiceDe(t.getTramite());
        if (t.getNumero() > ultimoNumero[i]) {
            ultimoNumero[i] = t.getNumero();
        }
        if (t.getEstado() == EstadoTurno.EN_ESPERA) {
            colas[i].encolar(t);
        } else if (t.getEstado() == EstadoTurno.EN_ATENCION) {
            ventanillas[t.getVentanilla() - 1].setTurnoActual(t);
            if (ultimoLlamado == null || t.getHoraLlamada().isAfter(ultimoLlamado.getHoraLlamada())) {
                ultimoLlamado = t;
            }
        }
    }

    public Turno emitirTurno(Tramite tramite) {
        if (tramite == null) {
            throw new IllegalArgumentException("Seleccione el trámite que desea realizar el cliente.");
        }
        LocalDate hoy = LocalDate.now();
        if (!hoy.equals(fechaNumeracion)) {
            fechaNumeracion = hoy;
            ultimoNumero = new int[tramites.length];
        }
        int i = indiceDe(tramite);
        int numero = ultimoNumero[i] + 1;
        if (numero > Turno.NUMERO_MAXIMO) {
            throw new IllegalStateException("Se agotaron los turnos de hoy para " + tramite.getNombre()
                    + " (máximo 999).");
        }
        Turno nuevo = new Turno(tramite, hoy, numero, LocalTime.now());
        if (turnoDAO != null) {
            turnoDAO.insertar(nuevo);
        }
        ultimoNumero[i] = numero;
        colas[i].encolar(nuevo);
        avisarCambio();
        return nuevo;
    }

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

    public Turno llamarSiguiente(int numeroVentanilla) {
        Ventanilla v = getVentanilla(numeroVentanilla);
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

        Turno llamado = colaElegida.frente().copia();
        llamado.llamar(numeroVentanilla, LocalTime.now());
        guardar(llamado);

        colaElegida.desencolar();
        v.setTurnoActual(llamado);
        ultimoLlamado = llamado;
        avisarCambio();
        return llamado;
    }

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

    public Turno marcarNoPresentado(int numeroVentanilla) {
        Ventanilla v = ventanillaOcupada(numeroVentanilla);
        Turno t = v.getTurnoActual().copia();
        t.marcarNoPresentado();
        guardar(t);
        v.setTurnoActual(null);
        avisarCambio();
        return t;
    }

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
        Ventanilla v = getVentanilla(numeroVentanilla);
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

    public void configurarVentanilla(int numero, Cajero cajero, Tramite[] tramitesElegidos, boolean abierta) {
        Ventanilla v = getVentanilla(numero);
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

    public Object[][] reporteTiemposPromedio(LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la final.");
        }
        return new ReporteDAO().tiemposPromedio(desde, hasta);
    }

    public Tramite[] getTramites() {
        return tramites;
    }

    public Cajero[] getCajeros() {
        return cajeros;
    }

    public Ventanilla getVentanilla(int numero) {
        if (numero < 1 || numero > Ventanilla.CANTIDAD) {
            throw new IllegalArgumentException("La ventanilla " + numero
                    + " no existe. Las ventanillas válidas son de la 1 a la 5.");
        }
        return ventanillas[numero - 1];
    }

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
