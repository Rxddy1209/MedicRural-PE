import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MedicRuralGUI extends JFrame {

    private final MedicRuralPE.GestorInventario gestor;
    private JTable tabla;
    private DefaultTableModel modelo;

    public MedicRuralGUI() {

        gestor = MedicRuralPE.GestorInventario.obtenerInstancia();

        setTitle("MedicRural-PE | Sistema de Inventario Médico");
        setSize(1050, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        construirInterfaz();
        mostrarInventario();
    }

    private void construirInterfaz() {

        setLayout(new BorderLayout(10, 10));

        // Encabezado
        JLabel titulo = new JLabel(
                "MEDICRURAL-PE - INVENTARIO MÉDICO",
                SwingConstants.CENTER
        );

        titulo.setFont(new Font("Arial", Font.BOLD, 23));
        titulo.setForeground(Color.WHITE);
        titulo.setOpaque(true);
        titulo.setBackground(new Color(25, 75, 115));
        titulo.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        add(titulo, BorderLayout.NORTH);

        // Tabla de inventario
        modelo = new DefaultTableModel(
                new String[]{
                    "Código", "Producto", "Stock",
                    "Stock mínimo", "Vencimiento", "Tipo", "Estado"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        tabla.setRowHeight(27);
        tabla.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        JScrollPane desplazamiento = new JScrollPane(tabla);
        add(desplazamiento, BorderLayout.CENTER);

        // Panel de botones
        JPanel panelBotones = new JPanel(new GridLayout(5, 2, 10, 10));
        panelBotones.setBorder(
                BorderFactory.createEmptyBorder(10, 15, 15, 15)
        );

        agregarBoton(panelBotones, "Registrar producto",
                e -> registrarProducto());

        agregarBoton(panelBotones, "Ver inventario",
                e -> mostrarInventario());

        agregarBoton(panelBotones, "Modificar stock",
                e -> modificarStock());

        agregarBoton(panelBotones, "Registrar entrada",
                e -> registrarEntrada());

        agregarBoton(panelBotones, "Registrar salida",
                e -> registrarSalida());

        // NUEVO BOTÓN: ELIMINAR PRODUCTO
        agregarBoton(panelBotones, "Eliminar producto",
                e -> eliminarProducto());

        agregarBoton(panelBotones, "Alertas de stock",
                e -> mostrarAlertas());

        agregarBoton(panelBotones, "Próximos a vencer",
                e -> mostrarVencimientos());

        agregarBoton(panelBotones, "Reporte general",
                e -> mostrarReporte());

        add(panelBotones, BorderLayout.SOUTH);
    }

    // Crea botones y conecta sus eventos.
    private void agregarBoton(
            JPanel panel,
            String texto,
            java.awt.event.ActionListener accion) {

        JButton boton = new JButton(texto);

        boton.setFont(new Font("Arial", Font.BOLD, 13));
        boton.setBackground(new Color(225, 238, 248));
        boton.setFocusPainted(false);
        boton.addActionListener(accion);

        panel.add(boton);
    }

    // Registra un nuevo medicamento o insumo.
    private void registrarProducto() {

        try {
            String codigo = pedirTexto("Ingrese el código:");
            if (codigo == null) return;

            String nombre = pedirTexto("Ingrese el nombre:");
            if (nombre == null) return;

            Integer stock = pedirNumero("Stock inicial:", 0);
            if (stock == null) return;

            Integer minimo = pedirNumero("Stock mínimo:", 0);
            if (minimo == null) return;

            String fecha = pedirTexto(
                    "Fecha de vencimiento (AAAA-MM-DD):"
            );
            if (fecha == null) return;

            String tipo = pedirTexto(
                    "Tipo (Medicamento/Insumo médico):"
            );
            if (tipo == null) return;

            if (tipo.trim().isEmpty()) {
                tipo = "Medicamento";
            }

            MedicRuralPE.Medicamento nuevo =
                    MedicRuralPE.MedicamentoFactory.crearMedicamento(
                            codigo, nombre, stock, minimo, fecha, tipo
                    );

            gestor.agregar(nuevo);

            JOptionPane.showMessageDialog(
                    this,
                    "Producto registrado correctamente."
            );

            mostrarInventario();

        } catch (RuntimeException ex) {
            mostrarError(ex);
        }
    }

    // Muestra todos los productos.
    private void mostrarInventario() {
        mostrarTabla(gestor.listar());
    }

    // Modifica el stock total.
    private void modificarStock() {

        try {
            String codigo = pedirTexto("Código del producto:");
            if (codigo == null) return;

            Integer cantidad = pedirNumero(
                    "Ingrese la nueva cantidad:", 0
            );

            if (cantidad == null) return;

            MedicRuralPE.Medicamento producto =
                    gestor.actualizar(codigo, cantidad);

            JOptionPane.showMessageDialog(
                    this,
                    "Stock actualizado.\nEstado: "
                    + producto.verificarStock()
            );

            mostrarInventario();

        } catch (RuntimeException ex) {
            mostrarError(ex);
        }
    }

    // Registra el ingreso de productos.
    private void registrarEntrada() {

        try {
            String codigo = pedirTexto("Código del producto:");
            if (codigo == null) return;

            Integer cantidad = pedirNumero(
                    "Cantidad que ingresa:", 1
            );

            if (cantidad == null) return;

            MedicRuralPE.Medicamento producto =
                    gestor.entrada(codigo, cantidad);

            JOptionPane.showMessageDialog(
                    this,
                    "Entrada registrada.\nStock actual: "
                    + producto.getStock()
            );

            mostrarInventario();

        } catch (RuntimeException ex) {
            mostrarError(ex);
        }
    }

    // Registra la salida de productos.
    private void registrarSalida() {

        try {
            String codigo = pedirTexto("Código del producto:");
            if (codigo == null) return;

            Integer cantidad = pedirNumero(
                    "Cantidad que sale:", 1
            );

            if (cantidad == null) return;

            MedicRuralPE.Medicamento producto =
                    gestor.salida(codigo, cantidad);

            JOptionPane.showMessageDialog(
                    this,
                    "Salida registrada.\nStock actual: "
                    + producto.getStock()
            );

            mostrarInventario();

        } catch (RuntimeException ex) {
            mostrarError(ex);
        }
    }

    // Elimina un producto del inventario despues de confirmar.
    private void eliminarProducto() {

        try {
            String codigo = pedirTexto(
                    "Código del producto que desea eliminar:");

            if (codigo == null) return;

            MedicRuralPE.Medicamento producto =
                    gestor.buscar(codigo);

            if (producto == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "No se encontró un producto con ese código.",
                        "Producto no encontrado",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            int confirmar = JOptionPane.showConfirmDialog(
                    this,
                    "¿Está seguro de eliminar este producto?\n\n"
                    + "Código: " + producto.getCodigo() + "\n"
                    + "Producto: " + producto.getNombre(),
                    "Confirmar eliminación",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (confirmar == JOptionPane.YES_OPTION) {

                boolean eliminado = gestor.eliminar(codigo);

                if (eliminado) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Producto eliminado correctamente.");

                    mostrarInventario();
                }
            }

        } catch (RuntimeException ex) {
            mostrarError(ex);
        }
    }

    // Muestra los productos con stock bajo o agotado.
    private void mostrarAlertas() {

        List<MedicRuralPE.Medicamento> bajos =
                MedicRuralPE.Reporte.stockBajo(gestor.listar());

        List<MedicRuralPE.Medicamento> agotados =
                MedicRuralPE.Reporte.agotados(gestor.listar());

        java.util.ArrayList<MedicRuralPE.Medicamento> resultados =
                new java.util.ArrayList<>();

        resultados.addAll(bajos);
        resultados.addAll(agotados);

        mostrarTabla(resultados);
    }

    // Muestra los productos próximos a vencer.
    private void mostrarVencimientos() {

        List<MedicRuralPE.Medicamento> productos =
                MedicRuralPE.Reporte.proximosAVencer(
                        gestor.listar()
                );

        mostrarTabla(productos);
    }

    // Genera el reporte general.
    private void mostrarReporte() {

        int total = gestor.listar().size();

        int bajos = MedicRuralPE.Reporte.stockBajo(
                gestor.listar()
        ).size();

        int agotados = MedicRuralPE.Reporte.agotados(
                gestor.listar()
        ).size();

        int vencimientos = MedicRuralPE.Reporte.proximosAVencer(
                gestor.listar()
        ).size();

        String riesgo = gestor.getEstablecimiento()
                .calcularRiesgo();

        String mensaje =
                "========== REPORTE GENERAL ==========\n\n"
                + "Total de productos: " + total + "\n"
                + "Stock bajo: " + bajos + "\n"
                + "Productos agotados: " + agotados + "\n"
                + "Próximos a vencer: " + vencimientos + "\n"
                + "Riesgo del establecimiento: " + riesgo;

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Reporte de MedicRural-PE",
                JOptionPane.INFORMATION_MESSAGE
        );

    }

    // Actualiza visualmente la tabla.
    private void mostrarTabla(
            List<MedicRuralPE.Medicamento> productos) {

        modelo.setRowCount(0);

        for (MedicRuralPE.Medicamento producto : productos) {

            modelo.addRow(new Object[]{
                producto.getCodigo(),
                producto.getNombre(),
                producto.getStock(),
                producto.getStockMinimo(),
                producto.getVencimiento(),
                producto.getTipo(),
                producto.verificarStock()
            });
        }
    }

    // Solicita un texto al usuario.
    private String pedirTexto(String mensaje) {

        String valor = JOptionPane.showInputDialog(this, mensaje);

        if (valor == null) return null;

        if (valor.trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "El campo no puede estar vacío."
            );
            return null;
        }

        return valor.trim();
    }

    // Solicita números enteros y valida el mínimo.
    private Integer pedirNumero(String mensaje, int minimo) {

        String valor = JOptionPane.showInputDialog(this, mensaje);

        if (valor == null) return null;

        try {
            int numero = Integer.parseInt(valor.trim());

            if (numero < minimo) {
                throw new NumberFormatException();
            }

            return numero;

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Ingrese un número entero igual o mayor que "
                    + minimo
            );

            return null;
        }
    }

    // Presenta los errores al usuario.
    private void mostrarError(RuntimeException ex) {

        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Error del sistema",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
