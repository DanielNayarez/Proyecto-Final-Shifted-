import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// BASEDATOS: guarda y recupera los datos en SQLite (un archivo llamado driveheap.db).
// Idea simple: GUARDAR TODO de una vez (borra las tablas y las vuelve a llenar)
// y CARGAR TODO al abrir el programa. Solo se usan 3 tipos de SQL: SELECT, INSERT y DELETE.
public class BaseDatos {

    private static final String URL = "jdbc:sqlite:driveheap.db";

    // Abre una conexion con el archivo de la base de datos (lo crea si no existe).
    private static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    // Crea las 3 tablas si todavia no existen.
    public static void crearTablas() throws SQLException {
        try (Connection c = conectar(); Statement s = c.createStatement()) {
            // "extra" guarda la capacidad del tanque (gasolina) o la autonomia (electrico).
            s.execute("CREATE TABLE IF NOT EXISTS vehiculo (id INTEGER, tipo TEXT, modelo TEXT, anio INTEGER, "
                    + "kilometraje INTEGER, precio REAL, vendido INTEGER, extra REAL)");
            s.execute("CREATE TABLE IF NOT EXISTS usuario (nombre TEXT, credito REAL)");
            // "clase" vale F si el vehiculo es favorito del usuario, o P si es de su propiedad.
            s.execute("CREATE TABLE IF NOT EXISTS relacion (usuario TEXT, vehiculo_id INTEGER, clase TEXT)");
        }
    }

    // Guarda todo: vehiculos, usuarios y sus favoritos/propios.
    public static void guardarTodo(Catalogo catalogo, Usuario[] usuarios, int cantidadUsuarios) throws SQLException {
        try (Connection c = conectar();
             Statement s = c.createStatement();
             PreparedStatement pv = c.prepareStatement("INSERT INTO vehiculo (id, tipo, modelo, anio, kilometraje, "
                     + "precio, vendido, extra) VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
             PreparedStatement pu = c.prepareStatement("INSERT INTO usuario (nombre, credito) VALUES (?, ?)");
             PreparedStatement pr = c.prepareStatement("INSERT INTO relacion (usuario, vehiculo_id, clase) VALUES (?, ?, ?)")) {

            c.setAutoCommit(false);   // transaccion: o se guarda todo junto, o no se guarda nada

            s.execute("DELETE FROM relacion");
            s.execute("DELETE FROM vehiculo");
            s.execute("DELETE FROM usuario");

            // 1) vehiculos
            for (int i = 0; i < catalogo.getCantidad(); i++) {
                Vehiculo v = catalogo.getAuto(i);
                pv.setInt(1, v.getId());
                if (v instanceof AutoGasolina) {
                    AutoGasolina g = (AutoGasolina) v;
                    pv.setString(2, "G");
                    pv.setDouble(8, g.getCapacidadTanque());
                } else {
                    AutoElectrico e = (AutoElectrico) v;
                    pv.setString(2, "E");
                    pv.setDouble(8, e.getAutonomiaKm());
                }
                pv.setString(3, v.getModelo());
                pv.setInt(4, v.getAnio());
                pv.setInt(5, v.getKilometraje());
                pv.setDouble(6, v.getPrecio());
                pv.setInt(7, v.isVendido() ? 1 : 0);
                pv.executeUpdate();
            }

            // 2) usuarios y 3) sus favoritos y autos comprados
            for (int i = 0; i < cantidadUsuarios; i++) {
                Usuario u = usuarios[i];
                pu.setString(1, u.getNombre());
                pu.setDouble(2, u.getCredito());
                pu.executeUpdate();

                for (int j = 0; j < u.getFavoritos().tamanio(); j++) {
                    pr.setString(1, u.getNombre());
                    pr.setInt(2, u.getFavoritos().obtener(j).getId());
                    pr.setString(3, "F");
                    pr.executeUpdate();
                }
                for (int j = 0; j < u.getPropios().tamanio(); j++) {
                    pr.setString(1, u.getNombre());
                    pr.setInt(2, u.getPropios().obtener(j).getId());
                    pr.setString(3, "P");
                    pr.executeUpdate();
                }
            }

            c.commit();   // confirma todos los cambios
        }
    }

    // Carga todo en las estructuras que recibe. Devuelve cuantos usuarios cargo.
    // Los favoritos y propios se enlazan a los MISMOS objetos del catalogo (no a copias).
    public static int cargarTodo(Catalogo catalogo, Usuario[] usuarios) throws SQLException {
        int cantidad = 0;
        try (Connection c = conectar(); Statement s = c.createStatement()) {

            // 1) vehiculos: cada fila se convierte en UN objeto nuevo
            ResultSet rs = s.executeQuery("SELECT * FROM vehiculo ORDER BY rowid");
            while (rs.next()) {
                int id = rs.getInt("id");
                String modelo = rs.getString("modelo");
                int anio = rs.getInt("anio");
                int km = rs.getInt("kilometraje");
                double precio = rs.getDouble("precio");
                double extra = rs.getDouble("extra");
                Vehiculo v;
                if (rs.getString("tipo").equals("G")) {
                    v = new AutoGasolina(id, modelo, anio, km, precio, extra);
                } else {
                    v = new AutoElectrico(id, modelo, anio, km, precio, (int) extra);
                }
                v.setVendido(rs.getInt("vendido") == 1);
                catalogo.agregarAuto(v);
            }
            rs.close();

            // 2) usuarios
            rs = s.executeQuery("SELECT * FROM usuario ORDER BY rowid");
            while (rs.next()) {
                usuarios[cantidad] = new Usuario(rs.getString("nombre"), rs.getDouble("credito"));
                cantidad++;
            }
            rs.close();

            // 3) favoritos y propios: se busca al usuario y al vehiculo y se guarda la referencia
            rs = s.executeQuery("SELECT * FROM relacion ORDER BY rowid");
            while (rs.next()) {
                Usuario u = buscarUsuario(usuarios, cantidad, rs.getString("usuario"));
                Vehiculo v = catalogo.buscarPorId(rs.getInt("vehiculo_id"));
                if (u != null && v != null) {
                    if (rs.getString("clase").equals("F")) {
                        u.getFavoritos().agregarAlFinal(v);
                    } else {
                        u.getPropios().agregarAlFinal(v);
                    }
                }
            }
            rs.close();
        }
        return cantidad;
    }

    private static Usuario buscarUsuario(Usuario[] usuarios, int cantidad, String nombre) {
        for (int i = 0; i < cantidad; i++) {
            if (usuarios[i].getNombre().equals(nombre)) {
                return usuarios[i];
            }
        }
        return null;
    }
}
