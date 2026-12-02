package view;

import java.awt.BorderLayout;
import java.awt.Component;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;

/**
 * Ventana principal de la aplicación de gestión de venta de abarrotes.
 */
public class VentanaPrincipal extends JFrame {

    private final JTabbedPane pestanas = new JTabbedPane();

    public VentanaPrincipal() {
        setTitle("Sistema de Gestión - Venta de Abarrotes");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 720);
        setLocationRelativeTo(null);

        PanelVentas panelVentas = new PanelVentas();
        PanelProductos panelProductos = new PanelProductos();
        PanelCategorias panelCategorias = new PanelCategorias();
        PanelCompras panelCompras = new PanelCompras();
        PanelInventario panelInventario = new PanelInventario();
        PanelCaja panelCaja = new PanelCaja();

        pestanas.addTab("Ventas (POS)", panelVentas);
        pestanas.addTab("Productos", panelProductos);
        pestanas.addTab("Categorías", panelCategorias);
        pestanas.addTab("Compras", panelCompras);
        pestanas.addTab("Inventario", panelInventario);
        pestanas.addTab("Flujo de Caja", panelCaja);

        pestanas.addChangeListener(e -> recargarPestanaActual());

        add(pestanas, BorderLayout.CENTER);
        recargarPestanaActual();
    }

    private void recargarPestanaActual() {
        Component seleccionado = pestanas.getSelectedComponent();
        if (seleccionado instanceof Refrescable refrescable) {
            refrescable.recargarDatos();
        }
    }
}
