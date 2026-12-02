package view;

import controller.CategoriaController;
import controller.ProductoController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.Categoria;
import model.Producto;
import util.FormatoUtil;
import util.Validador;

/**
 * Panel Swing para gestionar el catálogo de productos.
 */
public class PanelProductos extends JPanel implements Refrescable {

    private final ProductoController controlador = new ProductoController();
    private final CategoriaController categoriaControlador = new CategoriaController();

    private final JTextField txtCodigo = new JTextField(12);
    private final JTextField txtNombre = new JTextField(20);
    private final JTextField txtDescripcion = new JTextField(22);
    private final JComboBox<Categoria> cmbCategoria = new JComboBox<>();
    private final JTextField txtPrecioCompra = new JTextField(8);
    private final JTextField txtPrecioVenta = new JTextField(8);
    private final JTextField txtStockInicial = new JTextField(6);
    private final JTextField txtStockMinimo = new JTextField(6);
    private final JTextField txtUnidad = new JTextField("Pieza", 10);
    private final JCheckBox chkActivo = new JCheckBox("Activo", true);

    private final JTextField txtBuscar = new JTextField(20);
    private final JButton btnBuscar = new JButton("Buscar");
    private final JButton btnGuardar = new JButton("Guardar");
    private final JButton btnLimpiar = new JButton("Limpiar");
    private final JButton btnDesactivar = new JButton("Desactivar");

    private final DefaultTableModel modeloTabla;
    private final JTable tabla;
    private int idSeleccionado = 0;

    public PanelProductos() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(crearFormulario(), BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(new String[]{
            "ID", "Código", "Nombre", "Categoría", "P. Compra", "P. Venta",
            "Stock", "Stock Mín.", "Unidad", "Estado"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarSeleccion();
            }
        });

        JPanel panelCentro = new JPanel(new BorderLayout(5, 5));
        JPanel barraBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barraBusqueda.add(new JLabel("Buscar (código, nombre o categoría):"));
        barraBusqueda.add(txtBuscar);
        barraBusqueda.add(btnBuscar);
        panelCentro.add(barraBusqueda, BorderLayout.NORTH);
        panelCentro.add(new JScrollPane(tabla), BorderLayout.CENTER);

