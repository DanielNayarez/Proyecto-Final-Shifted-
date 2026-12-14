import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

// VENTANA: la interfaz grafica (Swing). Hace lo mismo que hacia el menu de consola:
// cada boton llama a un metodo que usa las estructuras de datos (Catalogo, ListaSimple, Cola...).
// Despues de cada cambio, se guarda en la base de datos con guardar().
public class Ventana extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;   // lo pide JFrame; se puede ignorar

    // ------------------------------------------------------------ datos del programa
    private Catalogo catalogo = new Catalogo();
    private Usuario[] usuarios = new Usuario[20];
    private int cantidadUsuarios = 0;
    private Usuario actual;                                // usuario que esta usando el programa
    private Cola<Solicitud> cola = new Cola<>();           // solicitudes de compra pendientes
    private Transaccion transaccion = new Transaccion();
    private boolean usarBase = true;                       // false si la base de datos no se pudo abrir

    // ------------------------------------------------------------ componentes de la ventana
    private DefaultListModel<String> modeloLista = new DefaultListModel<>();
    private JList<String> lista = new JList<>(modeloLista);   // muestra los vehiculos
    private JTextArea salida = new JTextArea();               // muestra los resultados
    private JComboBox<String> comboUsuarios = new JComboBox<>();
    private JLabel etiquetaCredito = new JLabel();

    public Ventana() {
        super("DriveHeap - Catalogo Toyota seminuevos");
        cargarDatos();
        construirVentana();
        actualizarTodo();
        escribir("Bienvenido. Selecciona un vehiculo de la lista y usa los botones de la derecha.");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 680);
        setLocationRelativeTo(null);   // centrada en la pantalla
    }

    // ------------------------------------------------------------ datos: base de datos y ejemplo

    // Intenta cargar todo desde la base de datos. Si es la primera vez (no hay usuarios), carga el ejemplo.
    private void cargarDatos() {
        try {
            BaseDatos.crearTablas();
            cantidadUsuarios = BaseDatos.cargarTodo(catalogo, usuarios);
        } catch (SQLException e) {
            usarBase = false;
            catalogo = new Catalogo();
            usuarios = new Usuario[20];
            cantidadUsuarios = 0;
            JOptionPane.showMessageDialog(null, "No se pudo abrir la base de datos.\n"
                    + "El programa funcionara pero no guardara los cambios.\n\n" + e.getMessage());
        }
        if (cantidadUsuarios == 0) {
            cargarDatosIniciales();
            guardar();
        }
        actual = usuarios[0];
    }

    private void cargarDatosIniciales() {
        catalogo.agregarAuto(new AutoGasolina(105, "Corolla", 2019, 45000, 250000, 50));
        catalogo.agregarAuto(new AutoGasolina(101, "Camry", 2020, 30000, 380000, 60));
        catalogo.agregarAuto(new AutoElectrico(103, "bZ4X", 2023, 8000, 690000, 500));
        catalogo.agregarAuto(new AutoGasolina(104, "RAV4", 2018, 72000, 310000, 55));
        catalogo.agregarAuto(new AutoGasolina(102, "Yaris", 2021, 25000, 210000, 42));

        Usuario ana = new Usuario("Ana", 400000);
        Usuario luis = new Usuario("Luis", 150000);
        usuarios[0] = ana;
        usuarios[1] = luis;
        cantidadUsuarios = 2;
        actual = ana;

        // Los dos guardan la MISMA referencia al Corolla (garaje compartido).
        Vehiculo corolla = catalogo.buscarPorId(105);
        ana.getFavoritos().agregarAlFinal(corolla);
        luis.getFavoritos().agregarAlFinal(corolla);
    }

    // Guarda todo en la base de datos (si esta disponible).
    private void guardar() {
        if (!usarBase) {
            return;
        }
        try {
            BaseDatos.guardarTodo(catalogo, usuarios, cantidadUsuarios);
        } catch (SQLException e) {
            escribir("ERROR al guardar en la base de datos: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------ construccion de la ventana

    private void construirVentana() {
        setLayout(new BorderLayout());

        // Arriba: selector de usuario
        JPanel arriba = new JPanel();
        arriba.add(new JLabel("Usuario actual:"));
        for (int i = 0; i < cantidadUsuarios; i++) {
            comboUsuarios.addItem(usuarios[i].getNombre());
        }
        comboUsuarios.setActionCommand("usuario");
        comboUsuarios.addActionListener(this);
        arriba.add(comboUsuarios);
        arriba.add(etiquetaCredito);
        add(arriba, BorderLayout.NORTH);

        // Izquierda: lista de vehiculos
        lista.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane panelLista = new JScrollPane(lista);
        panelLista.setPreferredSize(new Dimension(520, 400));
        add(panelLista, BorderLayout.WEST);

        // Centro: texto con los resultados
        salida.setEditable(false);
        salida.setFont(new Font("Monospaced", Font.PLAIN, 12));
        add(new JScrollPane(salida), BorderLayout.CENTER);

        // Derecha: botones
        JPanel botones = new JPanel(new GridLayout(0, 1, 5, 5));
        botones.add(crearBoton("Agregar vehiculo", "agregar"));
        botones.add(crearBoton("Eliminar seleccionado", "eliminar"));
        botones.add(crearBoton("Cambiar precio", "precio"));
        botones.add(crearBoton("Ordenar catalogo", "ordenar"));
        botones.add(crearBoton("Buscar por id", "buscar"));
        botones.add(crearBoton("Marcar como favorito", "favorito"));
        botones.add(crearBoton("Ver favoritos y compras", "verFavoritos"));
        botones.add(crearBoton("Solicitar compra", "solicitar"));
        botones.add(crearBoton("Atender siguiente solicitud", "atender"));
        botones.add(crearBoton("Ver cola de solicitudes", "verCola"));
        botones.add(crearBoton("Modo debug (direcciones)", "debug"));
        botones.add(crearBoton("Limpiar pantalla", "limpiar"));
        botones.add(crearBoton("Reiniciar datos de ejemplo", "reiniciar"));
        add(botones, BorderLayout.EAST);
    }

    private JButton crearBoton(String texto, String comando) {
        JButton boton = new JButton(texto);
        boton.setActionCommand(comando);   // nombre interno del boton
        boton.addActionListener(this);     // avisa a esta ventana cuando se pulsa
        return boton;
    }

    // Se ejecuta cada vez que se pulsa un boton: revisa cual fue y llama al metodo correspondiente.
    public void actionPerformed(ActionEvent e) {
        String comando = e.getActionCommand();
        if (comando.equals("agregar")) {
            agregarVehiculo();
        } else if (comando.equals("eliminar")) {
            eliminarVehiculo();
        } else if (comando.equals("precio")) {
            cambiarPrecio();
        } else if (comando.equals("ordenar")) {
            ordenarCatalogo();
        } else if (comando.equals("buscar")) {
            buscarPorId();
        } else if (comando.equals("favorito")) {
            marcarFavorito();
        } else if (comando.equals("verFavoritos")) {
            verFavoritos();
        } else if (comando.equals("solicitar")) {
            solicitarCompra();
        } else if (comando.equals("atender")) {
            atenderSolicitud();
        } else if (comando.equals("verCola")) {
            verCola();
        } else if (comando.equals("debug")) {
            modoDebug();
        } else if (comando.equals("limpiar")) {
            salida.setText("");
        } else if (comando.equals("reiniciar")) {
            reiniciarDatos();
        } else if (comando.equals("usuario")) {
            cambiarUsuario();
        }
    }

    // ------------------------------------------------------------ acciones del catalogo

    private void agregarVehiculo() {
        String[] tipos = {"Gasolina", "Electrico"};
        int tipo = elegir("Tipo de vehiculo:", tipos);
        if (tipo < 0) {
            return;
        }
        Integer id = pedirEntero("Id:");
        if (id == null) {
            return;
        }
        String modelo = pedirTexto("Modelo:");
        if (modelo == null) {
            return;
        }
        Integer anio = pedirEntero("Anio:");
        if (anio == null) {
            return;
        }
        Integer km = pedirEntero("Kilometraje:");
        if (km == null) {
            return;
        }
        Double precio = pedirDecimal("Precio:");
        if (precio == null) {
            return;
        }
        Vehiculo nuevo;
        if (tipo == 0) {
            Double tanque = pedirDecimal("Capacidad del tanque (litros):");
            if (tanque == null) {
                return;
            }
            nuevo = new AutoGasolina(id, modelo, anio, km, precio, tanque);
        } else {
            Integer autonomia = pedirEntero("Autonomia (km):");
            if (autonomia == null) {
                return;
            }
            nuevo = new AutoElectrico(id, modelo, anio, km, precio, autonomia);
        }
        if (catalogo.agregarAuto(nuevo)) {
            guardar();
            actualizarTodo();
            escribir("Agregado: " + nuevo);
            escribir("  Nuevo objeto en el Heap: " + nuevo.direccion());
        } else {
            mensaje("Ya existe un vehiculo con ese id.");
        }
    }

    private void eliminarVehiculo() {
        Vehiculo v = seleccionado();
        if (v == null) {
            return;
        }
        if (v.isVendido()) {
            mensaje("No se puede eliminar un vehiculo ya vendido.");
            return;
        }
        catalogo.eliminarAuto(v.getId());
        for (int i = 0; i < cantidadUsuarios; i++) {
            usuarios[i].getFavoritos().eliminar(v);   // tambien se quita de los favoritos
        }
        guardar();
        actualizarTodo();
        escribir("Eliminado: " + v.getModelo());
        escribir("  Sin referencias que lo apunten, el Garbage Collector podra liberar " + v.direccion());
    }

    // Demuestra las referencias compartidas: se cambia UN objeto y todos lo ven.
    private void cambiarPrecio() {
        Vehiculo v = seleccionado();
        if (v == null) {
            return;
        }
        Double nuevoPrecio = pedirDecimal("Nuevo precio de " + v.getModelo() + ":");
        if (nuevoPrecio == null) {
            return;
        }
        v.setPrecio(nuevoPrecio);
        guardar();
        actualizarTodo();
        escribir("Precio cambiado en el objeto " + v.direccion());
        for (int i = 0; i < cantidadUsuarios; i++) {
            if (usuarios[i].getFavoritos().contiene(v)) {
                escribir("  Favorito de " + usuarios[i].getNombre() + " ahora muestra: " + v);
            }
        }
    }

    // ------------------------------------------------------------ ordenar y buscar

    private void ordenarCatalogo() {
        String[] criterios = {"Precio", "Anio", "Kilometraje", "Id"};
        int criterio = elegir("Ordenar por:", criterios);
        if (criterio < 0) {
            return;
        }
        String[] algoritmos = {"Burbuja", "Seleccion", "Insercion"};
        int algoritmo = elegir("Algoritmo:", algoritmos);
        if (algoritmo < 0) {
            return;
        }
        Vehiculo[] copia = catalogo.copiarAArreglo();   // se ordena una copia de las referencias
        int comparaciones;
        if (algoritmo == 0) {
            comparaciones = Ordenamientos.burbuja(copia, criterio + 1);
        } else if (algoritmo == 1) {
            comparaciones = Ordenamientos.seleccion(copia, criterio + 1);
        } else {
            comparaciones = Ordenamientos.insercion(copia, criterio + 1);
        }
        escribir("Orden por " + criterios[criterio] + " con " + algoritmos[algoritmo] + ":");
        for (int i = 0; i < copia.length; i++) {
            escribir("  " + copia[i]);
        }
        escribir("Comparaciones realizadas: " + comparaciones);
        escribir("(El catalogo original no cambio: solo se ordeno una copia de las referencias.)");
    }

    private void buscarPorId() {
        Integer id = pedirEntero("Id a buscar:");
        if (id == null) {
            return;
        }
        Vehiculo[] arreglo = catalogo.copiarAArreglo();

        int posicion = Busquedas.lineal(arreglo, id);
        escribir("Busqueda LINEAL : " + resultado(arreglo, posicion) + " (comparaciones: " + Busquedas.comparaciones + ")");

        Ordenamientos.insercion(arreglo, 4);   // la binaria necesita el arreglo ordenado por id
        posicion = Busquedas.binaria(arreglo, id);
        escribir("Busqueda BINARIA: " + resultado(arreglo, posicion) + " (comparaciones: " + Busquedas.comparaciones + ")");
    }

    private String resultado(Vehiculo[] arreglo, int posicion) {
        if (posicion == -1) {
            return "no encontrado";
        }
        return "encontrado -> " + arreglo[posicion];
    }

    // ------------------------------------------------------------ favoritos y usuario

    private void marcarFavorito() {
        Vehiculo v = seleccionado();
        if (v == null) {
            return;
        }
        if (actual.getFavoritos().contiene(v)) {
            mensaje("Ese vehiculo ya es favorito de " + actual.getNombre() + ".");
            return;
        }
        actual.getFavoritos().agregarAlFinal(v);
        guardar();
        escribir("Favorito guardado. Se guardo la REFERENCIA (" + v.direccion() + "), no una copia.");
    }

    private void verFavoritos() {
        escribir("Favoritos de " + actual.getNombre() + ":");
        if (actual.getFavoritos().tamanio() == 0) {
            escribir("  (ninguno)");
        }
        for (int i = 0; i < actual.getFavoritos().tamanio(); i++) {
            escribir("  " + actual.getFavoritos().obtener(i));
        }
        escribir("Autos comprados por " + actual.getNombre() + ":");
        if (actual.getPropios().tamanio() == 0) {
            escribir("  (ninguno)");
        }
        for (int i = 0; i < actual.getPropios().tamanio(); i++) {
            escribir("  " + actual.getPropios().obtener(i));
        }
    }

    private void cambiarUsuario() {
        int posicion = comboUsuarios.getSelectedIndex();
        if (posicion >= 0 && posicion < cantidadUsuarios) {
            actual = usuarios[posicion];
            actualizarCredito();
            escribir("Ahora el usuario actual es " + actual.getNombre() + ".");
        }
    }

    // ------------------------------------------------------------ cola de solicitudes y compra

    private void solicitarCompra() {
        Vehiculo v = seleccionado();
        if (v == null) {
            return;
        }
        if (v.isVendido()) {
            mensaje("Ese vehiculo ya fue vendido.");
            return;
        }
        cola.encolar(new Solicitud(actual, v));
        escribir("Solicitud agregada: " + actual.getNombre() + " quiere el " + v.getModelo()
                + ". Lugares en la cola: " + cola.tamanio());
    }

    private void atenderSolicitud() {
        Solicitud s = cola.desencolar();   // sale el PRIMERO que llego (FIFO)
        if (s == null) {
            mensaje("No hay solicitudes en la cola.");
            return;
        }
        escribir("Atendiendo: " + s);
        if (catalogo.buscarPorId(s.getVehiculo().getId()) == null) {
            escribir("Solicitud descartada: el vehiculo ya no esta en el catalogo.");
            return;
        }
        boolean exito = transaccion.comprarVehiculo(s.getComprador(), s.getVehiculo());
        escribir(transaccion.getRegistro());   // muestra la pila de llamadas
        if (exito) {
            escribir("COMPRA EXITOSA");
        } else {
            escribir("COMPRA RECHAZADA");
        }
        guardar();
        actualizarTodo();
    }

    private void verCola() {
        escribir("Solicitudes en espera (la primera es la siguiente en atenderse):");
        escribir(cola.comoTexto());
    }

    // ------------------------------------------------------------ modo debug y reinicio

    private void modoDebug() {
        escribir("Vehiculos del catalogo y su direccion en el Heap:");
        for (int i = 0; i < catalogo.getCantidad(); i++) {
            escribir("  " + catalogo.getAuto(i).direccion() + "  <-  " + catalogo.getAuto(i).getModelo());
        }
        escribir("Nodos de la lista de favoritos de " + actual.getNombre() + ":");
        escribir(actual.getFavoritos().depurar());
        escribir("Si la direccion de un favorito es igual a la del catalogo, es el MISMO objeto.");
    }

    private void reiniciarDatos() {
        int respuesta = JOptionPane.showConfirmDialog(this,
                "Se borraran todos los datos y se cargaran los de ejemplo. Continuar?",
                "Reiniciar datos", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        catalogo = new Catalogo();      // los objetos anteriores quedan sin referencias
        usuarios = new Usuario[20];
        cola = new Cola<>();
        cargarDatosIniciales();
        guardar();
        comboUsuarios.setSelectedIndex(0);
        actualizarTodo();
        escribir("Datos reiniciados. Los objetos anteriores quedaron sin referencias: el Garbage Collector podra liberarlos.");
    }

    // ------------------------------------------------------------ actualizar lo que se ve

    private void actualizarTodo() {
        actualizarLista();
        actualizarCredito();
    }

    private void actualizarLista() {
        modeloLista.clear();
        for (int i = 0; i < catalogo.getCantidad(); i++) {
            modeloLista.addElement(catalogo.getAuto(i).toString());
        }
    }

    private void actualizarCredito() {
        etiquetaCredito.setText("   " + actual);
    }

    // ------------------------------------------------------------ utilidades

    // Devuelve el vehiculo seleccionado en la lista (la posicion de la lista coincide con la del catalogo).
    private Vehiculo seleccionado() {
        int posicion = lista.getSelectedIndex();
        if (posicion < 0) {
            mensaje("Primero selecciona un vehiculo de la lista.");
            return null;
        }
        return catalogo.getAuto(posicion);
    }

    // Agrega una linea de texto al area de resultados y baja hasta el final.
    private void escribir(String texto) {
        salida.append(texto + "\n");
        salida.setCaretPosition(salida.getDocument().getLength());
    }

    private void mensaje(String texto) {
        JOptionPane.showMessageDialog(this, texto);
    }

    // Muestra botones con las opciones y devuelve la posicion elegida (-1 si se cierra la ventana).
    private int elegir(String titulo, String[] opciones) {
        return JOptionPane.showOptionDialog(this, titulo, "DriveHeap", JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
    }

    // Pide un texto. Devuelve null si el usuario cancela o lo deja vacio.
    private String pedirTexto(String pregunta) {
        String texto = JOptionPane.showInputDialog(this, pregunta);
        if (texto == null || texto.trim().equals("")) {
            return null;
        }
        return texto.trim();
    }

    // Pide un numero entero. Devuelve null si cancela o escribe algo que no es un numero.
    private Integer pedirEntero(String pregunta) {
        String texto = pedirTexto(pregunta);
        if (texto == null) {
            return null;
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            mensaje("Escribe un numero entero valido.");
            return null;
        }
    }

    // Pide un numero con decimales. Devuelve null si cancela o escribe algo que no es un numero.
    private Double pedirDecimal(String pregunta) {
        String texto = pedirTexto(pregunta);
        if (texto == null) {
            return null;
        }
        try {
            return Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            mensaje("Escribe un numero valido.");
            return null;
        }
    }
}
