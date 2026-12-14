// USUARIO: cliente o vendedor.
// Sus listas guardan REFERENCIAS a los autos del catalogo, no copias.
// Por eso, si el precio de un auto cambia, el usuario lo ve al instante (garaje compartido).
public class Usuario {

    private String nombre;
    private double credito;
    private ListaSimple<Vehiculo> favoritos = new ListaSimple<>();
    private ListaSimple<Vehiculo> propios = new ListaSimple<>();

    public Usuario(String nombre, double credito) {
        this.nombre = nombre;
        this.credito = credito;
    }

    public String getNombre() { return nombre; }
    public double getCredito() { return credito; }
    public void setCredito(double credito) { this.credito = credito; }
    public ListaSimple<Vehiculo> getFavoritos() { return favoritos; }
    public ListaSimple<Vehiculo> getPropios() { return propios; }

    public String toString() {
        return nombre + " (credito: $" + String.format("%,.0f", credito) + ")";
    }
}
