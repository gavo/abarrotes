package controller;

import java.sql.SQLException;
import java.util.List;
import model.MovimientoInventario;
import model.MovimientoInventario.Tipo;
import model.Producto;
import service.InventarioService;

/**
 * Controlador MVC para el control de inventario y alertas de stock.
 */
public class InventarioController {

    private final InventarioService servicio = new InventarioService();

    public List<Producto> listarProductos() throws SQLException {
        return servicio.listarTodosProductos();
    }

    public List<Producto> listarProductosConStockBajo() throws SQLException {
        return servicio.listarProductosConStockBajo();
    }

    public List<MovimientoInventario> listarMovimientosRecientes(int limite) throws SQLException {
        return servicio.listarMovimientosRecientes(limite);
    }

    public void registrarAjuste(int productoId, Tipo tipo, int cantidad, String motivo) throws SQLException {
        servicio.registrarAjuste(productoId, tipo, cantidad, motivo);
    }
}
