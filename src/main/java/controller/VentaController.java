package controller;

import java.sql.SQLException;
import java.util.List;
import model.DetalleVenta;
import model.Venta;
import service.VentaService;

/**
 * Controlador MVC para la gestión de ventas.
 */
public class VentaController {

    private final VentaService servicio = new VentaService();

    public int registrarVenta(Venta venta) throws SQLException {
        return servicio.registrarVenta(venta);
    }

    public List<Venta> listarRecientes(int limite) throws SQLException {
        return servicio.listarRecientes(limite);
    }

    public List<DetalleVenta> listarDetallesPorVenta(int ventaId) throws SQLException {
        return servicio.listarDetallesPorVenta(ventaId);
    }
}
