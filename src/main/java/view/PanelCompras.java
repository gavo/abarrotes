package view;

import controller.CompraController;
import controller.ProductoController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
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
import javax.swing.table.DefaultTableModel;
import model.Compra;
import model.DetalleCompra;
import model.Producto;
import util.FormatoUtil;
import util.Validador;

/**
 * Panel Swing para gestionar compras a proveedores y abastecimiento de stock.
 */
public class PanelCompras extends JPanel implements Refrescable {

    private final CompraController compraControlador = new CompraController();
    private final ProductoController productoControlador = new ProductoController();

    private final JTextField txtProveedor = new JTextField(18);
    private final JComboBox<Producto> cmbProducto = new JComboBox<>();
    private final JTextField txtCantidad = new JTextField("1", 5);
    private final JTextField txtCostoUnitario = new JTextField(8);
    private final JButton btnAgregar = new JButton("Agregar");
    private final JButton btnQuitar = new JButton("Quitar");

    private final DefaultTableModel modeloDetalle;
    private final JTable tablaDetalle;
    private final List<DetalleCompra> detalles = new ArrayList<>();

    private final JLabel lblTotal = new JLabel("$ 0.00");
    private final JTextField txtObservacion = new JTextField(18);
    private final JButton btnConfirmar = new JButton("Registrar Compra");
    private final JButton btnLimpiar = new JButton("Limpiar");

    private final DefaultTableModel modeloHistorial;
    private final JTable tablaHistorial;

    public PanelCompras() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloDetalle = new DefaultTableModel(
                new String[]{"Código", "Producto", "Cantidad", "Costo Unit.", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaDetalle = new JTable(modeloDetalle);

        modeloHistorial = new DefaultTableModel(
                new String[]{"ID Compra", "Fecha", "Proveedor", "Total", "Observación"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaHistorial = new JTable(modeloHistorial);

        JSplitPane divisor = new JSplitPane(JSplitPane.VERTICAL_SPLIT, crearPanelCompra(), crearPanelHistorial());
        divisor.setResizeWeight(0.62);
        add(divisor, BorderLayout.CENTER);

        configurarEventos();
    }

    private JPanel crearPanelCompra() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Nueva Compra a Proveedor"));

        JPanel barraSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        cmbProducto.setPreferredSize(new Dimension(240, 26));
        barraSuperior.add(new JLabel("Proveedor:"));
        barraSuperior.add(txtProveedor);
        barraSuperior.add(new JLabel("Producto:"));
        barraSuperior.add(cmbProducto);
        barraSuperior.add(new JLabel("Cant.:"));
        barraSuperior.add(txtCantidad);
        barraSuperior.add(new JLabel("Costo:"));
        barraSuperior.add(txtCostoUnitario);
        barraSuperior.add(btnAgregar);
        barraSuperior.add(btnQuitar);

        JPanel barraInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 5));
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 16f));
        barraInferior.add(new JLabel("Observación:"));
        barraInferior.add(txtObservacion);
        barraInferior.add(new JLabel("Total Compra:"));
        barraInferior.add(lblTotal);
        barraInferior.add(btnLimpiar);
        barraInferior.add(btnConfirmar);

        panel.add(barraSuperior, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaDetalle), BorderLayout.CENTER);
        panel.add(barraInferior, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelHistorial() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Compras Recientes"));
        panel.add(new JScrollPane(tablaHistorial), BorderLayout.CENTER);
        return panel;
    }

    private void configurarEventos() {
        cmbProducto.addActionListener(e -> {
            Producto p = (Producto) cmbProducto.getSelectedItem();
            if (p != null && p.getPrecioCompra() != null) {
                txtCostoUnitario.setText(p.getPrecioCompra().toString());
            }
        });
        btnAgregar.addActionListener(e -> agregarDetalle());
        btnQuitar.addActionListener(e -> quitarDetalle());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnConfirmar.addActionListener(e -> registrarCompra());
    }

    private void agregarDetalle() {
        Producto producto = (Producto) cmbProducto.getSelectedItem();
        if (producto == null) {
            FormatoUtil.mostrarAdvertencia(this, "No hay productos disponibles.");
            return;
        }
        try {
            int cantidad = Validador.parsearEnteroPositivo(txtCantidad.getText(), "Cantidad");
            BigDecimal costo = Validador.parsearDecimalPositivo(txtCostoUnitario.getText(), "Costo unitario");

            DetalleCompra detalle = new DetalleCompra();
            detalle.setProductoId(producto.getId());
            detalle.setCodigoProducto(producto.getCodigo());
            detalle.setNombreProducto(producto.getNombre());
            detalle.setCantidad(cantidad);
            detalle.setCostoUnitario(costo);
            detalle.setSubtotal(costo.multiply(BigDecimal.valueOf(cantidad)));
            detalles.add(detalle);
            refrescarTablaDetalle();
            txtCantidad.setText("1");
        } catch (IllegalArgumentException ex) {
            FormatoUtil.mostrarAdvertencia(this, ex.getMessage());
        }
    }

    private void quitarDetalle() {
        int fila = tablaDetalle.getSelectedRow();
        if (fila >= 0) {
            detalles.remove(fila);
            refrescarTablaDetalle();
        }
    }

    private void refrescarTablaDetalle() {
        modeloDetalle.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        for (DetalleCompra d : detalles) {
            modeloDetalle.addRow(new Object[]{
                d.getCodigoProducto(),
                d.getNombreProducto(),
                d.getCantidad(),
                FormatoUtil.formatearMoneda(d.getCostoUnitario()),
                FormatoUtil.formatearMoneda(d.getSubtotal())
            });
            total = total.add(d.getSubtotal());
        }
        lblTotal.setText(FormatoUtil.formatearMoneda(total));
    }

    private void registrarCompra() {
        try {
            Compra compra = new Compra();
            compra.setProveedor(txtProveedor.getText());
            compra.setObservacion(txtObservacion.getText().trim());
            compra.setDetalles(new ArrayList<>(detalles));

            int compraId = compraControlador.registrarCompra(compra);
            FormatoUtil.mostrarInfo(this, "Compra #" + compraId + " registrada exitosamente.");
            limpiarFormulario();
            recargarDatos();
        } catch (IllegalArgumentException ex) {
            FormatoUtil.mostrarAdvertencia(this, ex.getMessage());
        } catch (SQLException ex) {
            FormatoUtil.mostrarError(this, "Error al registrar compra: " + ex.getMessage());
        }
    }

    private void limpiarFormulario() {
        txtProveedor.setText("");
        txtObservacion.setText("");
        txtCantidad.setText("1");
        detalles.clear();
        refrescarTablaDetalle();
    }

    @Override
    public void recargarDatos() {
        try {
            cmbProducto.removeAllItems();
            for (Producto p : productoControlador.listarTodos(true)) {
                cmbProducto.addItem(p);
            }
            modeloHistorial.setRowCount(0);
            for (Compra c : compraControlador.listarRecientes(20)) {
                modeloHistorial.addRow(new Object[]{
                    c.getId(),
                    FormatoUtil.formatearFechaHora(c.getFecha()),
                    c.getProveedor(),
                    FormatoUtil.formatearMoneda(c.getTotal()),
                    c.getObservacion()
                });
            }
        } catch (SQLException ex) {
            FormatoUtil.mostrarError(this, "Error al cargar compras: " + ex.getMessage());
        }
    }
}
