// LISTASIMPLE: lista enlazada hecha a mano, generica.
// Cada nodo apunta solo al siguiente. Se recorre de principio a fin.
public class ListaSimple<T> {

    private Nodo<T> cabeza;   // primer nodo de la lista
    private int tamanio;

    public ListaSimple() {
        cabeza = null;
        tamanio = 0;
    }

    // Agrega al final. Recorre toda la lista para llegar al ultimo nodo: O(n).
    public void agregarAlFinal(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (cabeza == null) {
            cabeza = nuevo;
        } else {
            Nodo<T> actual = cabeza;
            while (actual.getSiguiente() != null) {
                actual = actual.getSiguiente();
            }
            actual.setSiguiente(nuevo);
        }
        tamanio++;
    }

    // Devuelve el dato en la posicion indicada (0 es el primero), o null si no existe. O(n).
    public T obtener(int indice) {
        if (indice < 0 || indice >= tamanio) {
            return null;
        }
        Nodo<T> actual = cabeza;
        for (int i = 0; i < indice; i++) {
            actual = actual.getSiguiente();
        }
        return actual.getDato();
    }

    // Dice si el MISMO objeto esta en la lista (compara con ==, es decir, por direccion).
    public boolean contiene(T dato) {
        Nodo<T> actual = cabeza;
        while (actual != null) {
            if (actual.getDato() == dato) {
                return true;
            }
            actual = actual.getSiguiente();
        }
        return false;
    }

    // Quita el nodo que guarda ese objeto: el nodo anterior pasa a apuntar al siguiente.
    public boolean eliminar(T dato) {
        Nodo<T> anterior = null;
        Nodo<T> actual = cabeza;
        while (actual != null) {
            if (actual.getDato() == dato) {
                if (anterior == null) {
                    cabeza = actual.getSiguiente();       // era el primero
                } else {
                    anterior.setSiguiente(actual.getSiguiente());
                }
                tamanio--;
                return true;
            }
            anterior = actual;
            actual = actual.getSiguiente();
        }
        return false;
    }

    public int tamanio() { return tamanio; }

    // Modo Debug: devuelve un texto con la direccion de cada nodo, a quien apunta y la direccion de su dato.
    public String depurar() {
        if (cabeza == null) {
            return "  (lista vacia)\n";
        }
        String texto = "";
        Nodo<T> actual = cabeza;
        while (actual != null) {
            String siguiente = "null";
            if (actual.getSiguiente() != null) {
                siguiente = actual.getSiguiente().direccion();
            }
            texto = texto + "  " + actual.direccion() + " | siguiente=" + siguiente
                    + " | dato en @" + Integer.toHexString(System.identityHashCode(actual.getDato()))
                    + " = " + actual.getDato() + "\n";
            actual = actual.getSiguiente();
        }
        return texto;
    }
}
