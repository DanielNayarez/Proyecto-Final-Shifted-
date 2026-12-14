// BUSQUEDAS: busqueda lineal y busqueda binaria de un vehiculo por id.
// Despues de cada busqueda, la variable "comparaciones" dice cuantas comparaciones hizo.
public class Busquedas {

    public static int comparaciones = 0;

    // LINEAL: revisa uno por uno desde el inicio. O(n). Funciona con el arreglo en cualquier orden.
    public static int lineal(Vehiculo[] arreglo, int id) {
        comparaciones = 0;
        for (int i = 0; i < arreglo.length; i++) {
            comparaciones++;
            if (arreglo[i].getId() == id) {
                return i;
            }
        }
        return -1;   // -1 significa "no encontrado"
    }

    // BINARIA: mira el elemento del medio y descarta una mitad en cada paso. O(log n).
    // IMPORTANTE: el arreglo debe estar ORDENADO por id, si no, no funciona.
    public static int binaria(Vehiculo[] arreglo, int id) {
        comparaciones = 0;
        int bajo = 0;
        int alto = arreglo.length - 1;
        while (bajo <= alto) {
            int medio = (bajo + alto) / 2;
            comparaciones++;
            if (arreglo[medio].getId() == id) {
                return medio;
            } else if (arreglo[medio].getId() < id) {
                bajo = medio + 1;    // el id esta en la mitad derecha
            } else {
                alto = medio - 1;    // el id esta en la mitad izquierda
            }
        }
        return -1;
    }
}
