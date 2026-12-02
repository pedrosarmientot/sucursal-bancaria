package banco.turnos.estructuras;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ColaEnlazadaTest {
    @Test
    void colaNuevaEstaVacia() {
        ColaEnlazada<String> cola = new ColaEnlazada<>();
        assertTrue(cola.estaVacia());
        assertEquals(0, cola.tamano());
    }

    @Test
    void desencolarColaVaciaLanzaError() {
        ColaEnlazada<String> cola = new ColaEnlazada<>();
        IllegalStateException e = assertThrows(IllegalStateException.class, cola::desencolar);
        assertEquals("La cola está vacía.", e.getMessage());
    }

    @Test
    void frenteDeColaVaciaLanzaError() {
        ColaEnlazada<String> cola = new ColaEnlazada<>();
        assertThrows(IllegalStateException.class, cola::frente);
    }

    @Test
    void noSePuedeEncolarNull() {
        ColaEnlazada<String> cola = new ColaEnlazada<>();
        assertThrows(IllegalArgumentException.class, () -> cola.encolar(null));
        assertTrue(cola.estaVacia());
    }

    @Test
    void conUnElementoTamanoEsUno() {
        ColaEnlazada<String> cola = new ColaEnlazada<>();
        cola.encolar("P-014");
        assertFalse(cola.estaVacia());
        assertEquals(1, cola.tamano());
        assertEquals("P-014", cola.frente());
    }

    @Test
    void consultarElFrenteNoLoRetira() {
        ColaEnlazada<String> cola = new ColaEnlazada<>();
        cola.encolar("P-014");
        cola.frente();
        assertEquals(1, cola.tamano());
    }

    @Test
    void desencolarElUnicoElementoDejaLaColaVacia() {
        ColaEnlazada<String> cola = new ColaEnlazada<>();
        cola.encolar("P-014");
        assertEquals("P-014", cola.desencolar());
        assertTrue(cola.estaVacia());
        assertEquals(0, cola.tamano());
        cola.encolar("T-005");
        assertEquals("T-005", cola.frente());
    }

    @Test
    void respetaElOrdenDeLlegada() {
        ColaEnlazada<String> cola = new ColaEnlazada<>();
        cola.encolar("P-014");
        cola.encolar("P-015");
        cola.encolar("P-016");
        assertEquals(3, cola.tamano());
        assertEquals("P-014", cola.desencolar());
        assertEquals("P-015", cola.desencolar());
        assertEquals("P-016", cola.desencolar());
        assertTrue(cola.estaVacia());
    }

    @Test
    void aArregloYToStringVanDelFrenteAlFinal() {
        ColaEnlazada<String> cola = new ColaEnlazada<>();
        cola.encolar("A");
        cola.encolar("B");
        assertArrayEquals(new String[]{"A", "B"}, cola.aArreglo(new String[2]));
        assertEquals("frente -> A -> B -> null", cola.toString());
    }
}
