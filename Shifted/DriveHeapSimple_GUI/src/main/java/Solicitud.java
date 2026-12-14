// SOLICITUD: una peticion de compra (quien la pide y que auto quiere).
// Estas solicitudes se guardan en una Cola, y se atienden en orden de llegada.
public class Solicitud {

    private Usuario comprador;
    private Vehiculo vehiculo;

    public Solicitud(Usuario comprador, Vehiculo vehiculo) {
        this.comprador = comprador;
        this.vehiculo = vehiculo;
    }

    public Usuario getComprador() { return comprador; }
    public Vehiculo getVehiculo() { return vehiculo; }

    public String toString() {
        return comprador.getNombre() + " quiere el " + vehiculo.getModelo();
    }
}
