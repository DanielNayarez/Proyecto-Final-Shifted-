// COLA (Queue): estructura FIFO, "el primero en llegar es el primero en salir".
// Es generica y esta hecha con nodos enlazados.
public class Cola<T> {

    private Nodo<T> frente;   // el siguiente en salir
    private Nodo<T> fin;      // el ultimo en llegar
    private int tamanio;

    // Agrega al final de la cola: O(1).
    public void encolar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (fin == null) {
            frente = nuevo;
            fin = nuevo;
        } else {
            fin.setSiguiente(nuevo);
            fin = nuevo;
        }
        tamanio++;
    }

    // Saca el primero de la cola y lo devuelve (null si esta vacia): O(1).
    public T desencolar() {
        if (frente == null) {
            return null;
        }
        T dato = frente.getDato();
        frente = frente.getSiguiente();
        if (frente == null) {
            fin = null;
        }
        tamanio--;
        return dato;
    }

    public boolean estaVacia() { return tamanio == 0; }
    public int tamanio() { return tamanio; }

    // Devuelve un texto con la cola de adelante hacia atras, sin sacar a nadie.
    public String comoTexto() {
        if (frente == null) {
            return "  (cola vacia)\n";
        }
        String texto = "";
        Nodo<T> actual = frente;
        int posicion = 1;
        while (actual != null) {
            texto = texto + "  " + posicion + ". " + actual.getDato() + "\n";
            actual = actual.getSiguiente();
            posicion++;
        }
        return texto;
    }
}
