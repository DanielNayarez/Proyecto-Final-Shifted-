// CATALOGO: el TDA (Tipo de Dato Abstracto) del proyecto.
// Quien lo usa solo conoce las operaciones (agregar, buscar, eliminar), no como se guardan los autos.
// Por dentro usa un ARREGLO que crece solo cuando se llena (arreglo dinamico).
public class Catalogo {

    private Vehiculo[] autos = new Vehiculo[5];   // arreglo: guarda REFERENCIAS a los autos
    private int cantidad = 0;                     // cuantos autos hay realmente

    // Agrega un auto. Devuelve false si ya existe uno con ese id.
    public boolean agregarAuto(Vehiculo auto) {
        if (buscarPorId(auto.getId()) != null) {
            return false;
        }
        if (cantidad == autos.length) {
            crecer();
        }
        autos[cantidad] = auto;
        cantidad++;
        return true;
    }

    // Si el arreglo se llena, se crea otro del doble de tamanio y se copian las referencias.
    private void crecer() {
        Vehiculo[] nuevo = new Vehiculo[autos.length * 2];
        for (int i = 0; i < cantidad; i++) {
            nuevo[i] = autos[i];
        }
        autos = nuevo;
    }

    // Busca por id recorriendo el arreglo: O(n). Devuelve null si no existe.
    public Vehiculo buscarPorId(int id) {
        for (int i = 0; i < cantidad; i++) {
            if (autos[i].getId() == id) {
                return autos[i];
            }
        }
        return null;
    }

    // Quita el auto y mueve los siguientes una posicion a la izquierda: O(n).
    public Vehiculo eliminarAuto(int id) {
        for (int i = 0; i < cantidad; i++) {
            if (autos[i].getId() == id) {
                Vehiculo quitado = autos[i];
                for (int j = i; j < cantidad - 1; j++) {
                    autos[j] = autos[j + 1];
                }
                autos[cantidad - 1] = null;   // ya nadie lo apunta desde aqui
                cantidad--;
                return quitado;
            }
        }
        return null;
    }

    public int getCantidad() { return cantidad; }

    public Vehiculo getAuto(int posicion) { return autos[posicion]; }

    // Copia las referencias a un arreglo del tamanio exacto.
    // Se usa para ordenar y buscar sin alterar el orden del catalogo.
    public Vehiculo[] copiarAArreglo() {
        Vehiculo[] copia = new Vehiculo[cantidad];
        for (int i = 0; i < cantidad; i++) {
            copia[i] = autos[i];
        }
        return copia;
    }
}
