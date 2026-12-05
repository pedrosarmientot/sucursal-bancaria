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

class GestorTurnosTest {
    private static final LocalTime AHORA = LocalTime.of(10, 0);

    private final GestorTurnos gestor = crearEjemplo(AHORA);
    private final Tramite pagos = gestor.getTramites()[1];
    private final Tramite tarjetas = gestor.getTramites()[2];

    private static GestorTurnos crearEjemplo(LocalTime ahora) {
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
            v[i].setAbierta(i != 4);
        }
        GestorTurnos g = new GestorTurnos(tramites, cajeros, v, null, null);
        LocalDate hoy = LocalDate.now();

        int[] minutosPagos = {22, 18, 15, 11, 6, 2};
        for (int i = 0; i < minutosPagos.length; i++) {
            g.agregarTurnoCargado(new Turno(pag, hoy, 14 + i, ahora.minusMinutes(minutosPagos[i])));
        }
        g.agregarTurnoCargado(new Turno(tar, hoy, 5, ahora.minusMinutes(9)));
        g.agregarTurnoCargado(new Turno(tar, hoy, 6, ahora.minusMinutes(4)));
        g.agregarTurnoCargado(new Turno(dep, hoy, 12, ahora.minusMinutes(7)));
        g.agregarTurnoCargado(new Turno(dep, hoy, 13, ahora.minusMinutes(1)));

        Turno d11 = new Turno(dep, hoy, 11, ahora.minusMinutes(12));
        d11.llamar(1, ahora.minusMinutes(3));
        g.agregarTurnoCargado(d11);
        Turno c3 = new Turno(cre, hoy, 3, ahora.minusMinutes(30));
        c3.llamar(4, ahora.minusMinutes(10));
        g.agregarTurnoCargado(c3);
        return g;
    }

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
        assertEquals(5, gestor.personasEnCola(pagos));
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
        assertEquals(2, gestor.personasEnCola(gestor.getTramites()[0]));
    }

    @Test
    void cp13_ventanillaSinTramites() {
        GestorTurnos g = gestorSinTurnos(null);
        Ventanilla v2 = g.getVentanilla(2);
        v2.setCajero(new Cajero("CJ02", "Luis"));
        v2.setAbierta(true);
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> g.llamarSiguiente(2));
        assertEquals("La ventanilla 2 no tiene trámites asignados.", e.getMessage());
    }

    @Test
    void cp20_alCargar_elUltimoLlamadoEsElDeLlamadaMasReciente() {
        assertEquals("D-011", gestor.getUltimoLlamado().getCodigo());
        assertEquals(1, gestor.getUltimoLlamado().getVentanilla());
    }

    @Test
    void cp08_errorDeBaseDeDatos_elTurnoSigueEnLaCola() {
        TurnoDAO daoQueFalla = new TurnoDAO() {
            @Override
            public void insertar(Turno t) {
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
        assertEquals(1, g.personasEnCola(dep));
        assertEquals(EstadoTurno.EN_ESPERA, g.turnosEnCola(dep)[0].getEstado());
        assertTrue(g.getVentanilla(1).estaLibre());
    }

    @Test
    void cp09_noSePresento_soloDespuesDeDosLlamadas() {
        gestor.llamarSiguiente(3);
        assertThrows(IllegalStateException.class, () -> gestor.marcarNoPresentado(3));

        assertEquals(2, gestor.volverALlamar(3).getLlamadas());
        assertThrows(IllegalStateException.class, () -> gestor.volverALlamar(3));

        Turno t = gestor.marcarNoPresentado(3);
        assertEquals(EstadoTurno.NO_SE_PRESENTO, t.getEstado());
        assertTrue(gestor.getVentanilla(3).estaLibre());
        assertEquals("P-015", gestor.llamarSiguiente(3).getCodigo());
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

        assertEquals(15, gestor.tiempoEstimadoEspera(pagos, delante));
    }

    @Test
    void codigoDelTurnoTieneTresCifras() {
        assertEquals("P-007", new Turno(pagos, LocalDate.now(), 7, AHORA).getCodigo());
        assertThrows(IllegalArgumentException.class, () -> new Turno(pagos, LocalDate.now(), 1000, AHORA));
    }
}
