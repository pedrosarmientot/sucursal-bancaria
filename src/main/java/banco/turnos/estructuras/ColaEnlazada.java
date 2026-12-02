package banco.turnos.estructuras;

public class ColaEnlazada<T> {
    private Nodo<T> frente;
    private Nodo<T> fin;
    private int tamano;

    public ColaEnlazada() {
        frente = null;
        fin = null;
        tamano = 0;
    }

    public void encolar(T elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("No se puede añadir un elemento vacío a la cola.");
        }
        Nodo<T> nuevo = new Nodo<>(elemento);
        if (estaVacia()) {
            frente = nuevo;
        } else {
            fin.setSiguiente(nuevo);
        }
        fin = nuevo;
        tamano++;
    }

    public T desencolar() {
        if (estaVacia()) {
            throw new IllegalStateException("La cola está vacía.");
        }
        T dato = frente.getDato();
        frente = frente.getSiguiente();
        if (frente == null) {
            fin = null;
        }
        tamano--;
        return dato;
    }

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
