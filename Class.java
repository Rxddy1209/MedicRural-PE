
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

public class MedicRuralGUI extends JFrame {

    private final MedicRuralPE.GestorInventario gestor;
    private final DefaultTableModel modelo;
    private final JTable tabla;

    public MedicRuralGUI() {

        gestor = MedicRuralPE.GestorInventario.obtenerInstancia();

        setTitle("MedicRural-PE - Gestión de Inventario");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        modelo = new DefaultTableModel(
                new String[]{
                    "Código",
                    "Nombre",
                    "Stock",
                    "Stock mínimo",
                    "Vencimiento",
                    "Tipo",
                    "Estado"
                }, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modelo);

        JPanel panelBotones = new JPanel(
                new GridLayout(2, 4, 8, 8));

        JButton btnRegistrar =
                new JButton("Registrar producto");

        JButton btnConsultar =
                new JButton("Consultar inventario");

        JButton btnModificar =
                new JButton("Modificar stock");

        JButton btnEntrada =
                new JButton("Registrar entrada");

        JButton btnSalida =
                new JButton("Registrar salida");

        JButton btnEliminar =
                new JButton("Eliminar producto");

        JButton btnAlertas =
                new JButton("Ver alertas");

        JButton btnReporte =
                new JButton("Reporte general");

        panelBotones.add(btnRegistrar);
        panelBotones.add(btnConsultar);
        panelBotones.add(btnModificar);
        panelBotones.add(btnEntrada);
        panelBotones.add(btnSalida);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnAlertas);
        panelBotones.add(btnReporte);

        add(panelBotones, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        btnRegistrar.addActionListener(e -> registrarProducto());
        btnConsultar.addActionListener(e -> mostrarInventario());
        btnModificar.addActionListener(e -> modificarStock());
        btnEntrada.addActionListener(e -> registrarEntrada());
        btnSalida.addActionListener(e -> registrarSalida());
        btnEliminar.addActionListener(e -> eliminarProducto());
        btnAlertas.addActionListener(e -> mostrarAlertas());
        btnReporte.addActionListener(e -> mostrarReporte());

        mostrarInventario();
    }

    // ================= REGISTRAR PRODUCTO =================

