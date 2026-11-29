package banco.turnos.estructuras;

/**
 * Cola enlazada (primero en entrar, primero en salir) hecha con nodos propios.
 * Tiene una referencia al frente y otra al final, por eso añadir y retirar
 * no necesitan recorrer la cola. No usa ninguna colección de java.util.
 */
public class ColaEnlazada<T> {

    private Nodo<T> frente;
    private Nodo<T> fin;
    private int tamano;

    public ColaEnlazada() {
        frente = null;
        fin = null;
        tamano = 0;
    }

    /** Añade un elemento al final de la cola. */
    public void encolar(T elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("No se puede añadir un elemento vacío a la cola.");
        }
        Nodo<T> nuevo = new Nodo<>(elemento);
        if (estaVacia()) {
            frente = nuevo;          // si estaba vacía, el nuevo nodo es el frente
        } else {
            fin.setSiguiente(nuevo); // si no, se engancha detrás del último
        }
        fin = nuevo;
        tamano++;
    }

    /** Retira y devuelve el elemento del frente. */
    public T desencolar() {
        if (estaVacia()) {
            throw new IllegalStateException("La cola está vacía.");
        }
        T dato = frente.getDato();
        frente = frente.getSiguiente();
        if (frente == null) {
            fin = null;              // la cola quedó vacía
        }
        tamano--;
        return dato;
    }

    /** Devuelve el elemento del frente sin retirarlo. */
    public T frente() {
        if (estaVacia()) {
            throw new IllegalStateException("La cola está vacía.");
        }
        return frente.getDato();
    }

    public boolean estaVacia() {
        return frente == null;
    }

    public int tamano() {
        return tamano;
    }

    /**
     * Copia los elementos, del frente al final, en el arreglo recibido
     * (se usa para dibujar la cola en pantalla).
     */
    public T[] aArreglo(T[] arreglo) {
        int i = 0;
        Nodo<T> actual = frente;
        while (actual != null) {
            arreglo[i] = actual.getDato();
            actual = actual.getSiguiente();
            i++;
        }
        return arreglo;
    }

    @Override
    public String toString() {
        String texto = "frente -> ";
        Nodo<T> actual = frente;
        while (actual != null) {
            texto += actual.getDato() + " -> ";
            actual = actual.getSiguiente();
        }
        return texto + "null";
    }
}
