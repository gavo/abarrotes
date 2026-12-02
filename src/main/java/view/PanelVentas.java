package view;

import controller.ProductoController;
import controller.VentaController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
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
import model.DetalleVenta;
import model.Producto;
import model.Venta;
import util.FormatoUtil;
import util.Validador;

/**
 * Panel Swing para el Punto de Venta (POS) e historial de ventas recientes.
 */
public class PanelVentas extends JPanel implements Refrescable {

    private final VentaController ventaControlador = new VentaController();
    private final ProductoController productoControlador = new ProductoController();

    private final JComboBox<Producto> cmbProducto = new JComboBox<>();
    private final JTextField txtCantidad = new JTextField("1", 5);
    private final JButton btnAgregar = new JButton("Agregar al Carrito");
    private final JButton btnQuitar = new JButton("Quitar Seleccionado");

    private final DefaultTableModel modeloCarrito;
    private final JTable tablaCarrito;
    private final List<DetalleVenta> carrito = new ArrayList<>();

    private final JLabel lblTotal = new JLabel("$ 0.00");
    private final JTextField txtPago = new JTextField(10);
    private final JLabel lblCambio = new JLabel("$ 0.00");
    private final JTextField txtObservacion = new JTextField(18);
    private final JButton btnConfirmar = new JButton("Confirmar Venta");
    private final JButton btnCancelar = new JButton("Vaciar Carrito");

    private final DefaultTableModel modeloHistorial;
    private final JTable tablaHistorial;

    public PanelVentas() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloCarrito = new DefaultTableModel(
                new String[]{"Código", "Producto", "Cantidad", "Precio Unit.", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaCarrito = new JTable(modeloCarrito);

        modeloHistorial = new DefaultTableModel(
                new String[]{"ID Venta", "Fecha", "Total", "Pago", "Cambio", "Observación"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaHistorial = new JTable(modeloHistorial);

        JSplitPane divisor = new JSplitPane(JSplitPane.VERTICAL_SPLIT, crearPanelVenta(), crearPanelHistorial());
        divisor.setResizeWeight(0.65);
        add(divisor, BorderLayout.CENTER);

        configurarEventos();
    }

    private JPanel crearPanelVenta() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Nueva Venta"));

        JPanel barraSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        cmbProducto.setPreferredSize(new Dimension(280, 26));
        barraSuperior.add(new JLabel("Producto:"));
        barraSuperior.add(cmbProducto);
        barraSuperior.add(new JLabel("Cantidad:"));
        barraSuperior.add(txtCantidad);
        barraSuperior.add(btnAgregar);
        barraSuperior.add(btnQuitar);

        panel.add(barraSuperior, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaCarrito), BorderLayout.CENTER);

        JPanel panelCobro = new JPanel(new GridLayout(2, 1, 5, 5));
        JPanel filaTotales = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 16f));
        lblCambio.setFont(lblCambio.getFont().deriveFont(Font.BOLD, 15f));

        filaTotales.add(new JLabel("Total:"));
        filaTotales.add(lblTotal);
        filaTotales.add(new JLabel("Pago recibido:"));
        filaTotales.add(txtPago);
        filaTotales.add(new JLabel("Cambio:"));
        filaTotales.add(lblCambio);

        JPanel filaAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        filaAcciones.add(new JLabel("Observación:"));
        filaAcciones.add(txtObservacion);
        filaAcciones.add(btnCancelar);
        filaAcciones.add(btnConfirmar);

        panelCobro.add(filaTotales);
        panelCobro.add(filaAcciones);
        panel.add(panelCobro, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearPanelHistorial() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Ventas Recientes"));
        panel.add(new JScrollPane(tablaHistorial), BorderLayout.CENTER);
        return panel;
    }

    private void configurarEventos() {
        btnAgregar.addActionListener(e -> agregarAlCarrito());
        btnQuitar.addActionListener(e -> quitarDelCarrito());
        btnCancelar.addActionListener(e -> limpiarVenta());
        btnConfirmar.addActionListener(e -> confirmarVenta());
        txtPago.getDocument().addDocumentListener((SimpleDocumentListener) e -> actualizarCambio());
    }

