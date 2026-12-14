// VEHICULO: clase base de todos los autos del catalogo.
// Es abstracta: no se puede crear un "Vehiculo" suelto, solo un AutoGasolina o un AutoElectrico.
public abstract class Vehiculo {

    // Atributos PRIMITIVOS (int, double, boolean): su valor vive dentro del objeto.
    private int id;
    private int anio;
    private int kilometraje;
    private double precio;
    private boolean vendido;

    // Atributo de REFERENCIA (String): guarda la direccion de otro objeto.
    private String modelo;

    public Vehiculo(int id, String modelo, int anio, int kilometraje, double precio) {
        this.id = id;
        this.modelo = modelo;
        this.anio = anio;
        this.kilometraje = kilometraje;
        this.precio = precio;
        this.vendido = false;
    }

    // Cada clase hija decide que tipo de vehiculo es.
    public abstract String tipo();

    // Muestra la "direccion" del objeto en el Heap (sirve para el Modo Debug).
    public String direccion() {
        return getClass().getSimpleName() + "@" + Integer.toHexString(System.identityHashCode(this));
    }

    public int getId() { return id; }
    public String getModelo() { return modelo; }
    public int getAnio() { return anio; }
    public int getKilometraje() { return kilometraje; }
    public double getPrecio() { return precio; }
    public boolean isVendido() { return vendido; }

    public void setPrecio(double precio) { this.precio = precio; }
    public void setVendido(boolean vendido) { this.vendido = vendido; }

    public String toString() {
        String texto = "#" + id + " Toyota " + modelo + " " + anio + " (" + tipo() + ") "
                + kilometraje + " km, $" + String.format("%,.0f", precio);
        if (vendido) {
            texto = texto + " [VENDIDO]";
        }
        return texto;
    }
}
