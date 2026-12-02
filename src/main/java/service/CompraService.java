package service;

import dao.CompraDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import model.Compra;
import model.DetalleCompra;
import util.Validador;

/**
 * Servicio de lógica de negocio para el registro de compras a proveedores.
 */
public class CompraService {

    private final CompraDAO compraDAO = new CompraDAO();

    public int registrarCompra(Compra compra) throws SQLException {
        if (compra == null || !Validador.esTextoValido(compra.getProveedor())) {
            throw new IllegalArgumentException("El nombre del proveedor es obligatorio.");
        }
        if (compra.getDetalles() == null || compra.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("Debe agregar al menos un producto a la compra.");
        }

        BigDecimal totalCalculado = BigDecimal.ZERO;
        for (DetalleCompra detalle : compra.getDetalles()) {
            if (detalle.getCantidad() <= 0) {
                throw new IllegalArgumentException("La cantidad comprada debe ser mayor que cero.");
            }
            if (detalle.getCostoUnitario() == null || detalle.getCostoUnitario().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("El costo unitario debe ser mayor que cero.");
            }
            BigDecimal subtotal = detalle.getCostoUnitario().multiply(BigDecimal.valueOf(detalle.getCantidad()));
            detalle.setSubtotal(subtotal);
            totalCalculado = totalCalculado.add(subtotal);
        }

        compra.setProveedor(compra.getProveedor().trim());
        compra.setTotal(totalCalculado);
        return compraDAO.registrarCompra(compra);
    }

    public List<Compra> listarRecientes(int limite) throws SQLException {
        return compraDAO.listarRecientes(limite);
    }

    public List<DetalleCompra> listarDetallesPorCompra(int compraId) throws SQLException {
        return compraDAO.listarDetallesPorCompra(compraId);
    }
}