    private void agregarAlCarrito() {
        Producto producto = (Producto) cmbProducto.getSelectedItem();
        if (producto == null) {
            FormatoUtil.mostrarAdvertencia(this, "No hay productos activos disponibles.");
            return;
        }
        try {
            int cantidad = Validador.parsearEnteroPositivo(txtCantidad.getText(), "Cantidad");
            if (cantidad > producto.getStockActual()) {
                FormatoUtil.mostrarAdvertencia(this, "Stock insuficiente. Disponible: " + producto.getStockActual());
                return;
            }

            for (DetalleVenta d : carrito) {
                if (d.getProductoId() == producto.getId()) {
                    int nuevaCant = d.getCantidad() + cantidad;
                    if (nuevaCant > producto.getStockActual()) {
                        FormatoUtil.mostrarAdvertencia(this, "Supera el stock disponible (" + producto.getStockActual() + ").");
                        return;
                    }
                    d.setCantidad(nuevaCant);
                    d.setSubtotal(d.getPrecioUnitario().multiply(BigDecimal.valueOf(nuevaCant)));
                    refrescarCarrito();
                    return;
                }
            }

            DetalleVenta detalle = new DetalleVenta();
            detalle.setProductoId(producto.getId());
            detalle.setCodigoProducto(producto.getCodigo());
            detalle.setNombreProducto(producto.getNombre());
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(producto.getPrecioVenta());
            detalle.setSubtotal(producto.getPrecioVenta().multiply(BigDecimal.valueOf(cantidad)));
            carrito.add(detalle);
            refrescarCarrito();
            txtCantidad.setText("1");
        } catch (IllegalArgumentException ex) {
            FormatoUtil.mostrarAdvertencia(this, ex.getMessage());
        }
    }

    private void quitarDelCarrito() {
        int fila = tablaCarrito.getSelectedRow();
        if (fila >= 0) {
            carrito.remove(fila);
            refrescarCarrito();
        }
    }

    private void refrescarCarrito() {
        modeloCarrito.setRowCount(0);
        for (DetalleVenta d : carrito) {
            modeloCarrito.addRow(new Object[]{
                d.getCodigoProducto(),
                d.getNombreProducto(),
                d.getCantidad(),
                FormatoUtil.formatearMoneda(d.getPrecioUnitario()),
                FormatoUtil.formatearMoneda(d.getSubtotal())
            });
        }
        lblTotal.setText(FormatoUtil.formatearMoneda(calcularTotal()));
        actualizarCambio();
    }

    private BigDecimal calcularTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (DetalleVenta d : carrito) {
            total = total.add(d.getSubtotal());
        }
        return total;
    }

    private void actualizarCambio() {
        BigDecimal total = calcularTotal();
        try {
            BigDecimal pago = new BigDecimal(txtPago.getText().trim().replace(",", "."));
            BigDecimal cambio = pago.subtract(total);
            lblCambio.setText(FormatoUtil.formatearMoneda(cambio.max(BigDecimal.ZERO)));
        } catch (NumberFormatException ex) {
            lblCambio.setText("$ 0.00");
        }
    }

    private void confirmarVenta() {
        try {
            BigDecimal pago = Validador.parsearDecimalPositivo(txtPago.getText(), "Pago recibido");
            Venta venta = new Venta();
            venta.setPagoRecibido(pago);
            venta.setObservacion(txtObservacion.getText().trim());
            venta.setDetalles(new ArrayList<>(carrito));

            int ventaId = ventaControlador.registrarVenta(venta);
            FormatoUtil.mostrarInfo(this, "Venta #" + ventaId + " registrada exitosamente.\nCambio: "
                    + FormatoUtil.formatearMoneda(venta.getCambio()));
            limpiarVenta();
            recargarDatos();
        } catch (IllegalArgumentException ex) {
            FormatoUtil.mostrarAdvertencia(this, ex.getMessage());
        } catch (SQLException ex) {
            FormatoUtil.mostrarError(this, "No se pudo registrar la venta: " + ex.getMessage());
        }
    }

    private void limpiarVenta() {
        carrito.clear();
        txtPago.setText("");
        txtObservacion.setText("");
        txtCantidad.setText("1");
        refrescarCarrito();
    }

    @Override
    public void recargarDatos() {
        try {
            cmbProducto.removeAllItems();
            for (Producto p : productoControlador.listarTodos(true)) {
                cmbProducto.addItem(p);
            }
            modeloHistorial.setRowCount(0);
            for (Venta v : ventaControlador.listarRecientes(20)) {
                modeloHistorial.addRow(new Object[]{
                    v.getId(),
                    FormatoUtil.formatearFechaHora(v.getFecha()),
                    FormatoUtil.formatearMoneda(v.getTotal()),
                    FormatoUtil.formatearMoneda(v.getPagoRecibido()),
                    FormatoUtil.formatearMoneda(v.getCambio()),
                    v.getObservacion()
                });
            }
        } catch (SQLException ex) {
            FormatoUtil.mostrarError(this, "Error al cargar datos de ventas: " + ex.getMessage());
        }
    }
}
