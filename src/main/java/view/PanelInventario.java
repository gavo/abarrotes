package view;

import controller.InventarioController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.MovimientoInventario;
import model.MovimientoInventario.Tipo;
import model.Producto;
import util.FormatoUtil;
import util.Validador;

/**
 * Panel Swing para control de existencias, alertas de stock mínimo y ajustes manuales.
 */
public class PanelInventario extends JPanel implements Refrescable {

    private final InventarioController controlador = new InventarioController();

    private final JComboBox<Producto> cmbProducto = new JComboBox<>();
    private final JComboBox<Tipo> cmbTipo = new JComboBox<>(Tipo.values());
    private final JTextField txtCantidad = new JTextField(6);
    private final JTextField txtMotivo = new JTextField(20);
    private final JButton btnAplicar = new JButton("Aplicar Ajuste");
    private final JLabel lblAlertaStock = new JLabel(" ");

    private final DefaultTableModel modeloStock;
    private final JTable tablaStock;

    private final DefaultTableModel modeloMovimientos;
    private final JTable tablaMovimientos;

    public PanelInventario() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(crearPanelAjuste(), BorderLayout.NORTH);

        modeloStock = new DefaultTableModel(
                new String[]{"ID", "Código", "Producto", "Categoría", "Stock Actual", "Stock Mínimo", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaStock = new JTable(modeloStock);
        configurarRenderizadorAlertas();

        modeloMovimientos = new DefaultTableModel(
                new String[]{"Fecha", "Código", "Producto", "Tipo", "Cantidad", "Anterior", "Nuevo", "Motivo"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaMovimientos = new JTable(modeloMovimientos);

        JPanel panelStock = new JPanel(new BorderLayout());
        panelStock.setBorder(BorderFactory.createTitledBorder("Existencias Actuales"));
        panelStock.add(lblAlertaStock, BorderLayout.NORTH);
        panelStock.add(new JScrollPane(tablaStock), BorderLayout.CENTER);

        JPanel panelMovs = new JPanel(new BorderLayout());
        panelMovs.setBorder(BorderFactory.createTitledBorder("Historial de Movimientos de Inventario"));
        panelMovs.add(new JScrollPane(tablaMovimientos), BorderLayout.CENTER);

        JSplitPane divisor = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelStock, panelMovs);
        divisor.setResizeWeight(0.5);
        add(divisor, BorderLayout.CENTER);

        btnAplicar.addActionListener(e -> aplicarAjuste());
    }

    private JPanel crearPanelAjuste() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Ajuste Manual de Inventario"));
        cmbProducto.setPreferredSize(new Dimension(230, 26));

        panel.add(new JLabel("Producto:"));
        panel.add(cmbProducto);
        panel.add(new JLabel("Tipo:"));
        panel.add(cmbTipo);
        panel.add(new JLabel("Cantidad:"));
        panel.add(txtCantidad);
        panel.add(new JLabel("Motivo:"));
        panel.add(txtMotivo);
        panel.add(btnAplicar);
        return panel;
    }

    private void configurarRenderizadorAlertas() {
        tablaStock.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    String estado = String.valueOf(table.getValueAt(row, 6));
                    if ("STOCK BAJO".equals(estado)) {
                        c.setBackground(new Color(255, 224, 224));
                        c.setForeground(new Color(140, 0, 0));
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        });
    }

    private void aplicarAjuste() {
        Producto producto = (Producto) cmbProducto.getSelectedItem();
        if (producto == null) {
            FormatoUtil.mostrarAdvertencia(this, "No hay productos disponibles.");
            return;
        }
        try {
            Tipo tipo = (Tipo) cmbTipo.getSelectedItem();
            int cantidad = tipo == Tipo.AJUSTE
                    ? Validador.parsearEnteroNoNegativo(txtCantidad.getText(), "Stock nuevo")
                    : Validador.parsearEnteroPositivo(txtCantidad.getText(), "Cantidad");

            controlador.registrarAjuste(producto.getId(), tipo, cantidad, txtMotivo.getText());
            FormatoUtil.mostrarInfo(this, "Movimiento de inventario registrado.");
            txtCantidad.setText("");
            txtMotivo.setText("");
            recargarDatos();
        } catch (IllegalArgumentException ex) {
            FormatoUtil.mostrarAdvertencia(this, ex.getMessage());
        } catch (SQLException ex) {
            FormatoUtil.mostrarError(this, "Error al ajustar inventario: " + ex.getMessage());
        }
    }

    @Override
    public void recargarDatos() {
        try {
            List<Producto> productos = controlador.listarProductos();
            List<Producto> stockBajo = controlador.listarProductosConStockBajo();

            cmbProducto.removeAllItems();
            modeloStock.setRowCount(0);
            for (Producto p : productos) {
                cmbProducto.addItem(p);
                modeloStock.addRow(new Object[]{
                    p.getId(),
                    p.getCodigo(),
                    p.getNombre(),
                    p.getNombreCategoria(),
                    p.getStockActual(),
                    p.getStockMinimo(),
                    p.tieneStockBajo() ? "STOCK BAJO" : "OK"
                });
            }

            if (stockBajo.isEmpty()) {
                lblAlertaStock.setText(" Todos los productos cuentan con stock suficiente.");
                lblAlertaStock.setForeground(new Color(0, 110, 0));
            } else {
                lblAlertaStock.setText(" ATENCIÓN: " + stockBajo.size() + " producto(s) con stock bajo o agotado.");
                lblAlertaStock.setForeground(new Color(180, 0, 0));
            }

            modeloMovimientos.setRowCount(0);
            for (MovimientoInventario m : controlador.listarMovimientosRecientes(30)) {
                modeloMovimientos.addRow(new Object[]{
                    FormatoUtil.formatearFechaHora(m.getFecha()),
                    m.getCodigoProducto(),
                    m.getNombreProducto(),
                    m.getTipo().name(),
                    m.getCantidad(),
                    m.getStockAnterior(),
                    m.getStockNuevo(),
                    m.getMotivo()
                });
            }
        } catch (SQLException ex) {
            FormatoUtil.mostrarError(this, "Error al cargar inventario: " + ex.getMessage());
        }
    }
}
