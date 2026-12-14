// NODO: la pieza basica de las listas enlazadas.
// Es GENERICO: <T> significa "un tipo que se decide al usarlo" (Nodo<Vehiculo>, Nodo<Solicitud>...).
// Cada nodo guarda un dato y la direccion del siguiente nodo.
public class Nodo<T> {

    private T dato;
    private Nodo<T> siguiente;

    public Nodo(T dato) {
        this.dato = dato;
        this.siguiente = null;
    }

    public T getDato() { return dato; }
    public Nodo<T> getSiguiente() { return siguiente; }
    public void setSiguiente(Nodo<T> siguiente) { this.siguiente = siguiente; }

    // Direccion "teorica" del nodo, para el Modo Debug.
    public String direccion() {
        return "Nodo@" + Integer.toHexString(System.identityHashCode(this));
    }
}
