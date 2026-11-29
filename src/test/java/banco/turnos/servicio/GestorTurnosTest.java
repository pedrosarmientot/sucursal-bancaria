package banco.turnos.servicio;

import banco.turnos.datos.TurnoDAO;
import banco.turnos.modelo.Cajero;
import banco.turnos.modelo.EstadoTurno;
import banco.turnos.modelo.Tramite;
import banco.turnos.modelo.Turno;
import banco.turnos.modelo.Ventanilla;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Casos de prueba del CU «Llamar al siguiente cliente» (ver docs/4_casos_de_prueba.md).
 * Se usa la situación de ejemplo en memoria, sin base de datos.
 */
class GestorTurnosTest {

    private static final LocalTime AHORA = LocalTime.of(10, 0);

    private final GestorTurnos gestor = GestorTurnos.crearEjemplo(AHORA);
    private final Tramite pagos = gestor.getTramites()[1];
    private final Tramite tarjetas = gestor.getTramites()[2];

    /** Gestor con una sola ventanilla abierta (la 1, depósitos) y sin turnos. */
    private static GestorTurnos gestorSinTurnos(TurnoDAO dao) {
        Tramite dep = new Tramite("DEP", "Depósitos y extracciones", 'D', 4);
        Ventanilla[] v = new Ventanilla[Ventanilla.CANTIDAD];
        for (int i = 0; i < v.length; i++) {
            v[i] = new Ventanilla(i + 1);
        }
        v[0].setCajero(new Cajero("CJ01", "Ana"));
        v[0].setTramites(new Tramite[]{dep});
        v[0].setAbierta(true);
        return new GestorTurnos(new Tramite[]{dep}, new Cajero[0], v, dao, null);
    }

    @Test
    void cp01_ejemploDelEnunciado_llamaAP014() {
        assertEquals(6, gestor.personasEnCola(pagos));
        assertEquals(2, gestor.personasEnCola(tarjetas));

        Turno llamado = gestor.llamarSiguiente(3);

        assertEquals("P-014", llamado.getCodigo());
        assertEquals(EstadoTurno.EN_ATENCION, llamado.getEstado());
        assertEquals(3, llamado.getVentanilla());
        assertEquals(5, gestor.personasEnCola(pagos));          // salió de la cola
        assertEquals("P-015", gestor.turnosEnCola(pagos)[0].getCodigo());
        assertEquals(2, gestor.personasEnCola(tarjetas));
        assertEquals(llamado, gestor.getVentanilla(3).getTurnoActual());
        assertEquals(llamado, gestor.getUltimoLlamado());
    }

    @Test
    void cp02_llamadasSeguidas_intercalanPagosYTarjetasPorAntiguedad() {
        String[] esperado = {"P-014", "P-015", "P-016", "P-017", "T-005", "P-018", "T-006", "P-019"};
        for (String codigo : esperado) {
            assertEquals(codigo, gestor.llamarSiguiente(3).getCodigo());
            gestor.finalizarAtencion(3);
        }
    }

    @Test
    void cp03_colasVacias_muestraMensaje() {
        GestorTurnos g = gestorSinTurnos(null);
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> g.llamarSiguiente(1));
        assertEquals("No hay clientes esperando para los trámites de la ventanilla 1 (Depósitos y extracciones).",
                e.getMessage());
    }

    @Test
    void cp04_unSoloTurno_seLlamaYLaColaQuedaVacia() {
        GestorTurnos g = gestorSinTurnos(null);
        Tramite dep = g.getTramites()[0];
        assertEquals("D-001", g.emitirTurno(dep).getCodigo());

        assertEquals("D-001", g.llamarSiguiente(1).getCodigo());
        assertEquals(0, g.personasEnCola(dep));
    }

    @Test
    void cp05_ventanillaQueNoExiste() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> gestor.llamarSiguiente(6));
        assertEquals("La ventanilla 6 no existe. Las ventanillas válidas son de la 1 a la 5.", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> gestor.llamarSiguiente(0));
    }

    @Test
    void cp06_ventanillaCerrada() {
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> gestor.llamarSiguiente(5));
        assertEquals("La ventanilla 5 está cerrada.", e.getMessage());
    }

    @Test
    void cp07_ventanillaOcupada() {
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> gestor.llamarSiguiente(1));
        assertTrue(e.getMessage().startsWith("La ventanilla 1 está atendiendo al turno D-011."));
        assertEquals(2, gestor.personasEnCola(gestor.getTramites()[0]));   // la cola no cambió
    }

    @Test
    void cp08_errorDeBaseDeDatos_elTurnoSigueEnLaCola() {
        // DAO falso que simula una caída de la base de datos al actualizar
        TurnoDAO daoQueFalla = new TurnoDAO() {
            @Override
            public void insertar(Turno t) {
                // la inserción funciona
            }

            @Override
            public void actualizar(Turno t) {
                throw new RuntimeException("No se pudo actualizar el turno " + t.getCodigo() + ": conexión perdida");
            }
        };
        GestorTurnos g = gestorSinTurnos(daoQueFalla);
        Tramite dep = g.getTramites()[0];
        g.emitirTurno(dep);

        RuntimeException e = assertThrows(RuntimeException.class, () -> g.llamarSiguiente(1));
        assertEquals("No se pudo actualizar el turno D-001: conexión perdida", e.getMessage());
        assertEquals(1, g.personasEnCola(dep));                                 // sigue en la cola
        assertEquals(EstadoTurno.EN_ESPERA, g.turnosEnCola(dep)[0].getEstado()); // y sin cambios
        assertTrue(g.getVentanilla(1).estaLibre());
    }

    @Test
    void cp09_noSePresento_soloDespuesDeDosLlamadas() {
        gestor.llamarSiguiente(3);
        assertThrows(IllegalStateException.class, () -> gestor.marcarNoPresentado(3));

        assertEquals(2, gestor.volverALlamar(3).getLlamadas());
        assertThrows(IllegalStateException.class, () -> gestor.volverALlamar(3));   // no hay tercera llamada

        Turno t = gestor.marcarNoPresentado(3);
        assertEquals(EstadoTurno.NO_SE_PRESENTO, t.getEstado());
        assertTrue(gestor.getVentanilla(3).estaLibre());
        assertEquals("P-015", gestor.llamarSiguiente(3).getCodigo());   // P-014 no vuelve a la cola
    }

    @Test
    void cp10_finDeAtencion_liberaLaVentanilla() {
        gestor.llamarSiguiente(3);
        Turno t = gestor.finalizarAtencion(3);
        assertEquals(EstadoTurno.ATENDIDO, t.getEstado());
        assertTrue(gestor.getVentanilla(3).estaLibre());
        assertThrows(IllegalStateException.class, () -> gestor.finalizarAtencion(3));
    }

    @Test
    void emitirTurno_vaAlFinalYCalculaLaEspera() {
        int delante = gestor.personasEnCola(pagos);
        Turno t = gestor.emitirTurno(pagos);
        assertEquals("P-020", t.getCodigo());
        assertEquals("P-020", gestor.turnosEnCola(pagos)[6].getCodigo());
        // 6 personas × 5 min / 2 ventanillas (2 y 3) = 15 min
        assertEquals(15, gestor.tiempoEstimadoEspera(pagos, delante));
    }

    @Test
    void codigoDelTurnoTieneTresCifras() {
        assertEquals("P-007", new Turno(pagos, LocalDate.now(), 7, AHORA).getCodigo());
        assertThrows(IllegalArgumentException.class, () -> new Turno(pagos, LocalDate.now(), 1000, AHORA));
    }
}
