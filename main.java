
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class MedicRuralPE {

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            new MedicRuralGUI().setVisible(true);
        });
    }

    // ================= MEDICAMENTO =================

    public static class Medicamento {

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
                        "El código y el nombre son obligatorios.");
            }

            if (stock < 0 || stockMinimo < 0) {
                throw new IllegalArgumentException(
                        "El stock no puede ser negativo.");
            }

            LocalDate.parse(vencimiento);

            this.codigo = codigo.trim();
            this.nombre = nombre.trim();
            this.stock = stock;
            this.stockMinimo = stockMinimo;
            this.vencimiento = vencimiento;
            this.tipo = tipo;
        }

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

        public void actualizarStock(int cantidad) {
            if (cantidad < 0) {
                throw new IllegalArgumentException(
                        "El stock no puede ser negativo.");
            }
            stock = cantidad;
        }

        public void registrarEntrada(int cantidad) {
            if (cantidad <= 0) {
                throw new IllegalArgumentException(
                        "La cantidad debe ser mayor que cero.");
            }
            stock += cantidad;
        }

        public void registrarSalida(int cantidad) {
            if (cantidad <= 0) {
                throw new IllegalArgumentException(
                        "La cantidad debe ser mayor que cero.");
            }

            if (cantidad > stock) {
                throw new IllegalArgumentException(
                        "No hay suficiente stock disponible.");
            }

            stock -= cantidad;
        }

        public String verificarStock() {
            if (stock == 0) {
                return "AGOTADO";
            } else if (stock <= stockMinimo) {
                return "STOCK BAJO";
            }
            return "NORMAL";
        }

        public boolean proximoAVencer() {
            LocalDate fecha = LocalDate.parse(vencimiento);
            long dias = ChronoUnit.DAYS.between(
                    LocalDate.now(), fecha);

            return dias >= 0 && dias <= 30;
        }

        public JsonElement aJson(Gson gson) {
            return gson.toJsonTree(this);
        }
    }

    // ================= ESTABLECIMIENTO =================

    public static class Establecimiento {

        private String nombre;
        private String accesibilidad;
        private int diasReserva;

        public Establecimiento(String nombre,
                String accesibilidad, int diasReserva) {
            this.nombre = nombre;
            this.accesibilidad = accesibilidad;
            this.diasReserva = diasReserva;
        }

        public String getNombre() {
            return nombre;
        }

        public String calcularRiesgo() {
            if (diasReserva <= 3
                    || "Difícil".equalsIgnoreCase(accesibilidad)) {
                return "ALTO";
            } else if (diasReserva <= 7) {
                return "MEDIO";
            }
            return "BAJO";
        }
    }

    // ================= MOVIMIENTO =================

    public static class Movimiento {

        private String codigo;
        private String tipo;
        private int cantidad;
        private String fecha;

        public Movimiento(String codigo, String tipo, int cantidad) {
            this.codigo = codigo;
            this.tipo = tipo;
            this.cantidad = cantidad;
            this.fecha = LocalDate.now().toString();
        }

        public String getCodigo() {
            return codigo;
        }

        public String getTipo() {
            return tipo;
        }

        public int getCantidad() {
            return cantidad;
        }

        public String getFecha() {
            return fecha;
        }
    }

    // ================= FACTORY =================

    public static class MedicamentoFactory {

        public static Medicamento crearMedicamento(
                String codigo,
                String nombre,
                int stock,
                int minimo,
                String vencimiento,
                String tipo) {

            return new Medicamento(
                    codigo, nombre, stock, minimo, vencimiento, tipo);
        }
    }

    // ================= GESTOR DE INVENTARIO =================

    public static class GestorInventario {

        private static GestorInventario instancia;

        private final List<Medicamento> medicamentos;
        private final List<Movimiento> movimientos;
        private final Establecimiento establecimiento;

        private final Gson gson;
        private final Path archivo;

        private GestorInventario() {

            medicamentos = new ArrayList<>();
            movimientos = new ArrayList<>();

            establecimiento = new Establecimiento(
                    "Centro de Salud Rural",
                    "Difícil",
                    5);

            gson = new GsonBuilder()
                    .setPrettyPrinting()
                    .create();

            archivo = Path.of("medicamentos.json");

            cargar();
        }

        public static GestorInventario obtenerInstancia() {
            if (instancia == null) {
                instancia = new GestorInventario();
            }
            return instancia;
        }

        public Establecimiento getEstablecimiento() {
            return establecimiento;
        }

        public List<Medicamento> listar() {
            return new ArrayList<>(medicamentos);
        }

        public List<Movimiento> getMovimientos() {
            return new ArrayList<>(movimientos);
        }

        public Medicamento buscar(String codigo) {

            for (Medicamento medicamento : medicamentos) {
                if (medicamento.getCodigo()
                        .equalsIgnoreCase(codigo.trim())) {
                    return medicamento;
                }
            }

            return null;
        }

        public boolean agregar(Medicamento medicamento) {

            if (medicamento == null) {
                return false;
            }

            if (buscar(medicamento.getCodigo()) != null) {
                return false;
            }

            medicamentos.add(medicamento);
            guardar();

            return true;
        }

        // NUEVA FUNCIÓN: ELIMINAR PRODUCTO

        public boolean eliminar(String codigo) {

            Medicamento medicamento = buscar(codigo);

            if (medicamento == null) {
                return false;
            }

            medicamentos.remove(medicamento);
            guardar();

            return true;
        }

        public Medicamento actualizar(String codigo, int cantidad) {

            Medicamento medicamento = buscar(codigo);

            if (medicamento == null) {
                return null;
            }

            medicamento.actualizarStock(cantidad);
            guardar();

            return medicamento;
        }

        public Medicamento entrada(String codigo, int cantidad) {

            Medicamento medicamento = buscar(codigo);

            if (medicamento == null) {
                return null;
            }

            medicamento.registrarEntrada(cantidad);

            movimientos.add(new Movimiento(
                    codigo, "ENTRADA", cantidad));

            guardar();

            return medicamento;
        }

        public Medicamento salida(String codigo, int cantidad) {

            Medicamento medicamento = buscar(codigo);

            if (medicamento == null) {
                return null;
            }

            medicamento.registrarSalida(cantidad);

            movimientos.add(new Movimiento(
                    codigo, "SALIDA", cantidad));

            guardar();

            return medicamento;
        }

        private void guardar() {

            try {
                String json = gson.toJson(medicamentos);
                Files.writeString(archivo, json);

            } catch (IOException e) {
                throw new RuntimeException(
                        "No se pudo guardar el inventario.", e);
            }
        }

        private void cargar() {

            if (!Files.exists(archivo)) {
                return;
            }

            try {
                String contenido = Files.readString(archivo);

                if (contenido.trim().isEmpty()) {
                    return;
                }

                JsonArray datos = JsonParser
                        .parseString(contenido)
                        .getAsJsonArray();

                for (JsonElement elemento : datos) {

                    Medicamento medicamento = gson.fromJson(
                            elemento, Medicamento.class);

                    if (medicamento != null) {
                        medicamentos.add(medicamento);
                    }
                }

            } catch (Exception e) {
                System.out.println(
                        "Error al cargar inventario: "
                        + e.getMessage());
            }
        }
    }

    // ================= REPORTES =================

    public static class Reporte {

        public static List<Medicamento> stockBajo(
                List<Medicamento> lista) {

            List<Medicamento> resultado = new ArrayList<>();

            for (Medicamento medicamento : lista) {
                if (medicamento.getStock() > 0
                        && medicamento.getStock()
                        <= medicamento.getStockMinimo()) {
                    resultado.add(medicamento);
                }
            }

            return resultado;
        }

        public static List<Medicamento> agotados(
                List<Medicamento> lista) {

            List<Medicamento> resultado = new ArrayList<>();

            for (Medicamento medicamento : lista) {
                if (medicamento.getStock() == 0) {
                    resultado.add(medicamento);
                }
            }

            return resultado;
        }

        public static List<Medicamento> proximosAVencer(
                List<Medicamento> lista) {

            List<Medicamento> resultado = new ArrayList<>();

            for (Medicamento medicamento : lista) {
                if (medicamento.proximoAVencer()) {
                    resultado.add(medicamento);
                }
            }

            return resultado;
        }

        public static List<String> nombres(
                List<Medicamento> lista) {

            List<String> resultado = new ArrayList<>();

            for (Medicamento medicamento : lista) {
                resultado.add(medicamento.getNombre());
            }

            return resultado;
        }

        public static String mostrar(List<Medicamento> lista) {

            StringBuilder texto = new StringBuilder();

            for (Medicamento medicamento : lista) {
                texto.append(medicamento.getCodigo())
                        .append(" - ")
                        .append(medicamento.getNombre())
                        .append(" - Stock: ")
                        .append(medicamento.getStock())
                        .append("\n");
            }

            return texto.toString();
        }

        public static String resumen(List<Medicamento> lista) {

            int unidades = 0;

            for (Medicamento medicamento : lista) {
                unidades += medicamento.getStock();
            }

            return "Productos registrados: " + lista.size()
                    + "\nUnidades disponibles: " + unidades
                    + "\nProductos con stock bajo: "
                    + stockBajo(lista).size()
                    + "\nProductos agotados: "
                    + agotados(lista).size()
                    + "\nPróximos a vencer: "
                    + proximosAVencer(lista).size();
        }
    }
}
