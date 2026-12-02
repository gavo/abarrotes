package service;

import dao.InventarioDAO;
import dao.ProductoDAO;
import java.sql.SQLException;
import java.util.List;
import model.MovimientoInventario;
import model.MovimientoInventario.Tipo;
import model.Producto;
import util.Validador;

/**
 * Servicio de lógica de negocio para control de existencias y ajustes de inventario.
 */
public class InventarioService {

    private final InventarioDAO inventarioDAO = new InventarioDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();

    public List<Producto> listarTodosProductos() throws SQLException {
        return productoDAO.listarTodos(true);
    }

    public List<Producto> listarProductosConStockBajo() throws SQLException {
        return productoDAO.listarStockBajo();
    }

    public List<MovimientoInventario> listarMovimientosRecientes(int limite) throws SQLException {
        return inventarioDAO.listarMovimientos(limite);
    }

    public void registrarAjuste(int productoId, Tipo tipo, int cantidad, String motivo) throws SQLException {
        if (productoId <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un producto válido.");
        }
        if (tipo == null) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de movimiento.");
        }
        if (tipo == Tipo.AJUSTE && cantidad < 0) {
            throw new IllegalArgumentException("El stock ajustado no puede ser negativo.");
        }
        if (tipo != Tipo.AJUSTE && cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad del movimiento debe ser mayor que cero.");
        }
        if (!Validador.esTextoValido(motivo)) {
            throw new IllegalArgumentException("Debe indicar el motivo del movimiento de inventario.");
        }
        inventarioDAO.registrarAjuste(productoId, tipo, cantidad, motivo.trim());
    }
}
