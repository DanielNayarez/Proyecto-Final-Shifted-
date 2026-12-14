// ORDENAMIENTOS: tres algoritmos clasicos para ordenar un arreglo de vehiculos.
// Ordenar solo cambia de lugar las REFERENCIAS dentro del arreglo; los autos no se copian.
// Cada metodo devuelve cuantas comparaciones hizo, para comparar su eficiencia.
public class Ordenamientos {

    // criterio: 1 = precio, 2 = anio, 3 = kilometraje, 4 = id
    // Devuelve un numero negativo si a va antes que b, 0 si son iguales, positivo si a va despues.
    private static int comparar(Vehiculo a, Vehiculo b, int criterio) {
        if (criterio == 1) {
            return Double.compare(a.getPrecio(), b.getPrecio());
        } else if (criterio == 2) {
            return Integer.compare(a.getAnio(), b.getAnio());
        } else if (criterio == 3) {
            return Integer.compare(a.getKilometraje(), b.getKilometraje());
        } else {
            return Integer.compare(a.getId(), b.getId());
        }
    }

    // BURBUJA: compara cada par de vecinos y los intercambia si estan al reves. O(n^2).
    public static int burbuja(Vehiculo[] arreglo, int criterio) {
        int comparaciones = 0;
        for (int i = 0; i < arreglo.length - 1; i++) {
            for (int j = 0; j < arreglo.length - 1 - i; j++) {
                comparaciones++;
                if (comparar(arreglo[j], arreglo[j + 1], criterio) > 0) {
                    Vehiculo temporal = arreglo[j];
                    arreglo[j] = arreglo[j + 1];
                    arreglo[j + 1] = temporal;
                }
            }
        }
        return comparaciones;
    }

    // SELECCION: busca el menor de lo que falta y lo pone en su lugar. O(n^2).
    public static int seleccion(Vehiculo[] arreglo, int criterio) {
        int comparaciones = 0;
        for (int i = 0; i < arreglo.length - 1; i++) {
            int menor = i;
            for (int j = i + 1; j < arreglo.length; j++) {
                comparaciones++;
                if (comparar(arreglo[j], arreglo[menor], criterio) < 0) {
                    menor = j;
                }
            }
            Vehiculo temporal = arreglo[i];
            arreglo[i] = arreglo[menor];
            arreglo[menor] = temporal;
        }
        return comparaciones;
    }

    // INSERCION: toma cada elemento y lo mete en su lugar entre los que ya estan ordenados. O(n^2).
    public static int insercion(Vehiculo[] arreglo, int criterio) {
        int comparaciones = 0;
        for (int i = 1; i < arreglo.length; i++) {
            Vehiculo clave = arreglo[i];
            int j = i - 1;
            while (j >= 0) {
                comparaciones++;
                if (comparar(arreglo[j], clave, criterio) > 0) {
                    arreglo[j + 1] = arreglo[j];   // desplaza a la derecha
                    j--;
                } else {
                    break;
                }
            }
            arreglo[j + 1] = clave;
        }
        return comparaciones;
    }
}
