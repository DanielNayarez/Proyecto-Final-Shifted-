// AUTOGASOLINA: hereda todo de Vehiculo y agrega la capacidad del tanque.
public class AutoGasolina extends Vehiculo {

    private double capacidadTanque; // en litros

    public AutoGasolina(int id, String modelo, int anio, int kilometraje, double precio, double capacidadTanque) {
        super(id, modelo, anio, kilometraje, precio); // llama al constructor de Vehiculo
        this.capacidadTanque = capacidadTanque;
    }

    public double getCapacidadTanque() { return capacidadTanque; }

    public String tipo() { return "Gasolina"; }
}