    private void registrarProducto() {

        try {
            String codigo = pedirTexto(
                    "Ingrese el código del producto:");

            if (codigo == null) return;

            String nombre = pedirTexto(
                    "Ingrese el nombre del producto:");

            if (nombre == null) return;

            Integer stock = pedirNumero(
                    "Ingrese el stock inicial:");

            if (stock == null) return;

            Integer minimo = pedirNumero(
                    "Ingrese el stock mínimo:");

            if (minimo == null) return;

            String vencimiento = pedirTexto(
                    "Ingrese el vencimiento (AAAA-MM-DD):");

            if (vencimiento == null) return;

            String tipo = pedirTexto(
                    "Ingrese el tipo de producto:");

            if (tipo == null) return;

            MedicRuralPE.Medicamento nuevo =
                    MedicRuralPE.MedicamentoFactory.crearMedicamento(
                            codigo, nombre, stock, minimo,
                            vencimiento, tipo);

            boolean agregado = gestor.agregar(nuevo);

            if (agregado) {
                JOptionPane.showMessageDialog(
                        this,
                        "Producto registrado correctamente.");

                mostrarInventario();

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Ya existe un producto con ese código.");
            }

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    // ================= CONSULTAR INVENTARIO =================

    private void mostrarInventario() {

        modelo.setRowCount(0);

        List<MedicRuralPE.Medicamento> lista = gestor.listar();

        for (MedicRuralPE.Medicamento medicamento : lista) {

            modelo.addRow(new Object[]{
                medicamento.getCodigo(),
                medicamento.getNombre(),
                medicamento.getStock(),
                medicamento.getStockMinimo(),
                medicamento.getVencimiento(),
                medicamento.getTipo(),
                medicamento.verificarStock()
            });
        }
    }

    // ================= MODIFICAR STOCK =================

    private void modificarStock() {

        String codigo = pedirTexto(
                "Ingrese el código del producto:");

        if (codigo == null) return;

        MedicRuralPE.Medicamento medicamento =
                gestor.buscar(codigo);

        if (medicamento == null) {
            mostrarNoEncontrado();
            return;
        }

        Integer cantidad = pedirNumero(
                "Ingrese el nuevo stock:");

        if (cantidad == null) return;

        try {
            gestor.actualizar(codigo, cantidad);

            JOptionPane.showMessageDialog(
                    this,
                    "Stock actualizado correctamente.");

            mostrarInventario();

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    // ================= REGISTRAR ENTRADA =================

    private void registrarEntrada() {

        String codigo = pedirTexto(
                "Ingrese el código del producto:");

        if (codigo == null) return;

        Integer cantidad = pedirNumero(
                "Ingrese la cantidad que ingresará:");

        if (cantidad == null) return;

        try {
            MedicRuralPE.Medicamento resultado =
                    gestor.entrada(codigo, cantidad);

            if (resultado == null) {
                mostrarNoEncontrado();
                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Entrada registrada correctamente.");

            mostrarInventario();

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    // ================= REGISTRAR SALIDA =================

    private void registrarSalida() {

        String codigo = pedirTexto(
                "Ingrese el código del producto:");

        if (codigo == null) return;

        Integer cantidad = pedirNumero(
                "Ingrese la cantidad que saldrá:");

        if (cantidad == null) return;

        try {
            MedicRuralPE.Medicamento resultado =
                    gestor.salida(codigo, cantidad);

            if (resultado == null) {
                mostrarNoEncontrado();
                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Salida registrada correctamente.");

            mostrarInventario();

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    // ================= ELIMINAR PRODUCTO =================

    private void eliminarProducto() {

        String codigo = pedirTexto(
                "Ingrese el código del producto que desea eliminar:");

        if (codigo == null) return;

        MedicRuralPE.Medicamento medicamento =
                gestor.buscar(codigo);

        if (medicamento == null) {
            mostrarNoEncontrado();
            return;
        }

        int confirmar = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de eliminar este producto?\n\n"
                + "Código: " + medicamento.getCodigo()
                + "\nNombre: " + medicamento.getNombre(),
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirmar == JOptionPane.YES_OPTION) {

            boolean eliminado = gestor.eliminar(codigo);

            if (eliminado) {
                JOptionPane.showMessageDialog(
                        this,
                        "Producto eliminado correctamente.");

                mostrarInventario();

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "No se pudo eliminar el producto.");
            }
        }
    }

    // ================= ALERTAS =================

    private void mostrarAlertas() {

        List<MedicRuralPE.Medicamento> lista = gestor.listar();

        StringBuilder mensaje = new StringBuilder();

        mensaje.append("PRODUCTOS CON STOCK BAJO\n");
        mensaje.append("------------------------------\n");

        List<MedicRuralPE.Medicamento> stockBajo =
                MedicRuralPE.Reporte.stockBajo(lista);

        if (stockBajo.isEmpty()) {
            mensaje.append("No hay productos con stock bajo.\n");
        } else {
            mensaje.append(
                    MedicRuralPE.Reporte.mostrar(stockBajo));
        }

        mensaje.append("\nPRODUCTOS AGOTADOS\n");
        mensaje.append("------------------------------\n");

        List<MedicRuralPE.Medicamento> agotados =
                MedicRuralPE.Reporte.agotados(lista);

        if (agotados.isEmpty()) {
            mensaje.append("No hay productos agotados.\n");
        } else {
            mensaje.append(
                    MedicRuralPE.Reporte.mostrar(agotados));
        }

        mensaje.append("\nPRODUCTOS PRÓXIMOS A VENCER\n");
        mensaje.append("------------------------------\n");

        List<MedicRuralPE.Medicamento> vencimientos =
                MedicRuralPE.Reporte.proximosAVencer(lista);

        if (vencimientos.isEmpty()) {
            mensaje.append("No hay productos próximos a vencer.\n");
        } else {
            mensaje.append(
                    MedicRuralPE.Reporte.mostrar(vencimientos));
        }

        JTextArea area = new JTextArea(
                mensaje.toString(), 20, 45);

        area.setEditable(false);

        JOptionPane.showMessageDialog(
                this,
                new JScrollPane(area),
                "Alertas del inventario",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ================= REPORTE GENERAL =================

    private void mostrarReporte() {

        String reporte =
                MedicRuralPE.Reporte.resumen(gestor.listar());

        JOptionPane.showMessageDialog(
                this,
                reporte,
                "Reporte general",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ================= MÉTODOS AUXILIARES =================

    private String pedirTexto(String mensaje) {

        String valor = JOptionPane.showInputDialog(
                this, mensaje);

        if (valor == null) {
            return null;
        }

        valor = valor.trim();

        if (valor.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "El campo no puede estar vacío.");

            return null;
        }

        return valor;
    }

    private Integer pedirNumero(String mensaje) {

        String valor = JOptionPane.showInputDialog(
                this, mensaje);

        if (valor == null) {
            return null;
        }

        try {
            int numero = Integer.parseInt(valor.trim());

            if (numero < 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Ingrese un número igual o mayor que cero.");

                return null;
            }

            return numero;

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Debe ingresar un número válido.");

            return null;
        }
    }

    private void mostrarNoEncontrado() {

        JOptionPane.showMessageDialog(
                this,
                "No se encontró un producto con ese código.",
                "Producto no encontrado",
                JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarError(Exception e) {

        JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
