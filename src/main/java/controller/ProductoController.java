package controller;

import java.sql.SQLException;
import java.util.List;
import model.Producto;
import service.ProductoService;

/**
 * Controlador MVC para la gestión de productos.
 */
public class ProductoController {

    private final ProductoService servicio = new ProductoService();

    public List<Producto> listarTodos(boolean soloActivos) throws SQLException {
        return servicio.listarTodos(soloActivos);
    }

    public List<Producto> buscar(String criterio, boolean soloActivos) throws SQLException {
        return servicio.buscar(criterio, soloActivos);
    }

    public int guardar(Producto producto) throws SQLException {
        return servicio.guardar(producto);
    }

    public boolean desactivar(int id) throws SQLException {
        return servicio.desactivar(id);
    }
}
