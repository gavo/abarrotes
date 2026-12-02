package controller;

import java.sql.SQLException;
import java.util.List;
import model.Compra;
import model.DetalleCompra;
import service.CompraService;

/**
 * Controlador MVC para la gestión de compras a proveedores.
 */
public class CompraController {

    private final CompraService servicio = new CompraService();

    public int registrarCompra(Compra compra) throws SQLException {
        return servicio.registrarCompra(compra);
    }

    public List<Compra> listarRecientes(int limite) throws SQLException {
        return servicio.listarRecientes(limite);
    }

    public List<DetalleCompra> listarDetallesPorCompra(int compraId) throws SQLException {
        return servicio.listarDetallesPorCompra(compraId);
    }
}
