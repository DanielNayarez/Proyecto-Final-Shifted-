# DriveHeap (versión simple con ventana y base de datos)

Catálogo de autos Toyota seminuevos. Es la versión simple de consola, a la que se le agregó, de la forma más sencilla posible:

- **Una ventana (Swing):** botones y una lista, en lugar del menú de consola.
- **Una base de datos (SQLite):** los cambios se guardan en el archivo `driveheap.db` y se recuperan al volver a abrir.

## Cómo ejecutarlo en VS Code

1. *File → Open Folder* y elige la carpeta `DriveHeapSimple_GUI` (la que contiene `pom.xml`).
2. Espera a que VS Code cargue el proyecto. La primera vez descarga el driver de SQLite (necesita internet).
   Si hace falta: clic derecho en `pom.xml` → **Maven → Reload Project**.
3. Abre `src/main/java/Main.java` y pulsa **▶ Run**. Se abre la ventana.

Swing viene incluido en el JDK, no hay que instalar nada más. El archivo `driveheap.db` se crea solo en la carpeta del proyecto.

## Cómo usar la ventana

- A la izquierda aparece la **lista de vehículos**. Selecciona uno para usar los botones que lo necesitan
  (eliminar, cambiar precio, favorito, solicitar compra).
- Arriba eliges el **usuario actual** (Ana o Luis).
- En el centro aparecen los **resultados** de cada acción.

## Los 15 archivos (en `src/main/java/`)

| Archivo | Qué es | Cambio respecto a la versión de consola |
|---|---|---|
| `Vehiculo`, `AutoGasolina`, `AutoElectrico` | Modelo de los autos | Igual |
| `Usuario`, `Solicitud` | Usuario y petición de compra | Igual |
| `Nodo`, `ListaSimple`, `Cola` | Estructuras genéricas hechas a mano | `ListaSimple.depurar()` y `Cola.comoTexto()` ahora **devuelven** el texto en vez de imprimirlo |
| `Catalogo` | El TDA (arreglo dinámico) | Igual |
| `Ordenamientos`, `Busquedas` | Burbuja, selección, inserción; lineal y binaria | Igual |
| `Transaccion` | La compra paso a paso (Call Stack) | Guarda el texto en un registro, en lugar de imprimirlo |
| **`BaseDatos`** | **Nuevo:** guarda y carga con SQLite | |
| **`Ventana`** | **Nuevo:** la interfaz gráfica | Reemplaza al menú de `Main` |
| `Main` | Solo abre la ventana | Pasó de 328 a 7 líneas |

Lo que se estudió de estructuras de datos **no cambió**. Solo se agregaron dos archivos nuevos.

## Cómo funciona la base de datos

Se usa la idea más simple: **guardar todo de una vez** y **cargar todo al abrir**.

- `guardarTodo`: borra las tablas (`DELETE`) y las vuelve a llenar (`INSERT`). Se ejecuta después de cada cambio.
- `cargarTodo`: lee las tablas (`SELECT`) al abrir y reconstruye los objetos.
- Todo el guardado va dentro de una **transacción** (`setAutoCommit(false)` y `commit()`): o se guarda completo, o no se guarda.

**Tres tablas:**

| Tabla | Columnas | Guarda |
|---|---|---|
| `vehiculo` | id, tipo (G/E), modelo, anio, kilometraje, precio, vendido, extra | Los autos (`extra` = tanque o autonomía) |
| `usuario` | nombre, credito | Los usuarios |
| `relacion` | usuario, vehiculo_id, clase (F/P) | Qué auto es **F**avorito o **P**ropio de cada usuario |

Al cargar, los favoritos y propios se enlazan a los **mismos objetos** del catálogo: no se crean copias, así el garaje compartido sigue funcionando.

**Qué NO se guarda:** la cola de solicitudes (solo vive mientras el programa está abierto).

Para ver el contenido de `driveheap.db` dentro de VS Code, instala la extensión **SQLite Viewer** y haz clic en el archivo.

## Qué hace cada botón

| Botón | Tema de la materia |
|---|---|
| Agregar vehículo / Eliminar seleccionado | Arreglo dinámico, TDA, Garbage Collector |
| Cambiar precio | Referencias compartidas |
| Ordenar catálogo | Ordenamientos y Big-O |
| Buscar por id | Búsqueda lineal vs. binaria |
| Marcar como favorito / Ver favoritos y compras | Lista simple |
| Solicitar compra / Ver cola | Cola (FIFO) |
| Atender siguiente solicitud | Cola + Call Stack (LIFO) |
| Modo debug | Stack y Heap, direcciones de memoria |
| Reiniciar datos de ejemplo | Vuelve al estado inicial y guarda |

## Demostración sugerida

1. Selecciona el Corolla y pulsa **Modo debug**: el Corolla del catálogo y el de Ana tienen la misma dirección.
2. Con el Corolla seleccionado, **Cambiar precio**: Ana y Luis lo ven cambiado.
3. **Ordenar catálogo** por precio con los tres algoritmos, y **Buscar por id** (104).
4. Selecciona el Camry; con **Luis** pulsa **Solicitar compra**; cambia a **Ana** y vuelve a solicitarlo; **Ver cola**.
5. **Atender siguiente solicitud** dos veces: Luis es rechazado (crédito) y Ana compra. Se ve la pila de llamadas.
6. **Cierra la ventana y vuelve a ejecutar**: el Camry sigue vendido y Ana conserva su nuevo crédito.
7. Elimina el Yaris. Si quieren volver al inicio: **Reiniciar datos de ejemplo**.

## Qué se quitó respecto a la versión de consola

La opción de **registrar usuario** (no es de estructuras de datos; Ana y Luis alcanzan) y el menú de texto, que reemplazan los botones.
