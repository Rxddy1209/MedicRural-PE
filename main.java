import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

// Sistema de gestion de inventario medico MedicRural-PE.
public class MedicRuralPE {

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            new MedicRuralGUI().setVisible(true);
        });
    }

    // Clase que representa un medicamento o insumo medico.
    static class Medicamento {

        private String codigo;
        private String nombre;
        private int stock;
        private int stockMinimo;
        private String vencimiento;
        private String tipo;

        public Medicamento(String codigo, String nombre, int stock,
                int stockMinimo, String vencimiento, String tipo) {

            if (codigo == null || codigo.trim().isEmpty()
                    || nombre == null || nombre.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "El codigo y el nombre son obligatorios.");
            }

            if (stock < 0 || stockMinimo < 0) {
                throw new IllegalArgumentException(
                        "Las cantidades no pueden ser negativas.");
            }

            try {
                LocalDate.parse(vencimiento);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException(
                        "La fecha debe tener el formato AAAA-MM-DD.");
            }

            this.codigo = codigo.trim().toUpperCase();
            this.nombre = nombre.trim();
            this.stock = stock;
            this.stockMinimo = stockMinimo;
            this.vencimiento = vencimiento;
            this.tipo = (tipo == null || tipo.trim().isEmpty())
                    ? "Medicamento" : tipo;
        }

        // Getters para consultar los datos desde la interfaz grafica.
        public String getCodigo() {
            return codigo;
        }

        public String getNombre() {
            return nombre;
        }

        public int getStock() {
            return stock;
        }

        public int getStockMinimo() {
            return stockMinimo;
        }

        public String getVencimiento() {
            return vencimiento;
        }

        public String getTipo() {
            return tipo;
        }

        // Actualiza la cantidad total del inventario.
        public void actualizarStock(int cantidad) {
            if (cantidad < 0) {
                throw new IllegalArgumentException(
                        "El stock no puede ser negativo.");
            }
            this.stock = cantidad;
        }

        // Registra el ingreso de productos.
        public void registrarEntrada(int cantidad) {
            if (cantidad <= 0) {
                throw new IllegalArgumentException(
                        "La cantidad de entrada debe ser mayor que cero.");
            }
            this.stock += cantidad;
        }

        // Registra la salida de productos.
        public void registrarSalida(int cantidad) {
            if (cantidad <= 0) {
                throw new IllegalArgumentException(
                        "La cantidad de salida debe ser mayor que cero.");
            }

            if (cantidad > stock) {
                throw new IllegalArgumentException(
                        "No hay stock suficiente para realizar la salida.");
            }

            this.stock -= cantidad;
        }

        // Verifica el estado del inventario.
        public String verificarStock() {
            if (stock == 0) {
                return "AGOTADO";
            }

            if (stock <= stockMinimo) {
                return "STOCK BAJO";
            }

            return "NORMAL";
        }

        // Comprueba si el producto vence en los proximos 30 dias.
        public boolean proximoAVencer() {
            LocalDate fechaVencimiento = LocalDate.parse(vencimiento);

            long diferencia =
                    java.time.temporal.ChronoUnit.DAYS.between(
                            LocalDate.now(), fechaVencimiento);

            return diferencia >= 0 && diferencia <= 30;
        }

        // Convierte los datos del medicamento a formato JSON.
        public JsonObject aJson() {
            JsonObject objeto = new JsonObject();

            objeto.addProperty("codigo", codigo);
            objeto.addProperty("nombre", nombre);
            objeto.addProperty("stock", stock);
            objeto.addProperty("stock_minimo", stockMinimo);
            objeto.addProperty("vencimiento", vencimiento);
            objeto.addProperty("tipo", tipo);

            return objeto;
        }
    }

    // Representa el establecimiento de salud rural.
    static class Establecimiento {

        private String nombre;
        private String accesibilidad;
        private int diasReserva;

        public Establecimiento(String nombre, String accesibilidad,
                int diasReserva) {

            this.nombre = nombre;
            this.accesibilidad = accesibilidad.toLowerCase();
            this.diasReserva = diasReserva;
        }

        public String calcularRiesgo() {

            if (accesibilidad.equals("baja") || diasReserva <= 3) {
                return "ALTO";
            }

            if (diasReserva <= 7) {
                return "MEDIO";
            }

            return "BAJO";
        }
    }

    // Registra los movimientos del inventario.
    static class Movimiento {

        private String codigo;
        private String tipo;
        private int cantidad;
        private String fecha;

        public Movimiento(String codigo, String tipo, int cantidad) {

            this.codigo = codigo;
            this.tipo = tipo;
            this.cantidad = cantidad;

            this.fecha = LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }

        public JsonObject aJson() {
            JsonObject objeto = new JsonObject();

            objeto.addProperty("codigo", codigo);
            objeto.addProperty("tipo", tipo);
            objeto.addProperty("cantidad", cantidad);
            objeto.addProperty("fecha", fecha);

            return objeto;
        }
    }

    // Patron Factory para crear medicamentos e insumos.
    static class MedicamentoFactory {

        public static Medicamento crearMedicamento(
                String codigo, String nombre, int stock,
                int minimo, String vencimiento, String tipo) {

            return new Medicamento(
                    codigo, nombre, stock, minimo, vencimiento, tipo);
        }
    }

    // Patron Singleton: mantiene una unica instancia del inventario.
    static class GestorInventario {

        private static GestorInventario instancia;

        private final List<Medicamento> recursos;
        private final List<Movimiento> movimientos;
        private final Establecimiento establecimiento;

        private final Path archivoDatos = Path.of("medicamentos.json");

        private final Gson gson =
                new GsonBuilder().setPrettyPrinting().create();

        private GestorInventario() {

            recursos = new ArrayList<>();
            movimientos = new ArrayList<>();

            establecimiento = new Establecimiento(
                    "Centro de Salud Rural Santa Rosa, Chugur, Cajamarca",
                    "media", 7);

            cargarDatos();
        }

        public static synchronized GestorInventario obtenerInstancia() {

            if (instancia == null) {
                instancia = new GestorInventario();
            }

            return instancia;
        }

        // Busca un producto por su codigo.
        public Medicamento buscar(String codigo) {

            String codigoNormalizado =
                    codigo.trim().toUpperCase();

            for (Medicamento recurso : recursos) {
                if (recurso.codigo.equals(codigoNormalizado)) {
                    return recurso;
                }
            }

            return null;
        }

        // Agrega un nuevo producto.
        public void agregar(Medicamento recurso) {

            if (buscar(recurso.codigo) != null) {
                throw new IllegalArgumentException(
                        "Ya existe un producto con ese codigo.");
            }

            recursos.add(recurso);
            guardarDatos();
        }

        // Elimina un producto por su codigo.
        public boolean eliminar(String codigo) {

            Medicamento recurso = buscar(codigo);

            if (recurso == null) {
                return false;
            }

            recursos.remove(recurso);
            guardarDatos();
            return true;
        }

        // Actualiza el stock total.
        public Medicamento actualizar(String codigo, int nuevaCantidad) {

            Medicamento recurso = buscar(codigo);

            if (recurso == null) {
                throw new IllegalArgumentException(
                        "No se encontro el producto.");
            }

            recurso.actualizarStock(nuevaCantidad);
            guardarDatos();

            return recurso;
        }

        // Registra una entrada de productos.
        public Medicamento entrada(String codigo, int cantidad) {

            Medicamento recurso = buscar(codigo);

            if (recurso == null) {
                throw new IllegalArgumentException(
                        "No se encontro el producto.");
            }

            recurso.registrarEntrada(cantidad);

            movimientos.add(
                    new Movimiento(codigo, "ENTRADA", cantidad));

            guardarDatos();

            return recurso;
        }

        // Registra una salida de productos.
        public Medicamento salida(String codigo, int cantidad) {

            Medicamento recurso = buscar(codigo);

            if (recurso == null) {
                throw new IllegalArgumentException(
                        "No se encontro el producto.");
            }

            recurso.registrarSalida(cantidad);

            movimientos.add(
                    new Movimiento(codigo, "SALIDA", cantidad));

            guardarDatos();

            return recurso;
        }

        public List<Medicamento> listar() {
            return recursos;
        }

        public List<Movimiento> getMovimientos() {
            return movimientos;
        }

        public Establecimiento getEstablecimiento() {
            return establecimiento;
        }

        // Guarda el inventario y los movimientos en JSON.
        public void guardarDatos() {

            JsonObject datos = new JsonObject();

            JsonArray medicamentosJson = new JsonArray();

            for (Medicamento recurso : recursos) {
                medicamentosJson.add(recurso.aJson());
            }

            JsonArray movimientosJson = new JsonArray();

            for (Movimiento movimiento : movimientos) {
                movimientosJson.add(movimiento.aJson());
            }

            datos.add("medicamentos", medicamentosJson);
            datos.add("movimientos", movimientosJson);

            try {
                Files.writeString(
                        archivoDatos, gson.toJson(datos));

            } catch (IOException e) {
                throw new RuntimeException(
                        "No se pudieron guardar los datos: "
                        + e.getMessage());
            }
        }

        // Carga los datos almacenados.
        public void cargarDatos() {

            if (!Files.exists(archivoDatos)) {

                recursos.add(MedicamentoFactory.crearMedicamento(
                        "M001", "Paracetamol", 100, 20,
                        "2027-12-31", "Medicamento"));

                recursos.add(MedicamentoFactory.crearMedicamento(
                        "M002", "Amoxicilina", 10, 20,
                        "2027-06-30", "Medicamento"));

                recursos.add(MedicamentoFactory.crearMedicamento(
                        "I001", "Guantes descartables", 0, 30,
                        "2028-01-31", "Insumo medico"));

                guardarDatos();
                return;
            }

            try {

                String contenido = Files.readString(archivoDatos);

                JsonObject datos =
                        JsonParser.parseString(contenido)
                                .getAsJsonObject();

                JsonArray medicamentosJson =
                        datos.getAsJsonArray("medicamentos");

                if (medicamentosJson != null) {

                    for (int i = 0; i < medicamentosJson.size(); i++) {

                        JsonObject item =
                                medicamentosJson.get(i).getAsJsonObject();

                        String tipo = item.has("tipo")
                                ? item.get("tipo").getAsString()
                                : "Medicamento";

                        recursos.add(
                                MedicamentoFactory.crearMedicamento(
                                        item.get("codigo").getAsString(),
                                        item.get("nombre").getAsString(),
                                        item.get("stock").getAsInt(),
                                        item.get("stock_minimo").getAsInt(),
                                        item.get("vencimiento").getAsString(),
                                        tipo));
                    }
                }

                JsonArray movimientosJson =
                        datos.getAsJsonArray("movimientos");

                if (movimientosJson != null) {

                    for (int i = 0; i < movimientosJson.size(); i++) {

                        JsonObject item =
                                movimientosJson.get(i).getAsJsonObject();

                        Movimiento movimiento = new Movimiento(
                                item.get("codigo").getAsString(),
                                item.get("tipo").getAsString(),
                                item.get("cantidad").getAsInt());

                        movimiento.fecha =
                                item.get("fecha").getAsString();

                        movimientos.add(movimiento);
                    }
                }

            } catch (Exception e) {

                throw new RuntimeException(
                        "No se pudo cargar el inventario: "
                        + e.getMessage());
            }
        }
    }

    // Clase encargada de generar consultas y reportes.
    static class Reporte {

        // Productos con stock bajo.
        public static List<Medicamento> stockBajo(
                List<Medicamento> recursos) {

            return recursos.stream()
                    .filter(r -> r.verificarStock()
                            .equals("STOCK BAJO"))
                    .collect(Collectors.toList());
        }

        // Productos agotados.
        public static List<Medicamento> agotados(
                List<Medicamento> recursos) {

            return recursos.stream()
                    .filter(r -> r.verificarStock()
                            .equals("AGOTADO"))
                    .collect(Collectors.toList());
        }

        // Productos proximos a vencer.
        public static List<Medicamento> proximosAVencer(
                List<Medicamento> recursos) {

            return recursos.stream()
                    .filter(Medicamento::proximoAVencer)
                    .collect(Collectors.toList());
        }

        // Obtiene los nombres de los productos.
        public static List<String> nombres(
                List<Medicamento> recursos) {

            return recursos.stream()
                    .map(r -> r.nombre)
                    .collect(Collectors.toList());
        }

        // Muestra los productos en consola.
        public static void mostrar(List<Medicamento> recursos) {

            if (recursos.isEmpty()) {
                System.out.println(
                        "No hay productos para mostrar.");
                return;
            }

            System.out.printf("%n%-8s %-25s %8s %12s %-12s%n",
                    "CODIGO", "PRODUCTO", "STOCK",
                    "MINIMO", "ESTADO");

            System.out.println("-".repeat(70));

            for (Medicamento r : recursos) {

                String nombreCorto = r.nombre.length() > 25
                        ? r.nombre.substring(0, 25)
                        : r.nombre;

                System.out.printf("%-8s %-25s %8d %12d %-12s%n",
                        r.codigo, nombreCorto, r.stock,
                        r.stockMinimo, r.verificarStock());
            }
        }

        // Genera un resumen general del inventario.
        public static void resumen(GestorInventario gestor) {

            System.out.println(
                    "\n========== REPORTE GENERAL ==========");

            System.out.println(
                    "Total de productos: "
                    + gestor.recursos.size());

            System.out.println(
                    "Stock bajo: "
                    + stockBajo(gestor.recursos).size());

            System.out.println(
                    "Agotados: "
                    + agotados(gestor.recursos).size());

            System.out.println(
                    "Proximos a vencer (30 dias): "
                    + proximosAVencer(gestor.recursos).size());

            System.out.println(
                    "Riesgo del establecimiento: "
                    + gestor.establecimiento.calcularRiesgo());

            mostrar(gestor.recursos);
        }
    }
}
