package service;

import dao.ProductoDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import model.Producto;
import util.Validador;

/**
 * Servicio de lógica de negocio para la gestión de productos.
 */
public class ProductoService {

    private final ProductoDAO productoDAO = new ProductoDAO();

    public List<Producto> listarTodos(boolean soloActivos) throws SQLException {
        return productoDAO.listarTodos(soloActivos);
    }

    public List<Producto> buscar(String criterio, boolean soloActivos) throws SQLException {
        if (!Validador.esTextoValido(criterio)) {
            return listarTodos(soloActivos);
        }
        return productoDAO.buscar(criterio.trim(), soloActivos);
    }

    public int guardar(Producto producto) throws SQLException {
        validarProducto(producto);
        if (producto.getId() == 0) {
            return productoDAO.insertar(producto);
        }
        productoDAO.actualizar(producto);
        return producto.getId();
    }

    public boolean desactivar(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un producto válido.");
        }
        return productoDAO.desactivar(id);
    }

    private void validarProducto(Producto p) {
        if (p == null) {
            throw new IllegalArgumentException("Datos de producto inválidos.");
        }
        if (!Validador.esTextoValido(p.getCodigo())) {
            throw new IllegalArgumentException("El código del producto es obligatorio.");
        }
        if (!Validador.esTextoValido(p.getNombre())) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        }
        if (p.getCategoriaId() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una categoría.");
        }
        if (p.getPrecioCompra() == null || p.getPrecioCompra().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio de compra debe ser mayor que cero.");
        }
        if (p.getPrecioVenta() == null || p.getPrecioVenta().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio de venta debe ser mayor que cero.");
        }
        if (p.getStockActual() < 0 || p.getStockMinimo() < 0) {
            throw new IllegalArgumentException("Las cantidades de stock no pueden ser negativas.");
        }
        p.setCodigo(p.getCodigo().trim().toUpperCase());
        p.setNombre(p.getNombre().trim());
    }
}