        add(panelCentro, BorderLayout.CENTER);
        configurarEventos();
    }

    private JPanel crearFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Datos del Producto"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 5, 4, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Código:"), gbc);
        gbc.gridx = 1;
        panel.add(txtCodigo, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 3;
        panel.add(txtNombre, gbc);

        gbc.gridx = 4;
        panel.add(new JLabel("Categoría:"), gbc);
        gbc.gridx = 5;
        panel.add(cmbCategoria, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("P. Compra:"), gbc);
        gbc.gridx = 1;
        panel.add(txtPrecioCompra, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("P. Venta:"), gbc);
        gbc.gridx = 3;
        panel.add(txtPrecioVenta, gbc);

        gbc.gridx = 4;
        panel.add(new JLabel("Unidad:"), gbc);
        gbc.gridx = 5;
        panel.add(txtUnidad, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Stock Inicial:"), gbc);
        gbc.gridx = 1;
        panel.add(txtStockInicial, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("Stock Mínimo:"), gbc);
        gbc.gridx = 3;
        panel.add(txtStockMinimo, gbc);

        gbc.gridx = 4;
        panel.add(new JLabel("Descripción:"), gbc);
        gbc.gridx = 5;
        panel.add(txtDescripcion, gbc);

        JPanel filaBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filaBotones.add(chkActivo);
        filaBotones.add(btnGuardar);
        filaBotones.add(btnLimpiar);
        filaBotones.add(btnDesactivar);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 6;
        panel.add(filaBotones, gbc);

        return panel;
    }

    private void configurarEventos() {
        btnGuardar.addActionListener(e -> guardarProducto());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnDesactivar.addActionListener(e -> desactivarProducto());
        btnBuscar.addActionListener(e -> buscarProductos());
        txtBuscar.addActionListener(e -> buscarProductos());
    }

    private void guardarProducto() {
        try {
            Categoria cat = (Categoria) cmbCategoria.getSelectedItem();
            if (cat == null) {
                throw new IllegalArgumentException("Debe crear y seleccionar una categoría primero.");
            }
            Producto p = new Producto();
            p.setId(idSeleccionado);
            p.setCodigo(txtCodigo.getText());
            p.setNombre(txtNombre.getText());
            p.setDescripcion(txtDescripcion.getText());
            p.setCategoriaId(cat.getId());
            p.setPrecioCompra(Validador.parsearDecimalPositivo(txtPrecioCompra.getText(), "Precio Compra"));
            p.setPrecioVenta(Validador.parsearDecimalPositivo(txtPrecioVenta.getText(), "Precio Venta"));
            int stockIni = idSeleccionado == 0
                    ? Validador.parsearEnteroNoNegativo(txtStockInicial.getText(), "Stock Inicial")
                    : 0;
            p.setStockActual(stockIni);
            p.setStockMinimo(Validador.parsearEnteroNoNegativo(txtStockMinimo.getText(), "Stock Mínimo"));
            p.setUnidadMedida(Validador.esTextoValido(txtUnidad.getText()) ? txtUnidad.getText().trim() : "Pieza");
            p.setActivo(chkActivo.isSelected());

            controlador.guardar(p);
            FormatoUtil.mostrarInfo(this, "Producto guardado correctamente.");
            limpiarFormulario();
            recargarDatos();
        } catch (IllegalArgumentException ex) {
            FormatoUtil.mostrarAdvertencia(this, ex.getMessage());
        } catch (SQLException ex) {
            FormatoUtil.mostrarError(this, "Error de base de datos: " + ex.getMessage());
        }
    }

    private void desactivarProducto() {
        if (idSeleccionado <= 0) {
            FormatoUtil.mostrarAdvertencia(this, "Seleccione un producto de la tabla.");
            return;
        }
        if (!FormatoUtil.confirmar(this, "¿Desea desactivar el producto seleccionado?")) {
            return;
        }
        try {
            controlador.desactivar(idSeleccionado);
            FormatoUtil.mostrarInfo(this, "Producto desactivado.");
            limpiarFormulario();
            recargarDatos();
        } catch (SQLException ex) {
            FormatoUtil.mostrarError(this, "Error al desactivar producto: " + ex.getMessage());
        }
    }

    private void buscarProductos() {
        try {
            llenarTabla(controlador.buscar(txtBuscar.getText(), false));
        } catch (SQLException ex) {
            FormatoUtil.mostrarError(this, "Error al buscar productos: " + ex.getMessage());
        }
    }

    private void cargarSeleccion() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return;
        }
        idSeleccionado = (int) modeloTabla.getValueAt(fila, 0);
        txtCodigo.setText(String.valueOf(modeloTabla.getValueAt(fila, 1)));
        txtNombre.setText(String.valueOf(modeloTabla.getValueAt(fila, 2)));
        String nombreCat = String.valueOf(modeloTabla.getValueAt(fila, 3));
        for (int i = 0; i < cmbCategoria.getItemCount(); i++) {
            if (cmbCategoria.getItemAt(i).getNombre().equals(nombreCat)) {
                cmbCategoria.setSelectedIndex(i);
                break;
            }
        }
        txtPrecioCompra.setText(String.valueOf(modeloTabla.getValueAt(fila, 4)));
        txtPrecioVenta.setText(String.valueOf(modeloTabla.getValueAt(fila, 5)));
        txtStockInicial.setText(String.valueOf(modeloTabla.getValueAt(fila, 6)));
        txtStockInicial.setEnabled(false);
        txtStockMinimo.setText(String.valueOf(modeloTabla.getValueAt(fila, 7)));
        txtUnidad.setText(String.valueOf(modeloTabla.getValueAt(fila, 8)));
        chkActivo.setSelected("Activo".equals(modeloTabla.getValueAt(fila, 9)));
    }

    private void limpiarFormulario() {
        idSeleccionado = 0;
        txtCodigo.setText("");
        txtNombre.setText("");
        txtDescripcion.setText("");
        txtPrecioCompra.setText("");
        txtPrecioVenta.setText("");
        txtStockInicial.setText("0");
        txtStockInicial.setEnabled(true);
        txtStockMinimo.setText("5");
        txtUnidad.setText("Pieza");
        chkActivo.setSelected(true);
        tabla.clearSelection();
    }

    private void llenarTabla(List<Producto> productos) {
        modeloTabla.setRowCount(0);
        for (Producto p : productos) {
            modeloTabla.addRow(new Object[]{
                p.getId(),
                p.getCodigo(),
                p.getNombre(),
                p.getNombreCategoria(),
                p.getPrecioCompra(),
                p.getPrecioVenta(),
                p.getStockActual(),
                p.getStockMinimo(),
                p.getUnidadMedida(),
                p.isActivo() ? "Activo" : "Inactivo"
            });
        }
    }

    @Override
    public void recargarDatos() {
        try {
            cmbCategoria.removeAllItems();
            for (Categoria c : categoriaControlador.listarTodas(true)) {
                cmbCategoria.addItem(c);
            }
            llenarTabla(controlador.listarTodos(false));
        } catch (SQLException ex) {
            FormatoUtil.mostrarError(this, "Error al cargar productos: " + ex.getMessage());
        }
    }
}
