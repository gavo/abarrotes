package view;

import controller.CategoriaController;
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
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.Categoria;
import util.FormatoUtil;

/**
 * Panel Swing para gestionar el catálogo de categorías.
 */
public class PanelCategorias extends JPanel implements Refrescable {

    private final CategoriaController controlador = new CategoriaController();

    private final JTextField txtNombre = new JTextField(22);
    private final JTextField txtDescripcion = new JTextField(28);
    private final JCheckBox chkActivo = new JCheckBox("Activo", true);
    private final JButton btnGuardar = new JButton("Guardar");
    private final JButton btnLimpiar = new JButton("Limpiar");
    private final JButton btnDesactivar = new JButton("Desactivar");

    private final DefaultTableModel modeloTabla;
    private final JTable tabla;

    private int idSeleccionado = 0;

    public PanelCategorias() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(crearFormulario(), BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(new String[]{"ID", "Nombre", "Descripción", "Estado"}, 0) {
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

        add(new JScrollPane(tabla), BorderLayout.CENTER);
        configurarEventos();
    }

    private JPanel crearFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Datos de la Categoría"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Nombre:"), gbc);

        gbc.gridx = 1;
        panel.add(txtNombre, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("Descripción:"), gbc);

        gbc.gridx = 3;
        panel.add(txtDescripcion, gbc);

        gbc.gridx = 4;
        panel.add(chkActivo, gbc);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botones.add(btnGuardar);
        botones.add(btnLimpiar);
        botones.add(btnDesactivar);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 5;
        panel.add(botones, gbc);

        return panel;
    }

    private void configurarEventos() {
        btnGuardar.addActionListener(e -> guardarCategoria());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnDesactivar.addActionListener(e -> desactivarCategoria());
    }

    private void guardarCategoria() {
        try {
            Categoria categoria = new Categoria();
            categoria.setId(idSeleccionado);
            categoria.setNombre(txtNombre.getText());
            categoria.setDescripcion(txtDescripcion.getText());
            categoria.setActivo(chkActivo.isSelected());

            controlador.guardar(categoria);
            FormatoUtil.mostrarInfo(this, "Categoría guardada correctamente.");
            limpiarFormulario();
            recargarDatos();
        } catch (IllegalArgumentException ex) {
            FormatoUtil.mostrarAdvertencia(this, ex.getMessage());
        } catch (SQLException ex) {
            FormatoUtil.mostrarError(this, "Error de base de datos: " + ex.getMessage());
        }
    }

    private void desactivarCategoria() {
        if (idSeleccionado <= 0) {
            FormatoUtil.mostrarAdvertencia(this, "Seleccione una categoría de la tabla.");
            return;
        }
        if (!FormatoUtil.confirmar(this, "¿Desea desactivar la categoría seleccionada?")) {
            return;
        }
        try {
            controlador.desactivar(idSeleccionado);
            FormatoUtil.mostrarInfo(this, "Categoría desactivada.");
            limpiarFormulario();
            recargarDatos();
        } catch (SQLException ex) {
            FormatoUtil.mostrarError(this, "No se pudo desactivar la categoría: " + ex.getMessage());
        }
    }

    private void cargarSeleccion() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return;
        }
        idSeleccionado = (int) modeloTabla.getValueAt(fila, 0);
        txtNombre.setText(String.valueOf(modeloTabla.getValueAt(fila, 1)));
        Object desc = modeloTabla.getValueAt(fila, 2);
        txtDescripcion.setText(desc != null ? desc.toString() : "");
        chkActivo.setSelected("Activo".equals(modeloTabla.getValueAt(fila, 3)));
    }

    private void limpiarFormulario() {
        idSeleccionado = 0;
        txtNombre.setText("");
        txtDescripcion.setText("");
        chkActivo.setSelected(true);
        tabla.clearSelection();
    }

    @Override
    public void recargarDatos() {
        try {
            List<Categoria> categorias = controlador.listarTodas(false);
            modeloTabla.setRowCount(0);
            for (Categoria c : categorias) {
                modeloTabla.addRow(new Object[]{
                    c.getId(),
                    c.getNombre(),
                    c.getDescripcion(),
                    c.isActivo() ? "Activo" : "Inactivo"
                });
            }
        } catch (SQLException ex) {
            FormatoUtil.mostrarError(this, "Error al cargar categorías: " + ex.getMessage());
        }
    }
}
