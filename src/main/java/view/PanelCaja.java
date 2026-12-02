package view;

import controller.CajaController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import model.MovimientoCaja;
import model.MovimientoCaja.Tipo;
import util.FormatoUtil;
import util.Validador;

/**
 * Panel Swing para gestionar el flujo de caja (ingresos, egresos y saldo).
 */
public class PanelCaja extends JPanel implements Refrescable {

    private final CajaController controlador = new CajaController();

    private final JLabel lblIngresos = new JLabel("$ 0.00", SwingConstants.CENTER);
    private final JLabel lblEgresos = new JLabel("$ 0.00", SwingConstants.CENTER);
    private final JLabel lblSaldo = new JLabel("$ 0.00", SwingConstants.CENTER);

    private final JTextField txtDesde = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField txtHasta = new JTextField(LocalDate.now().toString(), 10);
    private final JButton btnConsultar = new JButton("Consultar");

    private final JComboBox<Tipo> cmbTipo = new JComboBox<>(Tipo.values());
    private final JTextField txtConcepto = new JTextField(22);
    private final JTextField txtMonto = new JTextField(8);
    private final JButton btnRegistrar = new JButton("Registrar Movimiento");

    private final DefaultTableModel modeloTabla;
    private final JTable tabla;

    public PanelCaja() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelSuperior = new JPanel(new BorderLayout(8, 8));
        panelSuperior.add(crearPanelResumen(), BorderLayout.NORTH);
        panelSuperior.add(crearPanelControles(), BorderLayout.CENTER);
        add(panelSuperior, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(
                new String[]{"ID", "Fecha", "Tipo", "Concepto", "Referencia", "Monto"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        btnConsultar.addActionListener(e -> recargarDatos());
        btnRegistrar.addActionListener(e -> registrarMovimiento());
    }

    private JPanel crearPanelResumen() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 12, 0));
        panel.add(crearTarjeta("Total Ingresos", lblIngresos, new Color(0, 120, 40)));
        panel.add(crearTarjeta("Total Egresos", lblEgresos, new Color(180, 30, 30)));
        panel.add(crearTarjeta("Saldo del Periodo", lblSaldo, new Color(20, 70, 150)));
        return panel;
    }

    private JPanel crearTarjeta(String titulo, JLabel valor, Color colorTexto) {
        JPanel tarjeta = new JPanel(new BorderLayout());
        tarjeta.setBorder(BorderFactory.createTitledBorder(titulo));
        valor.setFont(valor.getFont().deriveFont(Font.BOLD, 18f));
        valor.setForeground(colorTexto);
        tarjeta.add(valor, BorderLayout.CENTER);
        return tarjeta;
    }

    private JPanel crearPanelControles() {
        JPanel contenedor = new JPanel(new GridLayout(2, 1, 5, 5));

        JPanel filtro = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filtro.setBorder(BorderFactory.createTitledBorder("Filtro por Fechas (YYYY-MM-DD)"));
        filtro.add(new JLabel("Desde:"));
        filtro.add(txtDesde);
        filtro.add(new JLabel("Hasta:"));
        filtro.add(txtHasta);
        filtro.add(btnConsultar);

        JPanel registro = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        registro.setBorder(BorderFactory.createTitledBorder("Movimiento Manual de Caja"));
        registro.add(new JLabel("Tipo:"));
        registro.add(cmbTipo);
        registro.add(new JLabel("Concepto:"));
        registro.add(txtConcepto);
        registro.add(new JLabel("Monto:"));
        registro.add(txtMonto);
        registro.add(btnRegistrar);

        contenedor.add(filtro);
        contenedor.add(registro);
        return contenedor;
    }

    private void registrarMovimiento() {
        try {
            Tipo tipo = (Tipo) cmbTipo.getSelectedItem();
            BigDecimal monto = Validador.parsearDecimalPositivo(txtMonto.getText(), "Monto");
            controlador.registrarMovimientoManual(tipo, txtConcepto.getText(), monto);
            FormatoUtil.mostrarInfo(this, "Movimiento registrado en caja.");
            txtConcepto.setText("");
            txtMonto.setText("");
            recargarDatos();
        } catch (IllegalArgumentException ex) {
            FormatoUtil.mostrarAdvertencia(this, ex.getMessage());
        } catch (SQLException ex) {
            FormatoUtil.mostrarError(this, "Error al registrar movimiento: " + ex.getMessage());
        }
    }

    @Override
    public void recargarDatos() {
        try {
            LocalDate desde = LocalDate.parse(txtDesde.getText().trim());
            LocalDate hasta = LocalDate.parse(txtHasta.getText().trim());

            BigDecimal ingresos = controlador.obtenerTotalIngresos(desde, hasta);
            BigDecimal egresos = controlador.obtenerTotalEgresos(desde, hasta);
            BigDecimal saldo = controlador.obtenerSaldo(desde, hasta);

            lblIngresos.setText(FormatoUtil.formatearMoneda(ingresos));
            lblEgresos.setText(FormatoUtil.formatearMoneda(egresos));
            lblSaldo.setText(FormatoUtil.formatearMoneda(saldo));

            List<MovimientoCaja> movimientos = controlador.listarPorRangoFechas(desde, hasta);
            modeloTabla.setRowCount(0);
            for (MovimientoCaja m : movimientos) {
                modeloTabla.addRow(new Object[]{
                    m.getId(),
                    FormatoUtil.formatearFechaHora(m.getFecha()),
                    m.getTipo().name(),
                    m.getConcepto(),
                    m.getReferenciaTipo(),
                    FormatoUtil.formatearMoneda(m.getMonto())
                });
            }
        } catch (DateTimeParseException ex) {
            FormatoUtil.mostrarAdvertencia(this, "Formato de fecha inválido. Use YYYY-MM-DD.");
        } catch (IllegalArgumentException ex) {
            FormatoUtil.mostrarAdvertencia(this, ex.getMessage());
        } catch (SQLException ex) {
            FormatoUtil.mostrarError(this, "Error al consultar flujo de caja: " + ex.getMessage());
        }
    }
}
