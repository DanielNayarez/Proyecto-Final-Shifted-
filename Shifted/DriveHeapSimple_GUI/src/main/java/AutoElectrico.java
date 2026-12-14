// AUTOELECTRICO: hereda todo de Vehiculo y agrega la autonomia de la bateria.
public class AutoElectrico extends Vehiculo {

    private int autonomiaKm;

    public AutoElectrico(int id, String modelo, int anio, int kilometraje, double precio, int autonomiaKm) {
        super(id, modelo, anio, kilometraje, precio);
        this.autonomiaKm = autonomiaKm;
    }

    public int getAutonomiaKm() { return autonomiaKm; }

    public String tipo() { return "Electrico"; }
}
